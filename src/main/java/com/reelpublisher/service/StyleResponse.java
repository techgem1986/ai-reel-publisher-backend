package com.reelpublisher.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StyleResponse {
    private String id;
    private String name;
    private String displayName;
    private String description;
    private Boolean isActive;
    private Integer generationTimeEstimateSeconds;
}