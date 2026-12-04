package com.example.backend_core.service;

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
            baseUrl = "http://" + baseUrl;
        }
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        String hostPart = baseUrl.replace("http://", "").replace("https://", "");
        if (!hostPart.contains(":")) {
            baseUrl = baseUrl + ":8000";
        }
        return baseUrl;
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
        try {
            if (audioBytes == null || audioBytes.length < 100) {
                throw new IllegalArgumentException("Audio recording is empty or too short.");
            }
            String url = normalizeAiBaseUrl(aiBaseUrl) + "/evaluate";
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

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    url, request, Map.class);

            return response.getBody();

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("AI Service error: " + e.getMessage());
        }
    }
}