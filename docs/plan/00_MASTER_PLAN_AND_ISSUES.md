# Kế Hoạch Tổng Thể, Vấn Đề Tồn Đọng & Yêu Cầu Người Dùng

> **Dự án:** English Training App — Điện toán đám mây (IS2023 - Nhóm 10 - VKU)  
> **Repository:** `english_training_app` (nhánh `main`)  
> **Trạng thái tài liệu:** Master Plan dùng để các Agent phối hợp triển khai tuần tự từng giai đoạn, không nhảy cóc, không sửa chắp vá.

---

## 1. Các Yêu Cầu Cốt Lõi Của Chủ Dự Án (User Requirements)

1. **Sửa triệt để tính năng Thu âm & Chấm điểm Phát âm AI (`/api/evaluate`)**:
   - Đảm bảo thu âm từ trình duyệt, gửi lên Backend Java -> sang AI Engine (`english-ai`) -> lưu DB -> trả về điểm số & phân tích từng từ đúng/sai mượt mà trên Production (`https://english-frontend-1gwz.onrender.com`).
   - Dữ liệu luyện tập phải được ghi nhận và hiển thị đầy đủ trên Account Dashboard / History.
2. **Nâng cấp vai trò của Cloudinary CDN (không chỉ để lưu Avatar)**:
   - Hiện tại Cloudinary chỉ có duy nhất chức năng upload avatar (`CloudinaryService.uploadAvatar`), tần suất dùng cực thấp nên chưa chứng minh được giá trị hiệu quả trong kiến trúc Cloud.
   - Cần bổ sung tính năng mới khai thác trọn vẹn năng lực lưu trữ & phân phối đa phương tiện của Cloudinary (ưu tiên **Cloud Voice Journal — lưu & phát lại audio thu âm chấm điểm**, tùy chọn thêm ảnh minh họa flashcard từ vựng cá nhân).
3. **Đảm bảo giao diện chuẩn Enterprise PaaS & Song ngữ**:
   - Không dùng emoji "AI slop", giữ phong cách thiết kế SaaS/PaaS chuyên nghiệp, hỗ trợ đầy đủ chuyển ngữ Anh/Việt (`VN/EN` trên Navbar), logo click về trang chủ, theo dõi tiến độ bài học đang học/đã học.
4. **Hoàn thiện CI/CD GitHub Actions & Hạ tầng Render 100% thực chất**:
   - Chứng minh được Pipeline CI/CD của GitHub Actions thực sự chạy kiểm thử và kích hoạt Deploy Hook lên Render (có log minh họa đưa vào báo cáo).
   - Chống ngủ đông đồng bộ cho cả Frontend, Backend và AI Engine.
5. **Báo cáo & Tài liệu chuẩn cấu trúc 3 Chương**:
   - **Chap 1:** Giới thiệu môn học, giới thiệu về Cloud, các công cụ sử dụng.
   - **Chap 2:** Công cụ chi tiết, các cấu hình, mô hình kiến trúc, quá trình building - design - implement - deploy.
   - **Chap 3:** Demo toàn bộ các dịch vụ Cloud đã triển khai (Render Blueprint, 4 services, DB, Cloudinary, CI/CD GitHub Actions) + Demo tính năng của App (kèm hướng dẫn vị trí chụp ảnh & giải thích từng ảnh) + So sánh các dịch vụ Cloud khác.

---

## 2. Danh Sách Các Vấn Đề Tồn Đọng Đã Kiểm Chứng (Current Gaps)

