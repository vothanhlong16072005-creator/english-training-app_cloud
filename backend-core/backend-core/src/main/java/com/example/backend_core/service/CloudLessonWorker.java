package com.example.backend_core.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.example.backend_core.dto.TranscriptResponse;
import com.example.backend_core.model.Lesson;
import com.example.backend_core.model.LessonIngestJob;
import com.example.backend_core.model.Sentence;
import com.example.backend_core.repository.LessonIngestJobRepository;
import com.example.backend_core.repository.LessonRepository;
import com.example.backend_core.repository.SentenceRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Asynchronous background worker processing YouTube transcript & Groq AI enrichment jobs.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CloudLessonWorker {

    private final LessonIngestJobRepository jobRepository;
    private final LessonRepository lessonRepository;
    private final SentenceRepository sentenceRepository;
    private final RestTemplate restTemplate;

    @Value("${ai.service.url:${AI_SERVICE_URL:http://localhost:8000}}")
    private String aiBaseUrl;

    @Async("cloudStudioExecutor")
    public void processImportJobAsync(String jobId) {
        LessonIngestJob job = jobRepository.findById(jobId).orElse(null);
        if (job == null) {
            return;
        }

        try {
            updateJobProgress(job, "FETCHING_TRANSCRIPT", 35, null);

            TranscriptResponse response = fetchTranscriptWithFallback(job.getVideoId());
            if (response == null || response.getSentences() == null || response.getSentences().isEmpty()) {
                throw new IllegalStateException("No English captions or transcript available for this YouTube video.");
            }

            updateJobProgress(job, "SAVING", 80, null);
            Lesson savedLesson = persistLessonAndSentences(job, response.getSentences());

            job.setStatus("COMPLETED");
            job.setProgressPercent(100);
            job.setLessonId(savedLesson.getId());
            job.setTotalSentences(response.getSentences().size());
            job.setErrorMessage(null);
            jobRepository.save(job);
            log.info("Cloud Studio job {} completed: lessonId={}, sentences={}",
                    jobId, savedLesson.getId(), response.getSentences().size());
        } catch (Exception ex) {
            log.warn("Cloud Studio job {} failed: {}", jobId, ex.getMessage());
            job.setStatus("FAILED");
            job.setProgressPercent(100);
            job.setErrorMessage(ex.getMessage() != null ? ex.getMessage() : "Processing failed");
            jobRepository.save(job);
        }
    }

    @Transactional
    protected Lesson persistLessonAndSentences(LessonIngestJob job, List<Map<String, Object>> rawSentences) {
        Lesson lesson = new Lesson();
        lesson.setTitle(job.getTitle());
        lesson.setDescription("Imported via AI Personal Cloud Studio (" + job.getVideoId() + ")");
        lesson.setYoutubeUrl(job.getYoutubeUrl());
        lesson.setVideoId(job.getVideoId());
        lesson.setLevel(job.getLevel() != null ? job.getLevel() : "B1");
        lesson.setCategory(job.getCategory() != null ? job.getCategory() : "Cloud Studio");
        lesson.setOwnerId(job.getUserId());
        lesson.setVisibility(job.getVisibility() != null ? job.getVisibility() : "PRIVATE");
        lesson.setSourceType("USER_CLOUD");
        lesson.setCreatedAt(LocalDateTime.now());
        Lesson saved = lessonRepository.save(lesson);

        List<Sentence> entities = new ArrayList<>(rawSentences.size());
        for (int i = 0; i < rawSentences.size(); i++) {
            Map<String, Object> item = rawSentences.get(i);
            Object orderObj = item.get("order_index");
            int orderIndex = orderObj instanceof Number n ? n.intValue() : i;
            entities.add(Sentence.builder()
                    .lesson(saved)
                    .content(item.get("content") != null ? item.get("content").toString() : "")
                    .startTime(Double.valueOf(item.get("start_time").toString()))
                    .endTime(Double.valueOf(item.get("end_time").toString()))
                    .orderIndex(orderIndex)
                    .translation(item.get("translation") != null ? item.get("translation").toString() : "")
                    .ipa(item.get("ipa") != null ? item.get("ipa").toString() : "")
                    .build());
        }
        sentenceRepository.saveAll(entities);
        return saved;
    }

    private TranscriptResponse fetchTranscriptWithFallback(String videoId) {
        RuntimeException lastError = null;
        for (String baseUrl : AIService.buildCandidateAiBaseUrls(aiBaseUrl)) {
            try {
                return restTemplate.getForObject(baseUrl + "/transcript/" + videoId, TranscriptResponse.class);
            } catch (RuntimeException ex) {
                lastError = ex;
            }
        }
        if (lastError != null) {
            throw lastError;
        }
        return null;
    }

    private void updateJobProgress(LessonIngestJob job, String status, int progress, String error) {
        job.setStatus(status);
        job.setProgressPercent(progress);
        job.setErrorMessage(error);
        jobRepository.save(job);
    }
}

