
package com.mentorplatform.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record ScheduleSessionRequest(

        @NotNull(message = "Session start time is required")
        Instant startAt,

        @NotNull(message = "Session end time is required")
        Instant endAt

) {
}
