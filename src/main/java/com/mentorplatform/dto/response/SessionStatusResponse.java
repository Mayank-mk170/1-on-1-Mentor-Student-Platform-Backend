
package com.mentorplatform.dto.response;

import com.mentorplatform.enums.SessionStatus;

import java.util.UUID;

public record SessionStatusResponse(

        String message,
        UUID sessionId,
        SessionStatus status

) {
}
