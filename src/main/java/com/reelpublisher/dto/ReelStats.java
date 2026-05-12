package com.reelpublisher.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReelStats {
    private Long generationTimeSeconds;
    private Long storyGenerationTimeSeconds;
    private Long videoGenerationTimeSeconds;
    private Long editingTimeSeconds;
}