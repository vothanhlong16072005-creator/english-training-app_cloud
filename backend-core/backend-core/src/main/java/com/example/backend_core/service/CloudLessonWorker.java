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
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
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
    private static final String GROQ_WHISPER_URL = "https://api.groq.com/openai/v1/audio/transcriptions";
    private static final String GROQ_ENRICH_MODEL = "llama-3.1-8b-instant";
    private static final String GROQ_WHISPER_MODEL = "whisper-large-v3-turbo";

    private static final Pattern YT_A11Y_TS = Pattern.compile(
            "^[\\s\\u00A0]*((?:\\d{1,2}:)?\\d{1,2}:\\d{2})(?:[\\s\\u00A0]*\\d+[\\s\\u00A0]*(?:giờ|phút|giây|hours?|minutes?|seconds?)(?:[\\s\\u00A0]*,?[\\s\\u00A0]*\\d+[\\s\\u00A0]*(?:giờ|phút|giây|hours?|minutes?|seconds?))*)[\\s\\u00A0]*(.*)$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern RESIDUAL_A11Y_UNIT = Pattern.compile(
            "^[\\s\\u00A0]*\\d+[\\s\\u00A0]*(?:giờ|phút|giây|hours?|minutes?|seconds?)[\\s\\u00A0]*",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern STANDALONE_TS = Pattern.compile("^[\\s\\u00A0]*((?:\\d{1,2}:)?\\d{1,2}:\\d{2})[\\s\\u00A0]*$");
    private static final Pattern INLINE_TS = Pattern.compile("^[\\s\\u00A0]*((?:\\d{1,2}:)?\\d{1,2}:\\d{2})[\\s\\u00A0]+(.+?)[\\s\\u00A0]*$");
    private static final Pattern CHAPTER_HEADER = Pattern.compile(
            "^(?:Phân\\s*cảnh|Chapter|Section|Part)\\s*\\d+\\s*:.*$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private final LessonIngestJobRepository jobRepository;
    private final LessonRepository lessonRepository;
    private final SentenceRepository sentenceRepository;
    private final CloudinaryService cloudinaryService;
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

    @Async("cloudStudioExecutor")
    public void processUploadedMediaAsync(
            String jobId,
            byte[] mediaBytes,
            String originalFilename,
            boolean isVideo
    ) {
        LessonIngestJob job = findJobWithRetry(jobId);
        if (job == null) {
            log.warn("Cloud Studio upload worker could not find job {} after retries; aborting.", jobId);
            return;
        }

        try {
            if (groqApiKey == null || groqApiKey.isBlank()) {
                throw new IllegalStateException("GROQ_API_KEY is required to auto-transcribe uploaded video/audio.");
            }

            // Phase 1: Upload media to Cloudinary CDN
            updateJobProgress(job, "UPLOADING_MEDIA", 25, null);
            String publicId = "user_" + job.getUserId() + "/" + job.getVideoId();
            Map<String, String> mediaAssets = cloudinaryService.uploadLessonMedia(mediaBytes, publicId, isVideo);
            String mediaUrl = mediaAssets.get("mediaUrl");
            String thumbnailUrl = mediaAssets.get("thumbnailUrl");
            if (mediaUrl == null || mediaUrl.isBlank()) {
                throw new IllegalStateException("Cloudinary upload succeeded without returning a media URL.");
            }
            job.setMediaUrl(mediaUrl);
            job.setThumbnailUrl(thumbnailUrl != null ? thumbnailUrl : "");
            job.setYoutubeUrl(mediaUrl);
            jobRepository.save(job);

            // Phase 2: Auto-transcribe with Groq Whisper verbose_json (start/end timestamps)
            updateJobProgress(job, "TRANSCRIBING_AI", 55, null);
            List<Map<String, Object>> sentences = transcribeUploadedMediaWithGroq(mediaBytes, originalFilename);
            if (sentences.isEmpty()) {
                throw new IllegalStateException("No English speech could be transcribed from the uploaded file.");
            }

            // Phase 3: Enrich IPA + Vietnamese translations
            updateJobProgress(job, "ENRICHING_AI", 78, null);
            enrichSentencesWithGroq(sentences);

            // Phase 4: Persist Lesson & Sentences
            updateJobProgress(job, "SAVING", 90, null);
            Lesson savedLesson = persistLessonAndSentences(job, sentences);

            job.setStatus("COMPLETED");
            job.setProgressPercent(100);
            job.setLessonId(savedLesson.getId());
            job.setTotalSentences(sentences.size());
            job.setErrorMessage(null);
            jobRepository.save(job);
            log.info("Cloud Studio upload job {} completed: lessonId={}, mediaType={}, sentences={}",
                    jobId, savedLesson.getId(), savedLesson.getMediaType(), sentences.size());
        } catch (Exception ex) {
            log.warn("Cloud Studio upload job {} failed: {}", jobId, ex.getMessage());
            job.setStatus("FAILED");
            job.setProgressPercent(100);
            job.setErrorMessage(ex.getMessage() != null ? ex.getMessage() : "Media processing failed");
            jobRepository.save(job);
        }
    }

    private List<Map<String, Object>> transcribeUploadedMediaWithGroq(byte[] mediaBytes, String originalFilename) {
        String safeFilename = (originalFilename != null && !originalFilename.isBlank())
                ? originalFilename
                : "lesson_media.mp4";

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(mediaBytes) {
            @Override
            public String getFilename() {
                return safeFilename;
            }
        });
        body.add("model", GROQ_WHISPER_MODEL);
        body.add("language", "en");
        body.add("response_format", "verbose_json");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.setBearerAuth(groqApiKey.trim());

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(GROQ_WHISPER_URL, request, String.class);
        return parseGroqVerboseSegments(response.getBody());
    }

    public static List<Map<String, Object>> parseGroqVerboseSegments(String jsonBody) {
        if (jsonBody == null || jsonBody.isBlank()) {
            return List.of();
        }
        JsonObject root = JsonParser.parseString(jsonBody).getAsJsonObject();
        List<Map<String, Object>> results = new ArrayList<>();

        if (root.has("segments") && root.get("segments").isJsonArray()) {
            JsonArray segments = root.getAsJsonArray("segments");
            for (JsonElement elem : segments) {
                if (!elem.isJsonObject()) {
                    continue;
                }
                JsonObject seg = elem.getAsJsonObject();
                String text = (seg.has("text") && !seg.get("text").isJsonNull())
                        ? seg.get("text").getAsString().replaceAll("\\s+", " ").trim()
                        : "";
                if (text.isEmpty()) {
                    continue;
                }
                double start = (seg.has("start") && seg.get("start").isJsonPrimitive())
                        ? seg.get("start").getAsDouble()
                        : results.size() * 4.0;
                double rawEnd = (seg.has("end") && seg.get("end").isJsonPrimitive())
                        ? seg.get("end").getAsDouble()
                        : start + 4.0;
                double end = Math.max(start + 0.5, rawEnd);

                results.add(buildSentenceMap(text, start, end, results.size()));
                if (results.size() >= MAX_IMPORT_SENTENCES) {
                    break;
                }
            }
        }

        if (results.isEmpty() && root.has("text") && !root.get("text").isJsonNull()) {
            return parseRawTranscript(root.get("text").getAsString());
        }
        return results;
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
     * Removes YouTube screen-reader timestamp prefixes such as "0:033 giây" or "1:051 phút, 5 giây"
     * (including Unicode non-breaking spaces) from transcript text.
     */
    public static String stripAccessibilityTimestampPrefix(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String trimmed = text.replace('\u00A0', ' ').trim();
        Matcher a11y = YT_A11Y_TS.matcher(trimmed);
        if (a11y.matches()) {
            return a11y.group(2).trim();
        }
        Matcher residual = RESIDUAL_A11Y_UNIT.matcher(trimmed);
        if (residual.find()) {
            return trimmed.substring(residual.end()).trim();
        }
        return trimmed;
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
            String line = rawLine.replace('\u00A0', ' ').trim();
            if (line.isEmpty() || CHAPTER_HEADER.matcher(line).matches()) {
                continue;
            }

            Matcher a11y = YT_A11Y_TS.matcher(line);
            if (a11y.matches()) {
                sawTimestamp = true;
                timeAnchors.add(new double[] { parseTimestampSeconds(a11y.group(1)) });
                segmentTexts.add(new StringBuilder(a11y.group(2).trim()));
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
                segmentTexts.add(new StringBuilder(stripAccessibilityTimestampPrefix(inline.group(2))));
                continue;
            }

            if (sawTimestamp && !segmentTexts.isEmpty()) {
                StringBuilder current = segmentTexts.get(segmentTexts.size() - 1);
                if (current.length() > 0) {
                    current.append(' ');
                }
                current.append(stripAccessibilityTimestampPrefix(line));
            }
        }

        List<Map<String, Object>> results = new ArrayList<>();
        if (sawTimestamp) {
            List<Double> starts = new ArrayList<>();
            List<String> contents = new ArrayList<>();
            for (int i = 0; i < segmentTexts.size() && contents.size() < MAX_IMPORT_SENTENCES; i++) {
                String text = stripAccessibilityTimestampPrefix(
                        segmentTexts.get(i).toString().replaceAll("\\s+", " ").trim());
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
            String line = stripAccessibilityTimestampPrefix(rawLine.replace('\u00A0', ' ').trim());
            if (line.isEmpty() || CHAPTER_HEADER.matcher(line).matches()) {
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
        lesson.setMediaType(job.getMediaType() != null && !job.getMediaType().isBlank()
                ? job.getMediaType()
                : "YOUTUBE");
        lesson.setMediaUrl(job.getMediaUrl());
        lesson.setThumbnailUrl(job.getThumbnailUrl());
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
