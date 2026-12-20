
package com.mentorplatform.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record JoinSessionRequest(

        @NotNull(message = "Session ID is required")
        UUID sessionId

) {
}
