package com.example.backend_core.controll;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.backend_core.model.Evaluation;
import com.example.backend_core.model.Lesson;
import com.example.backend_core.model.Sentence;
import com.example.backend_core.model.User;
import com.example.backend_core.repository.EvaluationRepository;
import com.example.backend_core.repository.SentenceRepository;
import com.example.backend_core.repository.UserRepository;
import com.example.backend_core.service.AIService;
import com.example.backend_core.service.CloudinaryService;
import com.example.backend_core.service.SmartReviewService;
import com.google.gson.Gson;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/evaluate")
@RequiredArgsConstructor
@Slf4j
public class EvaluationController {

        private final AIService aiService;
        private final CloudinaryService cloudinaryService;
        private final SmartReviewService smartReviewService;
        private final SentenceRepository sentenceRepository;
        private final UserRepository userRepository;
        private final EvaluationRepository evaluationRepository;

        @PostMapping
        public ResponseEntity<?> evaluate(
                        @RequestParam("audio") MultipartFile audio,
                        @RequestParam("sentenceId") Long sentenceId,
                        @RequestParam(value = "mode", defaultValue = "auto") String mode,
                        Authentication authentication
        ) {
                if (authentication == null || authentication.getName() == null) {
                        return ResponseEntity.status(401).body(Map.of("error", "Unauthorized. Please log in again."));
                }

                if (audio == null || audio.isEmpty()) {
                        return ResponseEntity.badRequest().body(Map.of("error", "Audio recording is empty."));
                }

                // Lấy user từ JWT token
                String username = authentication.getName();
                User user = userRepository.findByUsername(username)
                                .orElseThrow(() -> new RuntimeException("User not found: " + username));

                // Lấy sentence từ DB
                Sentence sentence = sentenceRepository.findById(sentenceId)
                                .orElseThrow(() -> new RuntimeException("Sentence not found: " + sentenceId));

                byte[] audioBytes;
                try {
                        audioBytes = audio.getBytes();
                } catch (Exception e) {
                        return ResponseEntity.badRequest().body(Map.of("error", "Unable to read audio bytes."));
                }

                // 1. Gọi Hybrid AI chấm phát âm (Render Whisper <-> Groq Cloud Failover)
                Map<String, Object> aiResult = aiService.evaluateWithFailover(
                                audioBytes, audio.getOriginalFilename(), sentence.getContent(), mode);

                if (aiResult == null) {
                        return ResponseEntity.status(502).body(Map.of("error", "AI service returned null result"));
                }

                // 2. Cloud Voice Journal: Lưu audio lên Cloudinary CDN (graceful fallback nếu Cloudinary lỗi)
                String audioUrl = null;
                try {
                        String publicId = "user_" + user.getId() + "/eval_" + System.currentTimeMillis();
                        audioUrl = cloudinaryService.uploadAudio(audioBytes, publicId);
                } catch (Exception ex) {
                        log.warn("Cloudinary audio upload skipped for user {}: {}", user.getId(), ex.getMessage());
                }

                // 3. Lưu Evaluation vào PostgreSQL
                Evaluation evaluation = new Evaluation();
                evaluation.setSentence(sentence);
                evaluation.setUser(user);
                evaluation.setTranscript(aiResult.get("transcript") != null ? aiResult.get("transcript").toString() : "");
                evaluation.setExpectedTextSnapshot(sentence.getContent());
                evaluation.setScore(aiResult.get("score") != null ? Double.valueOf(aiResult.get("score").toString()) : 0.0);
                Gson gson = new Gson();
                evaluation.setMistakes(gson.toJson(aiResult.get("mistakes")));
                evaluation.setAudioUrl(audioUrl);
                evaluation.setProviderUsed(aiResult.get("providerUsed") != null
                                ? aiResult.get("providerUsed").toString()
                                : "render-whisper");
                evaluation.setLatencyMs(aiResult.get("latencyMs") instanceof Number n ? n.longValue() : null);

                evaluationRepository.save(evaluation);

                Map<String, Object> responsePayload = new HashMap<>(aiResult);
                if (audioUrl != null) {
                        responsePayload.put("audioUrl", audioUrl);
                }
                return ResponseEntity.ok(responsePayload);
        }

        // GET /api/evaluate/history — lấy lịch sử an toàn của user đang login
        @GetMapping("/history")
        public ResponseEntity<?> getHistory(Authentication authentication) {
                if (authentication == null || authentication.getName() == null) {
                        return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
                }
                String username = authentication.getName();
                User user = userRepository.findByUsername(username)
                                .orElseThrow(() -> new RuntimeException("User not found: " + username));

                List<Map<String, Object>> history = evaluationRepository
                                .findByUserIdOrderByCreatedAtDesc(user.getId())
                                .stream()
                                .map(this::toSafeHistoryDto)
                                .collect(Collectors.toList());

                return ResponseEntity.ok(history);
        }

        // GET /api/evaluate/weak-words — PostgreSQL 16 JSONB aggregation cho Smart Review
        @GetMapping("/weak-words")
        public ResponseEntity<?> getWeakWords(Authentication authentication) {
                if (authentication == null || authentication.getName() == null) {
                        return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
                }
                User user = userRepository.findByUsername(authentication.getName())
                                .orElseThrow(() -> new RuntimeException("User not found: " + authentication.getName()));
                return ResponseEntity.ok(smartReviewService.getWeakWordsAnalytics(user.getId()));
        }

        // POST /api/evaluate/smart-review/save-all — lưu Top từ hay sai vào Sổ cá nhân
        @PostMapping("/smart-review/save-all")
        public ResponseEntity<?> saveWeakWordsToDeck(Authentication authentication) {
                if (authentication == null || authentication.getName() == null) {
                        return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
                }
                User user = userRepository.findByUsername(authentication.getName())
                                .orElseThrow(() -> new RuntimeException("User not found: " + authentication.getName()));
                return ResponseEntity.ok(smartReviewService.saveWeakWordsToDeck(user));
        }

        private Map<String, Object> toSafeHistoryDto(Evaluation ev) {
                Map<String, Object> dto = new HashMap<>();
                dto.put("id", ev.getId());
                dto.put("score", ev.getScore());
                dto.put("transcript", ev.getTranscript());
                dto.put("expectedTextSnapshot", ev.getExpectedTextSnapshot());
                dto.put("mistakes", ev.getMistakes());
                dto.put("audioUrl", ev.getAudioUrl());
                dto.put("providerUsed", ev.getProviderUsed());
                dto.put("latencyMs", ev.getLatencyMs());
                dto.put("createdAt", ev.getCreatedAt());

                Sentence s = ev.getSentence();
                if (s != null) {
                        Map<String, Object> sentenceMap = new HashMap<>();
                        sentenceMap.put("id", s.getId());
                        sentenceMap.put("content", s.getContent());
                        Lesson l = s.getLesson();
                        if (l != null) {
                                Map<String, Object> lessonMap = new HashMap<>();
                                lessonMap.put("id", l.getId());
                                lessonMap.put("title", l.getTitle());
                                sentenceMap.put("lesson", lessonMap);
                        }
                        dto.put("sentence", sentenceMap);
                }
                return dto;
        }
}