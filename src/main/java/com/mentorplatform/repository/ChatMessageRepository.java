
package com.mentorplatform.repository;

import com.mentorplatform.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChatMessageRepository
        extends JpaRepository<ChatMessage, UUID> {

    List<ChatMessage> findBySession_IdOrderBySentAtAsc(
            UUID sessionId
    );
}
