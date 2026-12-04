# Kế Hoạch Tái Thiết Kế Toàn Bộ Giao Diện (UI/UX Overhaul — Ưu Tiên Số 1)

> **Tài liệu tham chiếu bắt buộc:** Đọc [PRODUCT.md](../../PRODUCT.md) và [DESIGN.md](../../DESIGN.md) trước khi viết bất kỳ dòng CSS/JSX nào.  
> **Trạng thái hiện tại:** **ĐÃ TRIỂN KHAI XONG CODE GIAO DIỆN (UI-0 ➔ UI-5)** — đã pass `npm run lint` (0 errors, 0 warnings) và `npm run build`. Đang chờ kiểm thử trực quan trên trình duyệt và chuyển sang Giai đoạn 1–2 (Sửa Backend `/api/evaluate` + `LessonService`).

---

## Bước UI-0: Thiết Lập Nền Tảng Design Tokens & Thư Viện Icon (Global Setup) — [x] Đã hoàn thành

- **Mục tiêu:** Loại bỏ hoàn toàn emoji, SVG chắp vá, gradient AI slop và thiết lập bộ token dùng chung cho cả Light & Dark Mode.
- **Công việc cụ thể:**
  1. Cài đặt `lucide-react` trong `frontend-client/package.json`.
  2. Khôi phục lỗi syntax cục bộ hiện tại ở `frontend-client/src/pages/Recorder.jsx` (`git checkout --`) để lint sạch trước khi refactor.
  3. Viết lại `frontend-client/src/index.css`:
     - Nạp Google Fonts `Plus Jakarta Sans` & `JetBrains Mono`.
     - Khai báo toàn bộ CSS Variables từ `DESIGN.md` (`:root` và `:root.dark`).
     - Xóa bỏ `.glass-panel` mờ tím hồng và radial gradient blob trên `body`.
     - Thêm utility class sạch cho `.editorial-card`, `.skeleton-shimmer`, `.font-mono-ipa`.
  4. Kiểm tra `frontend-client/src/assets/css/lessondetail.css` xem có rule cũ nào xung đột với tokens mới thì dọn sạch.
  5. Làm sạch copywriting trong `frontend-client/src/i18n/vi.json` & `en.json`:
     - Thay toàn bộ tên cũ (`EnglishMaster` / `ENG-LAB` / `English AI Training`) bằng thương hiệu mới đã chốt.
     - Xóa sạch văn phong kiếm hiệp (*"ngươi"*, *"tẩu hỏa nhập ma"*, *"tu luyện"*, *"nam nhân Việt"*, *"Tàng Kinh Các"*) và toàn bộ emoji trong JSON.
     - Bổ sung key dịch cho Hero Banner, Metrics Strip, bộ lọc bài học, nhãn nút trong `LessonList` và `Recorder`.

---

## Bước UI-1: Thiết Kế Lại Khung Điều Hướng & Chân Trang (`Layout/`)

### 1.1. `frontend-client/src/Layout/header.jsx`
- Chiều cao gọn `64px` (`h-16`), nền `--bg-surface` kèm `border-b border-[var(--border-subtle)]`, sticky top.
- Logo thương hiệu mới: SVG geometric tối giản + Wordmark `font-extrabold` + badge nhỏ tinh tế (click về `/` mượt mà).
- Navigation tabs (`Bài học`, `Từ vựng`, `Tài khoản`) nằm giữa với active indicator mảnh sắc nét.
- Cụm bên phải: Nút chuyển `VI / EN` (`Languages` icon từ Lucide), nút `Sun / Moon` toggle theme, và thông tin User (Avatar + Tên + nút Logout tinh gọn; hoặc Login/Register với 1 nút Solid primary duy nhất).
- Hỗ trợ responsive menu gọn trên mobile (`< 768px`) không bị vỡ hàng.

### 1.2. `frontend-client/src/Layout/Footer.jsx`
- Đồng bộ tên thương hiệu mới, bỏ hoàn toàn 5 link chết (`/courses`, `/grammar`, `/faq`, `/contact`, `/privacy`).
- Chia bố cục sạch: Cột trái giới thiệu sản phẩm & thông tin Đề tài Đám mây Nhóm 10 VKU; Các cột phải dẫn tới các trang thật (`/`, `/vocabulary`, `/account`, `/history`) + thông số kiến trúc Cloud (Render + PostgreSQL + Cloudinary + Whisper AI).

