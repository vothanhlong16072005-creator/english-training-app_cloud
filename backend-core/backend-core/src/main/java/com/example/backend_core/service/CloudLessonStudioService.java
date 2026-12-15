package com.example.backend_core.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.example.backend_core.model.Lesson;
import com.example.backend_core.model.LessonIngestJob;
import com.example.backend_core.model.Sentence;
import com.example.backend_core.model.User;
import com.example.backend_core.repository.LessonIngestJobRepository;
import com.example.backend_core.repository.LessonRepository;
import com.example.backend_core.repository.SentenceRepository;

import lombok.RequiredArgsConstructor;

/**
 * Orchestrates AI Personal Cloud Studio imports with Deduplication Cache,
 * Async Request-Reply jobs, and per-tenant daily quota governance.
 */
@Service
@RequiredArgsConstructor
public class CloudLessonStudioService {

    public static final int DAILY_IMPORT_QUOTA = 5;
    public static final long MAX_UPLOAD_BYTES = 20L * 1024 * 1024;
    private static final Pattern YT_ID_PATTERN = Pattern.compile(
            "(?:v=|youtu\\.be/|shorts/|embed/)([a-zA-Z0-9_-]{11})");

    private final LessonRepository lessonRepository;
    private final SentenceRepository sentenceRepository;
    private final LessonIngestJobRepository jobRepository;
    private final CloudLessonWorker cloudLessonWorker;

    public static class QuotaExceededException extends RuntimeException {
        public QuotaExceededException(String message) {
            super(message);
        }
    }

