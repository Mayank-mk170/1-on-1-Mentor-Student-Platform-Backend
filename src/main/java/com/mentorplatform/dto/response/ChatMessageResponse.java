
package com.mentorplatform.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ChatMessageResponse(

        UUID id,
        UUID sessionId,
        UUID senderId,
        String senderName,
        String content,
        Instant sentAt

) {
}
