package com.example.backend_core.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.backend_core.model.Evaluation;

public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {
    List<Evaluation> findByUserIdOrderByCreatedAtDesc(Long userId);
    void deleteBySentence_IdIn(List<Long> sentenceIds);

    @Query(value = """
            SELECT
                LOWER(REGEXP_REPLACE(elem->>'word', '[^a-zA-Z0-9'']', '', 'g')) AS clean_word,
                COUNT(*) AS error_count,
                ROUND(AVG(e.score)::numeric, 1) AS avg_sentence_score,
                MAX(e.created_at) AS last_missed_at
            FROM evaluation e
            CROSS JOIN LATERAL jsonb_array_elements(
                CASE
                    WHEN jsonb_typeof(e.mistakes) = 'object' AND jsonb_typeof(e.mistakes->'word_analysis') = 'array'
                        THEN e.mistakes->'word_analysis'
                    WHEN jsonb_typeof(e.mistakes) = 'array'
                        THEN e.mistakes
                    ELSE '[]'::jsonb
                END
            ) AS elem
            WHERE e.user_id = :userId
              AND elem->>'status' IN ('wrong', 'missing')
              AND LENGTH(REGEXP_REPLACE(elem->>'word', '[^a-zA-Z0-9'']', '', 'g')) >= 2
            GROUP BY clean_word
            ORDER BY error_count DESC, last_missed_at DESC
            LIMIT 12
            """, nativeQuery = true)
    List<Object[]> findTopWeakWordsJsonb(@Param("userId") Long userId);
}