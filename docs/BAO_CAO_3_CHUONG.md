# BÁO CÁO ĐỒ ÁN HỌC PHẦN: ĐIỆN TOÁN ĐÁM MÂY (IS2023)
## ĐỀ TÀI: TRIỂN KHAI ỨNG DỤNG WEB FULL-STACK & POSTGRESQL LÊN RENDER CLOUD KÈM CI/CD TỰ ĐỘNG

> **Tên ứng dụng thực nghiệm:** **EnglishMaster — AI Speaking & Vocabulary Studio**  
> **Đơn vị:** Khoa Kỹ thuật Máy tính và Điện tử — Trường Đại học Công nghệ Thông tin và Truyền thông Việt - Hàn (VKU)  
> **Giảng viên hướng dẫn:** **TS. Hoàng Hữu Đức**  
> **Thực hiện:** **Nhóm 10**  
> **Kho mã nguồn:** [https://github.com/vothanhlong16072005-creator/english-training-app_cloud](https://github.com/vothanhlong16072005-creator/english-training-app_cloud)  
> **Địa chỉ Website Production:** [https://english-frontend-1gwz.onrender.com](https://english-frontend-1gwz.onrender.com)  
> **Địa chỉ Backend REST API:** [https://english-backend-bgos.onrender.com](https://english-backend-bgos.onrender.com)

---

# CHƯƠNG 1: GIỚI THIỆU MÔN HỌC, TỔNG QUAN ĐIỆN TOÁN ĐÁM MÂY & CÔNG CỤ SỬ DỤNG

## 1.1. Giới thiệu môn học & Mục tiêu đề tài
Học phần **Điện toán đám mây (Cloud Computing)** trang bị cho sinh viên tư duy kiến trúc phân tán, khả năng đóng gói dịch vụ bằng Container, quản trị cơ sở dữ liệu đám mây (DBaaS), lưu trữ media phi trạng thái (Stateless Object/CDN Storage) và tự động hóa quy trình kiểm thử – phát hành liên tục (CI/CD).

Xuất phát từ bài toán thực tiễn của đề tài số 10 (*"A Step-by-Step Guide to Deploying Full-Stack Web and PostgreSQL to Render with CI/CD"*), Nhóm 10 lựa chọn xây dựng và triển khai trọn vẹn hệ thống **EnglishMaster** — nền tảng luyện nói tiếng Anh theo phương pháp Shadowing qua video YouTube, tích hợp AI chấm điểm phát âm từng từ và sổ từ vựng cá nhân đồng bộ đám mây.

## 1.2. Tổng quan các mô hình Điện toán đám mây áp dụng
Hệ thống kết hợp đồng thời các mô hình dịch vụ đám mây hiện đại:
1. **PaaS (Platform as a Service) — Render Web Services:** Chạy trực tiếp 3 container độc lập (`english-frontend`, `english-backend`, `english-ai`) từ Dockerfile, tự động cấp chứng chỉ SSL/TLS HTTPS, quản lý biến môi trường và tự động định tuyến DNS nội bộ.
2. **DBaaS (Database as a Service) — Render Managed PostgreSQL 16:** Cơ sở dữ liệu quan hệ được quản trị hoàn toàn (backup, kết nối bảo mật nội bộ qua Private Network, hỗ trợ kiểu `JSONB` cho phân tích lỗi phát âm).
3. **IaC (Infrastructure as Code) — Render Blueprint (`render.yaml`):** Định nghĩa toàn bộ 4 thành phần hạ tầng bằng mã nguồn khai báo, cho phép tái dựng toàn bộ hệ thống trên đám mây chỉ bằng một thao tác.
4. **Media Storage & Global CDN — Cloudinary:** Tách biệt hoàn toàn dữ liệu nhị phân (ảnh đại diện `avatars/`, ảnh bìa `covers/`, bản thu âm giọng nói `pronunciations/`) khỏi container Ephemeral của Render và khỏi PostgreSQL, phân phối qua CDN toàn cầu với HTTP Range streaming.
5. **CI/CD & Automation — GitHub Actions + UptimeRobot:** Tự động biên dịch, chạy unit test, kiểm tra ESLint/Build trên mỗi lần push nhánh `main`, đồng thời duy trì trạng thái sẵn sàng dịch vụ trên Free Tier bằng cơ chế keep-alive định kỳ.

## 1.3. Tổng hợp Công cụ & Công nghệ sử dụng

| Tầng hệ thống | Công nghệ / Công cụ | Vai trò chính |
| :--- | :--- | :--- |
| **Frontend Client** | React 18, Vite 7, Tailwind CSS, `lucide-react`, `i18next` | Giao diện chuẩn *Lingua Editorial Studio* (Song ngữ EN/VI, Dark/Light mode, 3 biểu đồ SVG, Google OAuth2) |
| **Backend Core** | Java 17, Spring Boot 4.0.2, Spring Security (JWT), Hibernate 7 / JPA | REST API quản lý bài học, xác thực JWT/Google, chấm điểm kết hợp AI & Cloudinary |
| **AI Microservice** | Python 3.11, FastAPI, Faster-Whisper (`int8` CPU), Levenshtein, Groq LLM | Nhận diện giọng nói (STT), chấm điểm phát âm từng từ, trích xuất & dịch phụ đề YouTube |
| **Database** | PostgreSQL 16 (Render DBaaS) | Lưu `users`, `lesson`, `sentence`, `topic`, `vocabulary`, `user_vocabulary`, `evaluation` (`jsonb`) |
| **Media & CDN** | Cloudinary (`dstpzjcom`) | Lưu trữ & tối ưu ảnh (`w_300/w_1440`, `f_auto,q_auto`) và audio `.webm` (`resource_type: "video"`) |
| **Container & CI/CD** | Docker Multi-stage, GitHub Actions, Render Blueprint (`render.yaml`) | Đóng gói đồng nhất, chạy `mvnw test` + `npm run lint` + `npm run build` + `py_compile` |

---

# CHƯƠNG 2: KIẾN TRÚC HỆ THỐNG, CẤU HÌNH CHI TIẾT & QUÁ TRÌNH TRIỂN KHAI

## 2.1. Kiến trúc tổng thể trên Đám mây (Cloud Architecture)

```mermaid
flowchart LR
    User["Người học (Browser)"] -->|"HTTPS / TLS"| FE["english-frontend (React + Nginx)"]
    User -->|"REST API + JWT + Audio"| BE["english-backend (Spring Boot 4 / Java 17)"]
    BE -->|"Internal DNS :8000 (Multipart Audio)"| AI["english-ai (FastAPI + Faster-Whisper)"]
    BE -->|"SSL JDBC (Private Network)"| DB[("english-db (PostgreSQL 16)")]
    BE -->|"Media Upload (Avatar, Cover, Voice)"| CLD["Cloudinary CDN (dstpzjcom)"]
    User -->|"Stream Audio / Load Images"| CLD
    AI -->|"Transcript / Dịch & IPA"| YT["YouTube & Groq API"]
    GH["GitHub Actions CI/CD"] -->|"Deploy Hooks / Keep-Alive"| BE
    GH -->|"Deploy Hooks / Keep-Alive"| FE
    GH -->|"Keep-Alive"| AI
```

## 2.2. Chi tiết các cấu hình cốt lõi

### a) Infrastructure as Code (`render.yaml`)
- Khai báo 3 `web` services (`docker` runtime, region `singapore`, `plan: free`) và 1 `database` (`english-db`, PostgreSQL 16).
- `english-backend` nhận `SPRING_DATASOURCE_URL` tự động từ `english-db`, `AI_SERVICE_URL` tự động từ host nội bộ của `english-ai`, `SPRING_JPA_HIBERNATE_DDL_AUTO="update"`, và biến bảo mật `CLOUDINARY_API_SECRET` (`sync: false`, nhập qua Render Dashboard).

### b) Tối ưu Container & Bộ nhớ JVM cho Free Tier 512MB RAM
- `backend-core/backend-core/Dockerfile`: Sử dụng Multi-stage build (Maven build stage -> JRE Alpine/Slim runtime), giới hạn heap JVM `-Xmx350m -XX:+UseG1GC` để không vượt ngưỡng 512MB RAM của Render Free Tier.
- `ai-engine/Dockerfile` & `main.py`: Dùng `Faster-Whisper` (`compute_type="int8"`), cho phép chọn kích thước model qua `WHISPER_MODEL_SIZE`, dọn dẹp file âm thanh tạm trong khối `finally` để không rò rỉ dung lượng container.
- `frontend-client/Dockerfile`: Build tĩnh bằng Vite rồi phục vụ qua Nginx với cấu hình SPA fallback (`try_files $uri /index.html`).

### c) Chuẩn hóa Kết nối, Bảo mật & Dữ liệu
- **`AppConfig.java` & `AIService.java`:** Cấu hình `RestTemplate` với `connectTimeout = 15s`, `readTimeout = 65s` (chống treo kết nối khi AI Engine đang warm-up). Dùng chung helper `AIService.normalizeAiBaseUrl(...)` cho cả `AIService` và `LessonService` (tự động gắn `:8000` cho Render Internal DNS).
- **`SecurityConfig.java` & `UserController.java`:** Cho phép `HttpMethod.OPTIONS /**` cho CORS Preflight, mở `/error` để trả JSON lỗi chính xác thay vì 403 giả; kiểm tra quyền sở hữu (`Authentication.getName()` khớp user hoặc `ROLE_ADMIN`) chống IDOR trên các endpoint `/api/users/{id}/avatar`, `/cover`, `/profile`.
- **`Evaluation.java` & `EvaluationController.java`:** Ánh xạ chuẩn `@JdbcTypeCode(SqlTypes.JSON)` cho cột `mistakes` (`jsonb`) trên Hibernate 7; tích hợp **Cloud Voice Journal** đẩy file thu âm lên Cloudinary (`pronunciations/user_{id}/...`, `resource_type: "video"`) với cơ chế fallback an toàn nếu Cloudinary gián đoạn; trả DTO an toàn tại `GET /api/evaluate/history` (không bao giờ lộ `User.password` hay lỗi Lazy Proxy).
- **`EvaluationRepository.java` & `SmartReviewService.java` (PostgreSQL `JSONB` Analytics):** Khai thác trực tiếp truy vấn `CROSS JOIN LATERAL jsonb_array_elements(...)` trên Render PostgreSQL 16 DBaaS (`GET /api/evaluate/weak-words`) để tổng hợp Top 12 từ phát âm sai nhiều nhất, liên kết phiên âm IPA/nghĩa và cho phép lưu hàng loạt vào Sổ từ vựng cá nhân (`POST /api/evaluate/smart-review/save-all`).
- **Hybrid Cloud AI Failover & Circuit Breaker (`AIService.java`, `CloudAiCircuitBreaker.java`, `PronunciationScorer.java`):** Triển khai kiến trúc chống lỗi đơn điểm (Zero SPOF): gọi `english-ai` (Self-hosted Whisper) qua Circuit Breaker (`CLOSED` → `OPEN` → `HALF_OPEN`), tự động failover sang **Groq Cloud Whisper API** (`whisper-large-v3-turbo`) trong < 1 giây khi node Render gặp sự cố, kèm `PronunciationScorer` tính điểm Levenshtein độc lập bằng Java và ghi nhận telemetry (`providerUsed`, `latencyMs`).
- **AI Personal Cloud Studio (`CloudLessonStudioService.java`, `CloudLessonWorker.java`, `CloudStudioController.java`):** Thiết kế pipeline xử lý video bất đồng bộ (`POST /api/studio/lessons/import` trả `HTTP 202 Accepted`, `@Async` worker chạy nền cập nhật tiến độ `LessonIngestJob`), tối ưu chi phí nhờ **Cloud Content Deduplication Cache** (clone bài theo `videoId` trong < 50ms nếu đã xử lý trước đó), và phân tách **Multi-Tenant** (`PRIVATE`/`PUBLIC` chống IDOR) + giới hạn **Daily Quota** 5 bài AI/ngày/user.
- **`ContentExpansionSeeder.java`:** Tự động chạy idempotent khi khởi động (`ApplicationReadyEvent`), vá 3 bài học mẫu bị rỗng/trùng, bổ sung cấp độ CEFR (`A1`–`B2`), mở rộng lên **9 chủ đề / 156 từ vựng**, và tạo sẵn tài khoản `demo_student` có 14 phiên luyện tập + 8 từ cá nhân.

## 2.3. Quá trình Design – Implement – Deploy & Xử lý sự cố thực tế
1. **Design:** Thiết lập bộ tài liệu `PRODUCT.md` và `DESIGN.md` theo phong cách *Lingua Editorial Studio* kết hợp bảng màu Coral-Pink `#FF85B3` & Berry-Rose `#D61F69`, loại bỏ hoàn toàn emoji thừa và giao diện đơn điệu.
2. **Implement:** Xây dựng đầy đủ các phân hệ Frontend (Hero Banner, Studio luyện nói, Từ điển từ vựng + Flashcard 3D, Profile Cover + 3 biểu đồ SVG), Backend Spring Boot, và AI FastAPI.
3. **Troubleshooting & Deploy:** Khắc phục thành công các lỗi thực tế trên Production: CORS Preflight (`OPTIONS`), Spring `/error` trả 403 giả, thiếu port `:8000` khi gọi nội bộ giữa container Render, lỗi mapping `jsonb` trên Hibernate 7, và viết bộ unit test độc lập (`CoreLogicUnitTest`) giúp CI chạy `./mvnw test` không phụ thuộc kết nối DB ngoài.

---

# CHƯƠNG 3: DEMO HỆ THỐNG CLOUD, TÍNH NĂNG ỨNG DỤNG & SO SÁNH NỀN TẢNG

## 3.1. Demo Hạ tầng Cloud & CI/CD (Kèm hướng dẫn chụp ảnh minh họa)

| STT | Thành phần cần chụp ảnh | Vị trí lấy ảnh thực tế | Giải thích nội dung cần trình bày dưới ảnh |
| :-: | :--- | :--- | :--- |
| **1** | **Render Blueprint & 4 Services Live** | Render Dashboard → Blueprints / Services | Minh họa 4 thành phần `english-frontend`, `english-backend`, `english-ai`, `english-db` đều ở trạng thái **Live / Available** tại region Singapore. |
| **2** | **Render Environment Variables** | `english-backend` → Environment | Chứng minh tách biệt secret an toàn (`CLOUDINARY_API_SECRET`, `JWT_SECRET`, `SPRING_DATASOURCE_URL` liên kết từ DBaaS, `AI_SERVICE_URL` liên kết nội bộ). |
| **3** | **Cloudinary Media Library** | Cloudinary Console (`dstpzjcom`) → Media Library | Hiển thị 3 thư mục media thực tế: `avatars/` (ảnh đại diện 300x300), `covers/` (ảnh bìa 1440x420) và `pronunciations/` (file audio `.webm` của Cloud Voice Journal). |
| **4** | **GitHub Actions CI/CD Pipeline** | GitHub Repo → Tab **Actions** → Workflow mới nhất | Chứng minh 4 jobs (`backend-ci` chạy `./mvnw -B test`, `frontend-ci` chạy `eslint` + `vite build`, `ai-engine-ci` kiểm tra Python, `deploy-render`) đều xanh. |
| **5** | **Keep-Alive & UptimeRobot** | GitHub Actions (`keep_alive.yml`) / UptimeRobot Dashboard | Chứng minh cơ chế chống ngủ đông Free Tier ping định kỳ 5–10 phút giúp duy trì **Uptime 100%**. |

## 3.2. Demo Các Tính Năng Chính Của Ứng Dụng (Kèm hướng dẫn chụp ảnh)

| STT | Màn hình tính năng | Đường dẫn thực nghiệm | Điểm nhấn cần giải thích |
| :-: | :--- | :--- | :--- |
| **1** | **Trang chủ & Thư viện bài học CEFR** | `https://english-frontend-1gwz.onrender.com/` | Hero Banner *Lingua Editorial Studio*, chuyển ngữ tức thì `VN / EN`, bộ lọc trình độ **CEFR (`A1`–`B2`)**, tìm kiếm và trạng thái tiến độ bài học. |
| **2** | **Language Studio: Shadowing + AI Chấm điểm + Nghe lại giọng (Cloudinary)** | `/lesson/7` (hoặc `/lesson/10`) | Phát video YouTube đồng bộ phụ đề từng câu, nhấn **Bắt đầu đọc câu này**, AI Faster-Whisper trả điểm %, tô màu từng từ đúng/sai, và **trình phát audio nghe lại chính giọng thu âm lưu trên Cloudinary**. |
| **3** | **Kho Từ Vựng (9 Chủ đề · 156 Từ) & Flashcard 3D** | `/vocabulary` | Chuyển đổi giữa 9 chuyên đề chuẩn hóa (kèm phiên âm IPA, ví dụ song ngữ, phát âm mẫu) và **Sổ Từ Vựng Cá Nhân** đồng bộ PostgreSQL + lật thẻ Flashcard 3D. |
| **4** | **Đăng nhập Demo, Hồ sơ Analytics & JSONB Heatmap** | `/login` → bấm **Trải nghiệm nhanh tài khoản Demo (`demo_student`)** → `/account` | Hiển thị ảnh bìa Cloudinary/Preset, chỉnh sửa Bio & Mục tiêu ngày, tab **Analytics** với **3 biểu đồ SVG** (*Xu hướng điểm*, *Tần suất 7 ngày*, *Phân bổ độ chính xác*), **Bản đồ Lỗi Phát âm PostgreSQL 16 JSONB** + lưu từ hay sai vào Sổ cá nhân. |
| **5** | **Hybrid AI Failover & AI Personal Cloud Studio** | `/lesson/7` (công tắc Auto Failover / Groq Cloud Turbo) & `/` → nút **Nhập YouTube (Cloud Studio)** | Minh họa **High Availability** (badge `Render Whisper` vs `Groq Cloud Failover · 0.6s`) và **Async Cloud Media Pipeline** (`202 Accepted` → thanh tiến độ → `Cache Hit < 50ms` / chế độ `Private` vs `Public`). |

## 3.3. So sánh Render với các nền tảng Đám mây khác

| Tiêu chí so sánh | **Render** *(Lựa chọn của nhóm)* | **Railway** | **Fly.io** | **AWS EC2 / Elastic Beanstalk** |
| :--- | :--- | :--- | :--- | :--- |
| **Mô hình triển khai** | PaaS + IaC (`render.yaml` Blueprint) cực kỳ trực quan | PaaS tự động nhận diện Nixpacks / Dockerfile | Edge Micro-VMs phân tán gần người dùng | IaaS / PaaS truyền thống, cấu hình sâu |
| **Gói miễn phí (Free Tier)** | Có Web Service + PostgreSQL miễn phí (spin-down sau 15 phút không truy cập) | Chỉ còn Trial 30 ngày / $5 credit ban đầu | Free allowance giới hạn nhỏ, yêu cầu thẻ tín dụng sớm | Free Tier 12 tháng, dễ phát sinh phí ngoài ý muốn nếu cấu hình sai |
| **Hỗ trợ Docker & Microservices** | Tốt, hỗ trợ Private DNS nội bộ giữa các service | Tốt, hỗ trợ private networking nội bộ | Xuất sắc cho container nhẹ đa vùng | Linh hoạt nhất (ECS/EKS) nhưng độ phức tạp vận hành cao |
| **Managed PostgreSQL** | Tích hợp sẵn trong Blueprint `render.yaml`, cấp SSL tự động | Tích hợp 1-click trong project | Cần dùng Fly Postgres tự quản trị hoặc Supabase/Neon | Amazon RDS mạnh mẽ nhưng cấu hình VPC/Security Group phức tạp |
| **Phù hợp với đồ án sinh viên** | **Rất cao:** Cân bằng tốt giữa tính thực tế Cloud (IaC, Docker, DBaaS, SSL) và chi phí **0 VNĐ** | Cao (nhưng hết credit nhanh nếu chạy 24/7) | Trung bình (đòi hỏi cấu hình `fly.toml` & thẻ thanh toán) | Phù hợp môi trường doanh nghiệp quy mô lớn hơn là demo môn học |

---

## 3.4. Kết luận
Hệ thống **EnglishMaster** đã hoàn thiện trọn vẹn cả 3 phương diện: **Kiến trúc Đám mây** (4 dịch vụ Render Blueprint + Cloudinary Media CDN + GitHub Actions CI/CD), **Chất lượng Kỹ thuật** (Bảo mật JWT/IDOR, chuẩn hóa JSONB Hibernate 7, kiểm thử tự động JUnit/ESLint/Vite) và **Trải nghiệm Người dùng** (Giao diện đồng bộ, kho bài học phân cấp CEFR, 156 từ vựng và bảng phân tích luyện tập trực quan).

