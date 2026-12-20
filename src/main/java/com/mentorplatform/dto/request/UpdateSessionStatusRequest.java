
package com.mentorplatform.dto.request;

import com.mentorplatform.enums.SessionStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateSessionStatusRequest(

        @NotNull(message = "Session status is required")
        SessionStatus status

) {
}
