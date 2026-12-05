# HƯỚNG DẪN BÀN GIAO DỰ ÁN — NHÓM 10
## HỌC PHẦN: ĐIỆN TOÁN ĐÁM MÂY (IS2023) — TS. HOÀNG HỮU ĐỨC

---

### 1. BẢNG THÔNG TIN TRUY CẬP HỆ THỐNG TRỰC TUYẾN

| Hạng mục | Đường dẫn truy cập (Public URL) | Ghi chú vận hành |
| :--- | :--- | :--- |
| **Website chính thức** | [https://english-frontend-1gwz.onrender.com](https://english-frontend-1gwz.onrender.com) | Hoạt động 24/7 với HTTPS, giao diện học tập. |
| **Backend REST API** | [https://english-backend-bgos.onrender.com](https://english-backend-bgos.onrender.com) | Spring Boot 3 API Swagger/Health. |
| **Mã nguồn GitHub** | [english-training-app_cloud (GitHub)](https://github.com/vothanhlong16072005-creator/english-training-app_cloud) | Nhánh `main`, tự động CI/CD. |
| **Bảng giám sát Uptime** | [UptimeRobot Dashboard](https://uptimerobot.com) | Chỉ số sẵn sàng **100% Uptime**, ping 5 phút/lần. |

---

### 2. PHÂN CHIA TÀI LIỆU CHO CÁC THÀNH VIÊN TRONG NHÓM

#### 👤 Dành cho thành viên Viết Báo Cáo Kỹ Thuật (File Word):
* Mở 2 tệp chính thức (đã cập nhật đầy đủ đến hết Plan 6):
  1. [`docs/BAO_CAO_3_CHUONG.md`](file:///d:/VKU_SEMESTER_7/dien_toan_dam_may/final/english_training_app/docs/BAO_CAO_3_CHUONG.md) *(Bố cục chuẩn 3 Chương kèm hướng dẫn vị trí chụp ảnh minh họa & bảng so sánh nền tảng Cloud)*.
  2. [`docs/TONG_QUAN_HE_THONG_VA_THAY_DOI_PLAN_0_6.md`](file:///d:/VKU_SEMESTER_7/dien_toan_dam_may/final/english_training_app/docs/TONG_QUAN_HE_THAY_DOI_PLAN_0_6.md) *(Tổng hợp chi tiết mọi thay đổi từ Plan 0 đến hết Plan 6 để nối tiếp vào phần báo cáo trước Plan 0)*.
* Chèn thêm ảnh chụp màn hình UptimeRobot 100%, Render 4 dịch vụ Live, Cloudinary (`avatars/`, `covers/`, `pronunciations/`), và GitHub Actions CI/CD xanh.

---

#### 👤 Dành cho thành viên Thiết Kế Slide Thuyết Trình (14 Slides):
* Mở [`docs/DAN_Y_SLIDE_THUYET_TRINH.md`](file:///d:/VKU_SEMESTER_7/dien_toan_dam_may/final/english_training_app/docs/DAN_Y_SLIDE_THUYET_TRINH.md) (bản 14 slides chi tiết kèm lời thoại).
* Nhớ nhấn mạnh 4 điểm sáng Cloud mới nhất: **Cloudinary Voice Journal & Cover**, **PostgreSQL `JSONB` Weak-Words Heatmap**, **Hybrid AI Failover (`Render Whisper` ↔ `Groq Cloud`)**, và **AI Personal Cloud Studio (`202 Accepted` + Deduplication Cache + Multi-Tenant)**.

---

### 3. KỊCH BẢN LIVE DEMO 3 PHÚT (DÀNH CHO NGƯỜI THUYẾT TRÌNH TRÊN LỚP)

* **Giây 0 – 30s (Chứng minh Web Live & Giao diện Studio)**:
  * Mở trình duyệt vào: `https://english-frontend-1gwz.onrender.com`, chuyển đổi `VN <-> EN`, lọc bài theo **CEFR (`A1`–`B2`)**.
* **Giây 30 – 85s (Demo Shadowing + Hybrid AI Failover + Cloudinary Voice Journal)**:
  * Mở `/lesson/7` (hoặc `/login` bấm **Trải nghiệm nhanh tài khoản Demo (`demo_student`)**).
  * Bấm thu âm 1 câu (chọn **Auto Failover** hoặc **Groq Cloud Turbo**) → chỉ ra điểm %, từ đúng/sai, badge node xử lý + độ trễ (`s`), và **trình phát audio nghe lại giọng thu từ Cloudinary**.
* **Giây 85 – 130s (Demo Kho Từ Vựng, Analytics SVG & JSONB Smart Review)**:
  * Mở `/vocabulary`: xem **9 chủ đề / 156 từ vựng** & lật Flashcard 3D.
  * Mở `/account` → tab **Biểu đồ thống kê (`Analytics`)**: chỉ ra **3 biểu đồ SVG** + **Bản đồ Lỗi Phát âm PostgreSQL JSONB** + nút lưu từ hay sai vào Sổ cá nhân.
* **Giây 130 – 180s (Demo AI Cloud Studio, Render Blueprint & GitHub Actions)**:
  * Bấm **Nhập YouTube (Cloud Studio)** minh họa `Cache Hit < 50ms` / Async `202 Accepted`.
  * Mở nhanh tab **Render Dashboard** (4 dịch vụ xanh) và tab **GitHub Actions** (pipeline CI/CD xanh).
