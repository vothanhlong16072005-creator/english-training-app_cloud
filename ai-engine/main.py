import asyncio
import os
import json
import re
import tempfile

from fastapi import FastAPI, HTTPException, UploadFile, File, Form
from faster_whisper import WhisperModel
from youtube_transcript_api import YouTubeTranscriptApi
from groq import Groq
from Levenshtein import distance as levenshtein_distance
from dotenv import load_dotenv


load_dotenv()
groq_api_key = os.getenv("GROQ_API_KEY")
groq_client = Groq(api_key=groq_api_key) if groq_api_key else None


# Load Faster-Whisper 1 lần khi khởi động (mặc định tiny.en để tránh OOM 512MB RAM trên Render Free)
WHISPER_MODEL_SIZE = os.getenv("WHISPER_MODEL_SIZE", "tiny.en")
MAX_TRANSCRIPT_SENTENCES = int(os.getenv("MAX_TRANSCRIPT_SENTENCES", "60"))
print(f"Loading Whisper model ({WHISPER_MODEL_SIZE})...")
whisper_model = WhisperModel(WHISPER_MODEL_SIZE, device="cpu", compute_type="int8")
print("Whisper ready!")

app = FastAPI()


# =====================
# ROOT
# =====================
@app.get("/")
def root():
    return {"message": "AI Engine is running!"}


# =====================
# TRANSCRIPT YOUTUBE
# =====================
@app.get("/transcript/{video_id}")
async def get_transcript(video_id: str):
    try:
        # 1. Lấy transcript từ YouTube
        ytt = YouTubeTranscriptApi()
        try:
            fetched = ytt.fetch(video_id, languages=["en", "en-GB", "en-US"])
        except Exception:
            transcript_list = ytt.list(video_id)
            first = next(iter(transcript_list))
            fetched = first.fetch()

        # Xây dựng danh sách segment thô từ YouTube
        raw_segments = []
        for item in fetched:
            raw_segments.append({
                "content": item.text.strip(),
                "start_time": round(item.start, 2),
                "original_end_time": round(item.start + item.duration, 2),
            })

        # Sửa thời gian chồng chéo: end_time của segment hiện tại
        # = start_time của segment tiếp theo (đảm bảo không overlap)
        sentences = []
        for i, seg in enumerate(raw_segments):
            if i < len(raw_segments) - 1:
                end_time = raw_segments[i + 1]["start_time"]
            else:
                end_time = seg["original_end_time"]
            
            sentences.append({
                "content": seg["content"],
                "start_time": seg["start_time"],
                "end_time": end_time,
                "order_index": i
            })

        # Giới hạn tối đa MAX_TRANSCRIPT_SENTENCES câu để xử lý nhanh video dài 20+ phút
        sentences = sentences[:MAX_TRANSCRIPT_SENTENCES]

        # 2. Gọi Groq song song theo batch
        sentences_with_ai = await enrich_with_groq(sentences)

        return {
            "video_id": video_id,
            "total": len(sentences_with_ai),
            "sentences": sentences_with_ai
        }

    except Exception as e:
        import traceback
        err_text = str(e)
        print(f"--- LỖI TRANSCRIPT ---\n{traceback.format_exc()}")
        if (
            "blocking requests from your IP" in err_text
            or "IpBlocked" in err_text
            or "RequestBlocked" in err_text
        ):
            raise HTTPException(
                status_code=503,
                detail="YOUTUBE_CLOUD_IP_BLOCKED: YouTube blocked Render's cloud datacenter IP from auto-fetching captions.",
            )
        raise HTTPException(status_code=500, detail=err_text)


