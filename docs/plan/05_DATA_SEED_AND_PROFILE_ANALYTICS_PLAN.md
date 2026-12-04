# Kế Hoạch Nâng Cấp Dữ Liệu Học Tập, Tài Khoản Demo & Profile Analytics

> **Trạng thái:** ✅ Đã hoàn tất triển khai & push lên `origin/main` (commit `2220e19`)  
> **Tiêu chuẩn áp dụng:** [DESIGN.md](../../DESIGN.md) · [PRODUCT.md](../../PRODUCT.md) · `ecc-research-first` · `ui-ux-pro-max` · `impeccable-design`

> [!NOTE]
> Đã verify trước khi commit: `mvnw.cmd compile test-compile` -> `BUILD SUCCESS` (44 main + 2 test files); `npm run lint` -> exit 0; `npm run build` -> `built in 6.28s`. Render Auto-Deploy sẽ chạy `ContentExpansionSeeder` tự động khi Backend khởi động.

---

## Tổng Quan 4 Hạng Mục Triển Khai

| Thứ tự | Hạng mục | Phạm vi tệp chính | Mục tiêu định lượng |
| :---: | :--- | :--- | :--- |
| **1** | **Làm sạch & mở rộng Video Lessons + Phân cấp CEFR (`A1`–`B2`)** | `Lesson.java`, `LessonRequest.java`, `LessonController.java`, `LessonService.java`, `DatabaseSeeder.java`, `LessonList.jsx`, `vi.json`, `en.json` | Sửa 3 bài rỗng/trùng (#1, #2, #6), xóa emoji tiêu đề (#9, #10, #12), bổ sung 5 bài học mới → **12 bài học chuẩn** kèm câu luyện tập & bộ lọc CEFR |
| **2** | **Lấp đầy Topic trống & Mở rộng Kho Từ Vựng** | `DatabaseSeeder.java`, `Vocabulary.jsx`, `vi.json`, `en.json` | Lấp Topic #4 (*Công việc & Nghề nghiệp*) và Topic #5 (*Du lịch*), mở rộng Topic #1–#3, thêm 4 Topic mới → **9 chuyên mục / ~156 từ vựng** đầy đủ IPA + ví dụ |
| **3** | **Tạo Tài khoản Demo (`demo_student`) & Dữ liệu Luyện tập Mẫu** | `Evaluation.java`, `DatabaseSeeder.java`, `login.jsx`, `vi.json`, `en.json` | Tài khoản `demo_student` / `Demo@2026` có sẵn **14 lượt đánh giá phát âm (7 ngày gần nhất)** và **8 từ vựng cá nhân**, kèm nút điền nhanh trên trang Login |
| **4** | **Nâng cấp Profile UI, Ảnh Bìa Cloudinary & 3 Biểu Đồ Thống Kê** | `User.java`, `CloudinaryService.java`, `UserService.java`, `UserController.java`, `SecurityConfig.java`, `AccountDashboard.jsx`, `login.jsx`, `register.jsx`, `vi.json`, `en.json` | Sửa lỗi chồng chữ `-mt-10`, thêm `POST /api/users/{id}/cover` + `PATCH /api/users/{id}/profile` + `GET /api/users/me` có kiểm tra IDOR, thêm **4 preset ảnh bìa + upload Cloudinary**, và **3 biểu đồ SVG** |

---

## Chi Tiết Kỹ Thuật Từng Hạng Mục

### Hạng mục 1: Dữ liệu Bài học (`lesson` & `sentence`)
- Sửa tại chỗ (*in-place update*) các bài học lỗi để không gây vỡ khóa ngoại (`evaluation` / `sentence`):
  - **Lesson #1**: Thay thế `dQw4w9WgXcQ` bằng bài học phát âm nền tảng (`A1 - Pronunciation`), kèm bộ câu luyện tập có IPA & bản dịch.
  - **Lesson #2**: Thay thế `vLUKMeGi02A` bằng bài giao tiếp làm quen cơ bản (`A1 - Daily Conversation`), kèm bộ câu luyện tập.
  - **Lesson #6**: Thay thế bản trùng `yHNOHXFbP78` bằng bài giao tiếp gọi món ăn & đồ uống (`A2 - Travel & Lifestyle`), kèm bộ câu luyện tập.
  - **Lessons #4, #7, #9, #10, #11, #12**: Chuẩn hóa `level` (`A2`/`B1`/`B2`), `category`, và xóa bỏ các emoji cũ khỏi tiêu đề (#9, #10, #12).
  - **Lessons #13–#17**: Bổ sung 5 bài học thực tế mới (`Workplace English`, `Travel & Lifestyle`, `Pronunciation`, `BBC News`) có sẵn câu thoại kèm `start_time`, `end_time`, `ipa`, `translation`.
- Cập nhật `DatabaseSeeder.java` theo cơ chế **idempotent** (tự nhận diện bài rỗng / chưa có `level` / thiếu bài để vá mà không làm mất lịch sử người dùng thật trên Render PostgreSQL).

### Hạng mục 2: Chủ đề & Kho Từ Vựng (`topic` & `vocabulary`)
- Duy trì tương thích ID `1..5` đang có trong DB và chèn bổ sung không trùng lặp (*skip if word exists in topic*):
  1. **Động Vật** (`Animals & Wildlife`): 8 → 16 từ
  2. **Trái Cây & Thực Phẩm** (`Fruits & Food`): 7 → 18 từ
  3. **Giao Tiếp Cơ Bản** (`Everyday Communication`): 6 → 18 từ
  4. **Công Việc & Nghề Nghiệp** (`Work & Careers`): 0 → 20 từ
  5. **Du Lịch & Khám Phá** (`Travel & Exploration`): 0 → 20 từ
  6. **Công Nghệ Thông Tin & AI** (`Tech & Cloud Engineering`): 18 từ mới
  7. **Học Tập & Đại Học** (`Academic & Campus Life`): 16 từ mới
  8. **Sức Khỏe & Lối Sống** (`Health & Wellness`): 16 từ mới
  9. **Thành Ngữ Giao Tiếp** (`Idioms & Natural Expressions`): 14 cụm từ mới

### Hạng mục 3: Tài khoản Demo & Lỗi JSONB Hibernate 7
- Fix `Evaluation.java` bằng `@JdbcTypeCode(SqlTypes.JSON)` trên cột `mistakes` (`jsonb`) để JPA lưu/seed dữ liệu JSON an toàn trên PostgreSQL 16 + Spring Boot 4 / Hibernate 7.
- Cho phép `Evaluation.onCreate()` chỉ gán `LocalDateTime.now()` khi `createdAt == null`, giúp seeder rải 14 bản ghi lịch sử qua 7 ngày liên tiếp (`now - 6 days` → `now`).
- Thêm nút **"Dùng tài khoản Demo / Use Demo Account"** trên `login.jsx` giúp giảng viên hoặc người đánh giá trải nghiệm ngay toàn bộ biểu đồ và sổ từ vựng.

### Hạng mục 4: Profile Cover Photo Cloudinary & 3 Biểu Đồ
- **Bảo mật (`ecc-research-first`)**: `UserController` kiểm tra `Authentication.getName()` khớp chủ sở hữu `{id}` (hoặc role `ADMIN`) trước khi cho phép đổi Avatar, đổi Cover Photo hoặc cập nhật Bio / Mục tiêu ngày (`dailyGoal`).
- **Cloudinary CDN**: Bổ sung `CloudinaryService.uploadCover(file, "cover_" + id)` lưu vào thư mục `covers/` với transformation `w_1440,h_420,c_fill,q_auto,f_auto`.
- **Giao diện Profile & Biểu đồ (`AccountDashboard.jsx`)**:
  - Sửa lỗi layout header để tách biệt ảnh bìa `h-40 sm:h-48`, chỉ kéo Avatar (`-mt-12`), giữ tên/email/bio nằm gọn trên nền card.
  - **Biểu đồ 1**: *Xu hướng điểm phát âm* (SVG Area/Line Chart với đường trung bình và tooltip chi tiết từng lượt thu).
  - **Biểu đồ 2**: *Tần suất luyện tập 7 ngày qua* (SVG Bar Chart đối chiếu với đường mục tiêu hàng ngày `dailyGoal`).
  - **Biểu đồ 3**: *Phân bổ độ chính xác phát âm* (SVG Donut Ring chia 3 mức `>=85%`, `60-84%`, `<60%` + tiến độ học bài/từ vựng).
