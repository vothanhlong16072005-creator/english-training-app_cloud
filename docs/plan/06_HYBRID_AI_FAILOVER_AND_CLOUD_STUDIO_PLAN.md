# Kế Hoạch Kiến Trúc Đám Mây Nâng Cao: Hybrid AI Failover & AI Personal Cloud Studio

> **Trạng thái:** ✅ Đã hoàn tất triển khai cả Phần 1 & Phần 2 (`.\mvnw.cmd test`: 7/7 `CoreLogicUnitTest` PASS; `npm run lint` & `npm run build` PASS).  
> **Mục tiêu:** Bổ sung 2 trụ cột Cloud Architecture cấp cao vào hệ thống **EnglishMaster** để chứng minh rõ năng lực **High Availability / Fault Tolerance** và **Async Cloud Media Pipeline / Multi-Tenant SaaS** trong buổi bảo vệ học phần Điện toán đám mây.  
> **Tiêu chuẩn áp dụng:** [DESIGN.md](../../DESIGN.md) · [PRODUCT.md](../../PRODUCT.md) · `ecc-research-first` · `ts-strict-engineering` · `verification-before-completion`

---

## Tổng Quan Kiến Trúc Mục Tiêu

```mermaid
flowchart TB
    Client["Browser (Recorder.jsx / CloudStudio)"] -->|"1. POST /api/evaluate"| BE["Spring Boot Backend (english-backend)"]
    Client -->|"2. POST /api/studio/lessons/import (202 Accepted)"| BE

    subgraph Failover["Trụ cột #1: Hybrid AI Failover + Circuit Breaker"]
        CB{"Circuit Breaker\nCLOSED / OPEN / HALF_OPEN"}
        BE --> CB
        CB -->|"Primary (Self-Hosted)"| AI["Render Container: english-ai\n(Faster-Whisper CPU)"]
        CB -->|"Failover < 1s (Khi lỗi/timeout)"| GROQ_STT["Groq Cloud Whisper API\n(whisper-large-v3-turbo)"]
    end

    subgraph Pipeline["Trụ cột #2: Async Media Pipeline & Multi-Tenant SaaS"]
        BE -->|"Check video_id"| CACHE{"DB Cache Hit?"}
        CACHE -->|"Yes (< 50ms)"| CLONE["Clone Lesson & Sentences\n(0 AI Cost)"]
        CACHE -->|"No (Async Worker)"| WORKER["@Async Job Executor\n(Quota Check + Progress)"]
        WORKER -->|"Transcript + Groq LLM"| AI
        WORKER -->|"Persist PRIVATE/PUBLIC"| DB[("Render PostgreSQL 16")]
    end
```

---

# PHẦN 1: HYBRID CLOUD AI FAILOVER (`Render Whisper` ↔ `Groq Cloud Whisper`)

## 1.1. Bài toán & Giá trị Cloud Computing
- **Vấn đề hiện tại:** `english-ai` chạy Faster-Whisper trên Render Free Tier (0.1 CPU, 512MB RAM). Nếu container bị nghẽn, cold-start hoặc lỗi, tính năng chấm điểm phát âm bị gián đoạn (**Single Point of Failure**).
- **Giải pháp Cloud:** Triển khai **Hybrid Multi-Provider Failover + Circuit Breaker**:
  - **Primary Node:** `english-ai` (Self-hosted container trên Render).
  - **Cloud Failover Node:** **Groq Cloud Whisper API** (`https://api.groq.com/openai/v1/audio/transcriptions`, model `whisper-large-v3-turbo`) chạy trực tiếp từ Backend Java khi Primary lỗi/timeout hoặc khi người dùng chọn chế độ **Turbo Cloud**.
  - **Local Java Scoring Engine:** Port thuật toán tính điểm Levenshtein + phân tích từng từ (`word_analysis`, `extra_words`) sang Java để khi `english-ai` ngưng hoàn toàn, Backend vẫn tự chấm điểm được chỉ cần transcript từ Groq Cloud!

## 1.2. Các File Cần Tạo / Chỉnh Sửa (Phần 1)

