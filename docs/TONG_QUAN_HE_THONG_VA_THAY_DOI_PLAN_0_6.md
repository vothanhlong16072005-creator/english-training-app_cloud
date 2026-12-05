# TÀI LIỆU BÀN GIAO TỔNG QUAN HỆ THỐNG & NHẬT KÝ THAY ĐỔI (PLAN 0 → PLAN 6)

> **Mục đích tài liệu:** Cung cấp đầy đủ bức tranh kiến trúc hoàn chỉnh cuối cùng của dự án **EnglishMaster** và **toàn bộ các thay đổi kỹ thuật từ Plan 0 đến hết Plan 6** (nối tiếp phần báo cáo đã viết trước Plan 0), giúp thành viên phụ trách **Báo cáo 3 Chương** và **Slide Thuyết trình** cập nhật nhanh, chính xác 100%.

---

## PHẦN A: TỔNG QUAN TOÀN BỘ HỆ THỐNG HIỆN TẠI (CHỐT PHIÊN BẢN CUỐI)

### 1. Định danh & Địa chỉ Production (Live 24/7)
- **Tên hệ thống:** **EnglishMaster — AI Speaking & Cloud Vocabulary Studio**
- **Frontend Web App (React 18 + Vite 7 + Nginx):** [https://english-frontend-1gwz.onrender.com](https://english-frontend-1gwz.onrender.com)
- **Backend Core API (Spring Boot 4.0.2 + Java 17):** [https://english-backend-bgos.onrender.com](https://english-backend-bgos.onrender.com)
- **AI Microservice (FastAPI + Faster-Whisper + Groq LLM):** [https://english-ai-xg5b.onrender.com](https://english-ai-xg5b.onrender.com)
- **Database (Managed PostgreSQL DBaaS):** `english-db` (Render PostgreSQL SSL)
- **Media CDN:** Cloudinary (`dstpzjcom` — lưu `avatars/`, `covers/`, `pronunciations/`)
- **GitHub Repository:** [https://github.com/vothanhlong16072005-creator/english-training-app_cloud](https://github.com/vothanhlong16072005-creator/english-training-app_cloud)

### 2. Kiến trúc Cloud Tổng thể

```mermaid
flowchart LR
    User["Người học (HTTPS)"] -->|"SPA Static"| FE["english-frontend (React + Nginx)"]
    User -->|"REST API + JWT + Audio"| BE["english-backend (Spring Boot 4 / Java 17)"]

    BE -->|"Circuit Breaker: Primary"| AI["english-ai (FastAPI + Faster-Whisper)"]
    BE -->|"Failover < 1s (whisper-large-v3-turbo)"| GROQ["Groq Cloud AIaaS"]

    BE -->|"SSL JDBC + JSONB Lateral Queries"| DB[("PostgreSQL DBaaS")]
    BE -->|"Upload Avatars / Covers / Audio"| CLD["Cloudinary CDN (dstpzjcom)"]
    User -->|"Stream Audio & Images (HTTP Range)"| CLD

    GH["GitHub Actions CI/CD"] -->|"Tests + Lint + Build + Deploy Hooks"| BE
    GH -->|"Keep-Alive Cron (10m)"| AI
```

### 3. Cơ sở dữ liệu & Mô hình Bảng chính (PostgreSQL)
- `users`: Lưu `id`, `username`, `email`, `password` (BCrypt), `role` (`USER`/`ADMIN`), `google_id`, `avatar_url`, `cover_url`, `bio`, `daily_goal`.
- `lesson`: Lưu `id`, `title`, `description`, `youtube_url`, `video_id`, `level` (`A1`–`B2`), `category`, `owner_id`, `visibility` (`PUBLIC`/`PRIVATE`), `source_type` (`SYSTEM`/`USER_CLOUD`).
- `sentence`: Lưu `id`, `lesson_id`, `content`, `start_time`, `end_time`, `order_index`, `ipa`, `translation`.
- `topic` & `vocabulary`: 9 chủ đề chuẩn hóa với **156 từ vựng** kèm IPA, nghĩa tiếng Việt và câu ví dụ song ngữ.
- `user_vocabulary`: Sổ từ vựng cá nhân đồng bộ đám mây của từng user.
- `evaluation`: Lưu lịch sử chấm điểm AI (`score`, `transcript`, `expected_text_snapshot`, `mistakes` kiểu `jsonb`, `audio_url` trên Cloudinary, `provider_used`, `latency_ms`, `created_at`).
- `lesson_ingest_job`: Theo dõi trạng thái job bất đồng bộ của **AI Personal Cloud Studio** (`QUEUED`, `FETCHING_TRANSCRIPT`, `SAVING`, `COMPLETED`, `FAILED`, `cache_hit`, `progress_percent`).

---

## PHẦN B: CHI TIẾT TOÀN BỘ THAY ĐỔI TỪ PLAN 0 ĐẾN HẾT PLAN 6

> *Phần này tóm tắt đúng thứ tự triển khai thực tế sau bản báo cáo cũ để người viết báo cáo chỉ việc bổ sung nối tiếp vào Chương 2 & Chương 3.*

### 1. Plan 0 (`04_UI_DESIGN_SYSTEM_PLAN.md`) — Tái thiết kế Giao diện chuẩn Enterprise
- **Vấn đề trước Plan 0:** Giao diện cũ mang nhiều yếu tố "AI slop", emoji thừa, màu sắc thiếu đồng bộ, `Recorder.jsx` bị lỗi cú pháp cục bộ, Footer có link chết.
- **Thay đổi đã thực hiện:**
  - Thiết lập tài liệu chuẩn [PRODUCT.md](../PRODUCT.md) và [DESIGN.md](../DESIGN.md) theo phong cách **Lingua Editorial Studio** kết hợp bảng màu **Preply Coral-Pink (`#FF85B3`) & Berry-Rose (`#D61F69`)**, font `Plus Jakarta Sans` + `JetBrains Mono`, bộ icon `lucide-react` đồng bộ.
  - Thiết kế lại toàn bộ 18+ trang/component: `Header`, `Footer` (xóa link chết), `LessonList` (Hero Banner + Metrics Strip + Skeleton loaders), `LessonDetail`, `Recorder`, `DictationBox`, `Vocabulary` (Flashcard 3D), `AccountDashboard`, `History`, `Login/Register`, và 3 trang Admin.
  - Hoàn thiện chuyển ngữ song ngữ **EN / VI** (`vi.json`, `en.json`) và chế độ **Dark / Light Mode**.

### 2. Plan 0.5 (`05_DATA_SEED_AND_PROFILE_ANALYTICS_PLAN.md`) — Mở rộng Dữ liệu, Tài khoản Demo & Profile Analytics
- **Làm sạch & mở rộng Bài học (14 bài học CEFR):**
  - Tạo [ContentExpansionSeeder.java](../backend-core/backend-core/src/main/java/com/example/backend_core/config/ContentExpansionSeeder.java) chạy idempotent trên `ApplicationReadyEvent` (đồng bộ PostgreSQL sequence an toàn, không xóa lịch sử thật).
  - Vá tại chỗ 3 bài học lỗi/trùng (`#1` Rickroll `dQw4w9WgXcQ`, `#2` `vLUKMeGi02A`, `#6` trùng `yHNOHXFbP78`), xóa emoji tiêu đề, gán `level` (`A1`–`B2`) & `category`, bổ sung 5 bài BBC Learning English mới → tổng **14 bài học chuẩn** kèm bộ lọc CEFR trên `LessonList.jsx`.
- **Mở rộng Kho Từ vựng (9 Chủ đề · 156 Từ):** Lấp đầy Topic #4 (*Công Việc & Nghề Nghiệp*), Topic #5 (*Du Lịch*), mở rộng Topic #1–#3 và thêm 4 chủ đề mới (*Công Nghệ Thông Tin & AI*, *Học Tập & Đại Học*, *Sức Khỏe & Lối Sống*, *Thành Ngữ Giao Tiếp*).
- **Tài khoản Demo (`demo_student` / `Demo@2026`):** Tạo sẵn 14 lượt luyện nói rải qua 7 ngày gần nhất + 8 từ vựng cá nhân + nút **Trải nghiệm nhanh tài khoản Demo** 1-click ở `/login`.
- **Nâng cấp Profile, Cover Photo Cloudinary & Tab Analytics:**
  - Bổ sung `POST /api/users/{id}/cover` (Cloudinary `covers/`, `w_1440,h_420,c_fill`), `PATCH /api/users/{id}/profile` (Bio & Daily Goal), `GET /api/users/me`, và kiểm tra quyền sở hữu/ADMIN chống **IDOR**.
  - Sửa lỗi chồng chữ avatar/tên ở Profile Header, thêm 4 preset cover và tách riêng tab **Biểu đồ thống kê (`Analytics`)** với **3 biểu đồ SVG không dùng thư viện nặng** (*Xu hướng điểm*, *Tần suất 7 ngày*, *Phân bổ độ chính xác*).

### 3. Plan 1 & 2 (`01_PHASE1_2_AI_RECORDING_FIX.md`) — Sửa triệt để luồng Thu âm & Kết nối AI
- **Khắc phục lỗi `UnknownHostException: english-ai-xg5b` & Timeout:**
  - `AppConfig.java`: Cấu hình `RestTemplate` (`connectTimeout = 15s`, `readTimeout = 65s`).
  - `AIService.java` & `LessonService.java`: Loại bỏ hardcode `localhost:8000`, thêm `buildCandidateAiBaseUrls(...)` tự động fallback từ host nội bộ `http://english-ai-xg5b:8000` sang public HTTPS `https://english-ai-xg5b.onrender.com` khi mạng nội bộ Free Tier không phân giải được DNS.
- **Chuẩn hóa `Evaluation` & JSONB Hibernate 7:**
  - Thêm `@JdbcTypeCode(SqlTypes.JSON)` cho cột `mistakes` (`jsonb`) trên Hibernate 7.
  - Thêm `@JsonIgnore` cho `Evaluation.user` và dùng `toSafeHistoryDto()` tại `GET /api/evaluate/history` để không lộ password hash và tránh lỗi Lazy Proxy.
- **Tối ưu `ai-engine/main.py` & `apiClient.js`:** Kiểm tra audio rỗng HTTP 400, luôn dọn file tạm trong `finally`, hỗ trợ `WHISPER_MODEL_SIZE` env var, và bổ sung `api.patch()` ở Frontend.

### 4. Plan 3 (`02_PHASE3_CLOUDINARY_MEDIA_EXPANSION.md`) — Cloud Voice Journal (Lưu & Phát lại Giọng nói)
- Đọc `audio.getBytes()` 1 lần ở `EvaluationController` để vừa gửi AI chấm điểm vừa upload `.webm` lên Cloudinary CDN (`pronunciations/user_{id}/...`, `resource_type: "video"`) với cơ chế fallback an toàn nếu Cloudinary lỗi.
- Hiển thị trình phát `<audio controls>` nghe lại chính giọng thu âm của người dùng ngay sau khi chấm ở `Recorder.jsx` và trong `AccountDashboard` / `History.jsx`.

### 5. Plan 4 (`03_PHASE4_5_6_CICD_TESTING_DOCS.md`) — Chuẩn hóa CI/CD & Test Suite
- Tạo `CoreLogicUnitTest.java` (7/7 unit tests chạy độc lập không phụ thuộc DB ngoài); gắn `@Disabled` cho snapshot test Tuần 1 và `@EnabledIfEnvironmentVariable(SPRING_DATASOURCE_URL)` cho `BackendCoreApplicationTests`.
- Cập nhật `.github/workflows/deploy.yml` chạy `./mvnw -B test`, `eslint`, `vite build`, `py_compile` và cảnh báo rõ trạng thái Deploy Hook secrets.
- Cập nhật GitHub Repository **About**, **Topics**, và viết lại **`README.md`** bằng tiếng Anh chuẩn kỹ thuật.

### 6. Tính năng Cloud DBaaS (`JSONB` Phoneme Heatmap & Smart Review)
- Khai thác truy vấn bán cấu trúc `CROSS JOIN LATERAL jsonb_array_elements(...)` trực tiếp trên Render PostgreSQL (`EvaluationRepository.findTopWeakWordsJsonb`) qua API `GET /api/evaluate/weak-words` và `POST /api/evaluate/smart-review/save-all`.
- Hiển thị **Bản đồ Lỗi Phát âm & Ôn tập Thông minh** ngay trong tab `Analytics` (`WeakWordsHeatmap.jsx`) kèm thanh cường độ lỗi, nghe phát âm mẫu, nhảy thẳng tới bài học và lưu hàng loạt vào Sổ cá nhân.

### 7. Plan 6 (`06_HYBRID_AI_FAILOVER_AND_CLOUD_STUDIO_PLAN.md`) — Hybrid AI Failover & AI Personal Cloud Studio
- **Hybrid Cloud AI Failover (`Render Whisper` ↔ `Groq Cloud Whisper`):**
  - `CloudAiCircuitBreaker.java` (`CLOSED` → `OPEN` sau 2 lỗi → `HALF_OPEN` sau 60s) + `PronunciationScorer.java` (chấm điểm Levenshtein bằng Java).
  - Tự động failover sang **Groq Cloud Whisper (`whisper-large-v3-turbo`)** trong < 1 giây khi `english-ai` lỗi/timeout, kèm công tắc `Auto Failover` / `Groq Cloud Turbo` và badge telemetry (`providerUsed`, `latencyMs`) trên `Recorder.jsx`.
- **AI Personal Cloud Studio:**
  - Pipeline bất đồng bộ `POST /api/studio/lessons/import` trả `HTTP 202 Accepted`, xử lý nền qua `@Async("cloudStudioExecutor")` (`CloudLessonWorker`), theo dõi tiến độ qua `GET /api/studio/jobs/{jobId}`.
  - **Cloud Content Deduplication Cache:** Clone tức thì (< 50ms, `cacheHit = true`) nếu `videoId` đã từng được xử lý, không tốn quota AI.
  - **Multi-Tenant Isolation & Quota:** Phân quyền `PUBLIC` / `PRIVATE` chống IDOR trên `LessonController` và giới hạn **5 bài AI import mới/ngày/user**.
