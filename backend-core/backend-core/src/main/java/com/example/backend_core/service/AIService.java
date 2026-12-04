package com.example.backend_core.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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

@Service
public class AIService {

    private final RestTemplate restTemplate;

    @Value("${ai.service.url:${AI_SERVICE_URL:http://localhost:8000}}")
    private String aiBaseUrl;

    public AIService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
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

    @SuppressWarnings("unchecked")
    public Map<String, Object> evaluateAudio(byte[] audioBytes, String originalFilename, String expectedText) {
        if (audioBytes == null || audioBytes.length < 100) {
            throw new IllegalArgumentException("Audio recording is empty or too short.");
        }

        String filename = (originalFilename != null && !originalFilename.isBlank())
                ? originalFilename
                : "audio.webm";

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
            try {
                ResponseEntity<Map> response = restTemplate.postForEntity(
                        baseUrl + "/evaluate", request, Map.class);
                return response.getBody();
            } catch (ResourceAccessException ex) {
                lastError = new RuntimeException("AI Service unreachable at " + baseUrl + ": " + ex.getMessage(), ex);
            } catch (Exception ex) {
                throw new RuntimeException("AI Service error: " + ex.getMessage(), ex);
            }
        }
        throw lastError != null ? lastError : new RuntimeException("AI Service unavailable");
    }
}