| Thành phần | File | Thay đổi chi tiết |
| :--- | :--- | :--- |
| **Config & Env** | `render.yaml` | Thêm `GROQ_API_KEY` (`sync: false`) vào biến môi trường của `english-backend`. |
| **Java Scorer** | `service/PronunciationScorer.java` *(Mới)* | Port chính xác hàm `normalize()`, `levenshteinDistance()`, `calculateScore(expected, transcript)` trả về `{ score, mistakes: { word_analysis, extra_words } }`. |
| **Circuit Breaker & Groq Client** | `service/CloudAiCircuitBreaker.java` *(Mới)* | Quản lý state `CLOSED` → `OPEN` (sau 2 lỗi `ResourceAccessException`/5xx liên tiếp) → `HALF_OPEN` (sau 60 giây cooldown) bằng `AtomicInteger` & `AtomicLong`. |
| **AI Orchestrator** | `service/AIService.java` | Bổ sung `evaluateWithFailover(byte[] audioBytes, String filename, String expectedText, String mode)`: đo `latencyMs`, gọi Primary qua Circuit Breaker, tự động Failover sang Groq Whisper API nếu lỗi hoặc `mode = "groq_turbo"`, trả thêm `providerUsed` (`render-whisper` \| `groq-cloud-whisper`), `latencyMs`, `failoverTriggered`. |
| **Model & Controller** | `model/Evaluation.java` & `EvaluationController.java` | Thêm `providerUsed` (`VARCHAR(40)`) và `latencyMs` (`BIGINT`) vào `Evaluation` + `toSafeHistoryDto()`, nhận optional `@RequestParam(defaultValue = "auto") String mode`. |
| **Frontend UI** | `pages/Recorder.jsx`, `account/ProfileAnalyticsCharts.jsx`, `i18n/vi.json`, `i18n/en.json` | Thêm thanh chọn chế độ AI (`Auto Failover` / `Cloud Turbo`) và badge hiển thị node vừa xử lý + độ trễ (`Render Node · 3.4s` hoặc `Groq Cloud Failover · 0.6s`). |
| **Unit Tests** | `test/.../CoreLogicUnitTest.java` | Test `PronunciationScorer` (khớp logic với Python), test chuyển trạng thái `CloudAiCircuitBreaker` (`CLOSED` → `OPEN` → `HALF_OPEN`). |

---

# PHẦN 2: AI PERSONAL CLOUD STUDIO (ASYNC PIPELINE + CACHE + MULTI-TENANT)

## 2.1. Ba Cơ Chế Cloud-Native Cốt Lõi
1. **Async Request-Reply Pipeline (`202 Accepted`):** Giải quyết giới hạn HTTP proxy timeout trên Render khi xử lý video YouTube dài (10–15 phút, 150–250 câu). Client gửi link → nhận ngay `jobId` → polling `GET /api/studio/jobs/{jobId}` theo dõi từng pha (`QUEUED` → `FETCHING_TRANSCRIPT` → `ENRICHING_AI` → `COMPLETED`).
2. **Cloud Content Deduplication & Caching:** Nếu `videoId` đã từng có bản `Lesson` kèm `Sentence` trong PostgreSQL, hệ thống **clone ngay sang tài khoản người dùng (< 50ms)**, đánh dấu `cacheHit = true`, không gọi lại AI/Groq.
3. **Multi-Tenant Isolation & Daily Quota:**
   - Bài học có `ownerId` và `visibility` (`PUBLIC` | `PRIVATE`).
   - Bảo vệ IDOR tại `GET /api/lessons`, `GET /api/lessons/{id}`, `GET /api/sentences/lesson/{id}`, `DELETE /api/lessons/{id}`: người khác không xem/xóa được bài `PRIVATE`.
   - Áp dụng hạn mức (VD: tối đa **5 bài import mới / user / ngày**, `ADMIN` không giới hạn), trả `HTTP 429` nếu vượt ngưỡng.

## 2.2. Các File Cần Tạo / Chỉnh Sửa (Phần 2)

