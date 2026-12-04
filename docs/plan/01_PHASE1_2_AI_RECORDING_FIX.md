# Giai Đoạn 1 & 2: Chẩn Đoán & Sửa Triệt Để Luồng Thu Âm Chấm Điểm AI

> **Mục tiêu:** Đảm bảo 100% tính năng thu âm (`Recorder.jsx` -> `EvaluationController` -> `AIService` -> `english-ai` -> PostgreSQL `evaluation` -> `AccountDashboard`/`History`) hoạt động ổn định trên Render Production.

---

## Giai Đoạn 1: Dọn Sạch Working Tree & Chẩn Đoán Gốc Rễ

### Việc 1.1: Khôi phục trạng thái sạch cho Frontend & Backend cục bộ
- **Hiện trạng:** `frontend-client/src/pages/Recorder.jsx` đang bị lỗi cú pháp (`Parsing error: Unexpected token catch`) do chỉnh sửa cục bộ chưa commit; `GlobalExceptionHandler.java` có diff thừa 1 dòng trống.
- **Thao tác:**
  1. Kiểm tra `git diff` xác nhận không có thay đổi nào cần giữ lại trong 2 file đó.
  2. Chạy `git checkout -- frontend-client/src/pages/Recorder.jsx backend-core/backend-core/src/main/java/com/example/backend_core/controll/GlobalExceptionHandler.java`.
  3. Chạy `npm run lint` và `npm run build` trong `frontend-client/` để xác nhận **0 errors**.

### Việc 1.2: Chẩn đoán thực nghiệm luồng `/api/evaluate`
Trước khi sửa code mới, thực hiện kiểm tra từng mắt xích:
1. **Kiểm tra schema bảng `evaluation` trên PostgreSQL**:
   - Xác minh kiểu dữ liệu thực tế của cột `mistakes` (`jsonb` hay `text`) và các ràng buộc `NOT NULL`.
2. **Kiểm tra kết nối nội bộ `english-backend` -> `english-ai:8000`**:
   - Dùng một tài khoản test hợp lệ gọi `POST https://english-backend-bgos.onrender.com/api/evaluate` kèm file âm thanh `.webm`/`.wav` thật nhỏ (~1–2 giây) và `sentenceId` hợp lệ.
   - Ghi nhận chính xác HTTP status code và JSON body trả về (nhờ `GlobalExceptionHandler` đã hiển thị chi tiết `{"error": "..."}` thay vì 403 giả).
3. **Kiểm tra trạng thái `english-ai` trên Render**:
   - Xem `english-ai` có đang bị sleep (cold start > 30s) hay gặp `OOMKilled` (512MB RAM) khi chạy `whisper_model.transcribe(...)` hay không.

---

## Giai Đoạn 2: Sửa Triệt Để Các Lỗi Kỹ Thuật Cốt Lõi

### Việc 2.1: Chuẩn hóa Entity `Evaluation.java` & DTO trả về
- **File tác động:**
  - `backend-core/backend-core/src/main/java/com/example/backend_core/model/Evaluation.java`
  - `backend-core/backend-core/src/main/java/com/example/backend_core/controll/EvaluationController.java`
- **Vấn đề cần xử lý:**
  1. **Mapping cột `jsonb` trong Spring Boot 4 / Hibernate:**
     - Trường `mistakes` hiện là `@Column(columnDefinition = "jsonb") private String mistakes;`.
     - Sửa sang dùng mapping JSON chuẩn (`@JdbcTypeCode(SqlTypes.JSON)` nếu cột DB là `jsonb`, hoặc xác minh converter tương thích PostgreSQL `jsonb`) để `evaluationRepository.save(evaluation)` không bao giờ ném lỗi type mismatch `jsonb vs character varying`.
  2. **Bảo mật & Chống lỗi Lazy Serialization ở `GET /api/evaluate/history`:**
     - Tạo DTO trả về cho lịch sử (`EvaluationHistoryResponse` hoặc `@JsonIgnore` trên `Evaluation.user` / bỏ `password` khỏi JSON) để:
       - Không bao giờ rò rỉ hash mật khẩu của `User` ra API response.
       - Không bị lỗi `hibernateLazyInitializer` hoặc N+1 khi serialize `Sentence` / `Lesson`.
       - Vẫn giữ đủ các field mà `AccountDashboard.jsx` và `History.jsx` đang đọc (`id`, `score`, `transcript`, `expectedTextSnapshot`, `mistakes`, `createdAt`, `sentence.content`, `sentence.lesson.id`, `sentence.lesson.title`, và sau GĐ 3 sẽ có thêm `audioUrl`).

