package com.example.backend_core.controll;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend_core.model.Lesson;
import com.example.backend_core.model.User;
import com.example.backend_core.repository.LessonRepository;
import com.example.backend_core.repository.LessonRequest;
import com.example.backend_core.repository.UserRepository;
import com.example.backend_core.service.CloudLessonStudioService;
import com.example.backend_core.service.LessonService;

@RestController
@RequestMapping("/api/lessons")
public class LessonController {

    private final LessonService lessonService;
    private final LessonRepository lessonRepository;
    private final UserRepository userRepository;

    public LessonController(LessonService lessonService, LessonRepository lessonRepository, UserRepository userRepository) {
        this.lessonService = lessonService;
        this.lessonRepository = lessonRepository;
        this.userRepository = userRepository;
    }

    // GET /api/lessons — trả về bài PUBLIC + bài PRIVATE của chính user đang đăng nhập
    @GetMapping
    public List<Lesson> getAll(Authentication authentication) {
        User current = resolveUser(authentication);
        if (current != null && "ADMIN".equalsIgnoreCase(current.getRole())) {
            return lessonService.getAll();
        }
        if (current != null) {
            return lessonRepository.findVisibleToUser(current.getId());
        }
        return lessonRepository.findPublicLessons();
    }

    // GET /api/lessons/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable("id") Long id, Authentication authentication) {
        Lesson lesson = lessonService.getById(id);
        User current = resolveUser(authentication);
        boolean isAdmin = current != null && "ADMIN".equalsIgnoreCase(current.getRole());
        Long currentUserId = current != null ? current.getId() : null;
        if (!CloudLessonStudioService.isVisibilityAllowedForUser(lesson, currentUserId, isAdmin)) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "Private lesson access denied"));
        }
        return ResponseEntity.ok(lesson);
    }

    // POST /api/lessons
    // @PostMapping
    // public ResponseEntity<Lesson> create(@RequestBody LessonRequest request) {
    // Lesson lesson = new Lesson();
    // lesson.setTitle(request.getTitle());
    // lesson.setDescription(request.getDescription());
    // lesson.setYoutubeUrl(request.getYoutubeUrl());
    //
    // // Tự tách videoId từ URL
    // // https://youtube.com/watch?v=abc123 → abc123
    // String videoId = extractVideoId(request.getYoutubeUrl());
    // lesson.setVideoId(videoId);
    //
    // return ResponseEntity.ok(lessonService.create(lesson));
    // }

    @PostMapping
    public ResponseEntity<Lesson> create(@RequestBody LessonRequest request) {
        Lesson lesson = new Lesson();
        lesson.setTitle(request.getTitle());
        lesson.setDescription(request.getDescription());
        lesson.setYoutubeUrl(request.getYoutubeUrl());
        lesson.setVideoId(extractVideoId(request.getYoutubeUrl()));
        lesson.setLevel(request.getLevel());
        lesson.setCategory(request.getCategory());

        return ResponseEntity.ok(lessonService.createLesson(lesson));
    }

    // PUT /api/lessons/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Lesson> update(@PathVariable Long id,
            @RequestBody LessonRequest request) {
        Lesson updated = new Lesson();
        updated.setTitle(request.getTitle());
        updated.setDescription(request.getDescription());
        updated.setYoutubeUrl(request.getYoutubeUrl());
        updated.setVideoId(extractVideoId(request.getYoutubeUrl()));
        updated.setLevel(request.getLevel());
        updated.setCategory(request.getCategory());
        return ResponseEntity.ok(lessonService.update(id, updated));
    }

    // DELETE /api/lessons/{id} — ADMIN hoặc chủ sở hữu bài USER_CLOUD
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id, Authentication authentication) {
        User current = resolveUser(authentication);
        if (current == null) {
            return ResponseEntity.status(401).body(java.util.Map.of("error", "Unauthorized"));
        }
        Lesson lesson = lessonService.getById(id);
        boolean isAdmin = "ADMIN".equalsIgnoreCase(current.getRole());
        boolean isOwner = lesson.getOwnerId() != null && lesson.getOwnerId().equals(current.getId());
        if (!isAdmin && !isOwner) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "Forbidden"));
        }
        lessonService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private User resolveUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return null;
        }
        return userRepository.findByUsername(authentication.getName()).orElse(null);
    }

    // Helper: tách videoId từ YouTube URL
    private String extractVideoId(String url) {
        if (url == null)
            return null;
        if (url.contains("v=")) {
            return url.split("v=")[1].split("&")[0];
        }
        if (url.contains("youtu.be/")) {
            return url.split("youtu.be/")[1].split("\\?")[0];
        }
        return url;
    }
}