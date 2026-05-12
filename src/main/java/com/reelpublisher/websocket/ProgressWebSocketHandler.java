package com.reelpublisher.websocket;

import com.reelpublisher.entity.Reel;
import com.reelpublisher.entity.ReelStatus;
import com.reelpublisher.repository.ReelRepository;
import com.reelpublisher.service.ReelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ProgressWebSocketHandler {

    private final SimpMessagingTemplate messagingTemplate;
    private final ReelService reelService;
    private final ReelRepository reelRepository;

    @MessageMapping("/reels/{reelId}/subscribe")
    @SendTo("/topic/reels/{reelId}")
    public ProgressMessage subscribeToReel(@DestinationVariable UUID reelId) {
        log.info("Client subscribed to reel: {}", reelId);
        return ProgressMessage.builder()
                .type("status")
                .reelId(reelId.toString())
                .status("connected")
                .message("Connected to progress updates")
                .timestamp(LocalDateTime.now())
                .build();
    }

    public void sendProgress(UUID reelId, int progress, String currentStep, String message) {
        ProgressMessage update = ProgressMessage.builder()
                .type("progress")
                .reelId(reelId.toString())
                .status("processing")
                .progress(progress)
                .currentStep(currentStep)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();

        messagingTemplate.convertAndSend("/topic/reels/" + reelId, update);
        log.debug("Sent progress update for reel {}: {}% - {}", reelId, progress, message);
    }

    public void sendCompletion(UUID reelId, String videoUrl, String thumbnailUrl, long generationTimeSeconds) {
        ProgressMessage completion = ProgressMessage.builder()
                .type("completed")
                .reelId(reelId.toString())
                .status("completed")
                .progress(100)
                .message("Reel generation completed")
                .videoUrl(videoUrl)
                .thumbnailUrl(thumbnailUrl)
                .generationTimeSeconds(generationTimeSeconds)
                .timestamp(LocalDateTime.now())
                .build();

        messagingTemplate.convertAndSend("/topic/reels/" + reelId, completion);
        log.info("Sent completion update for reel: {}", reelId);
    }

    public void sendError(UUID reelId, String errorCode, String errorMessage) {
        ProgressMessage error = ProgressMessage.builder()
                .type("error")
                .reelId(reelId.toString())
                .status("failed")
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .timestamp(LocalDateTime.now())
                .build();

        messagingTemplate.convertAndSend("/topic/reels/" + reelId, error);
        log.error("Sent error update for reel {}: {} - {}", reelId, errorCode, errorMessage);
    }
}