    public static String extractYouTubeVideoId(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        String trimmed = url.trim();
        if (trimmed.matches("^[a-zA-Z0-9_-]{11}$")) {
            return trimmed;
        }
        Matcher matcher = YT_ID_PATTERN.matcher(trimmed);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    public static boolean isVisibilityAllowedForUser(Lesson lesson, Long currentUserId, boolean isAdmin) {
        if (lesson == null) {
            return false;
        }
        if (isAdmin || !"PRIVATE".equalsIgnoreCase(lesson.getVisibility())) {
            return true;
        }
        return currentUserId != null && currentUserId.equals(lesson.getOwnerId());
    }

    public static String detectUploadedMediaType(String filename, String contentType) {
        String lowerName = filename != null ? filename.trim().toLowerCase() : "";
        if (lowerName.endsWith(".mp4") || lowerName.endsWith(".webm") || lowerName.endsWith(".mov")) {
            return "CLOUDINARY_VIDEO";
        }
        if (lowerName.endsWith(".mp3") || lowerName.endsWith(".wav")
                || lowerName.endsWith(".m4a") || lowerName.endsWith(".ogg")) {
            return "CLOUDINARY_AUDIO";
        }

        String lowerMime = contentType != null ? contentType.trim().toLowerCase() : "";
        if (lowerMime.equals("video/mp4") || lowerMime.equals("video/webm") || lowerMime.equals("video/quicktime")) {
            return "CLOUDINARY_VIDEO";
        }
        if (lowerMime.equals("audio/mpeg") || lowerMime.equals("audio/mp3")
                || lowerMime.equals("audio/wav") || lowerMime.equals("audio/x-wav")
                || lowerMime.equals("audio/mp4") || lowerMime.equals("audio/x-m4a")
                || lowerMime.equals("audio/ogg")) {
            return "CLOUDINARY_AUDIO";
        }
        return null;
    }

    public Map<String, Object> getQuotaSummary(User user) {
        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        long usedToday = jobRepository.countByUserIdAndCacheHitFalseAndCreatedAtAfter(user.getId(), startOfDay);
        int remaining = isAdmin ? 999 : (int) Math.max(0, DAILY_IMPORT_QUOTA - usedToday);

        return Map.of(
                "dailyLimit", isAdmin ? 999 : DAILY_IMPORT_QUOTA,
                "usedToday", usedToday,
                "remainingToday", remaining
        );
    }

    public LessonIngestJob submitImportJob(
            User user,
            String youtubeUrl,
            String customTitle,
            String visibility,
            String level,
            String category
    ) {
        return submitImportJob(user, youtubeUrl, customTitle, visibility, level, category, null);
    }

    public LessonIngestJob submitImportJob(
            User user,
            String youtubeUrl,
            String customTitle,
            String visibility,
            String level,
            String category,
            String rawTranscript
    ) {
        String videoId = extractYouTubeVideoId(youtubeUrl);
        if (videoId == null) {
            throw new IllegalArgumentException("Invalid YouTube URL. Please provide a valid watch or youtu.be link.");
        }

        String safeVisibility = "PUBLIC".equalsIgnoreCase(visibility) ? "PUBLIC" : "PRIVATE";
        String safeLevel = (level != null && !level.isBlank()) ? level.trim().toUpperCase() : "B1";
        String safeCategory = (category != null && !category.isBlank()) ? category.trim() : "Cloud Studio";
        String cleanUrl = "https://www.youtube.com/watch?v=" + videoId;
        String resolvedTitle = (customTitle != null && !customTitle.isBlank())
                ? customTitle.trim()
                : "My Cloud Lesson (" + videoId + ")";

        // 1. Cloud Content Deduplication Cache: check if videoId already has processed sentences
        for (Lesson cachedSource : lessonRepository.findByVideoIdOrderByIdAsc(videoId)) {
            List<Sentence> cachedSentences = sentenceRepository.findByLesson_IdOrderByOrderIndexAsc(cachedSource.getId());
            if (!cachedSentences.isEmpty()) {
                Lesson cloned = cloneFromCache(user, cachedSource, cachedSentences, resolvedTitle, safeVisibility, safeLevel, safeCategory);
                LessonIngestJob hitJob = new LessonIngestJob();
                hitJob.setId(UUID.randomUUID().toString());
                hitJob.setUserId(user.getId());
                hitJob.setYoutubeUrl(cleanUrl);
                hitJob.setVideoId(videoId);
                hitJob.setTitle(cloned.getTitle());
                hitJob.setVisibility(safeVisibility);
                hitJob.setLevel(safeLevel);
                hitJob.setCategory(safeCategory);
                hitJob.setStatus("COMPLETED");
                hitJob.setProgressPercent(100);
                hitJob.setCacheHit(true);
                hitJob.setLessonId(cloned.getId());
                hitJob.setMediaType(cloned.getMediaType());
                hitJob.setMediaUrl(cloned.getMediaUrl());
                hitJob.setThumbnailUrl(cloned.getThumbnailUrl());
                hitJob.setTotalSentences(cachedSentences.size());
                return jobRepository.save(hitJob);
            }
        }

        // 2. Multi-Tenant Daily Quota Governance (non-cached AI imports only)
        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
            long usedToday = jobRepository.countByUserIdAndCacheHitFalseAndCreatedAtAfter(user.getId(), startOfDay);
            if (usedToday >= DAILY_IMPORT_QUOTA) {
                throw new QuotaExceededException(
                        "Daily Cloud Studio AI import quota reached (" + DAILY_IMPORT_QUOTA + "/day). Try a cached video or return tomorrow.");
            }
        }

        // 3. Create QUEUED job, commit immediately, and launch async background worker
        LessonIngestJob job = new LessonIngestJob();
        job.setId(UUID.randomUUID().toString());
        job.setUserId(user.getId());
        job.setYoutubeUrl(cleanUrl);
        job.setVideoId(videoId);
        job.setTitle(resolvedTitle);
        job.setVisibility(safeVisibility);
        job.setLevel(safeLevel);
        job.setCategory(safeCategory);
        job.setMediaType("YOUTUBE");
        job.setStatus("QUEUED");
        job.setProgressPercent(10);
        job.setCacheHit(false);
        LessonIngestJob saved = jobRepository.saveAndFlush(job);

        cloudLessonWorker.processImportJobAsync(saved.getId(), rawTranscript);
        return saved;
    }

