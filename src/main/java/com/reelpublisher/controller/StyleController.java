package com.reelpublisher.controller;

import com.reelpublisher.service.StyleResponse;
import com.reelpublisher.service.StyleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/styles")
@RequiredArgsConstructor
public class StyleController {

    private final StyleService styleService;

    @GetMapping
    public ResponseEntity<List<StyleResponse>> getStyles() {
        log.info("GET /api/v1/styles");
        List<StyleResponse> styles = styleService.getActiveStyles();
        return ResponseEntity.ok(styles);
    }
}