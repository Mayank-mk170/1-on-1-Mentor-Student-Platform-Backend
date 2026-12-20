
package com.mentorplatform.dto.execution;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CodeExecutionResponse(

        String output,
        String error,
        String status,

        @JsonProperty("exit_code")
        Integer exitCode,

        Integer signal,
        boolean truncated,
        String time,
        String total,
        String memory
) {
}
