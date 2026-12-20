
package com.mentorplatform.dto.response;

import java.util.List;
import java.util.UUID;

public record ChatHistoryResponse(

        UUID sessionId,
        List<ChatMessageResponse> messages

) {
}
