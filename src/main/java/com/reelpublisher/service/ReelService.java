package com.reelpublisher.service;

import com.reelpublisher.dto.*;
import com.reelpublisher.entity.Reel;
import com.reelpublisher.entity.ReelStatus;
import com.reelpublisher.entity.ReelStyle;
import com.reelpublisher.exception.ConflictException;
import com.reelpublisher.exception.InvalidRequestException;
import com.reelpublisher.exception.ResourceNotFoundException;
import com.reelpublisher.repository.ReelRepository;
import com.reelpublisher.repository.ReelStyleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReelService {

    private final ReelRepository reelRepository;
    private final ReelStyleRepository reelStyleRepository;

    @Transactional
    public ReelResponse generateReel(ReelGenerateRequest request) {
        log.info("Generating reel for topic: {}, style: {}", request.getTopic(), request.getStyle());

        // Validate style exists
        ReelStyle style = reelStyleRepository.findByName(request.getStyle())
                .orElseThrow(() -> new InvalidRequestException("Invalid style: " + request.getStyle()));

        if (!style.getIsActive()) {
            throw new InvalidRequestException("Style '" + request.getStyle() + "' is not available");
        }

        // Create reel record
        String title = request.getTitle() != null ? request.getTitle() :
                generateDefaultTitle(request.getTopic(), request.getStyle());

        Reel reel = Reel.builder()
                .title(title)
                .topic(request.getTopic())
                .style(request.getStyle())
                .duration(request.getDuration())
                .status(ReelStatus.PENDING)
                .progress(0)
                .currentStep("pending")
                .build();

        reel = reelRepository.save(reel);
        log.info("Reel created with id: {}", reel.getId());

        return mapToResponse(reel);
    }

    @Transactional(readOnly = true)
    public ReelResponse getReel(UUID reelId) {
        Reel reel = reelRepository.findById(reelId)
                .orElseThrow(() -> new ResourceNotFoundException("Reel", reelId.toString()));
        return mapToResponse(reel);
    }

    @Transactional(readOnly = true)
    public ReelListResponse listReels(int page, int pageSize, String status, String sortBy, String sortOrder) {
        Sort sort;
        if ("asc".equalsIgnoreCase(sortOrder)) {
            sort = Sort.by(sortBy != null ? sortBy : "createdAt").ascending();
        } else {
            sort = Sort.by(sortBy != null ? sortBy : "createdAt").descending();
        }

        Pageable pageable = PageRequest.of(page - 1, pageSize, sort);
        Page<Reel> reelPage;

        if (status != null && !status.isEmpty()) {
            reelPage = reelRepository.findByStatus(status, pageable);
        } else {
            reelPage = reelRepository.findAll(pageable);
        }

        List<ReelResponse> reels = reelPage.getContent().stream()
                .map(this::mapToListResponse)
                .collect(Collectors.toList());

        Pagination pagination = Pagination.builder()
                .total(reelPage.getTotalElements())
                .page(page)
                .pageSize(pageSize)
                .totalPages(reelPage.getTotalPages())
                .build();

        return ReelListResponse.builder()
                .reels(reels)
                .pagination(pagination)
                .build();
    }

    @Transactional
    public void deleteReel(UUID reelId) {
        Reel reel = reelRepository.findById(reelId)
                .orElseThrow(() -> new ResourceNotFoundException("Reel", reelId.toString()));

        if (ReelStatus.PROCESSING.equals(reel.getStatus())) {
            throw new ConflictException("Cannot delete reel that is currently processing");
        }

        reelRepository.delete(reel);
        log.info("Deleted reel: {}", reelId);
    }

    @Transactional
    public ReelResponse cancelReel(UUID reelId) {
        Reel reel = reelRepository.findById(reelId)
                .orElseThrow(() -> new ResourceNotFoundException("Reel", reelId.toString()));

        if (ReelStatus.COMPLETED.equals(reel.getStatus())) {
            throw new ConflictException("Cannot cancel completed reel");
        }

        reel.setStatus(ReelStatus.CANCELLED);
        reel = reelRepository.save(reel);
        log.info("Cancelled reel: {}", reelId);

        return mapToResponse(reel);
    }

    @Transactional
    public void updateProgress(UUID reelId, int progress, String currentStep, String status) {
        Reel reel = reelRepository.findById(reelId)
                .orElseThrow(() -> new ResourceNotFoundException("Reel", reelId.toString()));

        reel.setProgress(progress);
        reel.setCurrentStep(currentStep);
        reel.setStatus(status);

        if (ReelStatus.COMPLETED.equals(status)) {
            reel.setCompletedAt(LocalDateTime.now());
        }

        reelRepository.save(reel);
    }

    private ReelResponse mapToResponse(Reel reel) {
        ReelResponse.ReelResponseBuilder builder = ReelResponse.builder()
                .id(reel.getId())
                .title(reel.getTitle())
                .topic(reel.getTopic())
                .style(reel.getStyle())
                .duration(reel.getDuration())
                .status(reel.getStatus())
                .progress(reel.getProgress())
                .currentStep(reel.getCurrentStep())
                .videoUrl(reel.getVideoUrl())
                .thumbnailUrl(reel.getThumbnailUrl())
                .fileSizeMb(reel.getFileSizeMb())
                .errorMessage(reel.getErrorMessage())
                .createdAt(reel.getCreatedAt())
                .completedAt(reel.getCompletedAt());

        if (reel.getCreatedAt() != null && reel.getCompletedAt() != null) {
            builder.stats(ReelStats.builder()
                    .generationTimeSeconds(Duration.between(reel.getCreatedAt(), reel.getCompletedAt()).getSeconds())
                    .build());
        }

        return builder.build();
    }

    private ReelResponse mapToListResponse(Reel reel) {
        return ReelResponse.builder()
                .id(reel.getId())
                .title(reel.getTitle())
                .topic(reel.getTopic())
                .style(reel.getStyle())
                .duration(reel.getDuration())
                .status(reel.getStatus())
                .progress(reel.getProgress())
                .thumbnailUrl(reel.getThumbnailUrl())
                .fileSizeMb(reel.getFileSizeMb())
                .createdAt(reel.getCreatedAt())
                .completedAt(reel.getCompletedAt())
                .build();
    }

    private String generateDefaultTitle(String topic, String style) {
        String shortTopic = topic.length() > 40 ? topic.substring(0, 40) + "..." : topic;
        return shortTopic + " (" + style + ")";
    }
}