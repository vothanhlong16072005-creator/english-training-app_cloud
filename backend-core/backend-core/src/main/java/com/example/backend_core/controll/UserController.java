package com.example.backend_core.controll;

import java.io.IOException;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.backend_core.model.User;
import com.example.backend_core.repository.UserRepository;
import com.example.backend_core.service.CloudinaryService;
import com.example.backend_core.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private static final long MAX_AVATAR_BYTES = 5L * 1024L * 1024L;
    private static final long MAX_COVER_BYTES = 8L * 1024L * 1024L;

    private final UserRepository userRepository;
    private final CloudinaryService cloudinaryService;

    /**
     * GET /api/users/me
     * Trả về thông tin hồ sơ an toàn của người dùng hiện tại.
     */
    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        return userRepository.findByUsername(authentication.getName())
                .<ResponseEntity<?>>map(user -> ResponseEntity.ok(UserService.toSafeProfileMap(user)))
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "User not found")));
    }

    /**
     * POST /api/users/{id}/avatar
     * Body: multipart/form-data với field "file" là file ảnh
     */
    @PostMapping("/{id}/avatar")
    public ResponseEntity<?> uploadAvatar(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        User user = findAuthorizedUser(id, authentication);
        if (user == null) {
            return unauthorizedOrNotFound(id, authentication);
        }

        ResponseEntity<?> validationError = validateImageUpload(file, MAX_AVATAR_BYTES, "5MB");
        if (validationError != null) {
            return validationError;
        }

        try {
            String avatarUrl = cloudinaryService.uploadAvatar(file, "user_" + id);
            user.setAvatarUrl(avatarUrl);
            userRepository.save(user);

            return ResponseEntity.ok(Map.of(
                    "message", "Upload avatar thành công",
                    "avatarUrl", avatarUrl
            ));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Upload thất bại: " + e.getMessage()));
        }
    }

    /**
     * POST /api/users/{id}/cover
     * Body: multipart/form-data với field "file" là file ảnh bìa (tối đa 8MB)
     */
    @PostMapping("/{id}/cover")
    public ResponseEntity<?> uploadCover(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        User user = findAuthorizedUser(id, authentication);
        if (user == null) {
            return unauthorizedOrNotFound(id, authentication);
        }

        ResponseEntity<?> validationError = validateImageUpload(file, MAX_COVER_BYTES, "8MB");
        if (validationError != null) {
            return validationError;
        }

        try {
            String coverUrl = cloudinaryService.uploadCover(file, "cover_" + id);
            user.setCoverUrl(coverUrl);
            userRepository.save(user);

            return ResponseEntity.ok(Map.of(
                    "message", "Upload cover thành công",
                    "coverUrl", coverUrl
            ));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Upload cover thất bại: " + e.getMessage()));
        }
    }

    /**
     * PATCH /api/users/{id}/profile
     * Cập nhật bio, mục tiêu luyện tập hàng ngày (dailyGoal) hoặc chọn preset ảnh bìa.
     */
    @PatchMapping("/{id}/profile")
    public ResponseEntity<?> updateProfile(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body,
            Authentication authentication) {

        User user = findAuthorizedUser(id, authentication);
        if (user == null) {
            return unauthorizedOrNotFound(id, authentication);
        }

        if (body.containsKey("bio")) {
            Object rawBio = body.get("bio");
            String bio = rawBio != null ? rawBio.toString().trim() : "";
            if (bio.length() > 240) {
                bio = bio.substring(0, 240);
            }
            user.setBio(bio);
        }

        if (body.containsKey("dailyGoal") && body.get("dailyGoal") != null) {
            try {
                int parsed = Integer.parseInt(body.get("dailyGoal").toString());
                user.setDailyGoal(Math.max(1, Math.min(100, parsed)));
            } catch (NumberFormatException ignored) {
                return ResponseEntity.badRequest().body(Map.of("error", "dailyGoal must be an integer between 1 and 100"));
            }
        }

        if (body.containsKey("coverUrl")) {
            Object rawCover = body.get("coverUrl");
            String cover = rawCover != null ? rawCover.toString().trim() : "";
            if (cover.isEmpty()) {
                user.setCoverUrl(null);
            } else if (cover.startsWith("preset:") || cover.startsWith("https://res.cloudinary.com/")) {
                user.setCoverUrl(cover);
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid coverUrl value"));
            }
        }

        User saved = userRepository.save(user);
        return ResponseEntity.ok(UserService.toSafeProfileMap(saved));
    }

    private User findAuthorizedUser(Long id, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return null;
        }
        User target = userRepository.findById(id).orElse(null);
        if (target == null) {
            return null;
        }
        boolean isOwner = authentication.getName().equals(target.getUsername());
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()) || "ADMIN".equals(a.getAuthority()));
        return (isOwner || isAdmin) ? target : null;
    }

    private ResponseEntity<?> unauthorizedOrNotFound(Long id, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        if (userRepository.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.status(403).body(Map.of("error", "Forbidden: cannot modify another user's profile"));
    }

    private ResponseEntity<?> validateImageUpload(MultipartFile file, long maxBytes, String maxLabel) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "File ảnh không được để trống"));
        }
        if (file.getSize() > maxBytes) {
            return ResponseEntity.badRequest().body(Map.of("error", "Kích thước ảnh tối đa " + maxLabel));
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Chỉ chấp nhận file ảnh (jpg, png, webp...)"));
        }
        return null;
    }
}
