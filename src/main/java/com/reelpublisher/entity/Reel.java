package com.reelpublisher.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reels", indexes = {
    @Index(name = "idx_reels_status", columnList = "status"),
    @Index(name = "idx_reels_created_at", columnList = "createdAt")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 500)
    private String topic;

    @Column(nullable = false, length = 100)
    private String style;

    @Column(nullable = false)
    private Integer duration;

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String status = ReelStatus.PENDING;

    @Builder.Default
    private Integer progress = 0;

    @Column(length = 100)
    private String currentStep;

    @Column(length = 500)
    private String videoUrl;

    @Column(length = 500)
    private String thumbnailUrl;

    @Column(name = "file_size_mb")
    private Double fileSizeMb;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    private LocalDateTime completedAt;

    @PrePersist
    protected void onCreate() {
        if (status == null) {
            status = ReelStatus.PENDING;
        }
        if (progress == null) {
            progress = 0;
        }
    }
}