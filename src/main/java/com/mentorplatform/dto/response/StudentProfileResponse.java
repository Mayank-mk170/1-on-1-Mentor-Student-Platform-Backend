
package com.mentorplatform.dto.response;

import java.time.Instant;
import java.util.UUID;

public record StudentProfileResponse(

        UUID id,
        UUID userId,
        String fullName,
        String email,
        String bio,
        String interests,
        String learningGoals,
        String skillLevel,
        String profilePicture,
        Instant createdAt,
        Instant updatedAt

) {
}
