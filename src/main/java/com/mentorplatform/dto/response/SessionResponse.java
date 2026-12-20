
package com.mentorplatform.dto.response;

import com.mentorplatform.enums.SessionStatus;

import java.time.Instant;
import java.util.UUID;

public record SessionResponse(

        UUID id,

        UUID mentorId,
        String mentorName,

        // Nullable until a student accepts the invitation
        UUID studentId,
        String studentName,

        String title,
        String description,

        Instant startAt,
        Instant endAt,

        SessionStatus status,

        Instant createdAt,
        Instant updatedAt

) {
}