| ID | Mức độ | Vấn đề thực tế đã kiểm chứng | Vị trí / Bằng chứng |
| :--- | :---: | :--- | :--- |
| **GAP-01** | ✅ Đã xử lý | **Working tree cục bộ bị lỗi cú pháp ở `Recorder.jsx`**: Đã khôi phục & tái thiết kế hoàn chỉnh cùng toàn bộ Studio UI; `npm run lint` pass 0 errors, 0 warnings. | `frontend-client/src/pages/Recorder.jsx` |
| **GAP-02** | 🔴 Cao | **Nghi vấn lỗi runtime của luồng Thu âm AI (`/api/evaluate`)**: Chưa có lần test End-to-End xác nhận thành công trên Production sau commit `e43c316`. Cần kiểm tra thực nghiệm 3 điểm nghẽn: (a) `Evaluation.mistakes` khai báo `@Column(columnDefinition = "jsonb")` nhưng thiếu `@JdbcTypeCode(SqlTypes.JSON)` cho Spring Boot 4 / Hibernate 7; (b) `WhisperModel("base")` có thể chạm ngưỡng RAM 512MB hoặc bị timeout khi wake-up; (c) `Evaluation` serialize Lazy Proxy (`User` chứa `password`, `Sentence`). | `backend-core/.../model/Evaluation.java`, `EvaluationController.java`, `AppConfig.java`, `ai-engine/main.py` |
| **GAP-03** | 🔴 Cao | **Hardcode `localhost:8000` khi tạo bài học mới**: `LessonService.createLesson()` gọi `"http://localhost:8000/transcript/" + videoId` thay vì dùng biến môi trường `AI_SERVICE_URL` (`english-ai:8000`). | `backend-core/.../service/LessonService.java#L56` |
| **GAP-04** | 🟠 Trung bình | **Cloudinary mới chỉ dùng cho Avatar**: Mới có `uploadAvatar()`, chưa lưu/stream audio thu âm chấm điểm hay media học tập nào khác. | `backend-core/.../service/CloudinaryService.java` |
| **GAP-05** | 🟠 Trung bình | **GitHub Actions Secrets chưa được thiết lập**: `gh secret list` trống. Trong log `deploy.yml`, job `deploy-render` bỏ qua 3 bước curl Render Deploy Hook nhưng vẫn in thông báo thành công giả. Trong `keep_alive.yml`, bước ping `english-ai` bị bỏ qua vì thiếu `RENDER_AI_URL`. | `.github/workflows/deploy.yml`, `.github/workflows/keep_alive.yml` |
| **GAP-06** | 🟡 Thấp | **Unit/Integration test cũ không còn khớp**: `ReviewerDbVerificationTest.java` vẫn check `res.cloudinary.com/dqqbvzmrr/` và cứng `assertEquals(6, userCount)`. CI phải chạy `-DskipTests`. | `backend-core/.../test/.../ReviewerDbVerificationTest.java` |
| **GAP-07** | 🟡 Thấp | **Tài liệu & `README.md` chưa đồng bộ**: Vẫn ghi cloud name cũ `dqqbvzmrr` (thực tế `render.yaml` là `dstpzjcom`), link ở `HUONG_DAN_BAN_GIAO_NHOM_10.md` dòng 20 sai đường dẫn, thiếu tài liệu tính năng mới (Personal Vocab Deck, EN/VI, Voice Journal), và báo cáo đang chia 5 chương thay vì 3 chương. | `README.md`, `docs/*.md`, `.env.example` |

---

## 3. Lộ Trình Triển Khai Ưu Tiên (Execution Roadmap)

> [!IMPORTANT]
> **Nguyên tắc cho các Agent triển khai:** Làm xong giai đoạn nào phải **verify (compile / lint / curl / test / visual check)** dứt điểm giai đoạn đó mới chuyển bước tiếp theo. Không tự ý bỏ qua bước kiểm thử.
> **Thứ tự ưu tiên mới nhất từ chủ dự án:** Làm **Giai đoạn 0 (Tái thiết kế toàn bộ UI/UX chuẩn Lingua Editorial Studio + Preply Banner)** TRƯỚC, sau đó mới tới các giai đoạn sửa AI Backend, Cloudinary Voice Journal, CI/CD và Báo cáo.

