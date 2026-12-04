# Giai Đoạn 3: Khai Thác Toàn Diện Cloudinary Media CDN

> **Bối cảnh:** Hiện tại `CloudinaryService.java` mới chỉ có 1 chức năng `uploadAvatar` (`avatars/user_{id}`). Người dùng rất ít khi đổi avatar (thường dùng mặc định Google OAuth), khiến thành phần Cloudinary CDN trong kiến trúc đám mây chưa phát huy hết giá trị nghiệp vụ thực tế.

---

## Tính Năng #1 (Trọng Tâm): Cloud Voice Journal — Lưu & Phát Lại Giọng Thu Âm Chấm Điểm

### 1. Giá trị Nghiệp vụ & Học thuật (Cloud Computing)
- **Với người học tiếng Anh:** Trước đây, file thu âm `.webm` gửi lên AI Engine chấm xong là bị xóa mất (`os.unlink`). Người học chỉ thấy điểm số và chữ sai, **không thể nghe lại giọng mình lúc vừa đọc** để đối chiếu với giọng mẫu YouTube. Với Cloud Voice Journal, mọi lần thu âm đều có nút Play nghe lại ngay sau khi chấm và trong toàn bộ Lịch sử luyện tập.
- **Với đồ án Điện toán đám mây:**
  - Chứng minh rõ bài toán **Offloading Binary Media Storage**: Không lưu file âm thanh BLOB nặng vào PostgreSQL (vốn giới hạn 1GB ở Free Tier) và không lưu vào ổ đĩa Ephemeral của Render container (bị mất mỗi lần redeploy).
  - Tận dụng **Global CDN Streaming** (`res.cloudinary.com/.../video/upload/...`) hỗ trợ HTTP Range Requests để tua/phát âm thanh tức thì từ trình duyệt.

### 2. Kiến trúc Luồng Xử Lý Đề Xuất
```
[Browser Recorder.jsx]
   │  (POST multipart/form-data: audio.webm + sentenceId)
   ▼
[Spring Boot: EvaluationController]
   ├─► 1. Gọi AIService -> english-ai:8000/evaluate (chấm điểm + transcript + mistakes)
   ├─► 2. Đẩy audio bytes lên Cloudinary (resource_type: "video", folder: "pronunciations/user_{id}/")
   │      (Graceful fallback: nếu Cloudinary lỗi tạm thời, vẫn lưu điểm AI bình thường với audioUrl = null)
   └─► 3. Lưu vào PostgreSQL bảng `evaluation` (kèm cột `audio_url`)
   ▼
[Response JSON trả về Frontend: score, transcript, mistakes, audioUrl]
```

### 3. Các File Cần Chỉnh Sửa
1. **Backend Model & Migration tự động:**
   - `backend-core/.../model/Evaluation.java`: Thêm `@Column(name = "audio_url", columnDefinition = "TEXT") private String audioUrl;` (Hibernate `ddl-auto=update` sẽ tự thêm cột vào PostgreSQL).
2. **Backend Service:**
   - `backend-core/.../service/CloudinaryService.java`:
     - Thêm method `uploadAudio(byte[] bytes, String publicId)` sử dụng `ObjectUtils.asMap("public_id", "pronunciations/" + publicId, "resource_type", "video", "overwrite", false)`.
     - Đọc trước `byte[] audioBytes = audio.getBytes()` trong Controller/Service để vừa gửi AI Engine vừa upload Cloudinary an toàn (tránh stream `MultipartFile` bị đọc hết một lần).
3. **Backend Controller:**
   - `backend-core/.../controll/EvaluationController.java`:
     - Trong `evaluate()`: upload audio lên Cloudinary (bọc `try-catch` riêng để không làm hỏng luồng chấm AI nếu Cloudinary có sự cố), gán `evaluation.setAudioUrl(audioUrl)` và put `"audioUrl"` vào JSON trả về cho `Recorder.jsx`.
     - Trong `getHistory()`: trả về `audioUrl` cùng lịch sử.
4. **Frontend UI (Chuẩn SaaS/PaaS, Song ngữ EN/VI):**
   - `frontend-client/src/pages/Recorder.jsx`: Hiển thị trình phát `<audio controls src={result.audioUrl} />` gọn đẹp ngay trong card kết quả chấm điểm.
   - `frontend-client/src/account/AccountDashboard.jsx` & `History.jsx`: Ở mỗi dòng lịch sử luyện tập, nếu có `audioUrl` thì hiển thị nút/thanh nghe lại giọng thu âm của chính lần luyện tập đó.
   - `frontend-client/src/i18n/en.json` & `vi.json`: Bổ sung khóa dịch cho nhãn nghe lại giọng thu âm (`"Phát lại bản thu của bạn"` / `"Playback your recording"`).

---

## Tính Năng #2 (Tùy Chọn Mở Rộng): Visual Flashcard Media cho Sổ Từ Vựng Cá Nhân

> *Chỉ triển khai nếu chủ dự án xác nhận làm thêm sau khi xong Tính năng #1.*

- **Mục đích:** Cho phép người dùng khi tạo từ mới trong **Sổ Từ Vựng Cá Nhân** (`UserVocabulary`) được tải lên 1 ảnh minh họa trực quan cho từ vựng đó.
- **Tận dụng Cloudinary Image Transformation:**
  - Upload vào folder `vocab-cards/user_{id}/`, `resource_type: "image"`.
  - Áp dụng transformation tối ưu dung lượng tự động: `w_600,h_400,c_limit,f_auto,q_auto` (tự động chuyển sang WebP/AVIF cho trình duyệt hiện đại).
- **File tác động (nếu làm):**
  - `UserVocabulary.java` (thêm `imageUrl`), `UserVocabularyController.java` (endpoint hoặc multipart upload), `CloudinaryService.java` (`uploadVocabImage`), `Vocabulary.jsx` & `AccountDashboard.jsx`.

---

## Tiêu Chí Nghiệm Thu Giai Đoạn 3
- [ ] Thực hiện thu âm 1 câu thoại -> trên Cloudinary Dashboard (`dstpzjcom`) xuất hiện file audio trong thư mục `pronunciations/`.
- [ ] CSDL PostgreSQL bảng `evaluation` lưu được URL `https://res.cloudinary.com/dstpzjcom/video/upload/...`.
- [ ] Người dùng nghe lại được chính giọng mình trực tiếp trên trang kết quả và trong tab Lịch sử của `AccountDashboard`.
- [ ] Trường hợp cố tình thiếu/sai `CLOUDINARY_API_SECRET` vẫn không làm sập tính năng chấm điểm AI (chỉ bỏ qua `audioUrl`).

