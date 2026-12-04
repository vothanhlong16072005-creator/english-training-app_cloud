# Giai Đoạn 4, 5 & 6: Hoàn Thiện CI/CD Thật, Kiểm Thử Live & Báo Cáo 3 Chương

---

## Giai Đoạn 4: Hoàn Thiện Hạ Tầng CI/CD & Bộ Test Tự Động

### Việc 4.1: Thiết lập GitHub Secrets & Render Env Vars thật
Để pipeline `.github/workflows/deploy.yml` và `.github/workflows/keep_alive.yml` hoạt động đúng như thiết kế trong tài liệu (không bị skip bước):
1. **Trên Render Dashboard (`https://dashboard.render.com`):**
   - Vào từng service (`english-backend`, `english-frontend`, `english-ai`) -> **Settings -> Deploy Hook** -> copy URL.
   - Lấy Public URL của `english-ai` (dạng `https://english-ai-xxxx.onrender.com`).
   - Kiểm tra mục **Environment** của `english-backend` xem `CLOUDINARY_API_SECRET` đã điền đúng secret của cloud `dstpzjcom` chưa.
   - Kiểm tra mục **Environment** của `english-ai` xem `GROQ_API_KEY` đã được nhập chưa (nếu cần demo tạo bài học mới từ YouTube).
2. **Trên GitHub Repository (`Settings -> Secrets and variables -> Actions`):**
   - Thêm 4 secrets:
     - `RENDER_BACKEND_DEPLOY_HOOK`
     - `RENDER_FRONTEND_DEPLOY_HOOK`
     - `RENDER_AI_DEPLOY_HOOK`
     - `RENDER_AI_URL`
3. **Cập nhật `.github/workflows/deploy.yml` (nếu cần):**
   - Bổ sung kiểm tra rõ ràng xem secret có rỗng không (in warning nếu chưa cấu hình, thay vì luôn in `"đã gửi thành công"` khi step trước bị skip).

### Việc 4.2: Chuẩn hóa Test Suite (`ReviewerDbVerificationTest.java`)
- **Vấn đề:** `backend-core/backend-core/src/test/java/com/example/backend_core/ReviewerDbVerificationTest.java` đang viết cứng `dqqbvzmrr` và `assertEquals(6, userCount)` gắn chặt vào trạng thái DB Tuần 1, khiến `./mvnw test` không thể chạy chung trong CI.
- **Hướng xử lý:**
  - Đánh dấu test phụ thuộc dữ liệu DB production cũ bằng `@Tag("manual-week1")` hoặc `@Disabled("Snapshot test from Week 1")`, và bổ sung unit test độc lập cho logic mới (`AIService` URL normalization, `EvaluationController` DTO / validation, `SecurityConfig` permissions) để `./mvnw test` chạy pass ổn định trong CI.

---

## Giai Đoạn 5: Kiểm Thử Nghiệm Thu End-to-End Trên Production

Checklist bắt buộc chạy trực tiếp trên `https://english-frontend-1gwz.onrender.com` sau khi deploy hoàn chỉnh:
1. [ ] **Trang chủ & Đa ngôn ngữ:** Chuyển `VN <-> EN` trên Navbar; bấm Logo `EnglishMaster` ở mọi trang đều quay về `/`.
2. [ ] **Xác thực & Avatar Cloudinary:** Đăng nhập tài khoản thường & Google OAuth2; đổi avatar ở `/account` -> ảnh tải lên `res.cloudinary.com/dstpzjcom/...` và giữ nguyên sau khi F5.
3. [ ] **Luyện nói Shadowing + AI + Voice Journal:**
   - Mở `/lesson/10`, phát video YouTube, bấm **"Bắt đầu đọc câu này"**, đọc 1 câu, bấm Dừng.
   - Xác nhận: Hiện điểm %, tô màu từng từ đúng/sai, câu AI nghe được, **và nút Play nghe lại giọng vừa thu âm từ Cloudinary**.
   - Kiểm tra `/account` -> thấy **Tổng lượt luyện tập tăng**, **Bài học đang rèn luyện** hiển thị bài vừa học, tab **Lịch sử** có bản ghi mới kèm trình phát lại audio.
