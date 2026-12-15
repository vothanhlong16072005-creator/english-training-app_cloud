package com.example.backend_core.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AIService {

    private static final String GROQ_WHISPER_URL = "https://api.groq.com/openai/v1/audio/transcriptions";
    private static final String GROQ_WHISPER_MODEL = "whisper-large-v3-turbo";

    private final RestTemplate restTemplate;
    private final RestTemplate primaryAiRestTemplate;
    private final CloudAiCircuitBreaker circuitBreaker;

    @Value("${ai.service.url:${AI_SERVICE_URL:http://localhost:8000}}")
    private String aiBaseUrl;

    @Value("${groq.api.key:${GROQ_API_KEY:}}")
    private String groqApiKey;

    @Autowired
    public AIService(
            RestTemplate restTemplate,
            @Qualifier("primaryAiRestTemplate") RestTemplate primaryAiRestTemplate,
            CloudAiCircuitBreaker circuitBreaker
    ) {
        this.restTemplate = restTemplate;
        this.primaryAiRestTemplate = primaryAiRestTemplate;
        this.circuitBreaker = circuitBreaker;
    }

    public AIService(RestTemplate restTemplate, CloudAiCircuitBreaker circuitBreaker) {
        this(restTemplate, restTemplate, circuitBreaker);
    }

    public AIService(RestTemplate restTemplate) {
        this(restTemplate, restTemplate, new CloudAiCircuitBreaker());
    }

    public static String normalizeAiBaseUrl(String rawUrl) {
        String baseUrl = (rawUrl != null && !rawUrl.isBlank()) ? rawUrl.trim() : "http://localhost:8000";
        if (!baseUrl.startsWith("http://") && !baseUrl.startsWith("https://")) {
            baseUrl = baseUrl.contains(".onrender.com") ? "https://" + baseUrl : "http://" + baseUrl;
        }
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        String hostPart = baseUrl.replace("http://", "").replace("https://", "");
        // Append :8000 only for bare internal service names (e.g. english-ai-xg5b) or localhost
        if (!hostPart.contains(":") && !hostPart.contains(".") && !baseUrl.startsWith("https://")) {
            baseUrl = baseUrl + ":8000";
        }
        return baseUrl;
    }

    public static List<String> buildCandidateAiBaseUrls(String rawUrl) {
        String primary = normalizeAiBaseUrl(rawUrl);
        List<String> candidates = new ArrayList<>();
        candidates.add(primary);

        String hostOnly = primary.replace("http://", "").replace("https://", "").split(":")[0];
        if (!hostOnly.isBlank() && !"localhost".equalsIgnoreCase(hostOnly) && !hostOnly.contains(".")) {
            String renderPublic = "https://" + hostOnly + ".onrender.com";
            if (!candidates.contains(renderPublic)) {
                candidates.add(renderPublic);
            }
        }
        return candidates;
    }

    public Map<String, Object> evaluateAudio(MultipartFile audio, String expectedText) {
        try {
            return evaluateAudio(audio.getBytes(), audio.getOriginalFilename(), expectedText);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("AI Service error: " + e.getMessage());
        }
    }

    public Map<String, Object> evaluateAudio(byte[] audioBytes, String originalFilename, String expectedText) {
        return evaluateWithFailover(audioBytes, originalFilename, expectedText, "auto");
    }

    public Map<String, Object> evaluateWithFailover(
            byte[] audioBytes,
            String originalFilename,
            String expectedText,
            String mode
    ) {
        if (audioBytes == null || audioBytes.length < 100) {
            throw new IllegalArgumentException("Audio recording is empty or too short.");
        }

        String normalizedMode = mode != null ? mode.trim().toLowerCase() : "auto";
        String filename = (originalFilename != null && !originalFilename.isBlank())
                ? originalFilename
                : "audio.webm";
        boolean hasGroqKey = groqApiKey != null && !groqApiKey.isBlank();

        // Explicit Groq Cloud Turbo mode
        if ("groq_turbo".equals(normalizedMode)) {
            if (!hasGroqKey) {
                throw new RuntimeException("GROQ_API_KEY is not configured for Cloud Turbo mode.");
            }
            return runGroqWhisperEvaluation(audioBytes, filename, expectedText, false);
        }

        // Latency-first Hybrid Auto Failover: Groq Cloud Whisper primary -> Self-Hosted Render Whisper fallback
        if (hasGroqKey && circuitBreaker.allowPrimaryRequest()) {
            try {
                Map<String, Object> result = runGroqWhisperEvaluation(audioBytes, filename, expectedText, false);
                circuitBreaker.recordSuccess();
                return result;
            } catch (RuntimeException groqEx) {
                circuitBreaker.recordFailure();
                log.warn("Groq Cloud Whisper failed ({}). Failing over to self-hosted Render Whisper.",
                        groqEx.getMessage());
                return runPrimaryRenderEvaluation(audioBytes, filename, expectedText, true);
            }
        }

        if (hasGroqKey) {
            log.warn("Circuit Breaker OPEN ({}): failing over directly to self-hosted Render Whisper.",
                    circuitBreaker.getState());
        }
        return runPrimaryRenderEvaluation(audioBytes, filename, expectedText, hasGroqKey);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> runPrimaryRenderEvaluation(
            byte[] audioBytes,
            String filename,
            String expectedText,
            boolean failoverTriggered
    ) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("audio", new ByteArrayResource(audioBytes) {
            @Override
            public String getFilename() {
                return filename;
            }
        });
        body.add("expected_text", expectedText);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

        RuntimeException lastError = null;
        for (String baseUrl : buildCandidateAiBaseUrls(aiBaseUrl)) {
            long startMs = System.currentTimeMillis();
            try {
                ResponseEntity<Map> response = primaryAiRestTemplate.postForEntity(
                        baseUrl + "/evaluate", request, Map.class);
                if (!failoverTriggered) {
                    circuitBreaker.recordSuccess();
                }
                Map<String, Object> payload = new HashMap<>();
                if (response.getBody() != null) {
                    payload.putAll(response.getBody());
                }
                payload.put("providerUsed", "render-whisper");
                payload.put("latencyMs", System.currentTimeMillis() - startMs);
                payload.put("failoverTriggered", failoverTriggered);
                payload.put("circuitState", circuitBreaker.getState().name());
                return payload;
            } catch (ResourceAccessException ex) {
                lastError = new RuntimeException("AI Service unreachable at " + baseUrl + ": " + ex.getMessage(), ex);
            } catch (Exception ex) {
                throw new RuntimeException("AI Service error: " + ex.getMessage(), ex);
            }
        }
        throw lastError != null ? lastError : new RuntimeException("AI Service unavailable");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> runGroqWhisperEvaluation(
            byte[] audioBytes,
            String filename,
            String expectedText,
            boolean failoverTriggered
    ) {
        long startMs = System.currentTimeMillis();
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(audioBytes) {
            @Override
            public String getFilename() {
                return filename;
            }
        });
        body.add("model", GROQ_WHISPER_MODEL);
        body.add("language", "en");
        body.add("response_format", "json");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.setBearerAuth(groqApiKey.trim());

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(GROQ_WHISPER_URL, request, Map.class);

        String transcript = "";
        if (response.getBody() != null && response.getBody().get("text") != null) {
            transcript = response.getBody().get("text").toString().trim();
        }

        Map<String, Object> scored = PronunciationScorer.scoreTranscript(expectedText, transcript);
        scored.put("providerUsed", "groq-cloud-whisper");
        scored.put("latencyMs", System.currentTimeMillis() - startMs);
        scored.put("failoverTriggered", failoverTriggered);
        scored.put("circuitState", circuitBreaker.getState().name());
        return scored;
    }

    public CloudAiCircuitBreaker.State getCircuitState() {
        return circuitBreaker.getState();
    }
}