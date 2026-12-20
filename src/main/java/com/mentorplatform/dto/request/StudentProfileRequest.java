
package com.mentorplatform.dto.request;

import jakarta.validation.constraints.Size;

public record StudentProfileRequest(

        @Size(max = 1000, message = "Bio cannot exceed 1000 characters")
        String bio,

        @Size(max = 500, message = "Interests cannot exceed 500 characters")
        String interests,

        @Size(max = 2000, message = "Learning goals cannot exceed 2000 characters")
        String learningGoals,

        @Size(max = 50, message = "Skill level cannot exceed 50 characters")
        String skillLevel,

        @Size(max = 500, message = "Profile picture URL is too long")
        String profilePicture

) {
}
