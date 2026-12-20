
package com.mentorplatform.dto.response;

import java.time.Instant;
import java.util.UUID;

public record SessionInvitationResponse(
        String message,
        UUID sessionId,
        String invitationToken,
        String invitationLink,
        Instant invitationExpiresAt
) {}
