package com.example.backend_core.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.backend_core.model.Lesson;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    @Query("SELECT l FROM Lesson l WHERE l.visibility IS NULL OR l.visibility = 'PUBLIC' ORDER BY l.id ASC")
    List<Lesson> findPublicLessons();

    @Query("SELECT l FROM Lesson l WHERE l.visibility IS NULL OR l.visibility = 'PUBLIC' OR l.ownerId = :userId ORDER BY l.id ASC")
    List<Lesson> findVisibleToUser(@Param("userId") Long userId);

    List<Lesson> findByVideoIdOrderByIdAsc(String videoId);
}