---

## Bước UI-2: Trang Chủ & Banner Chuẩn Editorial Kiểu Preply (`LessonList.jsx`)

- **File:** `frontend-client/src/pages/LessonList.jsx`
- **Cấu trúc mới từ trên xuống dưới:**
  1. **Preply-Inspired Editorial Hero Banner (Full-bleed `--banner-surface`):**
     - **Trái:** Badge viền liền `1.5px` (*"Speak with precision"* / *"Luyện nói có đo lường"*), H1 `clamp(2rem, 3.8vw, 3.25rem)` đen/trắng tương phản cao, 1 dòng mô tả súc tích, và **1 nút Solid CTA duy nhất** (*"Bắt đầu luyện tập →"* cuộn xuống danh sách bài học hoặc mở bài gần nhất).
     - **Phải:** Cụm **Product UI Preview Cards** trực quan (không dùng ảnh stock vô tri): hiển thị câu mẫu kèm IPA, đồng hồ điểm phát âm `88/100` (cung tròn SVG sạch) và thẻ phân tích từng từ (`Đúng` xanh ngọc / `Cần sửa` đỏ trầm) + nút mô phỏng thu âm.
  2. **Metrics Proof Strip (Thanh thông số thực chứng ngay dưới Banner):**
     - Grid 4–5 cột nền `--bg-surface`, số liệu thực (đếm động số bài học từ API + số câu thoại + công nghệ AI Whisper + Song ngữ + Cloud Uptime).
  3. **Danh Sách Bài Học (Lesson Catalog):**
     - Thanh tiêu đề mục + Ô tìm kiếm bài học theo tên + Bộ lọc nhanh (*Tất cả* / *Đang học* / *Đã hoàn thành* dựa trên `in_progress_lessons`).
     - Grid `1 -> 2 -> 3` cột: Card phẳng `--bg-surface`, `rounded-2xl`, thumbnail `16:9` có nút Play gọn góc hoặc hover overlay tinh tế (không glow tím hồng), tag trạng thái rõ ràng (*Đang học* / *Hoàn thành*), toàn bộ text đọc từ `i18n`.
     - Loading state dùng **Skeleton cards** khớp 100% layout thật.

---

## Bước UI-3: Không Gian Luyện Tập Cốt Lõi — Language Studio (`LessonDetail.jsx` & Components)

### 3.1. `frontend-client/src/pages/LessonDetail.jsx`
- Loại bỏ `border-2 border-dashed`, bỏ nút xanh Bootstrap `bg-blue-500`.
- Bố cục Studio 2 cột (`lg:grid-cols-12`, tỷ lệ `7 : 5` cân đối, responsive mượt trên tablet/mobile):
  - **Cột trái (Video & Focus Sentence Card):**
    - Breadcrumb / nút quay lại tinh gọn + Tiêu đề bài học + Metadata (`Clock` + `ExternalLink` từ `lucide-react`, timestamp font `JetBrains Mono`).
    - Khung Video `16:9` `rounded-2xl`.
    - **Active Sentence Focus Panel:** nền `--bg-surface`, viền `--border-subtle` `rounded-2xl`, chữ câu thoại to rõ (`ClickableSentence`), phiên âm IPA dùng `JetBrains Mono` màu `--status-warning` dễ quét, nghĩa tiếng Việt dịu mắt; ngăn cách tinh tế với khu vực `Recorder` ở chế độ Shadowing.
  - **Cột phải (Mode Tabs + Settings + Transcript Stream):**
    - Segmented Control 3 tab (`Shadowing`, `Dictation`, `Teleprompter`) gọn chuẩn SaaS.
    - Thanh Settings thu gọn/mở rộng thanh lịch, dùng Switch accessible có `role="switch"` và `aria-checked`.
    - Danh sách câu thoại có thanh cuộn gọn, highlight câu đang phát bằng viền trái `3px solid var(--accent-primary)` và nền tint nhẹ thay vì đổi màu thô.

