
package com.mentorplatform.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record CreateSessionRequest(

        @NotNull(message = "Mentor ID is required")
        UUID mentorId,

        @NotBlank(message = "Session title is required")
        @Size(max = 150, message = "Title cannot exceed 150 characters")
        String title,

        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description,

        @NotNull(message = "Start time is required")
        @Future(message = "Session start time must be in the future")
        Instant startAt,

        @NotNull(message = "End time is required")
        @Future(message = "Session end time must be in the future")
        Instant endAt

) {
}
