package com.reelpublisher.controller;

import com.reelpublisher.dto.ReelGenerateRequest;
import com.reelpublisher.dto.ReelListResponse;
import com.reelpublisher.dto.ReelResponse;
import com.reelpublisher.service.ReelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/reels")
@RequiredArgsConstructor
public class ReelController {

    private final ReelService reelService;

    @PostMapping("/generate")
    public ResponseEntity<ReelResponse> generateReel(@Valid @RequestBody ReelGenerateRequest request) {
        log.info("POST /api/v1/reels/generate - topic: {}, style: {}", request.getTopic(), request.getStyle());
        ReelResponse response = reelService.generateReel(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{reelId}")
    public ResponseEntity<ReelResponse> getReel(@PathVariable UUID reelId) {
        log.info("GET /api/v1/reels/{}", reelId);
        ReelResponse response = reelService.getReel(reelId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ReelListResponse> listReels(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder) {
        log.info("GET /api/v1/reels - page: {}, pageSize: {}, status: {}", page, pageSize, status);
        ReelListResponse response = reelService.listReels(page, pageSize, status, sortBy, sortOrder);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{reelId}/download")
    public ResponseEntity<Void> downloadReel(@PathVariable UUID reelId) {
        log.info("GET /api/v1/reels/{}/download", reelId);
        // Placeholder - will be implemented with actual file serving
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{reelId}/thumbnail")
    public ResponseEntity<Void> getThumbnail(@PathVariable UUID reelId) {
        log.info("GET /api/v1/reels/{}/thumbnail", reelId);
        // Placeholder - will be implemented with actual file serving
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/{reelId}")
    public ResponseEntity<Void> deleteReel(@PathVariable UUID reelId) {
        log.info("DELETE /api/v1/reels/{}", reelId);
        reelService.deleteReel(reelId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{reelId}/cancel")
    public ResponseEntity<ReelResponse> cancelReel(@PathVariable UUID reelId) {
        log.info("POST /api/v1/reels/{}/cancel", reelId);
        ReelResponse response = reelService.cancelReel(reelId);
        return ResponseEntity.ok(response);
    }
}