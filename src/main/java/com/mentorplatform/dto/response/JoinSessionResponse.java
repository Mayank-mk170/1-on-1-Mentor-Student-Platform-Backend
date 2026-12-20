
package com.mentorplatform.dto.response;

import java.util.UUID;

public record JoinSessionResponse(
        String message,
        UUID sessionId,
        String sessionStatus,
        String participantRole,
        String sessionRoom
) {
}