# =====================
# DỊCH + IPA (batch)
# =====================
async def _enrich_batch_with_groq(batch_start: int, batch: list) -> dict:
    numbered = "\n".join(
        f'{batch_start + i}|{s["content"]}' for i, s in enumerate(batch)
    )

    prompt = f"""You are a language assistant.
Each line has format: INDEX|ENGLISH_SENTENCE
Translate each to Vietnamese and provide IPA (American English).

Return ONLY a valid JSON array. No explanation, no markdown, no code block.
Each object must have: "index" (integer), "translation", "ipa"
The index must match exactly with input.

Input:
{numbered}"""

    batch_results = {}
    try:
        response = await asyncio.to_thread(
            groq_client.chat.completions.create,
            model="llama-3.1-8b-instant",
            messages=[{"role": "user", "content": prompt}],
            temperature=0.2,
            max_tokens=4096,
        )

        raw = response.choices[0].message.content.strip()

        # Strip markdown nếu có
        if raw.startswith("```"):
            raw = raw.split("```")[1]
            if raw.startswith("json"):
                raw = raw[4:]
        raw = raw.strip()

        # Extract JSON array
        start = raw.find("[")
        end = raw.rfind("]") + 1
        if start == -1 or end == 0:
            raise ValueError("Không tìm thấy JSON array trong response")

        data_list = json.loads(raw[start:end])

        for item in data_list:
            if isinstance(item, dict) and "index" in item:
                batch_results[int(item["index"])] = item

        print(f"✓ Groq batch {batch_start}–{batch_start + len(batch) - 1} xong!")

    except Exception as e:
        import traceback
        print(f"=== GROQ LỖI batch {batch_start}: {e} ===")
        print(traceback.format_exc())

    return batch_results


async def enrich_with_groq(sentences):
    """Dịch và lấy IPA cho các câu song song theo batch để tránh timeout."""
    if not groq_client:
        print("=== GROQ_API_KEY chưa cấu hình, bỏ qua dịch/IPA ===")
        for sentence in sentences:
            sentence["translation"] = ""
            sentence["ipa"] = ""
        return sentences

    BATCH_SIZE = 30
    tasks = [
        _enrich_batch_with_groq(batch_start, sentences[batch_start : batch_start + BATCH_SIZE])
        for batch_start in range(0, len(sentences), BATCH_SIZE)
    ]
    batch_dicts = await asyncio.gather(*tasks)

    all_results = {}
    for bd in batch_dicts:
        all_results.update(bd)

    # Ghép kết quả vào sentences
    for i, sentence in enumerate(sentences):
        item = all_results.get(i)
        if item:
            sentence["translation"] = item.get("translation", "")
            sentence["ipa"] = item.get("ipa", "")
        else:
            sentence["translation"] = ""
            sentence["ipa"] = ""

    print(f"✓ Groq dịch xong tổng {len(sentences)} câu!")
    return sentences


# async def enrich_with_groq(sentences):
#     try:
#         numbered = "\n".join(
#             f'{i}|{s["content"]}' for i, s in enumerate(sentences)
#         )

#         prompt = f"""You are a language assistant.
# Each line has format: INDEX|ENGLISH_SENTENCE
# Translate each to Vietnamese and provide IPA (American English).
# Return ONLY a JSON array. No explanation, no markdown, no code block.
# Each object must have: "index" (integer), "translation", "ipa"
# The index must match exactly with input.

# Input:
# {numbered}"""

#         response = client.models.generate_content(
#             model="gemini-2.0-flash",
#             contents=prompt
#         )
#         raw = response.text.strip()

#         # Strip markdown nếu có
#         if "```" in raw:
#             raw = raw.split("```")[1]
#             if raw.startswith("json"):
#                 raw = raw[4:]
#         raw = raw.strip()

#         # Extract array thẳng, bỏ qua text thừa
#         start = raw.find("[")
#         end = raw.rfind("]") + 1
#         if start == -1 or end == 0:
#             raise ValueError("Không tìm thấy JSON array trong response")

#         data_list = json.loads(raw[start:end])

#         for sentence, item in zip(sentences, data_list):
#             if isinstance(item, dict):
#                 sentence["translation"] = item.get("translation", "")
#                 sentence["ipa"] = item.get("ipa", "")
#             else:
#                 sentence["translation"] = ""
#                 sentence["ipa"] = ""

#         print(f"✓ Gemini dịch xong {len(sentences)} câu!")
#         return sentences

