package com.example.backend_core.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure-Java Levenshtein pronunciation scorer matching ai-engine/main.py semantics
 * so Backend can score Groq Cloud Whisper transcripts independently during failover.
 */
public final class PronunciationScorer {

    private PronunciationScorer() {
    }

    public static String normalize(String text) {
        if (text == null) {
            return "";
        }
        return text.toLowerCase()
                .replaceAll("[^\\p{Alnum}\\s_]", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    public static int levenshteinDistance(String a, String b) {
        int n = a.length();
        int m = b.length();
        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];

        for (int j = 0; j <= m; j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= n; i++) {
            curr[0] = i;
            char ca = a.charAt(i - 1);
            for (int j = 1; j <= m; j++) {
                int cost = (ca == b.charAt(j - 1)) ? 0 : 1;
                curr[j] = Math.min(
                        Math.min(curr[j - 1] + 1, prev[j] + 1),
                        prev[j - 1] + cost
                );
            }
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }
        return prev[m];
    }

    public static Map<String, Object> scoreTranscript(String expected, String transcript) {
        String safeExpected = expected != null ? expected : "";
        String safeTranscript = transcript != null ? transcript : "";

        String expNorm = normalize(safeExpected);
        String traNorm = normalize(safeTranscript);

        int dist = levenshteinDistance(expNorm, traNorm);
        int maxLen = Math.max(Math.max(expNorm.length(), traNorm.length()), 1);
        double rawScore = (1.0 - (double) dist / maxLen) * 100.0;
        double score = Math.max(0.0, Math.round(rawScore * 100.0) / 100.0);

        String[] expRawWords = safeExpected.trim().isEmpty()
                ? new String[0]
                : safeExpected.trim().split("\\s+");
        List<String> traNormWords = new ArrayList<>();
        if (!traNorm.isEmpty()) {
            for (String w : traNorm.split(" ")) {
                if (!w.isEmpty()) {
                    traNormWords.add(w);
                }
            }
        }

        List<Map<String, String>> wordAnalysis = new ArrayList<>();
        for (String rawWord : expRawWords) {
            String cleanWord = normalize(rawWord);
            Map<String, String> entry = new HashMap<>();
            entry.put("word", rawWord);
            if (cleanWord.isEmpty()) {
                entry.put("status", "correct");
            } else if (traNormWords.remove(cleanWord)) {
                entry.put("status", "correct");
            } else {
                entry.put("status", "wrong");
            }
            wordAnalysis.add(entry);
        }

        Map<String, Object> mistakes = new HashMap<>();
        mistakes.put("word_analysis", wordAnalysis);
        mistakes.put("extra_words", traNormWords);

        Map<String, Object> result = new HashMap<>();
        result.put("transcript", safeTranscript);
        result.put("expected", safeExpected);
        result.put("score", score);
        result.put("mistakes", mistakes);
        return result;
    }
}

