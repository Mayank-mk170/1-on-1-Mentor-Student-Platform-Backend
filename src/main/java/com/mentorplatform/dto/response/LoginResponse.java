package com.mentorplatform.dto.response;

import com.mentorplatform.enums.UserRole;
import java.util.UUID;

public record LoginResponse(

        String message,
        UUID id,
        String token,
        String email,
        UserRole role

) {
}