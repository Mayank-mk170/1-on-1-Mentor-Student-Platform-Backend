
package com.mentorplatform.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MentorProfileResponse(

        UUID id,
        UUID userId,
        String fullName,
        String email,
        String bio,
        String expertise,
        Integer yearsExperience,
        BigDecimal hourlyRate,
        String profilePicture,
        Instant createdAt,
        Instant updatedAt

) {
}
