
package com.mentorplatform.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateMentorSessionRequest(

        @NotBlank(message = "Session title is required")
        @Size(max = 150, message = "Title cannot exceed 150 characters")
        String title,

        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description,

        @NotBlank(message = "Student email is required")
        @Email(message = "Please enter a valid student email")
        @Size(max = 254, message = "Email cannot exceed 254 characters")
        String studentEmail

//        @NotNull(message = "Start time is required")
//        @Future(message = "Session start time must be in the future")
//        Instant startAt,
//
//        @NotNull(message = "End time is required")
//        @Future(message = "Session end time must be in the future")
//        Instant endAt

) {}
