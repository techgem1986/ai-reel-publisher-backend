package com.reelpublisher.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReelGenerateRequest {

    @NotBlank(message = "Topic is required")
    @Size(min = 5, max = 500, message = "Topic must be between 5 and 500 characters")
    private String topic;

    @NotBlank(message = "Style is required")
    private String style;

    @NotNull(message = "Duration is required")
    @Min(value = 30, message = "Duration must be 30 seconds")
    @Max(value = 60, message = "Duration must be 30 or 60 seconds")
    @Builder.Default
    private Integer duration = 30;

    @Size(max = 255, message = "Title must be at most 255 characters")
    private String title;
}