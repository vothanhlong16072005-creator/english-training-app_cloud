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
import com.example.backend_core.model.Lesson;
import com.example.backend_core.model.User;
import com.example.backend_core.service.AIService;
import com.example.backend_core.service.CloudAiCircuitBreaker;
import com.example.backend_core.service.CloudLessonStudioService;
import com.example.backend_core.service.CloudLessonWorker;
import com.example.backend_core.service.PronunciationScorer;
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

    @Test
    void pronunciationScorer_computesExactAndPartialScores() {
        Map<String, Object> perfect = PronunciationScorer.scoreTranscript("Hello world", "hello, world!");
        assertEquals(100.0, perfect.get("score"));

        Map<String, Object> partial = PronunciationScorer.scoreTranscript("Good morning Mia", "Good Mia");
        double partialScore = ((Number) partial.get("score")).doubleValue();
        assertTrue(partialScore > 40.0 && partialScore < 80.0);
    }

    @Test
    void circuitBreaker_transitionsClosedOpenHalfOpenClosed() {
        CloudAiCircuitBreaker cb = new CloudAiCircuitBreaker(10_000L);
        assertEquals(CloudAiCircuitBreaker.State.CLOSED, cb.getState());
        assertTrue(cb.allowPrimaryRequest(1000L));

        cb.recordFailure(1000L);
        assertEquals(CloudAiCircuitBreaker.State.CLOSED, cb.getState());
        cb.recordFailure(2000L);
        assertEquals(CloudAiCircuitBreaker.State.OPEN, cb.getState());
        assertFalse(cb.allowPrimaryRequest(5000L));

        assertTrue(cb.allowPrimaryRequest(13000L));
        assertEquals(CloudAiCircuitBreaker.State.HALF_OPEN, cb.getState());
        cb.recordSuccess();
        assertEquals(CloudAiCircuitBreaker.State.CLOSED, cb.getState());
    }

    @Test
    void cloudStudio_extractsVideoIdsAndEnforcesTenantVisibility() {
        assertEquals("I_tRSrPru94", CloudLessonStudioService.extractYouTubeVideoId("https://www.youtube.com/watch?v=I_tRSrPru94&t=10s"));
        assertEquals("bq6GBbh3uhU", CloudLessonStudioService.extractYouTubeVideoId("https://youtu.be/bq6GBbh3uhU?si=abc"));
        assertNull(CloudLessonStudioService.extractYouTubeVideoId("https://example.com/not-youtube"));

        Lesson privateLesson = new Lesson();
        privateLesson.setOwnerId(10L);
        privateLesson.setVisibility("PRIVATE");

        assertTrue(CloudLessonStudioService.isVisibilityAllowedForUser(privateLesson, 10L, false));
        assertFalse(CloudLessonStudioService.isVisibilityAllowedForUser(privateLesson, 99L, false));
        assertTrue(CloudLessonStudioService.isVisibilityAllowedForUser(privateLesson, 99L, true));
    }

    @Test
    void cloudLessonWorker_parsesTranscriptFormatsAndEnforcesSentenceCap() {
        String youtubeMultiline = "0:00\nHello everyone.\n0:04\nWelcome to cloud computing.";
        var multilineParsed = CloudLessonWorker.parseRawTranscript(youtubeMultiline);
        assertEquals(2, multilineParsed.size());
        assertEquals("Hello everyone.", multilineParsed.get(0).get("content"));
        assertEquals(0.0, multilineParsed.get(0).get("start_time"));
        assertEquals(4.0, multilineParsed.get(0).get("end_time"));
        assertEquals(4.0, multilineParsed.get(1).get("start_time"));

        String inlineTimestamps = "0:10 First inline sentence\n1:05 Second inline sentence";
        var inlineParsed = CloudLessonWorker.parseRawTranscript(inlineTimestamps);
        assertEquals(2, inlineParsed.size());
        assertEquals("First inline sentence", inlineParsed.get(0).get("content"));
        assertEquals(10.0, inlineParsed.get(0).get("start_time"));
        assertEquals(65.0, inlineParsed.get(1).get("start_time"));

        StringBuilder longScript = new StringBuilder();
        for (int i = 0; i < 85; i++) {
            longScript.append("Sentence number ").append(i).append(". ");
        }
        var capped = CloudLessonWorker.parseRawTranscript(longScript.toString());
        assertEquals(CloudLessonWorker.MAX_IMPORT_SENTENCES, capped.size());
    }

    @Test
    void cloudLessonWorker_filtersChapterHeadersAndParsesGroqVerboseJson() {
        String withChapters = """
                Phân cảnh 1: Introduction
                0:00
                Hi there and welcome.
                Phân cảnh 2: Weekend goals
                0:12
                What do you do on weekends?
                Chapter 3: Wrap up
                0:25
                Thanks for listening.
                """;
        var parsed = CloudLessonWorker.parseRawTranscript(withChapters);
        assertEquals(3, parsed.size());
        assertEquals("Hi there and welcome.", parsed.get(0).get("content"));
        assertEquals("What do you do on weekends?", parsed.get(1).get("content"));
        assertEquals("Thanks for listening.", parsed.get(2).get("content"));

        String youtubeA11yCopied = """
                0:000 giâyHi everyone, it's Jessica here.
                0:033 giâyWelcome back to another episode of Five Minute English Practice.
                0:1010 giâyworkday.
                1:051 phút, 5 giâyHello world.
                """;
        var cleanedA11y = CloudLessonWorker.parseRawTranscript(youtubeA11yCopied);
        assertEquals(4, cleanedA11y.size());
        assertEquals("Hi everyone, it's Jessica here.", cleanedA11y.get(0).get("content"));
        assertEquals(0.0, cleanedA11y.get(0).get("start_time"));
        assertEquals("Welcome back to another episode of Five Minute English Practice.", cleanedA11y.get(1).get("content"));
        assertEquals(3.0, cleanedA11y.get(1).get("start_time"));
        assertEquals("workday.", cleanedA11y.get(2).get("content"));
        assertEquals(10.0, cleanedA11y.get(2).get("start_time"));
        assertEquals("Hello world.", cleanedA11y.get(3).get("content"));
        assertEquals(65.0, cleanedA11y.get(3).get("start_time"));

        assertEquals(
                "Hi everyone, it's Jessica here.",
                CloudLessonWorker.stripAccessibilityTimestampPrefix("0:000\u00A0giâyHi everyone, it's Jessica here."));
        assertEquals(
                "Welcome back to another episode of Five Minute English Practice.",
                CloudLessonWorker.stripAccessibilityTimestampPrefix("0:033 giâyWelcome back to another episode of Five Minute English Practice."));

        String verboseJson = """
                {
                  "text": "Hello cloud. Let's learn.",
                  "segments": [
                    {"start": 0.0, "end": 2.4, "text": " Hello cloud. "},
                    {"start": 2.4, "end": 5.1, "text": " Let's learn. "}
                  ]
                }
                """;
        var whisperSegments = CloudLessonWorker.parseGroqVerboseSegments(verboseJson);
        assertEquals(2, whisperSegments.size());
        assertEquals("Hello cloud.", whisperSegments.get(0).get("content"));
        assertEquals(0.0, whisperSegments.get(0).get("start_time"));
        assertEquals(2.4, whisperSegments.get(0).get("end_time"));
        assertEquals("Let's learn.", whisperSegments.get(1).get("content"));
    }

    @Test
    void cloudStudio_detectsSupportedUploadedMediaTypes() {
        assertEquals("CLOUDINARY_VIDEO", CloudLessonStudioService.detectUploadedMediaType("demo.mp4", "video/mp4"));
        assertEquals("CLOUDINARY_VIDEO", CloudLessonStudioService.detectUploadedMediaType("clip.MOV", null));
        assertEquals("CLOUDINARY_AUDIO", CloudLessonStudioService.detectUploadedMediaType("podcast.mp3", "audio/mpeg"));
        assertEquals("CLOUDINARY_AUDIO", CloudLessonStudioService.detectUploadedMediaType("voice.m4a", null));
        assertNull(CloudLessonStudioService.detectUploadedMediaType("malware.exe", "application/octet-stream"));
        assertEquals(20L * 1024 * 1024, CloudLessonStudioService.MAX_UPLOAD_BYTES);
    }
}

