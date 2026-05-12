package com.reelpublisher.service;

import com.reelpublisher.entity.ReelStyle;
import com.reelpublisher.repository.ReelStyleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StyleService {

    private final ReelStyleRepository reelStyleRepository;

    @Transactional(readOnly = true)
    public List<StyleResponse> getActiveStyles() {
        return reelStyleRepository.findByIsActiveTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private StyleResponse mapToResponse(ReelStyle style) {
        return StyleResponse.builder()
                .id(style.getId().toString())
                .name(style.getName())
                .displayName(capitalize(style.getName()))
                .description(style.getDescription())
                .isActive(style.getIsActive())
                .generationTimeEstimateSeconds(style.getGenerationTimeEstimateSeconds())
                .build();
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }
}