
package com.mentorplatform.controller;

import com.mentorplatform.dto.websocket.CodeMessage;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class CodeEditorController {

    private final SimpMessagingTemplate messagingTemplate;

    public CodeEditorController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/code")
    public void syncCode(@Payload CodeMessage message) {

        String destination = "/topic/session/" + message.sessionId();

        messagingTemplate.convertAndSend(destination, message);
    }
}