    public LessonIngestJob submitMediaUploadJob(
            User user,
            byte[] mediaBytes,
            String originalFilename,
            String contentType,
            String customTitle,
            String visibility,
            String level,
            String category
    ) {
        if (mediaBytes == null || mediaBytes.length < 1024) {
            throw new IllegalArgumentException("Uploaded media file is empty or too short.");
        }
        if (mediaBytes.length > MAX_UPLOAD_BYTES) {
            throw new IllegalArgumentException("File exceeds maximum allowed size of 20MB.");
        }
        String mediaType = detectUploadedMediaType(originalFilename, contentType);
        if (mediaType == null) {
            throw new IllegalArgumentException("Unsupported format. Please upload .mp4, .webm, .mov, .mp3, .wav, .m4a, or .ogg.");
        }

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
            long usedToday = jobRepository.countByUserIdAndCacheHitFalseAndCreatedAtAfter(user.getId(), startOfDay);
            if (usedToday >= DAILY_IMPORT_QUOTA) {
                throw new QuotaExceededException(
                        "Daily Cloud Studio AI import quota reached (" + DAILY_IMPORT_QUOTA + "/day).");
            }
        }

        String jobId = UUID.randomUUID().toString();
        String safeFilename = (originalFilename != null && !originalFilename.isBlank())
                ? originalFilename.trim()
                : ("upload" + ("CLOUDINARY_VIDEO".equals(mediaType) ? ".mp4" : ".mp3"));
        String strippedName = safeFilename.replaceFirst("\\.[^.]+$", "");
        String resolvedTitle = (customTitle != null && !customTitle.isBlank())
                ? customTitle.trim()
                : (strippedName.isBlank() ? "My Uploaded Lesson" : strippedName);

        String safeVisibility = "PUBLIC".equalsIgnoreCase(visibility) ? "PUBLIC" : "PRIVATE";
        String safeLevel = (level != null && !level.isBlank()) ? level.trim().toUpperCase() : "B1";
        String safeCategory = (category != null && !category.isBlank()) ? category.trim() : "Cloud Studio";

        LessonIngestJob job = new LessonIngestJob();
        job.setId(jobId);
        job.setUserId(user.getId());
        job.setYoutubeUrl("upload://" + safeFilename);
        job.setVideoId("cloud_" + jobId.substring(0, 8));
        job.setTitle(resolvedTitle);
        job.setVisibility(safeVisibility);
        job.setLevel(safeLevel);
        job.setCategory(safeCategory);
        job.setMediaType(mediaType);
        job.setStatus("QUEUED");
        job.setProgressPercent(10);
        job.setCacheHit(false);
        LessonIngestJob saved = jobRepository.saveAndFlush(job);

        cloudLessonWorker.processUploadedMediaAsync(
                saved.getId(),
                mediaBytes,
                safeFilename,
                "CLOUDINARY_VIDEO".equals(mediaType));
        return saved;
    }

    private Lesson cloneFromCache(
            User user,
            Lesson source,
            List<Sentence> sourceSentences,
            String resolvedTitle,
            String visibility,
            String level,
            String category
    ) {
        Lesson cloned = new Lesson();
        cloned.setTitle(resolvedTitle.startsWith("My Cloud Lesson (") && source.getTitle() != null
                ? source.getTitle()
                : resolvedTitle);
        cloned.setDescription(source.getDescription() != null
                ? source.getDescription()
                : "Cloned instantly via Cloud Content Deduplication Cache");
        cloned.setYoutubeUrl(source.getYoutubeUrl());
        cloned.setVideoId(source.getVideoId());
        cloned.setLevel(level);
        cloned.setCategory(category);
        cloned.setOwnerId(user.getId());
        cloned.setVisibility(visibility);
        cloned.setSourceType("USER_CLOUD");
        cloned.setMediaType(source.getMediaType() != null ? source.getMediaType() : "YOUTUBE");
        cloned.setMediaUrl(source.getMediaUrl());
        cloned.setThumbnailUrl(source.getThumbnailUrl());
        cloned.setCreatedAt(LocalDateTime.now());
        Lesson saved = lessonRepository.save(cloned);

        List<Sentence> copies = new ArrayList<>(sourceSentences.size());
        for (Sentence src : sourceSentences) {
            copies.add(Sentence.builder()
                    .lesson(saved)
                    .content(src.getContent())
                    .startTime(src.getStartTime())
                    .endTime(src.getEndTime())
                    .orderIndex(src.getOrderIndex())
                    .ipa(src.getIpa())
                    .translation(src.getTranslation())
                    .build());
        }
        sentenceRepository.saveAll(copies);
        return saved;
    }
}

