
package com.mentorplatform.controller;

import com.mentorplatform.dto.request.*;

import com.mentorplatform.dto.response.JoinSessionResponse;
import com.mentorplatform.dto.response.SessionInvitationDetailsResponse;
import com.mentorplatform.dto.response.SessionInvitationResponse;
import com.mentorplatform.dto.response.SessionResponse;
import com.mentorplatform.dto.response.SessionStatusResponse;

import com.mentorplatform.service.MentorshipSessionService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
public class MentorshipSessionController {

    private final MentorshipSessionService sessionService;

    public MentorshipSessionController(
            MentorshipSessionService sessionService
    ) {
        this.sessionService = sessionService;
    }

    // ==========================================
    // STUDENT: CREATE SESSION REQUEST
    // ==========================================

    @PostMapping
    public ResponseEntity<SessionResponse> createSession(
            @Valid @RequestBody CreateSessionRequest request,
            Authentication authentication
    ) {
        SessionResponse response = sessionService.createSession(
                authentication.getName(),
                request
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ==========================================
    // MENTOR: CREATE SESSION INVITATION
    // ==========================================

    @PostMapping("/mentor/invitations")
    public ResponseEntity<SessionInvitationResponse> createMentorSession(
            @Valid @RequestBody CreateMentorSessionRequest request,
            Authentication authentication
    ) {
        SessionInvitationResponse response =
                sessionService.createMentorSession(
                        authentication.getName(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ==========================================
    // PUBLIC: GET INVITATION DETAILS
    // ==========================================

    @GetMapping("/invitations/{token}")
    public ResponseEntity<SessionInvitationDetailsResponse>
    getSessionInvitationDetails(
            @PathVariable String token
    ) {
        SessionInvitationDetailsResponse response =
                sessionService.getSessionInvitationDetails(token);

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // STUDENT: ACCEPT INVITATION USING TOKEN
    // ==========================================

    @PostMapping("/invitations/accept")
    public ResponseEntity<SessionStatusResponse> acceptSessionInvitation(
            @Valid @RequestBody AcceptSessionInvitationRequest request,
            Authentication authentication
    ) {
        SessionStatusResponse response =
                sessionService.acceptSessionInvitation(
                        authentication.getName(),
                        request
                );

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // STUDENT: ACCEPT INVITATION FROM DASHBOARD
    // ==========================================

    @PatchMapping("/{sessionId}/invitation/accept")
    public ResponseEntity<SessionStatusResponse>
    acceptSessionInvitationFromDashboard(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        SessionStatusResponse response =
                sessionService.acceptSessionInvitation(
                        authentication.getName(),
                        sessionId
                );

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // STUDENT: DECLINE INVITATION FROM DASHBOARD
    // ==========================================

    @PatchMapping("/{sessionId}/invitation/decline")
    public ResponseEntity<SessionStatusResponse>
    declineSessionInvitation(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        SessionStatusResponse response =
                sessionService.declineSessionInvitation(
                        authentication.getName(),
                        sessionId
                );

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // MENTOR: APPROVE OR REJECT SESSION
    // ==========================================

    @PatchMapping("/{sessionId}/status")
    public ResponseEntity<SessionStatusResponse> updateSessionStatus(
            @PathVariable UUID sessionId,
            @Valid @RequestBody UpdateSessionStatusRequest request,
            Authentication authentication
    ) {
        SessionStatusResponse response =
                sessionService.updateSessionStatus(
                        authentication.getName(),
                        sessionId,
                        request
                );

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // STUDENT: CANCEL SESSION
    // ==========================================

    @PatchMapping("/{sessionId}/cancel")
    public ResponseEntity<SessionStatusResponse> cancelSession(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        SessionStatusResponse response =
                sessionService.cancelSession(
                        authentication.getName(),
                        sessionId
                );

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // MENTOR / STUDENT: GET SESSION DETAILS
    // ==========================================

    @GetMapping("/{sessionId}")
    public ResponseEntity<SessionResponse> getSessionDetails(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        SessionResponse response =
                sessionService.getSessionDetails(
                        authentication.getName(),
                        sessionId
                );

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // STUDENT: GET MY SESSIONS
    // ==========================================

    @GetMapping("/my")
    public ResponseEntity<Page<SessionResponse>> getStudentSessions(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<SessionResponse> sessions =
                sessionService.getStudentSessions(
                        authentication.getName(),
                        PageRequest.of(
                                page,
                                size,
                                Sort.by("startAt").descending()
                        )
                );

        return ResponseEntity.ok(sessions);
    }

    // ==========================================
    // MENTOR: GET MY SESSIONS
    // ==========================================

    @GetMapping("/mentor")
    public ResponseEntity<Page<SessionResponse>> getMentorSessions(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<SessionResponse> sessions =
                sessionService.getMentorSessions(
                        authentication.getName(),
                        PageRequest.of(
                                page,
                                size,
                                Sort.by("startAt").descending()
                        )
                );

        return ResponseEntity.ok(sessions);
    }

    // ==========================================
    // MENTOR / STUDENT: JOIN SESSION
    // ==========================================

    @PostMapping("/join")
    public ResponseEntity<JoinSessionResponse> joinSession(
            @Valid @RequestBody JoinSessionRequest request,
            Authentication authentication
    ) {
        JoinSessionResponse response =
                sessionService.joinSession(
                        authentication.getName(),
                        request.sessionId()
                );

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // MENTOR: START SESSION
    // ==========================================

    @PostMapping("/{sessionId}/start")
    public ResponseEntity<SessionStatusResponse> startSession(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        SessionStatusResponse response =
                sessionService.startSession(
                        authentication.getName(),
                        sessionId
                );

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // MENTOR: END SESSION
    // ==========================================

    @PostMapping("/{sessionId}/end")
    public ResponseEntity<SessionStatusResponse> endSession(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        SessionStatusResponse response =
                sessionService.endSession(
                        authentication.getName(),
                        sessionId
                );

        return ResponseEntity.ok(response);
    }

    // ==========================================
// MENTOR: SCHEDULE ACCEPTED INVITATION
// ==========================================

    @PatchMapping("/{sessionId}/schedule")
    public ResponseEntity<SessionResponse> scheduleAcceptedInvitation(
            @PathVariable UUID sessionId,
            @Valid @RequestBody ScheduleSessionRequest request,
            Authentication authentication
    ) {
        SessionResponse response =
                sessionService.scheduleAcceptedInvitation(
                        authentication.getName(),
                        sessionId,
                        request
                );

        return ResponseEntity.ok(response);
    }
}