### Việc 2.2: Sửa `LessonService.java` & Cấu hình Timeout `RestTemplate`
- **File tác động:**
  - `backend-core/backend-core/src/main/java/com/example/backend_core/config/AppConfig.java`
  - `backend-core/backend-core/src/main/java/com/example/backend_core/service/AIService.java`
  - `backend-core/backend-core/src/main/java/com/example/backend_core/service/LessonService.java`
- **Thao tác:**
  1. Trong `AppConfig.java`: Cấu hình `SimpleClientHttpRequestFactory` với `connectTimeout` (VD: 15s) và `readTimeout` (VD: 60s) cho bean `RestTemplate` để tránh treo vô hạn hoặc ngắt quá sớm khi AI đang warm-up.
  2. Trong `LessonService.java` (dòng 56): Loại bỏ hardcode `"http://localhost:8000/transcript/" + videoId`, dùng chung logic đọc `@Value("${ai.service.url:${AI_SERVICE_URL:http://localhost:8000}}")` + tự gắn `:8000` (tách helper dùng chung giữa `AIService` và `LessonService` để không lặp code).

### Việc 2.3: Tối ưu AI Engine & Audio Recording từ trình duyệt
- **File tác động:**
  - `ai-engine/main.py`
  - `frontend-client/src/pages/Recorder.jsx`
- **Thao tác:**
  1. **Trên `ai-engine/main.py`:**
     - Nếu kết quả chẩn đoán GĐ 1.2 cho thấy `base` vượt ngưỡng RAM 512MB hoặc quá chậm, cấu hình qua biến môi trường `WHISPER_MODEL_SIZE` (mặc định `"tiny"` hoặc `"base"` tùy benchmark thực tế trên Render Free Tier).
     - Kiểm tra trường hợp file audio rỗng/quá ngắn hoặc `ffmpeg` giải mã thất bại để trả HTTP 400 thông báo dễ hiểu thay vì crash 500.
     - Đảm bảo xóa file tạm trong khối `finally` (`if tmp_path and os.path.exists(tmp_path): os.unlink(tmp_path)`) để tránh rò rỉ ổ đĩa khi có exception.
  2. **Trên `frontend-client/src/pages/Recorder.jsx`:**
     - Chọn MIME type an toàn qua `MediaRecorder.isTypeSupported(...)` (`audio/webm;codecs=opus` -> `audio/webm` -> `audio/mp4` fallback cho Safari).
     - Kiểm tra `blob.size > 0` trước khi gửi (nếu micro không thu được gì thì báo người dùng thay vì gửi blob rỗng lên server).
     - Tắt nút bấm hoặc hiển thị trạng thái rõ ràng trong lúc đang ghi & đang chấm điểm để tránh user bấm đúp gửi nhiều request song song làm tràn RAM container AI.

---

## Tiêu Chí Nghiệm Thu Giai Đoạn 1 & 2
- [ ] `./mvnw compile test-compile` pass 0 lỗi; `npm run lint` và `npm run build` pass 0 lỗi.
- [ ] Bấm thu âm tại `/lesson/10` trên web live -> trả về điểm số, câu transcript và tô màu từ đúng/sai.
- [ ] Reload `/account` -> thấy phiên luyện tập vừa rồi xuất hiện trong Tổng quan & Lịch sử (`GET /api/evaluate/history` trả HTTP 200 sạch, không lộ trường nhạy cảm của User).