### 3.2. `frontend-client/src/pages/Recorder.jsx`
- **Khắc phục triệt để lỗi giao diện AI & lỗi Dark Mode:**
  - Xóa `bg-white` cứng trên card kết quả -> chuyển sang `--bg-surface` + `--border-subtle`.
  - Xóa nút tròn `animate-pulse` chói mắt -> thiết kế thanh điều khiển ghi âm tinh gọn (trạng thái Sẵn sàng -> Đang thu âm với đồng hồ đếm giây `JetBrains Mono` & chấm indicator chuyên nghiệp -> Đang phân tích AI -> Kết quả).
  - Bảng kết quả phân tích: Điểm số hiển thị theo thang màu ngữ nghĩa (Emerald / Amber / Rose), từng từ phân tích dạng badge/inline highlight rõ ràng, câu AI nghe được đặt trong block phụ `--bg-subtle`, chừa sẵn vị trí chuẩn cho trình phát `<audio>` Cloudinary (sẽ nối ở Giai đoạn Cloudinary).

### 3.3. `DictationBox.jsx`, `WordDictionaryPopup.jsx`, `ClickableSentence.jsx`
- Thay toàn bộ emoji (`💡`, `🎉`) bằng icon `lucide-react` (`Lightbulb`, `CheckCircle2`, `Volume2`, `RotateCcw`).
- Chuẩn hóa Dark Mode cho popup tra từ điển và khung nhập Dictation.

---

## Bước UI-4: Đồng Bộ Trang Từ Vựng, Tài Khoản, Lịch Sử & Xác Thực

1. **`frontend-client/src/auth/login.jsx` & `register.jsx`:**
   - Thay màn hình `bg-gray-50` đơn điệu bằng bố cục **Split Editorial Auth** (Desktop: cột trái giới thiệu giá trị sản phẩm + cột phải Form sạch; Mobile: 1 cột gọn), hỗ trợ 100% Dark/Light Mode, input focus rõ nét, nút hiển thị/ẩn mật khẩu (`Eye`/`EyeOff`), thông báo lỗi inline thân thiện.
2. **`frontend-client/src/pages/Vocabulary.jsx`:**
   - Giữ kiến trúc Flashcard 3D & Sổ từ vựng cá nhân đã làm tốt, nhưng thay toàn bộ CSS/màu sắc sang dùng biến CSS chung trong `DESIGN.md` và icon `lucide-react` đồng bộ để khớp 100% với Trang chủ & Studio.
3. **`frontend-client/src/account/AccountDashboard.jsx` & `History.jsx`:**
   - Chuyển `History.jsx` từ `bg-gray-50` cứng sang Design Tokens chung (hỗ trợ Dark Mode + song ngữ EN/VI).
   - Đồng bộ `AccountDashboard.jsx` với hệ thống `lucide-react` và tokens mới, đảm bảo không có Nested Card viền chồng viền.

---

## Bước UI-5: Đồng Bộ Admin & Kiểm Duyệt `impeccable audit`

1. Đồng bộ nhanh 3 trang Admin (`LessonModal.jsx`, `LessonEditor.jsx`, `VocabularyManager.jsx`) sang tokens mới để không bị "lệch tông" khi Admin thêm bài học hoặc quản lý từ vựng.
2. Kiểm tra lại toàn bộ 11 tiêu chí của `impeccable-design` & `ui-ux-pro-max`:
   - [ ] 0 emoji trên toàn bộ UI và i18n JSON.
   - [ ] 100% icon dùng `lucide-react` (`strokeWidth={1.75}`).
   - [ ] 0 `bg-white` / `bg-gray-50` cứng làm hỏng Dark Mode.
   - [ ] 0 link chết trong Header / Footer.
   - [ ] Kiểm tra responsive tại `375px` (Mobile), `768px` (Tablet), `1280px+` (Desktop).
   - [ ] Chạy `npm run lint` (0 errors) và `npm run build` thành công.
   - [ ] Mở trình duyệt trực tiếp (qua Browser subagent hoặc kiểm tra live) xác nhận trực quan Light & Dark mode đẹp, sắc nét.

