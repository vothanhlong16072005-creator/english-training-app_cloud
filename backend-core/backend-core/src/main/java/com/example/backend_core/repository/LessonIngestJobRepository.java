package com.example.backend_core.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend_core.model.LessonIngestJob;

public interface LessonIngestJobRepository extends JpaRepository<LessonIngestJob, String> {
    long countByUserIdAndCacheHitFalseAndCreatedAtAfter(Long userId, LocalDateTime since);
    List<LessonIngestJob> findTop10ByUserIdOrderByCreatedAtDesc(Long userId);
}

