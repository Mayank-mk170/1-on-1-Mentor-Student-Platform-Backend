
package com.mentorplatform.controller;

import com.mentorplatform.dto.request.ChatMessageRequest;
import com.mentorplatform.dto.response.ChatHistoryResponse;
import com.mentorplatform.dto.response.ChatMessageResponse;
import com.mentorplatform.service.ChatService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;
import java.util.UUID;

@Controller
@RequestMapping("/api/sessions")
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(
            ChatService chatService,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    // ==========================================
    // SEND REAL-TIME CHAT MESSAGE
    // ==========================================

    @MessageMapping("/chat")
    public void sendMessage(
            @Valid @Payload ChatMessageRequest request,
            Principal principal
    ) {

        if (principal == null) {
            throw new AccessDeniedException(
                    "Authentication required"
            );
        }

        ChatMessageResponse response =
                chatService.sendMessage(
                        principal.getName(),
                        request
                );

        String destination =
                "/topic/session/"
                        + response.sessionId()
                        + "/chat";

        messagingTemplate.convertAndSend(
                destination,
                response
        );
    }

    // ==========================================
    // GET CHAT HISTORY
    // ==========================================

    @GetMapping("/{sessionId}/chat")
    public ResponseEntity<ChatHistoryResponse> getChatHistory(
            @PathVariable UUID sessionId,
            Principal principal
    ) {

        if (principal == null) {
            throw new AccessDeniedException(
                    "Authentication required"
            );
        }

        ChatHistoryResponse response =
                chatService.getChatHistory(
                        principal.getName(),
                        sessionId
                );

        return ResponseEntity.ok(response);
    }
}
