
package com.mentorplatform.controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class VideoSignalingController {

    private final SimpMessagingTemplate messagingTemplate;

    private static final Set<String> ALLOWED_SIGNAL_TYPES = Set.of(
            "OFFER",
            "ANSWER",
            "ICE_CANDIDATE",
            "END_CALL"
    );

    public VideoSignalingController(
            SimpMessagingTemplate messagingTemplate
    ) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/video/signal")
    public void handleVideoSignal(
            @Payload Map<String, Object> message,
            Principal principal
    ) {

        // Check authenticated user
        if (principal == null) {
            throw new IllegalStateException(
                    "Unauthenticated video signaling request"
            );
        }

        if (message == null) {
            throw new IllegalArgumentException(
                    "Video signal message is required"
            );
        }

        // Read session ID
        Object sessionIdValue = message.get("sessionId");

        if (sessionIdValue == null) {
            throw new IllegalArgumentException(
                    "Session ID is required"
            );
        }

        // Read signal type
        Object typeValue = message.get("type");

        if (typeValue == null) {
            throw new IllegalArgumentException(
                    "Signal type is required"
            );
        }

        UUID sessionId;

        try {
            sessionId = UUID.fromString(
                    sessionIdValue.toString()
            );
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Invalid session ID",
                    exception
            );
        }

        String type = typeValue.toString();

        if (!ALLOWED_SIGNAL_TYPES.contains(type)) {
            throw new IllegalArgumentException(
                    "Invalid video signal type"
            );
        }

        // Copy original signaling message
        Map<String, Object> outgoingMessage =
                new HashMap<>(message);

        // Use authenticated sender identity
        outgoingMessage.put(
                "senderId",
                principal.getName()
        );

        // Build session video topic
        String destination =
                "/topic/session/" + sessionId + "/video";

        // Broadcast to session participants
        Object payload = outgoingMessage;

        messagingTemplate.convertAndSend(
                destination,
                payload
        );
    }
}
