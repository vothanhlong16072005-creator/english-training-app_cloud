# DESIGN.md — Lingua Editorial Studio Design System

> Single Source of Truth về thị giác theo `impeccable-design` & `ui-ux-pro-max`.
> **Phong cách:** **Lingua Editorial Studio** (Phong cách #1 kết hợp **Preply-inspired Color-Block Hero Banner**).

---

## 1. Triết Lý Thiết Kế (Design Principles)

1. **Tạp chí Học thuật kết hợp Studio Hiện đại:** Bề mặt sạch, tương phản cao, khoảng trắng thoáng để mắt tập trung vào phụ đề tiếng Anh, ký hiệu IPA và biểu đồ điểm phát âm.
2. **Loại bỏ 100% "AI Slop":**
   - ❌ Cấm dùng blob phát sáng mờ (`blur-[60px]`) sau tiêu đề.
   - ❌ Cấm chữ gradient cầu vồng 3 màu (`from-indigo-500 via-purple-500 to-pink-500`).
   - ❌ Cấm emoji làm icon UI (`⚠️`, `🎙`, `🔊`, `🎉`, `💡`, `🐾`, `🍎`).
   - ❌ Cấm khung viền nét đứt (`border-dashed`) ở khu vực nội dung chính và cấm lồng card trong card có viền dày (Nested Card Syndrome).
   - ❌ Cấm khóa cứng `bg-white` hoặc `bg-gray-50` khiến Dark Mode bị gãy.

---

## 2. Hệ Thống Màu Sắc (Curated Color Tokens)

### Light Mode (Default Editorial Canvas)
| Token | Giá trị Hex / RGBA | Vai trò |
| :--- | :--- | :--- |
| `--bg-canvas` | `#FAFAF9` | Nền trang chính (Stone-50 ấm, dịu mắt khi đọc lâu) |
| `--bg-surface` | `#FFFFFF` | Nền card, panel, header |
| `--bg-subtle` | `#F4F4F2` | Nền khu vực phụ, pill container, input background |
| `--bg-hover` | `#ECECE8` | Trạng thái hover cho item phẳng |
| `--border-subtle` | `rgba(18, 17, 23, 0.08)` | Đường viền mảnh ngăn khối |
| `--border-strong` | `rgba(18, 17, 23, 0.16)` | Đường viền khi focus / hover / khung nhấn |
| `--text-primary` | `#121117` | Chữ tiêu đề & nội dung chính (tương phản > 15:1) |
| `--text-secondary` | `#4A4955` | Mô tả phụ, metadata |
| `--text-muted` | `#71707E` | Nhãn nhỏ, timestamp |
| `--accent-primary` | `#D61F69` | Berry-Rose — nút hành động chính, link & trạng thái active đồng bộ với Banner Coral-Pink (đạt >5.4:1 với chữ trắng) |
| `--accent-primary-hover` | `#BE185D` | Hover của nút chính |
| `--accent-soft` | `#FFF0F6` | Blush Pink tint cho badge, pill active, câu thoại đang chọn |
| `--cta-ink` | `#121117` | Nút đen đặc trên Hero Banner kiểu Preply (chữ trắng `#FFFFFF`) |
| `--banner-surface` | `#FF85B3` | Nền khối màu Editorial Coral-Pink kiểu Preply cho Hero Banner & mặt sau Flashcard (Lựa chọn B đã chốt) |

### Dark Mode (Deep Editorial Slate)
| Token | Giá trị Hex / RGBA | Vai trò |
| :--- | :--- | :--- |
| `--bg-canvas` | `#0B0F17` | Nền tối sâu dịu mắt |
| `--bg-surface` | `#121826` | Nền card & panel |
| `--bg-subtle` | `#1A2234` | Nền phụ, tabs container, input |
| `--bg-hover` | `#232D42` | Trạng thái hover |
| `--border-subtle` | `rgba(255, 255, 255, 0.08)` | Viền mảnh trong suốt |
| `--border-strong` | `rgba(255, 255, 255, 0.16)` | Viền focus / hover |
| `--text-primary` | `#F8FAFC` | Chữ chính |
| `--text-secondary` | `#CBD5E1` | Chữ phụ |
| `--text-muted` | `#94A3B8` | Nhãn nhỏ |
| `--accent-primary` | `#3B82F6` | Cobalt sáng hơn cho nền tối (đạt WCAG AA) |
| `--accent-primary-hover` | `#60A5FA` | Hover |
| `--cta-ink` | `#FFFFFF` | Nút tương phản cao trên Dark Hero Banner (chữ `#121117`) |
| `--banner-surface` | `#3B182E` | Nền khối màu Coral-Pink trầm sang trọng cho Hero Banner bản Dark Mode |

### Màu Ngữ Nghĩa Cố Định (Semantic Tokens)
- **Correct / Mastered (`--status-success`):** Light `#059669` (nền tint `#ECFDF5`) | Dark `#34D399` (nền tint `rgba(16,185,129,0.12)`).
- **Pronunciation Mistake / Error (`--status-danger`):** Light `#E11D48` (nền tint `#FFF1F2`) | Dark `#FB7185` (nền tint `rgba(244,63,94,0.12)`).
- **IPA / Highlight / In-Progress (`--status-warning`):** Light `#D97706` (nền tint `#FFFBEB`) | Dark `#FBBF24` (nền tint `rgba(245,158,11,0.12)`).

---

## 3. Typography & Thang Kích Thước

- **Font chính (UI & Tiếng Việt):** `'Plus Jakarta Sans', system-ui, sans-serif` (hỗ trợ hoàn hảo dấu tiếng Việt và có trọng số `400, 500, 600, 700, 800`).
- **Font kỹ thuật (IPA, Timestamp, Điểm số):** `'JetBrains Mono', monospace` — bắt buộc dùng cho mọi chuỗi phiên âm `/ˈæp.əl/`, thời gian video `01:24 / 05:40`, chỉ số điểm `88/100` (`font-variant-numeric: tabular-nums`).
- **Thang kích thước:**
  - Hero Headline: `clamp(2rem, 3.8vw + 0.5rem, 3.25rem)`, `font-weight: 800`, `letter-spacing: -0.025em`, `line-height: 1.12`.
  - Page Title: `clamp(1.5rem, 2.2vw + 0.5rem, 2.125rem)`, `font-weight: 700`.
  - Section Title: `1.25rem` (`20px`), `font-weight: 700`.
  - Body / Transcript: `1rem` (`16px`) đến `1.125rem` (`18px`), `line-height: 1.6`.
  - Caption / Label: `0.75rem`–`0.875rem` (`12px–14px`), `font-weight: 600`.

---

## 4. Hình Khối, Khoảng Cách & Đổ Bóng

- **Bán kính bo góc đồng bộ (Mathematical Radius Scale):**
  - Control nhỏ (button, input, badge vuông): `8px` (`rounded-lg`).
  - Card nội dung con / tab item: `12px` (`rounded-xl`).
  - Panel lớn / Modal / Hero visual card: `16px` (`rounded-2xl`).
  - *Tuyệt đối không dùng `rounded-3xl` tùy tiện hay trộn `4px` với `24px` trong cùng 1 nhóm.*
- **Bóng đổ tinh tế (Multi-layer Subtle Elevation):**
  - Card tĩnh: không bóng (dùng `--border-subtle`), chỉ đổ bóng nhẹ khi hover hoặc nổi (dropdown/modal):
    `0 1px 2px rgba(18,17,23,0.04), 0 8px 24px -4px rgba(18,17,23,0.08)`.
- **Khoảng cách chuẩn lưới 4px/8px:** Chỉ dùng các bước `4px, 8px, 12px, 16px, 24px, 32px, 48px, 64px` (`gap-2`, `gap-3`, `gap-4`, `gap-6`, `gap-8`).

---

## 5. Quy Chuẩn Icon & Micro-Interactions

- **Thư viện duy nhất:** **`lucide-react`** — mặc định `size={18}` (nút/nav) hoặc `size={20}` (card), `strokeWidth={1.75}`.
- **Xử lý nút CTA:** Tối đa **1 nút solid chính** trong một cụm hành động; các nút phụ dùng ghost hoặc link text nhẹ.
- **Micro-interactions:**
  - Button hover: chuyển màu nền mượt `0.18s cubic-bezier(0.4, 0, 0.2, 1)`; Active: `active:scale-[0.98]`.
  - Card hover: dịch chuyển tối đa `-2px` kèm viền chuyển sang `--border-strong`.
  - Loading: Skeleton shimmer đúng hình dạng nội dung thay cho spinner xoay trơn giữa trang.
- **Accessibility (WCAG AA):** Mọi nút chỉ có icon đều bắt buộc có `aria-label`; mọi phần tử focusable đều có `focus-visible:ring-2`.

---

## 6. Quy Chuẩn Hero Banner Trang Chủ (Preply-Inspired Editorial Banner)

Cấu trúc cố định 2 phần gắn liền nhau trên Trang chủ (`/`):
1. **Khối Banner Chính (Full-bleed Color Block `--banner-surface`):**
   - **Cột trái (Text & Single CTA):**
     - Eyebrow badge đóng khung viền nét liền mảnh `1.5px` kèm 2 mũi tên/icon nhỏ (kiểu *"Progress takes two"* ➔ VD: *"Luyện nói có đo lường"* / *"Precision speaking"*).
     - Headline cỡ lớn (`40px–52px`, `font-extrabold`, căn trái, 2–3 dòng súc tích).
     - Mô tả ngắn 1 dòng rõ giá trị (Video Shadowing + AI Whisper + Cloud Progress).
     - **1 nút Solid CTA duy nhất** (`bg-[var(--cta-ink)]`, text tương phản, icon mũi tên phải) cuộn mượt xuống danh sách bài học hoặc vào thẳng bài học gợi ý.
   - **Cột phải (Live Product UI Showcase — Không dùng ảnh stock vô tri):**
     - Bố cục xếp lớp sạch sẽ mô phỏng giao diện thực của ứng dụng:
       - Thẻ nền video Shadowing với phụ đề thực tế + phiên âm IPA.
       - Thẻ nổi nhỏ #1: **Pronunciation Score Gauge (`88/100`)** với thanh cung tròn Emerald/Accent.
       - Thẻ nổi nhỏ #2: **Word Analysis & Voice Playback** (`Native ✓`, `Rhythm ✓`, `Clarity 92%`) + thanh sóng âm thanh gọn gàng.
2. **Thanh Chỉ Số Thực Chứng Ngay Dưới Banner (Metrics Strip):**
   - Nền `--bg-surface`, viền dưới `--border-subtle`, chia 4–5 cột cân đối:
     - `9+` Video bài học thực tế
     - `790+` Câu thoại kèm IPA
     - `Whisper AI` Chấm điểm từng từ
     - `EN / VI` Giao diện song ngữ
     - `100%` Hoạt động trên Cloud

