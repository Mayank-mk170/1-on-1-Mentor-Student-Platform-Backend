
package com.mentorplatform.dto.availability;

import jakarta.validation.constraints.NotBlank;

public class MentorTimezoneRequest {

    @NotBlank(message = "Timezone is required")
    private String timezone;

    public MentorTimezoneRequest() {
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }
}
