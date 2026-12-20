
package com.mentorplatform.dto.execution;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CodeExecutionRequest(

        @NotBlank(message = "Language is required")
        String language,

        @NotBlank(message = "Code cannot be empty")
        @Size(max = 100000, message = "Code cannot exceed 100 KB")
        String code,

        @Size(max = 100000, message = "Input is too large")
        String input
) {
}
