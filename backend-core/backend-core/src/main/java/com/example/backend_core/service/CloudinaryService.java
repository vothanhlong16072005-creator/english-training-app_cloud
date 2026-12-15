package com.example.backend_core.service;

import java.io.IOException;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    /**
     * Upload ảnh lên Cloudinary, lưu vào folder "avatars"
     * @param file  file ảnh từ request
     * @param publicId  tên file trên Cloudinary (ví dụ: "user_5")
     * @return URL công khai của ảnh sau khi upload
     */
    public String uploadAvatar(MultipartFile file, String publicId) throws IOException {
        @SuppressWarnings("unchecked")
        Map<String, Object> result = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap(
                        "public_id", "avatars/" + publicId,
                        "overwrite", true,          // ghi đè nếu cùng publicId
                        "resource_type", "image",
                        "transformation", "w_300,h_300,c_fill,g_face"  // crop 300x300 căn mặt
                )
        );
        return (String) result.get("secure_url");
    }

    public String uploadCover(MultipartFile file, String publicId) throws IOException {
        @SuppressWarnings("unchecked")
        Map<String, Object> result = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap(
                        "public_id", "covers/" + publicId,
                        "overwrite", true,
                        "resource_type", "image",
                        "transformation", "w_1440,h_420,c_fill,q_auto,f_auto"
                )
        );
        return (String) result.get("secure_url");
    }

    public String uploadAudio(byte[] audioBytes, String publicId) throws IOException {
        @SuppressWarnings("unchecked")
        Map<String, Object> result = cloudinary.uploader().upload(
                audioBytes,
                ObjectUtils.asMap(
                        "public_id", "pronunciations/" + publicId,
                        "overwrite", false,
                        "resource_type", "video"
                )
        );
        return (String) result.get("secure_url");
    }

    public Map<String, String> uploadLessonMedia(byte[] fileBytes, String publicId, boolean isVideo) throws IOException {
        @SuppressWarnings("unchecked")
        Map<String, Object> result = cloudinary.uploader().upload(
                fileBytes,
                ObjectUtils.asMap(
                        "public_id", "lessons/" + publicId,
                        "overwrite", false,
                        "resource_type", "video"
                )
        );
        String secureUrl = (String) result.get("secure_url");
        String thumbnailUrl = "";
        if (isVideo && secureUrl != null && secureUrl.contains("/video/upload/")) {
            thumbnailUrl = secureUrl
                    .replace("/video/upload/", "/video/upload/so_2.0,w_640,h_360,c_fill/")
                    .replaceAll("\\.(mp4|webm|mov|mkv)(\\?.*)?$", ".jpg$2");
        }
        return Map.of(
                "mediaUrl", secureUrl != null ? secureUrl : "",
                "thumbnailUrl", thumbnailUrl
        );
    }

    /**
     * Xóa ảnh khỏi Cloudinary theo publicId
     * @param publicId  ví dụ "avatars/user_5"
     */
    public void deleteImage(String publicId) throws IOException {
        cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
    }
}
