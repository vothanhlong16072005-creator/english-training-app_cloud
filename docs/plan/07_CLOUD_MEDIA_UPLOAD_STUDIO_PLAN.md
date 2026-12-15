# Plan 07: Multi-Source AI Personal Cloud Studio (2-Tab: YouTube Link + Local Video/Audio Upload)

## 1. Mục tiêu & Kiến trúc
Mở rộng **AI Personal Cloud Studio** thành **2 Tab** rõ ràng, giữ nguyên luồng YouTube hiện tại và bổ sung luồng **Upload Video/Audio từ máy tính (≤ 20MB)**:
1. **Tab 1 — YouTube Link:** Dán link YouTube (tận dụng Deduplication Cache `<50ms` + auto-fetch hoặc dán phụ đề thủ công khi YouTube chặn IP Cloud; tự động lọc bỏ dòng phân cảnh `Phân cảnh 1: ...` / `Chapter 1: ...`).
2. **Tab 2 — Upload Video / Audio (≤ 20MB ~ 3–5 phút):**
   - Người dùng chọn file `.mp4`, `.webm`, `.mov`, `.mp3`, `.wav`, `.m4a`, `.ogg` tối đa **20MB**.
   - **Pha 1 (`UPLOADING_MEDIA` · 25%):** Đẩy file lên **Cloudinary CDN** (`lessons/`), tự sinh ảnh đại diện (`thumbnailUrl`) từ khung hình thứ 2 nếu là video.
   - **Pha 2 (`TRANSCRIBING_AI` · 55%):** Gửi audio/video tới **Groq Cloud Whisper (`whisper-large-v3-turbo`, `response_format=verbose_json`)** để tự động bóc băng kèm mốc thời gian (`start`, `end`), giới hạn tối đa **60 câu đầu**.
   - **Pha 3 (`ENRICHING_AI` · 78%):** Gọi **Groq LLM (`llama-3.1-8b-instant`)** gắn **phiên âm IPA + dịch tiếng Việt** song ngữ.
   - **Pha 4 (`SAVING` · 90% → 100%):** Lưu `Lesson` (`mediaType = CLOUDINARY_VIDEO | CLOUDINARY_AUDIO`) và `Sentence` vào PostgreSQL.

## 2. Thay đổi theo từng tầng
- **Database & Models:** Bổ sung `media_type`, `media_url`, `thumbnail_url` vào `Lesson` và `LessonIngestJob`; giữ nguyên `youtube_url` và `video_id` `NOT NULL` để tương thích ngược 100%.
- **Spring Boot Backend:** Tăng `max-file-size=20MB`, `max-request-size=22MB`; thêm `CloudinaryService.uploadLessonMedia`; bổ sung `POST /api/studio/lessons/upload`; xử lý `@Async` trong `CloudLessonWorker`.
- **React Frontend:** `CloudStudioModal.jsx` 2 Tab; `LessonDetail.jsx` hỗ trợ đồng thời YouTube IFrame + HTML5 `<video>` + `<audio>` dùng chung Shadowing/Auto-Stop/Loop/Dictation/AI Recorder; `LessonList.jsx` hiển thị thumbnail Cloudinary + badge nguồn `Cloud Video` / `Cloud Audio`.

## 3. Tiêu chí kiểm thử
- `CoreLogicUnitTest` kiểm tra lọc dòng `Phân cảnh`, parse `verbose_json` của Groq Whisper, giới hạn 60 câu, nhận diện định dạng file upload (`mvnw.cmd test` PASS).
- Frontend `npm run lint` (0 errors) và `npm run build` (PASS).
