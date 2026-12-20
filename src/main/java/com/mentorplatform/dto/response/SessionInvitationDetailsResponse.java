
package com.mentorplatform.dto.response;

import java.time.Instant;
import java.util.UUID;

public record SessionInvitationDetailsResponse(

        UUID sessionId,

        String mentorName,

        String title,

        String description,

        Instant startAt,

        Instant endAt,

        Instant invitationExpiresAt

) {
}
