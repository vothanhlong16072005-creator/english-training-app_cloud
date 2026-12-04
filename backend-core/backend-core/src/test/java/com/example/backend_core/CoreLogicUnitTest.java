package com.example.backend_core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.example.backend_core.config.seed.LessonContentSeedCatalog;
import com.example.backend_core.config.seed.VocabularySeedCatalog;
import com.example.backend_core.model.Evaluation;
import com.example.backend_core.model.User;
import com.example.backend_core.service.AIService;
import com.example.backend_core.service.SmartReviewService;
import com.example.backend_core.service.UserService;

class CoreLogicUnitTest {

    @Test
    void normalizeAiBaseUrl_handlesRenderHostAndPorts() {
        assertEquals("http://english-ai:8000", AIService.normalizeAiBaseUrl("english-ai"));
        assertEquals("https://english-ai.onrender.com",
                AIService.normalizeAiBaseUrl("https://english-ai.onrender.com/"));
        assertEquals("http://localhost:8000", AIService.normalizeAiBaseUrl(null));
        assertEquals("http://localhost:8000", AIService.normalizeAiBaseUrl("  "));
        assertEquals("http://custom-ai:9000", AIService.normalizeAiBaseUrl("http://custom-ai:9000/"));

        var candidates = AIService.buildCandidateAiBaseUrls("english-ai-xg5b");
        assertEquals(2, candidates.size());
        assertEquals("http://english-ai-xg5b:8000", candidates.get(0));
        assertEquals("https://english-ai-xg5b.onrender.com", candidates.get(1));
    }

    @Test
    void toSafeProfileMap_neverExposesPasswordAndDefaultsDailyGoal() {
        User user = new User();
        user.setId(42L);
        user.setUsername("demo_student");
        user.setEmail("demo@englishmaster.app");
        user.setPassword("$2a$10$secretHashValue");
        user.setRole("USER");

        Map<String, Object> profile = UserService.toSafeProfileMap(user);

        assertFalse(profile.containsKey("password"));
        assertEquals(42L, profile.get("userId"));
        assertEquals("demo_student", profile.get("username"));
        assertEquals(10, profile.get("dailyGoal"));
    }

    @Test
    void seedCatalogs_areWellFormedAndNonEmpty() {
        var topics = VocabularySeedCatalog.allTopics();
        assertEquals(9, topics.size());

        int totalWords = topics.stream().mapToInt(t -> t.words().size()).sum();
        assertTrue(totalWords >= 150, "Expected at least 150 curated vocabulary entries, got " + totalWords);

        Set<String> expandedVideoIds = new HashSet<>();
        for (var lesson : LessonContentSeedCatalog.newExpandedLessons()) {
            assertFalse(lesson.sentences().isEmpty(), "Lesson must include starter sentences: " + lesson.title());
            assertTrue(expandedVideoIds.add(lesson.videoId()), "Duplicate videoId: " + lesson.videoId());
        }
    }

    @Test
    void smartReviewLookup_matchesLatestEvaluationContainingWeakWord() {
        Evaluation older = new Evaluation();
        older.setExpectedTextSnapshot("Good morning Mia.");
        Evaluation newer = new Evaluation();
        newer.setExpectedTextSnapshot("Let's check our deployment pipeline.");

        var matched = SmartReviewService.findLatestEvaluationContainingWord(List.of(newer, older), "deployment");
        assertSame(newer, matched);
        assertNull(SmartReviewService.findLatestEvaluationContainingWord(List.of(newer, older), "nonexistent"));
    }
}

