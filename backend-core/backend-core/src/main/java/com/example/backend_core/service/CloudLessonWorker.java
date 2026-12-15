package com.example.backend_core.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import com.example.backend_core.dto.TranscriptResponse;
import com.example.backend_core.model.Lesson;
import com.example.backend_core.model.LessonIngestJob;
import com.example.backend_core.model.Sentence;
import com.example.backend_core.repository.LessonIngestJobRepository;
import com.example.backend_core.repository.LessonRepository;
import com.example.backend_core.repository.SentenceRepository;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Asynchronous background worker processing YouTube transcript & Groq AI enrichment jobs.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CloudLessonWorker {

    public static final int MAX_IMPORT_SENTENCES = 60;
    private static final int GROQ_BATCH_SIZE = 30;
    private static final String GROQ_CHAT_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String GROQ_ENRICH_MODEL = "llama-3.1-8b-instant";

    private static final Pattern STANDALONE_TS = Pattern.compile("^\\s*((?:\\d{1,2}:)?\\d{1,2}:\\d{2})\\s*$");
    private static final Pattern INLINE_TS = Pattern.compile("^\\s*((?:\\d{1,2}:)?\\d{1,2}:\\d{2})\\s+(.+?)\\s*$");

    private final LessonIngestJobRepository jobRepository;
    private final LessonRepository lessonRepository;
    private final SentenceRepository sentenceRepository;
    private final RestTemplate restTemplate;

    @Value("${ai.service.url:${AI_SERVICE_URL:http://localhost:8000}}")
    private String aiBaseUrl;

    @Value("${groq.api.key:${GROQ_API_KEY:}}")
    private String groqApiKey;

    @Async("cloudStudioExecutor")
    public void processImportJobAsync(String jobId) {
        runImportJob(jobId, null);
    }

    @Async("cloudStudioExecutor")
    public void processImportJobAsync(String jobId, String rawTranscript) {
        runImportJob(jobId, rawTranscript);
    }

    private void runImportJob(String jobId, String rawTranscript) {
        LessonIngestJob job = findJobWithRetry(jobId);
        if (job == null) {
            log.warn("Cloud Studio worker could not find job {} after retries; aborting.", jobId);
            return;
        }

        try {
            List<Map<String, Object>> sentences;

            if (rawTranscript != null && !rawTranscript.isBlank()) {
                updateJobProgress(job, "ENRICHING_AI", 45, null);
                sentences = parseRawTranscript(rawTranscript);
                if (sentences.isEmpty()) {
                    throw new IllegalStateException("Transcript text is empty or could not be parsed into sentences.");
                }
                enrichSentencesWithGroq(sentences);
            } else {
                updateJobProgress(job, "FETCHING_TRANSCRIPT", 35, null);
                TranscriptResponse response = fetchTranscriptWithFallback(job.getVideoId());
                if (response == null || response.getSentences() == null || response.getSentences().isEmpty()) {
                    throw new IllegalStateException("No English captions or transcript available for this YouTube video.");
                }
                List<Map<String, Object>> raw = response.getSentences();
                int limit = Math.min(raw.size(), MAX_IMPORT_SENTENCES);
                sentences = new ArrayList<>(raw.subList(0, limit));
            }

            updateJobProgress(job, "SAVING", 85, null);
            Lesson savedLesson = persistLessonAndSentences(job, sentences);

            job.setStatus("COMPLETED");
            job.setProgressPercent(100);
            job.setLessonId(savedLesson.getId());
            job.setTotalSentences(sentences.size());
            job.setErrorMessage(null);
            jobRepository.save(job);
            log.info("Cloud Studio job {} completed: lessonId={}, sentences={}",
                    jobId, savedLesson.getId(), sentences.size());
        } catch (Exception ex) {
            log.warn("Cloud Studio job {} failed: {}", jobId, ex.getMessage());
            job.setStatus("FAILED");
            job.setProgressPercent(100);
            job.setErrorMessage(ex.getMessage() != null ? ex.getMessage() : "Processing failed");
            jobRepository.save(job);
        }
    }

    private LessonIngestJob findJobWithRetry(String jobId) {
        for (int attempt = 0; attempt < 3; attempt++) {
            LessonIngestJob found = jobRepository.findById(jobId).orElse(null);
            if (found != null) {
                return found;
            }
            try {
                Thread.sleep(150);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        return null;
    }

    /**
     * Parses pasted YouTube transcripts (multiline or inline timestamps) or plain English text
     * into timed sentence entries, capped at {@link #MAX_IMPORT_SENTENCES}.
     */
    public static List<Map<String, Object>> parseRawTranscript(String rawTranscript) {
        if (rawTranscript == null || rawTranscript.isBlank()) {
            return List.of();
        }

        String[] lines = rawTranscript.replace("\r\n", "\n").replace("\r", "\n").split("\n");
        List<double[]> timeAnchors = new ArrayList<>();
        List<StringBuilder> segmentTexts = new ArrayList<>();
        boolean sawTimestamp = false;

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }

            Matcher standalone = STANDALONE_TS.matcher(line);
            if (standalone.matches()) {
                sawTimestamp = true;
                timeAnchors.add(new double[] { parseTimestampSeconds(standalone.group(1)) });
                segmentTexts.add(new StringBuilder());
                continue;
            }

            Matcher inline = INLINE_TS.matcher(line);
            if (inline.matches()) {
                sawTimestamp = true;
                timeAnchors.add(new double[] { parseTimestampSeconds(inline.group(1)) });
                segmentTexts.add(new StringBuilder(inline.group(2).trim()));
                continue;
            }

            if (sawTimestamp && !segmentTexts.isEmpty()) {
                StringBuilder current = segmentTexts.get(segmentTexts.size() - 1);
                if (current.length() > 0) {
                    current.append(' ');
                }
                current.append(line);
            }
        }

        List<Map<String, Object>> results = new ArrayList<>();
        if (sawTimestamp) {
            List<Double> starts = new ArrayList<>();
            List<String> contents = new ArrayList<>();
            for (int i = 0; i < segmentTexts.size() && contents.size() < MAX_IMPORT_SENTENCES; i++) {
                String text = segmentTexts.get(i).toString().replaceAll("\\s+", " ").trim();
                if (!text.isEmpty()) {
                    starts.add(timeAnchors.get(i)[0]);
                    contents.add(text);
                }
            }
            for (int i = 0; i < contents.size(); i++) {
                double start = starts.get(i);
                double end = (i + 1 < contents.size())
                        ? Math.max(start + 1.0, starts.get(i + 1))
                        : start + 4.0;
                results.add(buildSentenceMap(contents.get(i), start, end, i));
            }
            return results;
        }

        // Plain English script/paragraph fallback: split lines and sentence endings
        List<String> plainSentences = new ArrayList<>();
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            for (String part : line.split("(?<=[.!?])\\s+")) {
                String clean = part.trim();
                if (!clean.isEmpty()) {
                    plainSentences.add(clean);
                    if (plainSentences.size() >= MAX_IMPORT_SENTENCES) {
                        break;
                    }
                }
            }
            if (plainSentences.size() >= MAX_IMPORT_SENTENCES) {
                break;
            }
        }

        for (int i = 0; i < plainSentences.size(); i++) {
            double start = i * 4.0;
            results.add(buildSentenceMap(plainSentences.get(i), start, start + 4.0, i));
        }
        return results;
    }

    private static Map<String, Object> buildSentenceMap(String content, double startTime, double endTime, int orderIndex) {
        Map<String, Object> map = new HashMap<>();
        map.put("content", content);
        map.put("start_time", Math.round(startTime * 100.0) / 100.0);
        map.put("end_time", Math.round(endTime * 100.0) / 100.0);
        map.put("order_index", orderIndex);
        map.put("translation", "");
        map.put("ipa", "");
        return map;
    }

    private static double parseTimestampSeconds(String ts) {
        String[] parts = ts.trim().split(":");
        double total = 0.0;
        for (String part : parts) {
            total = total * 60.0 + Integer.parseInt(part);
        }
        return total;
    }

    private void enrichSentencesWithGroq(List<Map<String, Object>> sentences) {
        if (groqApiKey == null || groqApiKey.isBlank() || sentences.isEmpty()) {
            log.info("GROQ_API_KEY not configured or sentences empty; skipping AI IPA/VI enrichment.");
            return;
        }

        Map<Integer, JsonObject> enrichedByIndex = new LinkedHashMap<>();
        for (int batchStart = 0; batchStart < sentences.size(); batchStart += GROQ_BATCH_SIZE) {
            int batchEnd = Math.min(batchStart + GROQ_BATCH_SIZE, sentences.size());
            StringBuilder numbered = new StringBuilder();
            for (int i = batchStart; i < batchEnd; i++) {
                numbered.append(i).append('|').append(sentences.get(i).get("content")).append('\n');
            }

            String prompt = """
                    You are a language assistant.
                    Each line has format: INDEX|ENGLISH_SENTENCE
                    Translate each to Vietnamese and provide IPA (American English).

                    Return ONLY a valid JSON array. No explanation, no markdown, no code block.
                    Each object must have: "index" (integer), "translation", "ipa"
                    The index must match exactly with input.

                    Input:
                    """ + numbered;

            try {
                Map<String, Object> reqBody = new HashMap<>();
                reqBody.put("model", GROQ_ENRICH_MODEL);
                reqBody.put("temperature", 0.2);
                reqBody.put("max_tokens", 4096);
                reqBody.put("messages", List.of(Map.of("role", "user", "content", prompt)));

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(groqApiKey.trim());

                HttpEntity<String> entity = new HttpEntity<>(new Gson().toJson(reqBody), headers);
                ResponseEntity<String> resp = restTemplate.postForEntity(GROQ_CHAT_URL, entity, String.class);

                String responseBody = resp.getBody();
                if (responseBody == null || responseBody.isBlank()) {
                    continue;
                }

                JsonObject root = JsonParser.parseString(responseBody).getAsJsonObject();
                JsonArray choices = root.getAsJsonArray("choices");
                if (choices == null || choices.isEmpty()) {
                    continue;
                }

                String raw = choices.get(0).getAsJsonObject()
                        .getAsJsonObject("message")
                        .get("content")
                        .getAsString()
                        .trim();

                if (raw.startsWith("```")) {
                    String[] fenced = raw.split("```");
                    if (fenced.length > 1) {
                        raw = fenced[1];
                        if (raw.startsWith("json")) {
                            raw = raw.substring(4);
                        }
                    }
                    raw = raw.trim();
                }

                int start = raw.indexOf('[');
                int end = raw.lastIndexOf(']');
                if (start == -1 || end <= start) {
                    continue;
                }

                JsonArray arr = JsonParser.parseString(raw.substring(start, end + 1)).getAsJsonArray();
                for (JsonElement elem : arr) {
                    if (!elem.isJsonObject()) {
                        continue;
                    }
                    JsonObject obj = elem.getAsJsonObject();
                    if (obj.has("index") && obj.get("index").isJsonPrimitive()) {
                        int idx = obj.get("index").getAsNumber().intValue();
                        enrichedByIndex.put(idx, obj);
                    }
                }
            } catch (Exception ex) {
                log.warn("Groq enrichment batch {}-{} skipped: {}", batchStart, batchEnd - 1, ex.getMessage());
            }
        }

        for (int i = 0; i < sentences.size(); i++) {
            JsonObject enriched = enrichedByIndex.get(i);
            if (enriched != null) {
                if (enriched.has("translation") && !enriched.get("translation").isJsonNull()) {
                    sentences.get(i).put("translation", enriched.get("translation").getAsString());
                }
                if (enriched.has("ipa") && !enriched.get("ipa").isJsonNull()) {
                    sentences.get(i).put("ipa", enriched.get("ipa").getAsString());
                }
            }
        }
    }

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
            } catch (HttpStatusCodeException ex) {
                String combined = (ex.getResponseBodyAsString() + " " + ex.getMessage());
                if (combined.contains("YOUTUBE_CLOUD_IP_BLOCKED")
                        || combined.contains("blocking requests from your IP")
                        || combined.contains("IpBlocked")
                        || combined.contains("RequestBlocked")) {
                    throw new IllegalStateException(
                            "YOUTUBE_CLOUD_IP_BLOCKED: YouTube blocked Render cloud servers from auto-fetching captions. Please copy the transcript from YouTube ('Show transcript') and paste it below.");
                }
                lastError = ex;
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
