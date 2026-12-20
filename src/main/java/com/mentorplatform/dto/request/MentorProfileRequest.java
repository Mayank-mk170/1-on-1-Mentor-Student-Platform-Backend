
package com.mentorplatform.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MentorProfileRequest(

        @Size(max = 1000, message = "Bio cannot exceed 1000 characters")
        String bio,

        @Size(max = 500, message = "Expertise cannot exceed 500 characters")
        String expertise,

        @Min(value = 0, message = "Experience cannot be negative")
        Integer yearsExperience,

        @DecimalMin(value = "0.0", message = "Hourly rate cannot be negative")
        BigDecimal hourlyRate,

        @Size(max = 500, message = "Profile picture URL is too long")
        String profilePicture

) {
}
