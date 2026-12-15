package com.example.backend_core.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "lesson_ingest_job")
public class LessonIngestJob {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "youtube_url", nullable = false)
    private String youtubeUrl;

    @Column(name = "video_id", nullable = false, length = 32)
    private String videoId;

    private String title;

    @Column(length = 20)
    private String visibility;

    @Column(length = 10)
    private String level;

    @Column(length = 80)
    private String category;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "progress_percent")
    private int progressPercent;

    @Column(name = "cache_hit")
    private boolean cacheHit;

    @Column(name = "total_sentences")
    private int totalSentences;

    @Column(name = "lesson_id")
    private Long lessonId;

    @Column(name = "media_type", length = 30)
    private String mediaType;

    @Column(name = "media_url", columnDefinition = "TEXT")
    private String mediaUrl;

    @Column(name = "thumbnail_url", columnDefinition = "TEXT")
    private String thumbnailUrl;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