4. [ ] **Từ vựng & Sổ từ vựng cá nhân:**
   - Mở `/vocabulary`, lật flashcard 3D ở các chuyên mục chuẩn UTF-8.
   - Chuyển sang tab **Sổ Từ Vựng Cá Nhân**, thêm 1 từ mới -> F5 kiểm tra dữ liệu vẫn còn trong PostgreSQL -> xóa thử 1 từ.
5. [ ] **CI/CD & Keep-Alive:**
   - Push 1 commit lên `main` -> vào GitHub Actions tab chụp log cả 4 jobs đều xanh và có dòng gọi Render Deploy Hook HTTP `200`/`201`.
   - Kiểm tra workflow `keep_alive.yml` ping được cả Backend, Frontend và AI Engine (`HTTP 200`).

---

## Giai Đoạn 6: Đồng Bộ Tài Liệu & Tái Cấu Trúc Báo Cáo 3 Chương

### Việc 6.1: Sửa các điểm sai lệch trong tài liệu hiện tại
- Thay toàn bộ tên Cloudinary cũ `dqqbvzmrr` -> `dstpzjcom` trong `README.md`, `docs/BAO_CAO_TOM_TAT_NHANH.md`, `.env.example`.
- Sửa đường dẫn sai trong `docs/HUONG_DAN_BAN_GIAO_NHOM_10.md` dòng 20 (`final/docs/...` -> `english_training_app/docs/...`).
- Cập nhật mô tả kiến trúc & tính năng mới vào `README.md` và `docs/DAN_Y_SLIDE_THUYET_TRINH.md`:
  - Enterprise PaaS UI (`Vocabulary`, `AccountDashboard`), Song ngữ EN/VI, Sổ từ vựng cá nhân, Theo dõi tiến độ bài học.
  - **Cloud Voice Journal** trên Cloudinary CDN (`resource_type: "video"`).
  - Các ca xử lý sự cố bổ sung (CORS Preflight `OPTIONS`, Spring `/error` -> 403 giả, Port `:8000` internal DNS, Hibernate `jsonb`).

### Việc 6.2: Chuẩn hóa Báo cáo theo đúng 3 Chương yêu cầu
Sắp xếp lại hoặc xuất bản tài liệu báo cáo theo đúng dàn ý 3 chương của nhóm:
- **Chương 1 (Chap 1):** Giới thiệu môn học, tổng quan Điện toán đám mây (PaaS, DBaaS, CDN, IaC), và các công cụ/công nghệ sử dụng.
- **Chương 2 (Chap 2):** Chi tiết các công cụ, cấu hình (`Dockerfile` Multi-stage & JVM `-Xmx350m`, `render.yaml`, `DataSourceConfig.java`, `SecurityConfig.java`, `CloudinaryService.java`), mô hình kiến trúc hệ thống, quá trình Design - Implement - Deploy.
- **Chương 3 (Chap 3):**
  - Toàn bộ ảnh demo & giải thích chi tiết:
    1. Hạ tầng Cloud trên Render (Blueprint `render.yaml`, 4 services xanh, PostgreSQL DB, Environment Variables).
    2. Cloudinary Dashboard (thư mục `avatars/` & `pronunciations/`).
    3. GitHub Actions CI/CD (4 jobs xanh, log Deploy Hook, Keep-Alive cron).
    4. UptimeRobot (100% Uptime).
    5. Toàn bộ luồng tính năng App (Trang chủ, Shadowing + AI chấm điểm + Nghe lại giọng trên Cloudinary, Từ vựng + Sổ từ vựng cá nhân, Account Dashboard).
  - So sánh dịch vụ Render với các nền tảng đám mây khác (Railway, Fly.io, Heroku, AWS Elastic Beanstalk / EC2).

