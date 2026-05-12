package com.reelpublisher.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgressMessage {
    private String type;
    private String reelId;
    private String status;
    private Integer progress;
    private String currentStep;
    private Integer stepProgress;
    private String message;
    private Long estimatedTimeRemainingSec;
    private String videoUrl;
    private String thumbnailUrl;
    private Long generationTimeSeconds;
    private Double fileSizeMb;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime timestamp;
}