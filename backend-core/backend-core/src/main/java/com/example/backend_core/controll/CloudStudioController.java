package com.example.backend_core.controll;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.backend_core.model.LessonIngestJob;
import com.example.backend_core.model.User;
import com.example.backend_core.repository.LessonIngestJobRepository;
import com.example.backend_core.repository.UserRepository;
import com.example.backend_core.service.CloudLessonStudioService;
import com.example.backend_core.service.CloudLessonStudioService.QuotaExceededException;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/studio")
@RequiredArgsConstructor
public class CloudStudioController {

    private final CloudLessonStudioService studioService;
    private final LessonIngestJobRepository jobRepository;
    private final UserRepository userRepository;

    @PostMapping("/lessons/import")
    public ResponseEntity<?> importYouTubeLesson(
            @RequestBody Map<String, String> body,
            Authentication authentication
    ) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        try {
            LessonIngestJob job = studioService.submitImportJob(
                    user,
                    body.get("youtubeUrl"),
                    body.get("title"),
                    body.get("visibility"),
                    body.get("level"),
                    body.get("category"),
                    body.get("transcriptText")
            );
            return ResponseEntity.accepted().body(job);
        } catch (QuotaExceededException ex) {
            return ResponseEntity.status(429).body(Map.of("error", ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping(value = "/lessons/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadMediaLesson(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "visibility", defaultValue = "PRIVATE") String visibility,
            @RequestParam(value = "level", defaultValue = "B1") String level,
            @RequestParam(value = "category", defaultValue = "Cloud Studio") String category,
            Authentication authentication
    ) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        try {
            byte[] bytes = file != null ? file.getBytes() : new byte[0];
            String filename = file != null ? file.getOriginalFilename() : null;
            String contentType = file != null ? file.getContentType() : null;
            LessonIngestJob job = studioService.submitMediaUploadJob(
                    user, bytes, filename, contentType, title, visibility, level, category);
            return ResponseEntity.accepted().body(job);
        } catch (QuotaExceededException ex) {
            return ResponseEntity.status(429).body(Map.of("error", ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(Map.of("error", "Unable to read uploaded file: " + ex.getMessage()));
        }
    }

    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<?> getJobStatus(
            @PathVariable String jobId,
            Authentication authentication
    ) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        LessonIngestJob job = jobRepository.findById(jobId).orElse(null);
        if (job == null) {
            return ResponseEntity.notFound().build();
        }
        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());
        if (!isAdmin && !user.getId().equals(job.getUserId())) {
            return ResponseEntity.status(403).body(Map.of("error", "Forbidden"));
        }
        return ResponseEntity.ok(job);
    }

    @GetMapping("/jobs")
    public ResponseEntity<?> getMyJobs(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(jobRepository.findTop10ByUserIdOrderByCreatedAtDesc(user.getId()));
    }

    @GetMapping("/quota")
    public ResponseEntity<?> getQuota(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(studioService.getQuotaSummary(user));
    }
}

