
package com.mentorplatform.dto.websocket;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CodeMessage(

        @NotNull(message = "Session ID is required")
        UUID sessionId,

        @NotNull(message = "Code content is required")
        String code

) {
}
