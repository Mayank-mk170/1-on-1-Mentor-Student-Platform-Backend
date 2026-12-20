
package com.mentorplatform.dto.response;

import com.mentorplatform.enums.UserRole;

import java.util.UUID;

public record RegisterResponse(

        String message,
        UUID userId,
        String fullName,
        String email,
        UserRole role

) {
}
