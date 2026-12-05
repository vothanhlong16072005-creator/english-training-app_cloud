package com.example.backend_core.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_core.model.Evaluation;
import com.example.backend_core.model.Lesson;
import com.example.backend_core.model.Sentence;
import com.example.backend_core.model.User;
import com.example.backend_core.model.UserVocabulary;
import com.example.backend_core.model.Vocabulary;
import com.example.backend_core.repository.EvaluationRepository;
import com.example.backend_core.repository.UserVocabularyRepository;
import com.example.backend_core.repository.VocabularyRepository;

import lombok.RequiredArgsConstructor;

/**
 * Aggregates recurring pronunciation mistakes directly via PostgreSQL 16 JSONB queries
 * and builds personalized Smart Review decks for learners.
 */
@Service
@RequiredArgsConstructor
public class SmartReviewService {

    private final EvaluationRepository evaluationRepository;
    private final VocabularyRepository vocabularyRepository;
    private final UserVocabularyRepository userVocabularyRepository;

    public Map<String, Object> getWeakWordsAnalytics(Long userId) {
        List<Object[]> rows = evaluationRepository.findTopWeakWordsJsonb(userId);
        List<Evaluation> userHistory = evaluationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        Map<String, Vocabulary> lexiconByWord = buildLexiconLookup();

        List<Map<String, Object>> weakWords = new ArrayList<>();
        for (Object[] row : rows) {
            String word = row[0] != null ? row[0].toString().trim() : "";
            if (word.isEmpty()) {
                continue;
            }
            long errorCount = row[1] instanceof Number n ? n.longValue() : 1L;
            double avgScore = row[2] instanceof Number n ? n.doubleValue() : 0.0;
            String lastMissedAt = row[3] != null ? row[3].toString() : null;

            Map<String, Object> item = new HashMap<>();
            item.put("word", word);
            item.put("errorCount", errorCount);
            item.put("avgScore", avgScore);
            item.put("lastMissedAt", lastMissedAt);

            Vocabulary lexiconMatch = lexiconByWord.get(word.toLowerCase());
            if (lexiconMatch != null) {
                item.put("ipa", lexiconMatch.getIpa());
                item.put("translation", lexiconMatch.getTranslation());
                item.put("example", lexiconMatch.getExample());
            }

            Evaluation sampleEval = findLatestEvaluationContainingWord(userHistory, word);
            if (sampleEval != null) {
                item.put("sampleSentence", sampleEval.getExpectedTextSnapshot());
                Sentence s = sampleEval.getSentence();
                if (s != null && s.getLesson() != null) {
                    Lesson l = s.getLesson();
                    item.put("lessonId", l.getId());
                    item.put("lessonTitle", l.getTitle());
                }
            }
            weakWords.add(item);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("engine", "PostgreSQL 16 JSONB Lateral Aggregation");
        response.put("totalEvaluationsAnalyzed", userHistory.size());
        response.put("weakWords", weakWords);
        return response;
    }

    @Transactional
    public Map<String, Object> saveWeakWordsToDeck(User user) {
        Map<String, Object> analytics = getWeakWordsAnalytics(user.getId());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> weakWords = (List<Map<String, Object>>) analytics.get("weakWords");

        int addedCount = 0;
        int skippedCount = 0;

        for (Map<String, Object> item : weakWords) {
            String word = (String) item.get("word");
            if (word == null || word.isBlank()) {
                continue;
            }
            if (userVocabularyRepository.existsByUserIdAndWord(user.getId(), word)) {
                skippedCount += 1;
                continue;
            }
            UserVocabulary uv = new UserVocabulary();
            uv.setUser(user);
            uv.setWord(word);
            uv.setIpa((String) item.getOrDefault("ipa", ""));
            String translation = (String) item.get("translation");
            uv.setTranslation(translation != null && !translation.isBlank()
                    ? translation
                    : "Từ cần luyện phát âm (Smart Review)");
            String example = (String) item.get("example");
            if (example == null || example.isBlank()) {
                example = (String) item.getOrDefault("sampleSentence", "");
            }
            uv.setExample(example);
            userVocabularyRepository.save(uv);
            addedCount += 1;
        }

        return Map.of(
                "addedCount", addedCount,
                "skippedCount", skippedCount,
                "totalWeakWords", weakWords.size()
        );
    }

    private Map<String, Vocabulary> buildLexiconLookup() {
        Map<String, Vocabulary> map = new HashMap<>();
        for (Vocabulary v : vocabularyRepository.findAll()) {
            if (v.getWord() != null) {
                map.putIfAbsent(v.getWord().trim().toLowerCase(), v);
            }
        }
        return map;
    }

    public static Evaluation findLatestEvaluationContainingWord(List<Evaluation> history, String cleanWord) {
        if (history == null || cleanWord == null) {
            return null;
        }
        String needle = cleanWord.toLowerCase();
        for (Evaluation ev : history) {
            String text = ev.getExpectedTextSnapshot();
            if (text != null && text.toLowerCase().contains(needle)) {
                return ev;
            }
        }
        return null;
    }
}