#     except Exception as e:
#         import traceback
#         print(f"=== GEMINI LỖI: {e} ===")
#         print(traceback.format_exc())
#         for s in sentences:
#             s["translation"] = ""
#             s["ipa"] = ""
#         return sentences

# =====================
# CHẤM ĐIỂM PHÁT ÂM
# =====================
@app.post("/evaluate")
async def evaluate(
    audio: UploadFile = File(...),
    expected_text: str = Form(...)
):
    tmp_path = None
    try:
        audio_bytes = await audio.read()
        if not audio_bytes or len(audio_bytes) < 100:
            raise HTTPException(status_code=400, detail="Audio recording is empty or too short.")

        # 1. Lưu audio tạm
        suffix = os.path.splitext(audio.filename)[1] if audio.filename else ".webm"
        with tempfile.NamedTemporaryFile(delete=False, suffix=suffix) as tmp:
            tmp.write(audio_bytes)
            tmp_path = tmp.name

        # 2. Faster-Whisper transcribe (tối ưu RAM 512MB & CPU tốc độ cao)
        segments, _ = whisper_model.transcribe(
            tmp_path,
            language="en",
            beam_size=1,
            vad_filter=True,
        )
        transcript = " ".join([seg.text.strip() for seg in segments])

        # 3. Tính điểm
        score, mistakes = calculate_score(expected_text, transcript)

        print(f"Expected  : {expected_text}")
        print(f"Transcript: {transcript}")
        print(f"Score     : {score}")

        return {
            "transcript": transcript,
            "expected": expected_text,
            "score": score,
            "mistakes": mistakes
        }

    except HTTPException:
        raise
    except Exception as e:
        import traceback
        print(f"--- LỖI EVALUATE ---\n{traceback.format_exc()}")
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        if tmp_path and os.path.exists(tmp_path):
            try:
                os.unlink(tmp_path)
            except OSError:
                pass


# =====================
# NORMALIZE TEXT
# =====================
def normalize(text: str) -> str:
    text = text.lower()
    text = re.sub(r"[^\w\s]", "", text)
    text = re.sub(r"\s+", " ", text).strip()
    return text


# =====================
# TÍNH ĐIỂM VÀ SOI LỖI TỪNG CHỮ
# =====================
def calculate_score(expected: str, transcript: str):
    exp_norm = normalize(expected)# Chuẩn hóa câu mẫu
    tra_norm = normalize(transcript) # Chuẩn hóa câu user đọc

    # 1. Tính tổng điểm 
    dist = levenshtein_distance(exp_norm, tra_norm) # Tính số lượng ký tự khác biệt
    max_len = max(len(exp_norm), len(tra_norm), 1)# Lấy độ dài chuỗi lớn nhất
    score = round((1 - dist / max_len) * 100, 2) # Công thức quy đổi ra % độ chính xác
    score = max(0.0, score) # đảm bảo không âm

    # 2. Thuật bóc tách và phân loại từng chữ
    exp_raw_words = expected.split() # Tách câu gốc (có giữ dấu phẩy, chấm)
    tra_norm_words = tra_norm.split() # Câu đọc của user (đã làm sạch)
    word_analysis = []

    for raw_w in exp_raw_words:
        clean_w = normalize(raw_w) # Làm sạch chữ hiện tại để so sánh
        
        if not clean_w: # Nếu chỉ là dấu câu đứng một mình
            word_analysis.append({"word": raw_w, "status": "correct"})
            continue
        
        # Nếu chữ này có trong luồng âm thanh user phát ra
        if clean_w in tra_norm_words:
            word_analysis.append({"word": raw_w, "status": "correct"})
            tra_norm_words.remove(clean_w) # Trảm nó đi để khỏi match nhầm chữ trùng phía sau
        else:
            word_analysis.append({"word": raw_w, "status": "wrong"})

    # Trả về đống mảng này cho Frontend tô màu
    mistakes = {
        "word_analysis": word_analysis,
        "extra_words": tra_norm_words # Những từ user phát âm thừa/thêm vào
    }

    return score, mistakes