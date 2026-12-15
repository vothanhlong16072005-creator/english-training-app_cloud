package com.example.backend_core.config;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import com.example.backend_core.config.seed.LessonContentSeedCatalog;
import com.example.backend_core.config.seed.LessonContentSeedCatalog.LegacyMetadataPatch;
import com.example.backend_core.config.seed.LessonContentSeedCatalog.LessonSeed;
import com.example.backend_core.config.seed.LessonContentSeedCatalog.SentenceSeed;
import com.example.backend_core.config.seed.VocabularySeedCatalog;
import com.example.backend_core.config.seed.VocabularySeedCatalog.TopicSeed;
import com.example.backend_core.config.seed.VocabularySeedCatalog.WordSeed;
import com.example.backend_core.model.Evaluation;
import com.example.backend_core.model.Lesson;
import com.example.backend_core.model.Sentence;
import com.example.backend_core.model.Topic;
import com.example.backend_core.model.User;
import com.example.backend_core.model.UserVocabulary;
import com.example.backend_core.model.Vocabulary;
import com.example.backend_core.repository.EvaluationRepository;
import com.example.backend_core.repository.LessonRepository;
import com.example.backend_core.repository.SentenceRepository;
import com.example.backend_core.repository.TopicRepository;
import com.example.backend_core.repository.UserRepository;
import com.example.backend_core.repository.UserVocabularyRepository;
import com.example.backend_core.repository.VocabularyRepository;
import com.example.backend_core.service.CloudLessonWorker;
import com.google.gson.Gson;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Idempotent post-startup content repair and expansion runner.
 * Safely upgrades existing databases (including production Render PostgreSQL)
 * without wiping existing user history or breaking foreign keys.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ContentExpansionSeeder {

    private final LessonRepository lessonRepository;
    private final SentenceRepository sentenceRepository;
    private final TopicRepository topicRepository;
    private final VocabularyRepository vocabularyRepository;
    private final UserRepository userRepository;
    private final EvaluationRepository evaluationRepository;
    private final UserVocabularyRepository userVocabularyRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transactionTemplate;

    private final Gson gson = new Gson();

    @EventListener(ApplicationReadyEvent.class)
    public void runExpansion() {
        try {
            transactionTemplate.executeWithoutResult(status -> {
                syncPostgresSequences();
                repairAndExpandLessons();
                cleanLegacyAccessibilityTimestampsInDb();
                expandTopicsAndVocabulary();
                seedDemoAccountAndHistory();
            });
            log.info("ContentExpansionSeeder completed cleanly.");
        } catch (Exception ex) {
            log.error("ContentExpansionSeeder failed: {}", ex.getMessage(), ex);
        }
    }

    private void syncPostgresSequences() {
        String[] tables = {
                "lesson", "sentence", "topic", "vocabulary",
                "users", "evaluation", "user_vocabulary"
        };
        for (String table : tables) {
            try {
                jdbcTemplate.execute(
                        "SELECT setval(pg_get_serial_sequence('" + table + "', 'id'), COALESCE(MAX(id), 1)) FROM " + table
                );
            } catch (Exception ignored) {
                // Non-PostgreSQL or sequence not created yet
            }
        }
    }

    private void repairAndExpandLessons() {
        List<Lesson> existingLessons = lessonRepository.findAll();

        // 0. Guard against ID=7 childhood lesson (`yHNOHXFbP78` 102 sentences) having mismatched `31y2Bq1RYQA`
        for (Lesson l : existingLessons) {
            if (Long.valueOf(7L).equals(l.getId()) && !"yHNOHXFbP78".equals(l.getVideoId())) {
                List<Sentence> sents = sentenceRepository.findByLesson_IdOrderByOrderIndexAsc(l.getId());
                if (sents.size() > 50) {
                    l.setVideoId("yHNOHXFbP78");
                    l.setYoutubeUrl("https://www.youtube.com/watch?v=yHNOHXFbP78");
                    l.setTitle("Talking about your childhood | Real Easy English");
                    l.setLevel("A2");
                    l.setCategory("Daily Conversation");
                    lessonRepository.save(l);
                    log.info("Restored lesson id=7 videoId back to yHNOHXFbP78");
                }
            }
        }

        // 1. Replace broken/empty placeholder lessons (#1, #2, #6 duplicate) in-place
        for (LessonSeed replacement : LessonContentSeedCatalog.brokenLessonReplacements()) {
            Optional<Lesson> candidate = findReplacementTarget(existingLessons, replacement);
            if (candidate.isPresent()) {
                Lesson target = candidate.get();
                List<Sentence> existingSentences = sentenceRepository.findByLesson_IdOrderByOrderIndexAsc(target.getId());
                boolean isBrokenLegacyVideo = replacement.legacyVideoIdToReplace().equals(target.getVideoId());
                if (isBrokenLegacyVideo || existingSentences.isEmpty()) {
                    target.setTitle(replacement.title());
                    target.setDescription(replacement.description());
                    target.setYoutubeUrl(replacement.youtubeUrl());
                    target.setVideoId(replacement.videoId());
                    target.setLevel(replacement.level());
                    target.setCategory(replacement.category());
                    lessonRepository.save(target);

                    if (existingSentences.isEmpty()) {
                        saveSeedSentences(target, replacement.sentences());
                    } else {
                        upgradePlaceholderSentencesInPlace(target, existingSentences, replacement.sentences());
                    }
                    log.info("Repaired legacy lesson id={} -> {} ({})", target.getId(), replacement.videoId(), replacement.level());
                } else {
                    upgradePlaceholderSentencesInPlace(target, existingSentences, replacement.sentences());
                }
            }
        }

        // Refresh after replacements
        existingLessons = lessonRepository.findAll();

        // 2. Patch clean titles, CEFR levels, and categories on existing BBC/Easy English lessons
        Map<String, LegacyMetadataPatch> patchByVideoId = new HashMap<>();
        for (LegacyMetadataPatch patch : LessonContentSeedCatalog.legacyMetadataPatches()) {
            patchByVideoId.put(patch.videoId(), patch);
        }

        for (Lesson lesson : existingLessons) {
            LegacyMetadataPatch patch = patchByVideoId.get(lesson.getVideoId());
            boolean changed = false;
            if (patch != null) {
                if (!patch.cleanTitle().equals(lesson.getTitle())) {
                    lesson.setTitle(patch.cleanTitle());
                    changed = true;
                }
                if (lesson.getLevel() == null || lesson.getLevel().isBlank()) {
                    lesson.setLevel(patch.level());
                    changed = true;
                }
                if (lesson.getCategory() == null || lesson.getCategory().isBlank()) {
                    lesson.setCategory(patch.category());
                    changed = true;
                }
            } else {
                if (lesson.getLevel() == null || lesson.getLevel().isBlank()) {
                    lesson.setLevel("A2");
                    changed = true;
                }
                if (lesson.getCategory() == null || lesson.getCategory().isBlank()) {
                    lesson.setCategory("Daily Conversation");
                    changed = true;
                }
            }
            if (changed) {
                lessonRepository.save(lesson);
            }
        }

        // 3. Insert additional curated lessons or upgrade placeholder scripts in-place
        Map<String, Lesson> systemLessonByVideoId = new HashMap<>();
        Set<String> presentVideoIds = new HashSet<>();
        for (Lesson lesson : lessonRepository.findAll()) {
            if (lesson.getVideoId() != null) {
                presentVideoIds.add(lesson.getVideoId());
                if (lesson.getSourceType() == null || "SYSTEM".equalsIgnoreCase(lesson.getSourceType())) {
                    systemLessonByVideoId.putIfAbsent(lesson.getVideoId(), lesson);
                }
            }
        }

        for (LessonSeed seed : LessonContentSeedCatalog.newExpandedLessons()) {
            if (!presentVideoIds.contains(seed.videoId())) {
                Lesson lesson = new Lesson();
                lesson.setTitle(seed.title());
                lesson.setDescription(seed.description());
                lesson.setYoutubeUrl(seed.youtubeUrl());
                lesson.setVideoId(seed.videoId());
                lesson.setLevel(seed.level());
                lesson.setCategory(seed.category());
                lesson.setCreatedAt(LocalDateTime.now());
                Lesson saved = lessonRepository.save(lesson);
                saveSeedSentences(saved, seed.sentences());
                presentVideoIds.add(seed.videoId());
                log.info("Seeded new lesson '{}' [{}]", saved.getTitle(), saved.getLevel());
            } else {
                Lesson existing = systemLessonByVideoId.get(seed.videoId());
                if (existing != null) {
                    List<Sentence> currentSentences = sentenceRepository.findByLesson_IdOrderByOrderIndexAsc(existing.getId());
                    upgradePlaceholderSentencesInPlace(existing, currentSentences, seed.sentences());
                }
            }
        }
    }

    private void upgradePlaceholderSentencesInPlace(
            Lesson lesson,
            List<Sentence> existingSentences,
            List<SentenceSeed> realSeeds
    ) {
        if (realSeeds == null || realSeeds.isEmpty()) {
            return;
        }
        // Only upgrade legacy placeholder seeds (<= 10 sentences) when real synced seeds have more lines
        if (existingSentences.size() > 10 || realSeeds.size() <= existingSentences.size()) {
            return;
        }

        List<Sentence> toSave = new ArrayList<>(realSeeds.size());
        for (int i = 0; i < realSeeds.size(); i++) {
            SentenceSeed seed = realSeeds.get(i);
            Sentence entity = (i < existingSentences.size())
                    ? existingSentences.get(i)
                    : Sentence.builder().lesson(lesson).build();
            entity.setContent(seed.content());
            entity.setStartTime(seed.startTime());
            entity.setEndTime(seed.endTime());
            entity.setOrderIndex(i);
            entity.setIpa(seed.ipa());
            entity.setTranslation(seed.translation());
            toSave.add(entity);
        }
        sentenceRepository.saveAll(toSave);
        log.info("Upgraded placeholder script in-place for lesson id={} ({}) -> {} real sentences",
                lesson.getId(), lesson.getVideoId(), realSeeds.size());
    }

    private void cleanLegacyAccessibilityTimestampsInDb() {
        List<Sentence> allSentences = sentenceRepository.findAll();
        List<Sentence> modified = new ArrayList<>();
        for (Sentence s : allSentences) {
            if (s.getContent() == null) {
                continue;
            }
            String cleaned = CloudLessonWorker.stripAccessibilityTimestampPrefix(s.getContent());
            if (!cleaned.isEmpty() && !cleaned.equals(s.getContent())) {
                s.setContent(cleaned);
                modified.add(s);
            }
        }
        if (!modified.isEmpty()) {
            sentenceRepository.saveAll(modified);
            log.info("Cleaned legacy YouTube accessibility timestamp prefixes from {} existing sentences.", modified.size());
        }
    }

    private Optional<Lesson> findReplacementTarget(List<Lesson> existingLessons, LessonSeed replacement) {
        // 1. Prefer exact legacy Lesson ID match (1L, 2L, 6L)
        if (replacement.targetLegacyId() != null) {
            for (Lesson l : existingLessons) {
                if (replacement.targetLegacyId().equals(l.getId())) {
                    return Optional.of(l);
                }
            }
        }
        // 2. For duplicate #6 (`yHNOHXFbP78` with <= 10 sentences), skip the real 102-sentence ID=7 lesson
        if ("yHNOHXFbP78".equals(replacement.legacyVideoIdToReplace())) {
            for (Lesson l : existingLessons) {
                if ("yHNOHXFbP78".equals(l.getVideoId())
                        && sentenceRepository.findByLesson_IdOrderByOrderIndexAsc(l.getId()).size() <= 10) {
                    return Optional.of(l);
                }
            }
        }
        // 3. Fallback by legacy broken videoId or new videoId still carrying <= 10 placeholder sentences
        return existingLessons.stream()
                .filter(l -> replacement.legacyVideoIdToReplace().equals(l.getVideoId())
                        || (replacement.videoId().equals(l.getVideoId())
                                && sentenceRepository.findByLesson_IdOrderByOrderIndexAsc(l.getId()).size() <= 10))
                .findFirst();
    }

    private void saveSeedSentences(Lesson lesson, List<SentenceSeed> seeds) {
        List<Sentence> entities = new ArrayList<>();
        for (int i = 0; i < seeds.size(); i++) {
            SentenceSeed s = seeds.get(i);
            entities.add(Sentence.builder()
                    .lesson(lesson)
                    .content(s.content())
                    .startTime(s.startTime())
                    .endTime(s.endTime())
                    .orderIndex(i)
                    .ipa(s.ipa())
                    .translation(s.translation())
                    .build());
        }
        sentenceRepository.saveAll(entities);
    }

    private void expandTopicsAndVocabulary() {
        List<Topic> existingTopics = topicRepository.findAll();
        Map<String, Topic> topicByNameLower = new HashMap<>();
        for (Topic t : existingTopics) {
            if (t.getName() != null) {
                topicByNameLower.put(t.getName().trim().toLowerCase(), t);
            }
        }

        int insertedWords = 0;
        for (TopicSeed topicSeed : VocabularySeedCatalog.allTopics()) {
            Topic topic = topicByNameLower.get(topicSeed.name().trim().toLowerCase());
            if (topic == null) {
                topic = new Topic();
                topic.setName(topicSeed.name());
                topic.setDescription(topicSeed.description());
                topic.setIcon(topicSeed.icon());
                topic = topicRepository.save(topic);
                topicByNameLower.put(topicSeed.name().trim().toLowerCase(), topic);
                log.info("Created new vocabulary topic '{}'", topic.getName());
            } else if (!topicSeed.description().equals(topic.getDescription())) {
                topic.setDescription(topicSeed.description());
                topic = topicRepository.save(topic);
            }

            List<Vocabulary> existingVocabs = vocabularyRepository.findByTopic_Id(topic.getId());
            Set<String> existingWordKeys = new HashSet<>();
            for (Vocabulary v : existingVocabs) {
                if (v.getWord() != null) {
                    existingWordKeys.add(v.getWord().trim().toLowerCase());
                }
            }

            List<Vocabulary> toInsert = new ArrayList<>();
            for (WordSeed ws : topicSeed.words()) {
                String key = ws.word().trim().toLowerCase();
                if (!existingWordKeys.contains(key)) {
                    Vocabulary vocab = new Vocabulary();
                    vocab.setTopic(topic);
                    vocab.setWord(ws.word());
                    vocab.setIpa(ws.ipa());
                    vocab.setTranslation(ws.translation());
                    vocab.setExample(ws.example());
                    vocab.setExampleTranslation(ws.exampleTranslation());
                    toInsert.add(vocab);
                    existingWordKeys.add(key);
                }
            }
            if (!toInsert.isEmpty()) {
                vocabularyRepository.saveAll(toInsert);
                insertedWords += toInsert.size();
            }
        }
        if (insertedWords > 0) {
            log.info("Inserted {} curated vocabulary entries across {} topics.", insertedWords, topicByNameLower.size());
        }
    }

    private void seedDemoAccountAndHistory() {
        User demoUser = userRepository.findByUsername("demo_student").orElseGet(() -> {
            User u = new User();
            u.setUsername("demo_student");
            u.setEmail("demo@englishmaster.app");
            u.setPassword(passwordEncoder.encode("Demo@2026"));
            u.setRole("USER");
            u.setIsActive(true);
            u.setBio("Cloud Computing student practicing daily English shadowing & pronunciation.");
            u.setDailyGoal(10);
            u.setCoverUrl("preset:coral-editorial");
            return userRepository.save(u);
        });

        // Seed rich analytics & personal deck for demo_student and primary reviewer Gmail account
        seedRichAnalyticsForUser(demoUser);

        userRepository.findByEmail("vothanhlong1704@gmail.com")
                .or(() -> userRepository.findByUsername("vothanhlong1704@gmail.com"))
                .ifPresent(this::seedRichAnalyticsForUser);
    }

    private void seedRichAnalyticsForUser(User targetUser) {
        if (targetUser == null) {
            return;
        }
        boolean profilePatched = false;
        if (targetUser.getCoverUrl() == null || targetUser.getCoverUrl().isBlank()) {
            targetUser.setCoverUrl("preset:coral-editorial");
            profilePatched = true;
        }
        if (targetUser.getBio() == null || targetUser.getBio().isBlank()) {
            targetUser.setBio("Cloud Computing student practicing daily English shadowing & pronunciation.");
            profilePatched = true;
        }
        if (targetUser.getDailyGoal() == null) {
            targetUser.setDailyGoal(10);
            profilePatched = true;
        }
        if (profilePatched) {
            targetUser = userRepository.save(targetUser);
        }

        // Seed 14 evaluation records spanning the last 7 days if user has no history yet
        if (evaluationRepository.findByUserIdOrderByCreatedAtDesc(targetUser.getId()).isEmpty()) {
            List<Sentence> allSentences = sentenceRepository.findAll();
            if (!allSentences.isEmpty()) {
                double[] scores = {64.0, 68.5, 72.0, 71.0, 76.5, 79.0, 82.5, 81.0, 85.0, 88.5, 86.0, 91.0, 93.5, 95.0};
                int[] daysAgo = {6, 6, 5, 5, 4, 4, 3, 2, 2, 1, 1, 1, 0, 0};
                int[] hoursOffset = {9, 19, 10, 21, 8, 20, 15, 9, 18, 10, 14, 20, 8, 11};

                List<Evaluation> evaluations = new ArrayList<>();
                for (int i = 0; i < scores.length; i++) {
                    Sentence sentence = allSentences.get((i * 7) % allSentences.size());
                    Evaluation ev = new Evaluation();
                    ev.setUser(targetUser);
                    ev.setSentence(sentence);
                    ev.setExpectedTextSnapshot(sentence.getContent());
                    ev.setTranscript(buildDemoTranscript(sentence.getContent(), scores[i]));
                    ev.setScore(scores[i]);
                    ev.setMistakes(buildDemoMistakesJson(sentence.getContent(), scores[i]));
                    ev.setProviderUsed(i % 4 == 0 ? "render-whisper" : "groq-cloud-whisper");
                    ev.setLatencyMs(i % 4 == 0 ? 1840L : 920L + (i * 45L));
                    ev.setCreatedAt(LocalDateTime.now().minusDays(daysAgo[i]).withHour(hoursOffset[i]).withMinute((i * 11) % 55));
                    evaluations.add(ev);
                }
                evaluationRepository.saveAll(evaluations);
                log.info("Seeded {} demo evaluation records for user {}.", evaluations.size(), targetUser.getUsername());
            }
        }

        // Seed 8 saved personal words if empty
        if (userVocabularyRepository.findByUserIdOrderByCreatedAtDesc(targetUser.getId()).isEmpty()) {
            List<WordSeed> demoSaved = List.of(
                    new WordSeed("articulate", "/ɑːrˈtɪk.jə.leɪt/", "diễn đạt rõ ràng", "Slow pacing helps you articulate every ending sound.", ""),
                    new WordSeed("latency", "/ˈleɪ.tən.si/", "độ trễ", "Low network latency makes voice feedback feel instant.", ""),
                    new WordSeed("deployment", "/dɪˈplɔɪ.mənt/", "sự triển khai hệ thống", "Automated deployment reduces manual release errors.", ""),
                    new WordSeed("collaborate", "/kəˈlæb.ə.reɪt/", "hợp tác", "Designers and engineers collaborate daily on the sprint.", ""),
                    new WordSeed("itinerary", "/aɪˈtɪn.ər.er.i/", "lịch trình chuyến đi", "Let's save a digital copy of our travel itinerary.", ""),
                    new WordSeed("milestone", "/ˈmaɪl.stoʊn/", "cột mốc quan trọng", "Passing production testing is our next key milestone.", ""),
                    new WordSeed("resilient", "/rɪˈzɪl.i.ənt/", "kiên cường, dẻo dai", "Healthy habits build a resilient mind and body.", ""),
                    new WordSeed("break the ice", "/breɪk ði aɪs/", "phá vỡ sự ngại ngùng", "A light joke helped break the ice at the workshop.", "")
            );
            List<UserVocabulary> deck = new ArrayList<>();
            for (WordSeed ws : demoSaved) {
                UserVocabulary uv = new UserVocabulary();
                uv.setUser(targetUser);
                uv.setWord(ws.word());
                uv.setIpa(ws.ipa());
                uv.setTranslation(ws.translation());
                uv.setExample(ws.example());
                deck.add(uv);
            }
            userVocabularyRepository.saveAll(deck);
            log.info("Seeded {} personal deck words for user {}.", deck.size(), targetUser.getUsername());
        }
    }

    private String buildDemoTranscript(String content, double score) {
        if (content == null) return "";
        String[] words = content.replaceAll("[^a-zA-Z0-9'\\s]", "").trim().split("\\s+");
        if (score >= 88 || words.length < 3) {
            return content;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            if (i > 0) sb.append(' ');
            if (i == words.length / 2 && score < 75) {
                sb.append("uh");
            } else {
                sb.append(words[i]);
            }
        }
        return sb.toString();
    }

    private String buildDemoMistakesJson(String content, double score) {
        Map<String, Object> payload = new HashMap<>();
        if (content == null) {
            payload.put("word_analysis", List.of());
            payload.put("extra_words", List.of());
            return gson.toJson(payload);
        }
        String[] words = content.replaceAll("[^a-zA-Z0-9'\\s]", "").trim().split("\\s+");
        List<Map<String, String>> items = new ArrayList<>();
        int errorIdx = score >= 88 ? -1 : (words.length / 2);
        int secondErrorIdx = score < 72 && words.length > 4 ? 1 : -1;

        for (int i = 0; i < words.length; i++) {
            Map<String, String> entry = new HashMap<>();
            entry.put("word", words[i]);
            if (i == errorIdx || i == secondErrorIdx) {
                entry.put("status", score < 70 ? "missing" : "wrong");
                entry.put("expected", words[i]);
                entry.put("actual", score < 70 ? "" : "uh");
            } else {
                entry.put("status", "correct");
            }
            items.add(entry);
        }
        payload.put("word_analysis", items);
        payload.put("extra_words", List.of());
        return gson.toJson(payload);
    }
}