| Thành phần | File | Thay đổi chi tiết |
| :--- | :--- | :--- |
| **Async Executor** | `config/AppConfig.java` | Kích hoạt `@EnableAsync` + bean `TaskExecutor` (`corePoolSize = 2`, `maxPoolSize = 4`, `queueCapacity = 20`) phù hợp 512MB RAM. |
| **Entity Updates** | `model/Lesson.java`, `model/LessonIngestJob.java` *(Mới)* | Thêm `ownerId`, `visibility` (`PUBLIC`/`PRIVATE`), `sourceType` (`SYSTEM`/`USER_CLOUD`) vào `Lesson`. Tạo `LessonIngestJob` (UUID `id`, `userId`, `youtubeUrl`, `videoId`, `visibility`, `status`, `progressPercent`, `cacheHit`, `lessonId`, `errorMessage`, `createdAt`). |
| **Repositories** | `repository/LessonRepository.java`, `repository/LessonIngestJobRepository.java` *(Mới)* | Thêm query `findVisibleLessonsForUser(Long userId)` (`visibility = 'PUBLIC' OR ownerId = :userId`), `findFirstByVideoIdOrderByIdAsc(String videoId)`, `countByUserIdAndCreatedAtAfter(...)` (đếm quota ngày). |
| **Cloud Pipeline Service** | `service/CloudLessonStudioService.java` *(Mới)* | Kiểm tra quota ngày + validate YouTube URL → kiểm tra **Deduplication Cache** (`videoId` đã có câu thoại chưa) → nếu miss thì tạo `LessonIngestJob` và chạy `@Async` worker gọi `english-ai` + cập nhật progress. |
| **Controller & Security** | `controll/CloudStudioController.java` *(Mới)*, `controll/LessonController.java`, `security/SecurityConfig.java` | Mở `POST /api/studio/lessons/import`, `GET /api/studio/jobs/{jobId}`, `GET /api/studio/quota` (yêu cầu đăng nhập); cập nhật `LessonController` lọc theo tenant & kiểm tra quyền xóa/xem bài `PRIVATE`. |
| **Frontend UI** | `pages/CloudStudioModal.jsx` *(Mới)*, `pages/LessonList.jsx`, `i18n/vi.json`, `i18n/en.json` | Nút **"Import YouTube / Cloud Studio"** trên `LessonList.jsx`, modal nhập link YouTube + chọn `Private`/`Public` + hiển thị quota còn lại + thanh tiến độ real-time từng pha + badge `Cache Hit` hoặc `Owner`. |
| **Unit Tests** | `test/.../CoreLogicUnitTest.java` | Test YouTube URL extraction, Multi-tenant visibility check, và Quota limit logic. |

---

## 3. Lộ Trình Triển Khai Tuần Tự & Kiểm Chứng

1. **Bước A (Hybrid AI Failover — Backend + Unit Test):**
   - Triển khai `PronunciationScorer`, `CloudAiCircuitBreaker`, nâng cấp `AIService` & `EvaluationController`, viết unit tests và chạy `.\mvnw.cmd test`.
2. **Bước B (Hybrid AI Failover — Frontend + Render Env):**
   - Cập nhật `Recorder.jsx` hiển thị provider badge + công tắc chế độ, cập nhật `render.yaml` (`GROQ_API_KEY` cho backend), chạy `npm run lint && npm run build`.
3. **Bước C (AI Personal Cloud Studio — Backend Async + Cache + Tenant/Quota):**
   - Triển khai `Lesson` fields mới, `LessonIngestJob`, `CloudLessonStudioService`, `CloudStudioController`, bảo mật IDOR trên `LessonController`, chạy `.\mvnw.cmd test`.
4. **Bước D (AI Personal Cloud Studio — Frontend + Báo cáo):**
   - Xây dựng `CloudStudioModal.jsx` + bộ lọc `My Cloud Lessons` trên `LessonList.jsx`, chạy `npm run lint && npm run build`, cập nhật `docs/BAO_CAO_3_CHUONG.md` & `.agents/memory/ACTIVE_CONTEXT.md`.