0. **[✅ ĐÃ XONG CODE — Giai đoạn 0: Tái thiết kế Toàn bộ Giao diện Website](./04_UI_DESIGN_SYSTEM_PLAN.md)** *(Tham chiếu [PRODUCT.md](../../PRODUCT.md) & [DESIGN.md](../../DESIGN.md))*
   - [x] Bước UI-0 → UI-5: Tái thiết kế toàn bộ 18+ components/pages theo phong cách **Lingua Editorial Studio + Preply Coral-Pink (`#FF85B3`) & Berry-Rose (`#D61F69`)**.
   - **[✅ ĐÃ XONG CODE — Giai đoạn 0.5: Mở rộng Dữ liệu Học tập, Tài khoản Demo & Profile Analytics](./05_DATA_SEED_AND_PROFILE_ANALYTICS_PLAN.md)** *(Commit `2220e19`)*
     - [x] Hạng mục 1: Dọn bài lỗi (#1, #2, #6), thêm phân cấp CEFR (`A1`–`B2`) và bổ sung 5 bài học YouTube + câu thoại (`ContentExpansionSeeder` + `LessonList.jsx`).
     - [x] Hạng mục 2: Lấp đầy Topic #4 & #5 đang trống và mở rộng lên 9 chủ đề / 156 từ vựng (`VocabularySeedCatalog.java` + `Vocabulary.jsx`).
     - [x] Hạng mục 3: Tạo tài khoản Demo (`demo_student` / `Demo@2026`) với 14 lượt luyện nói (7 ngày) + 8 từ vựng cá nhân + fix `@JdbcTypeCode(SqlTypes.JSON)` trên `Evaluation.mistakes`.
     - [x] Hạng mục 4: Sửa lỗi Profile UI, thêm `POST /api/users/{id}/cover` (Cloudinary), `PATCH /api/users/{id}/profile`, `GET /api/users/me` có kiểm tra IDOR, và 3 biểu đồ SVG thống kê (`ProfileAnalyticsCharts.jsx`).
1. **[✅ ĐÃ XONG CODE — Giai đoạn 1 & 2: Chẩn đoán & Sửa triệt để Thu âm AI](./01_PHASE1_2_AI_RECORDING_FIX.md)**
   - [x] Chuẩn hóa `Evaluation.java` (`@JdbcTypeCode(SqlTypes.JSON)` + `@JsonIgnore` + DTO an toàn tại `GET /api/evaluate/history`).
   - [x] Cấu hình timeout `RestTemplate` (`AppConfig.java`: 15s connect / 65s read) & dùng chung `AIService.normalizeAiBaseUrl()` trong `LessonService.java` (loại bỏ `localhost:8000`).
   - [x] Tối ưu `ai-engine/main.py` (`WHISPER_MODEL_SIZE`, kiểm tra audio rỗng HTTP 400, `finally` dọn file tạm).
2. **[✅ ĐÃ XONG CODE — Giai đoạn 3: Nâng cấp Cloudinary Full Power (Cloud Voice Journal)](./02_PHASE3_CLOUDINARY_MEDIA_EXPANSION.md)**
   - [x] `CloudinaryService.uploadAudio` + `Evaluation.audioUrl` + `EvaluationController` lưu audio thu âm lên Cloudinary (`pronunciations/`, graceful fallback).
   - [x] Hiển thị `<audio controls>` nghe lại giọng mình trên `Recorder.jsx`, `AccountDashboard.jsx` (`HistoryTab`) và `History.jsx` (song ngữ EN/VI).
3. **[✅ ĐÃ XONG CODE — Giai đoạn 4, 5 & 6: CI/CD, Kiểm thử & Báo cáo 3 Chương](./03_PHASE4_5_6_CICD_TESTING_DOCS.md)**
   - [x] Cập nhật `.github/workflows/deploy.yml` chạy `./mvnw -B test` và cảnh báo rõ nếu thiếu `RENDER_*_DEPLOY_HOOK` secrets.
   - [x] Chuẩn hóa test: thêm `CoreLogicUnitTest` (3 tests pass offline), gán `@Disabled` cho snapshot test Tuần 1, và `@EnabledIfEnvironmentVariable` cho `BackendCoreApplicationTests`.
   - [x] Đồng bộ `README.md`, `docs/BAO_CAO_TOM_TAT_NHANH.md`, `docs/HUONG_DAN_BAN_GIAO_NHOM_10.md` (`dstpzjcom`) và xuất bản báo cáo chuẩn 3 chương [BAO_CAO_3_CHUONG.md](../BAO_CAO_3_CHUONG.md).
   - [ ] Bước cuối trên Render Dashboard / GitHub UI (chủ dự án): kiểm tra `CLOUDINARY_API_SECRET`, `GROQ_API_KEY` và 4 GitHub Secrets + nghiệm thu live sau khi Render deploy xong.
4. **[✅ ĐÃ XONG CODE — Giai đoạn 7: Hybrid Cloud AI Failover & AI Personal Cloud Studio](./06_HYBRID_AI_FAILOVER_AND_CLOUD_STUDIO_PLAN.md)**
   - [x] Phần 1: Hybrid Cloud AI Failover (`Render Whisper` ↔ `Groq Cloud Whisper` + `CloudAiCircuitBreaker` + `PronunciationScorer` Java + công tắc & telemetry độ trễ trên `Recorder.jsx`).
   - [x] Phần 2: AI Personal Cloud Studio (Async Request-Reply `202 Accepted` qua `CloudLessonWorker` + Deduplication Cache `< 50ms` + Multi-Tenant `PRIVATE/PUBLIC` & Daily Quota 5 bài/ngày + `CloudStudioModal.jsx`).

---

## 4. Điểm Cần Hỏi Lại Chủ Dự Án Trước Khi Chạy Code

1. **Về Tên Thương Hiệu Mới (thay cho `EnglishMaster`):** Bạn chọn tên nào trong các gợi ý: **`EchoLing`** *(gợi phương pháp Shadowing/lặp âm)*, **`SpeakCraft`** *(rèn giũa phát âm)*, **`Voxora`**, hay **`Cadence`** (hoặc tên khác bạn thích)?
2. **Về Màu Nền Của Banner Kiểu Preply:** Bạn thích Banner dùng màu **Editorial Sky-Cobalt `#DCE6FF`** (hài hòa đồng bộ với Phong cách #1 Cobalt Blue), hay giữ đúng tone **Coral-Pink `#FF85B3`** nổi bật giống ảnh Preply bạn gửi?
3. **Về Cloudinary (Giai đoạn 3):** Bạn chọn triển khai **chỉ 3.1 (Cloud Voice Journal — lưu & phát lại file ghi âm chấm điểm)** hay làm **cả 3.1 + 3.2 (thêm ảnh minh họa vào Sổ từ vựng cá nhân)**?
4. **Về mô hình Whisper trên Render Free Tier 512MB RAM (Giai đoạn 2):** Nếu kiểm tra ở Giai đoạn 1 thấy `WhisperModel("base")` chạy trên 512MB RAM bị chậm (>20s) hoặc tràn RAM (`OOM`), bạn có đồng ý chuyển sang model `tiny` (nhẹ hơn, phản hồi nhanh khi demo) không?
5. **Về GitHub Secrets & Cấu trúc Báo cáo 3 Chương (Giai đoạn 4 & 6):** Xác nhận giúp tình trạng 3 `Deploy Hook URL` + `RENDER_AI_URL` + `CLOUDINARY_API_SECRET` / `GROQ_API_KEY`, và bạn muốn sửa `BAO_CAO_CHI_TIET_TOAN_DIEN_DU_AN.md` thành 3 chương hay tạo file mới `BAO_CAO_3_CHUONG.md`?

