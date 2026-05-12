package com.reelpublisher.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReelResponse {
    private UUID id;
    private String title;
    private String topic;
    private String style;
    private Integer duration;
    private String status;
    private Integer progress;
    private String currentStep;
    private String videoUrl;
    private String thumbnailUrl;
    private Double fileSizeMb;
    private String errorMessage;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private ReelStats stats;
}