
package com.mentorplatform.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AcceptSessionInvitationRequest(

        @NotBlank(message = "Invitation token is required")
        @Size(max = 100, message = "Invalid invitation token")
        String invitationToken

) {
}
