# PRODUCT.md — Product Identity & Core Experience

> Single Source of Truth về sản phẩm theo chuẩn `impeccable-design`. Mọi copywriting, màn hình và luồng người dùng phải bám sát tài liệu này.

---

## 1. Định Vị Thương Hiệu (Brand Identity)

- **Tên sản phẩm chính thức (Đã chốt):** **`EnglishMaster`** (thống nhất duy nhất tên này trên Header, Footer, Title, Auth và Docs; loại bỏ `ENG-LAB` và `English AI Training`).
- **Thông điệp cốt lõi (Tagline):**
  - **EN:** *Master spoken English with AI precision, word by word.*
  - **VI:** *Làm chủ phát âm tiếng Anh qua video thực tế và AI chấm điểm từng từ.*
- **Giọng văn sản phẩm (Tone of Voice):**
  - Chuyên nghiệp, rõ ràng, khích lệ nhưng khoa học (lấy cảm hứng từ Preply, Coursera, Linear).
  - **CẤM TUYỆT ĐỐI:** Ngôn ngữ kiếm hiệp/đùa cợt (*"ngươi", "tẩu hỏa nhập ma", "tu luyện", "nam nhân Việt", "Khí thế ngút trời"*) và câu chữ sáo rỗng kiểu AI (*"Đột phá giới hạn..."*).
  - **Nhất quán song ngữ:** Không trộn tiếng Anh chưa dịch vào giao diện tiếng Việt (`"Video Lesson"`, `"Watch & Practice"` phải đọc từ `i18n`).

---

## 2. Đối Tượng Người Dùng & Bài Toán Giải Quyết

1. **Người học tiếng Anh giao tiếp & phát âm (Sinh viên, người đi làm):**
   - Muốn luyện **Shadowing** & **Dictation** qua video thực tế (YouTube) có phụ đề đồng bộ, phiên âm quốc tế IPA và nghĩa tiếng Việt.
   - Cần **AI chấm điểm phát âm** chỉ ra cụ thể từ nào đọc đúng, từ nào sai/nuốt âm, kèm **nghe lại chính giọng thu âm của mình** (Cloud Voice Journal trên Cloudinary).
   - Muốn lưu lại các từ vựng mới vào **Sổ từ vựng cá nhân** để ôn bằng Flashcard 3D.
2. **Giảng viên / Hội đồng đánh giá đồ án Điện toán Đám mây (VKU):**
   - Kiểm chứng một sản phẩm Web Full-Stack Microservices hoàn chỉnh (Frontend React + Backend Spring Boot + AI Faster-Whisper + PostgreSQL 16 + Cloudinary CDN + CI/CD GitHub Actions).
   - Yêu cầu giao diện sạch sẽ, chuẩn doanh nghiệp/EdTech thực tế, không giống prototype AI tạo vội.

---

## 3. Các Luồng Nghiệp Vụ Cốt Lõi (Core User Flows)

1. **Khám phá & Chọn bài học (`/` — Landing & Lesson Catalog):**
   - Ấn tượng đầu tiên bằng **Editorial Hero Banner** (lấy cảm hứng từ Preply) kèm **Thanh chỉ số thực chứng** bên dưới -> Tìm kiếm/lọc bài học -> Nhìn rõ bài đang học dở / đã hoàn thành -> Bấm vào bài học.
2. **Phòng Luyện Nói & Nghe Chép (`/lesson/:id` — Language Studio):**
   - Chia 2 cột cân đối: Video 16:9 + Câu thoại hiện tại (IPA, nghĩa, tra từ nhanh) + Studio thu âm chấm điểm AI bên trái; Danh sách câu đồng bộ / Dictation / Teleprompter bên phải.
3. **Từ Vựng & Sổ Cá Nhân (`/vocabulary` — Lexicon Hub):**
   - Chọn chuyên đề có sẵn để lật Flashcard 3D hoặc chuyển sang **Sổ từ vựng cá nhân** để tự thêm/xóa/ôn từ riêng.
4. **Hồ Sơ & Tiến Độ (`/account`, `/history` — Learner Dashboard):**
   - Xem tổng quan điểm trung bình, số lượt luyện tập, bài học đang rèn luyện, quản lý từ đã lưu, nghe lại lịch sử thu âm (Cloudinary CDN), đổi avatar (Cloudinary CDN).
5. **Xác thực & Quản trị (`/login`, `/register`, `/admin`, `/admin/vocabulary`):**
   - Đăng nhập truyền thống / Google OAuth2, quản lý bài học & từ vựng dành cho Admin.

