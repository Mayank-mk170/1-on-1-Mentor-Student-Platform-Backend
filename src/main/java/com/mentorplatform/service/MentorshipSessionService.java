
package com.mentorplatform.service;

import com.mentorplatform.dto.request.AcceptSessionInvitationRequest;
import com.mentorplatform.dto.request.CreateMentorSessionRequest;
import com.mentorplatform.dto.request.CreateSessionRequest;
import com.mentorplatform.dto.request.ScheduleSessionRequest;
import com.mentorplatform.dto.request.UpdateSessionStatusRequest;

import com.mentorplatform.dto.response.JoinSessionResponse;
import com.mentorplatform.dto.response.SessionInvitationResponse;
import com.mentorplatform.dto.response.SessionInvitationDetailsResponse;
import com.mentorplatform.dto.response.SessionResponse;
import com.mentorplatform.dto.response.SessionStatusResponse;

import com.mentorplatform.entity.MentorAvailability;
import com.mentorplatform.entity.MentorProfile;
import com.mentorplatform.entity.MentorshipSession;
import com.mentorplatform.entity.User;

import com.mentorplatform.enums.SessionStatus;
import com.mentorplatform.enums.UserRole;

import com.mentorplatform.repository.MentorAvailabilityRepository;
import com.mentorplatform.repository.MentorProfileRepository;
import com.mentorplatform.repository.MentorshipSessionRepository;
import com.mentorplatform.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
public class MentorshipSessionService {

    // ==========================================
    // CONFIGURATION
    // ==========================================

    private static final List<SessionStatus> ACTIVE_STATUSES =
            List.of(
                    SessionStatus.REQUESTED,
                    SessionStatus.INVITED,
                    SessionStatus.CONFIRMED,
                    SessionStatus.IN_PROGRESS
            );

    private static final SecureRandom SECURE_RANDOM =
            new SecureRandom();

    private static final long INVITATION_VALIDITY_DAYS = 7;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    // ==========================================
    // DEPENDENCIES
    // ==========================================

    private final UserRepository userRepository;
    private final MentorProfileRepository mentorProfileRepository;
    private final MentorshipSessionRepository sessionRepository;
    private final MentorAvailabilityRepository availabilityRepository;

    public MentorshipSessionService(
            UserRepository userRepository,
            MentorProfileRepository mentorProfileRepository,
            MentorshipSessionRepository sessionRepository,
            MentorAvailabilityRepository availabilityRepository
    ) {
        this.userRepository = userRepository;
        this.mentorProfileRepository = mentorProfileRepository;
        this.sessionRepository = sessionRepository;
        this.availabilityRepository = availabilityRepository;
    }

    // ==========================================
    // STUDENT: CREATE SESSION REQUEST
    // ==========================================

    @Transactional
    public SessionResponse createSession(
            String studentEmail,
            CreateSessionRequest request
    ) {

        User student = getUserByEmail(studentEmail);
        checkRole(student, UserRole.STUDENT);

        validateSessionTime(
                request.startAt(),
                request.endAt()
        );

        // mentorId is the MentorProfile ID, not User ID.
        MentorProfile mentorProfile =
                mentorProfileRepository.findById(request.mentorId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Mentor profile not found"
                        ));

        User mentor = mentorProfile.getUser();
        checkRole(mentor, UserRole.MENTOR);

        User lockedMentor = lockUser(mentor.getId());
        User lockedStudent = lockUser(student.getId());

        // Student booking must follow mentor's weekly availability.
        checkAvailability(
                lockedMentor,
                lockedStudent,
                request.startAt(),
                request.endAt(),
                null,
                true
        );

        MentorshipSession session = new MentorshipSession();

        session.setMentor(lockedMentor);
        session.setStudent(lockedStudent);
        session.setTitle(request.title().trim());
        session.setDescription(request.description());
        session.setStartAt(request.startAt());
        session.setEndAt(request.endAt());
        session.setStatus(SessionStatus.REQUESTED);

        MentorshipSession savedSession =
                sessionRepository.save(session);

        return mapResponse(savedSession);
    }

    // ==========================================
    // MENTOR: CREATE SESSION INVITATION
    // ==========================================

    @Transactional
    public SessionInvitationResponse createMentorSession(
            String mentorEmail,
            CreateMentorSessionRequest request
    ) {

        User mentor = getUserByEmail(mentorEmail);
        checkRole(mentor, UserRole.MENTOR);

        // Find and validate the selected student.
        User student = getUserByEmail(
                request.studentEmail().trim()
        );

        checkRole(student, UserRole.STUDENT);

        // Lock both participants.
        User lockedMentor = lockUser(mentor.getId());
        User lockedStudent = lockUser(student.getId());

        // Generate secure invitation token.
        String rawToken = generateInvitationToken();
        String tokenHash = hashInvitationToken(rawToken);

        // Invitation expires after seven days.
        Instant expiry = Instant.now().plusSeconds(
                INVITATION_VALIDITY_DAYS * 24 * 60 * 60
        );

        MentorshipSession session = new MentorshipSession();

        session.setMentor(lockedMentor);
        session.setStudent(lockedStudent);

        session.setTitle(request.title().trim());
        session.setDescription(request.description());

        // Mentor-created invitations are initially unscheduled.
        session.setStartAt(null);
        session.setEndAt(null);

        session.setStatus(SessionStatus.INVITED);
        session.setInvitationTokenHash(tokenHash);
        session.setInvitationExpiresAt(expiry);

        MentorshipSession savedSession =
                sessionRepository.save(session);

        String invitationLink =
                frontendUrl.replaceAll("/+$", "")
                        + "/invite/"
                        + rawToken;

        return new SessionInvitationResponse(
                "Session invitation created successfully",
                savedSession.getId(),
                rawToken,
                invitationLink,
                expiry
        );
    }

    // ==========================================
    // PUBLIC: GET INVITATION DETAILS
    // ==========================================

    @Transactional(readOnly = true)
    public SessionInvitationDetailsResponse getSessionInvitationDetails(
            String token
    ) {

        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invitation token is required"
            );
        }

        String tokenHash = hashInvitationToken(token);

        MentorshipSession session = sessionRepository
                .findByInvitationTokenHash(tokenHash)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Invalid invitation link"
                ));

        if (session.getStatus() != SessionStatus.INVITED
                || session.getStudent() == null) {

            throw new ResponseStatusException(
                    HttpStatus.GONE,
                    "This invitation is no longer available"
            );
        }

        if (session.getInvitationExpiresAt() == null
                || !session.getInvitationExpiresAt().isAfter(Instant.now())) {

            throw new ResponseStatusException(
                    HttpStatus.GONE,
                    "This invitation has expired"
            );
        }

        return new SessionInvitationDetailsResponse(
                session.getId(),
                session.getMentor().getFullName(),
                session.getTitle(),
                session.getDescription(),
                session.getStartAt(),
                session.getEndAt(),
                session.getInvitationExpiresAt()
        );
    }

    // ==========================================
    // INVITATION TOKEN GENERATION
    // ==========================================

    private String generateInvitationToken() {

        byte[] tokenBytes = new byte[32];
        SECURE_RANDOM.nextBytes(tokenBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(tokenBytes);
    }

    private String hashInvitationToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(
                            java.nio.charset.StandardCharsets.UTF_8
                    )
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "Unable to generate invitation token hash",
                    exception
            );
        }
    }

    // ==========================================
    // SESSION TIME VALIDATION
    // ==========================================

    private void validateSessionTime(
            Instant startAt,
            Instant endAt
    ) {

        if (startAt == null || endAt == null
                || !endAt.isAfter(startAt)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Session end time must be after start time"
            );
        }

        if (!startAt.isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Session must start in the future"
            );
        }
    }

    // ==========================================
    // MENTOR: APPROVE OR REJECT REQUEST
    // ==========================================

    @Transactional
    public SessionStatusResponse updateSessionStatus(
            String mentorEmail,
            UUID sessionId,
            UpdateSessionStatusRequest request
    ) {

        User mentor = getUserByEmail(mentorEmail);
        checkRole(mentor, UserRole.MENTOR);

        if (request.status() != SessionStatus.CONFIRMED
                && request.status() != SessionStatus.REJECTED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Mentor can only confirm or reject a request"
            );
        }

        MentorshipSession session =
                sessionRepository.findByIdAndMentor(sessionId, mentor)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Session not found"
                        ));

        if (session.getStatus() != SessionStatus.REQUESTED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only requested sessions can be approved or rejected"
            );
        }

        if (request.status() == SessionStatus.CONFIRMED) {

            if (session.getStartAt() == null
                    || session.getEndAt() == null) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Session date and time must be scheduled before confirmation"
                );
            }

            User lockedMentor = lockUser(mentor.getId());
            User lockedStudent = lockUser(
                    session.getStudent().getId()
            );

            checkAvailability(
                    lockedMentor,
                    lockedStudent,
                    session.getStartAt(),
                    session.getEndAt(),
                    session.getId(),
                    true
            );

            session.setStatus(SessionStatus.CONFIRMED);

        } else {
            session.setStatus(SessionStatus.REJECTED);
        }

        sessionRepository.save(session);

        return new SessionStatusResponse(
                request.status() == SessionStatus.CONFIRMED
                        ? "Session confirmed successfully"
                        : "Session rejected successfully",
                session.getId(),
                session.getStatus()
        );
    }

    // ==========================================
    // MENTOR: SCHEDULE ACCEPTED INVITATION
    // ==========================================

    @Transactional
    public SessionResponse scheduleAcceptedInvitation(
            String mentorEmail,
            UUID sessionId,
            ScheduleSessionRequest request
    ) {

        User mentor = getUserByEmail(mentorEmail);
        checkRole(mentor, UserRole.MENTOR);

        MentorshipSession session =
                sessionRepository.findByIdAndMentor(sessionId, mentor)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Session not found"
                        ));

        if (session.getStatus() != SessionStatus.CONFIRMED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only accepted invitations can be scheduled"
            );
        }

        if (session.getStartAt() != null || session.getEndAt() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This session has already been scheduled"
            );
        }

        if (session.getStudent() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A student must be assigned before scheduling"
            );
        }

        validateSessionTime(request.startAt(), request.endAt());

        User lockedMentor = lockUser(mentor.getId());
        User lockedStudent = lockUser(session.getStudent().getId());

        // Mentor chooses the meeting time after the student accepts.
        // Do not restrict mentor-created invitations to weekly availability.
        // Keep mentor/student overlap checks enabled.
        checkAvailability(
                lockedMentor,
                lockedStudent,
                request.startAt(),
                request.endAt(),
                session.getId(),
                false
        );

        session.setStartAt(request.startAt());
        session.setEndAt(request.endAt());

        MentorshipSession savedSession = sessionRepository.save(session);
        return mapResponse(savedSession);
    }

    // ==========================================
    // STUDENT: CANCEL SESSION
    // ==========================================

    @Transactional
    public SessionStatusResponse cancelSession(
            String studentEmail,
            UUID sessionId
    ) {

        User student = getUserByEmail(studentEmail);
        checkRole(student, UserRole.STUDENT);

        MentorshipSession session =
                sessionRepository.findByIdAndStudent(sessionId, student)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Session not found"
                        ));

        if (session.getStatus() != SessionStatus.REQUESTED
                && session.getStatus() != SessionStatus.CONFIRMED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This session cannot be cancelled"
            );
        }

        // Unscheduled sessions can be cancelled.
        // Scheduled sessions cannot be cancelled after they start.
        if (session.getStartAt() != null
                && !session.getStartAt().isAfter(Instant.now())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A session that has already started cannot be cancelled"
            );
        }

        session.setStatus(SessionStatus.CANCELLED);
        sessionRepository.save(session);

        return new SessionStatusResponse(
                "Session cancelled successfully",
                session.getId(),
                session.getStatus()
        );
    }

    // ==========================================
    // MENTOR / STUDENT: GET SESSION DETAILS
    // ==========================================

    @Transactional(readOnly = true)
    public SessionResponse getSessionDetails(
            String email,
            UUID sessionId
    ) {

        User currentUser = getUserByEmail(email);

        MentorshipSession session =
                sessionRepository.findById(sessionId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Session not found"
                        ));

        boolean isMentor = session.getMentor()
                .getId()
                .equals(currentUser.getId());

        boolean isStudent = session.getStudent() != null
                && session.getStudent()
                .getId()
                .equals(currentUser.getId());

        if (!isMentor && !isStudent) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to access this session"
            );
        }

        return mapResponse(session);
    }

    // ==========================================
    // BOOKING AVAILABILITY AND CONFLICT CHECKS
    // ==========================================

    private void checkAvailability(
            User mentor,
            User student,
            Instant requestedStart,
            Instant requestedEnd,
            UUID excludedSessionId,
            boolean validateWeeklyAvailability
    ) {

        if (requestedStart == null || requestedEnd == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Session date and time are required for availability checking"
            );
        }

        // Apply weekly working hours only when requested.
        if (validateWeeklyAvailability) {
            checkMentorWorkingHours(
                    mentor,
                    requestedStart,
                    requestedEnd
            );
        }

        boolean mentorConflict;
        boolean studentConflict = false;

        if (excludedSessionId == null) {

            mentorConflict = sessionRepository
                    .existsByMentorAndStatusInAndStartAtLessThanAndEndAtGreaterThan(
                            mentor,
                            ACTIVE_STATUSES,
                            requestedEnd,
                            requestedStart
                    );

            if (student != null) {
                studentConflict = sessionRepository
                        .existsByStudentAndStatusInAndStartAtLessThanAndEndAtGreaterThan(
                                student,
                                ACTIVE_STATUSES,
                                requestedEnd,
                                requestedStart
                        );
            }

        } else {

            mentorConflict = sessionRepository
                    .existsByMentorAndStatusInAndStartAtLessThanAndEndAtGreaterThanAndIdNot(
                            mentor,
                            ACTIVE_STATUSES,
                            requestedEnd,
                            requestedStart,
                            excludedSessionId
                    );

            if (student != null) {
                studentConflict = sessionRepository
                        .existsByStudentAndStatusInAndStartAtLessThanAndEndAtGreaterThanAndIdNot(
                                student,
                                ACTIVE_STATUSES,
                                requestedEnd,
                                requestedStart,
                                excludedSessionId
                        );
            }
        }

        if (mentorConflict) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Mentor already has another session during this time"
            );
        }

        if (studentConflict) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You already have another session during this time"
            );
        }
    }

    // ==========================================
    // MENTOR WEEKLY AVAILABILITY VALIDATION
    // ==========================================

    private void checkMentorWorkingHours(
            User mentor,
            Instant requestedStart,
            Instant requestedEnd
    ) {

        MentorProfile mentorProfile =
                mentorProfileRepository.findByUser(mentor)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Mentor profile not found"
                        ));

        String timezone = mentorProfile.getTimezone();

        if (timezone == null || timezone.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Mentor timezone is not configured"
            );
        }

        ZoneId zoneId;

        try {
            zoneId = ZoneId.of(timezone);
        } catch (DateTimeException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Mentor timezone configuration is invalid"
            );
        }

        ZonedDateTime localStart = requestedStart.atZone(zoneId);
        ZonedDateTime localEnd = requestedEnd.atZone(zoneId);

        if (!localStart.toLocalDate().equals(localEnd.toLocalDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sessions must start and end on the same local date"
            );
        }

        var dayOfWeek = localStart.getDayOfWeek();

        LocalTime requestedStartTime = localStart.toLocalTime();
        LocalTime requestedEndTime = localEnd.toLocalTime();

        List<MentorAvailability> availableSlots =
                availabilityRepository
                        .findByMentorProfileAndDayOfWeekAndActiveTrue(
                                mentorProfile,
                                dayOfWeek
                        );

        boolean fitsAvailability = availableSlots.stream()
                .anyMatch(slot ->
                        !requestedStartTime.isBefore(slot.getStartTime())
                                && !requestedEndTime.isAfter(slot.getEndTime())
                );

        if (!fitsAvailability) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Requested session time is outside mentor's available hours"
            );
        }
    }

    // ==========================================
    // COMMON METHODS
    // ==========================================

    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    private User lockUser(UUID userId) {

        return userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    private void checkRole(User user, UserRole requiredRole) {

        if (user.getRole() != requiredRole) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to perform this action"
            );
        }
    }

    // ==========================================
    // RESPONSE MAPPING
    // ==========================================

    private SessionResponse mapResponse(MentorshipSession session) {

        return new SessionResponse(
                session.getId(),
                session.getMentor().getId(),
                session.getMentor().getFullName(),

                session.getStudent() != null
                        ? session.getStudent().getId()
                        : null,

                session.getStudent() != null
                        ? session.getStudent().getFullName()
                        : null,

                session.getTitle(),
                session.getDescription(),
                session.getStartAt(),
                session.getEndAt(),
                session.getStatus(),
                session.getCreatedAt(),
                session.getUpdatedAt()
        );
    }

    // ==========================================
    // STUDENT: GET MY SESSIONS
    // ==========================================

    @Transactional(readOnly = true)
    public Page<SessionResponse> getStudentSessions(
            String studentEmail,
            Pageable pageable
    ) {

        User student = getUserByEmail(studentEmail);
        checkRole(student, UserRole.STUDENT);

        return sessionRepository
                .findByStudent_Id(student.getId(), pageable)
                .map(this::mapResponse);
    }

    // ==========================================
    // MENTOR: GET MY SESSIONS
    // ==========================================

    @Transactional(readOnly = true)
    public Page<SessionResponse> getMentorSessions(
            String mentorEmail,
            Pageable pageable
    ) {

        User mentor = getUserByEmail(mentorEmail);
        checkRole(mentor, UserRole.MENTOR);

        return sessionRepository
                .findByMentor_Id(mentor.getId(), pageable)
                .map(this::mapResponse);
    }

    // ==========================================
    // MENTOR / STUDENT: JOIN SESSION
    // ==========================================

    @Transactional(readOnly = true)
    public JoinSessionResponse joinSession(
            String email,
            UUID sessionId
    ) {

        User currentUser = getUserByEmail(email);

        MentorshipSession session =
                sessionRepository.findById(sessionId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Session not found"
                        ));

        boolean isMentor = session.getMentor()
                .getId()
                .equals(currentUser.getId());

        boolean isStudent = session.getStudent() != null
                && session.getStudent()
                .getId()
                .equals(currentUser.getId());

        if (!isMentor && !isStudent) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to join this session"
            );
        }

        if (session.getStatus() != SessionStatus.CONFIRMED
                && session.getStatus() != SessionStatus.IN_PROGRESS) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only confirmed or ongoing sessions can be joined"
            );
        }

        if (session.getStartAt() == null
                || session.getEndAt() == null) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This session must be scheduled before joining"
            );
        }

        String participantRole = isMentor ? "MENTOR" : "STUDENT";
        String sessionRoom = "session-" + session.getId();

        return new JoinSessionResponse(
                "Successfully joined the session",
                session.getId(),
                session.getStatus().name(),
                participantRole,
                sessionRoom
        );
    }

    // ==========================================
    // MENTOR: START SESSION
    // ==========================================

    @Transactional
    public SessionStatusResponse startSession(
            String mentorEmail,
            UUID sessionId
    ) {

        User mentor = getUserByEmail(mentorEmail);
        checkRole(mentor, UserRole.MENTOR);

        MentorshipSession session =
                sessionRepository.findByIdAndMentor(sessionId, mentor)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Session not found"
                        ));

        if (session.getStatus() != SessionStatus.CONFIRMED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only confirmed sessions can be started"
            );
        }

        // Do not start an unscheduled session.
        if (session.getStartAt() == null
                || session.getEndAt() == null) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Session must be scheduled before it can be started"
            );
        }

        if (Instant.now().isBefore(session.getStartAt())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Session cannot be started before its scheduled time"
            );
        }

        if (!Instant.now().isBefore(session.getEndAt())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Scheduled session time has already ended"
            );
        }

        session.setStatus(SessionStatus.IN_PROGRESS);
        sessionRepository.save(session);

        return new SessionStatusResponse(
                "Session started successfully",
                session.getId(),
                session.getStatus()
        );
    }

    // ==========================================
    // MENTOR: END SESSION
    // ==========================================

    @Transactional
    public SessionStatusResponse endSession(
            String mentorEmail,
            UUID sessionId
    ) {

        User mentor = getUserByEmail(mentorEmail);
        checkRole(mentor, UserRole.MENTOR);

        MentorshipSession session =
                sessionRepository.findByIdAndMentor(sessionId, mentor)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Session not found"
                        ));

        if (session.getStatus() != SessionStatus.IN_PROGRESS) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only ongoing sessions can be ended"
            );
        }

        session.setStatus(SessionStatus.COMPLETED);
        sessionRepository.save(session);

        return new SessionStatusResponse(
                "Session ended successfully",
                session.getId(),
                session.getStatus()
        );
    }

    // ==========================================
    // STUDENT: ACCEPT SESSION INVITATION
    // ==========================================

    // ==========================================
// STUDENT: ACCEPT INVITATION USING TOKEN
// ==========================================

    @Transactional
    public SessionStatusResponse acceptSessionInvitation(
            String studentEmail,
            AcceptSessionInvitationRequest request
    ) {

        User student = getUserByEmail(studentEmail);
        checkRole(student, UserRole.STUDENT);

        String tokenHash = hashInvitationToken(
                request.invitationToken()
        );

        // Lock invitation row.
        MentorshipSession session =
                sessionRepository.findByInvitationTokenHashForUpdate(tokenHash)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Invalid invitation link"
                        ));

        if (session.getStatus() != SessionStatus.INVITED
                || session.getStudent() == null) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This invitation is no longer available"
            );
        }

        // Verify invitation ownership.
        if (!session.getStudent().getId().equals(student.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This invitation belongs to another student"
            );
        }

        if (session.getInvitationExpiresAt() == null
                || !session.getInvitationExpiresAt().isAfter(Instant.now())) {

            throw new ResponseStatusException(
                    HttpStatus.GONE,
                    "This invitation has expired"
            );
        }

        User lockedMentor = lockUser(session.getMentor().getId());
        User lockedStudent = lockUser(student.getId());

        session.setMentor(lockedMentor);
        session.setStudent(lockedStudent);
        session.setStatus(SessionStatus.CONFIRMED);

        // Remove invitation credentials.
        session.setInvitationTokenHash(null);
        session.setInvitationExpiresAt(null);

        sessionRepository.save(session);

        return new SessionStatusResponse(
                "Session invitation accepted successfully",
                session.getId(),
                session.getStatus()
        );
    }
// ==========================================
// STUDENT: ACCEPT INVITATION USING SESSION ID
// ==========================================

    @Transactional
    public SessionStatusResponse acceptSessionInvitation(
            String studentEmail,
            UUID sessionId
    ) {

        User student = getUserByEmail(studentEmail);
        checkRole(student, UserRole.STUDENT);

        // Lock invitation and verify student ownership.
        MentorshipSession session =
                sessionRepository.findByIdAndStudentForUpdate(
                        sessionId,
                        student
                ).orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Invitation not found"
                ));

        if (session.getStatus() != SessionStatus.INVITED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This invitation is no longer available"
            );
        }

        if (session.getInvitationExpiresAt() == null
                || !session.getInvitationExpiresAt().isAfter(Instant.now())) {

            throw new ResponseStatusException(
                    HttpStatus.GONE,
                    "This invitation has expired"
            );
        }

        User lockedMentor = lockUser(session.getMentor().getId());
        User lockedStudent = lockUser(student.getId());

        // Keep the session unscheduled.
        session.setMentor(lockedMentor);
        session.setStudent(lockedStudent);
        session.setStatus(SessionStatus.CONFIRMED);

        // Remove invitation credentials.
        session.setInvitationTokenHash(null);
        session.setInvitationExpiresAt(null);

        sessionRepository.save(session);

        return new SessionStatusResponse(
                "Session invitation accepted successfully",
                session.getId(),
                session.getStatus()
        );
    }
    // ==========================================
    // STUDENT: DECLINE SESSION INVITATION
    // ==========================================

    @Transactional
    public SessionStatusResponse declineSessionInvitation(
            String studentEmail,
            UUID sessionId
    ) {

        User student = getUserByEmail(studentEmail);
        checkRole(student, UserRole.STUDENT);

        // Lock invitation and verify student ownership.
        MentorshipSession session =
                sessionRepository.findByIdAndStudentForUpdate(
                        sessionId,
                        student
                ).orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Invitation not found"
                ));

        if (session.getStatus() != SessionStatus.INVITED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This invitation is no longer available"
            );
        }

        if (session.getInvitationExpiresAt() == null
                || !session.getInvitationExpiresAt().isAfter(Instant.now())) {

            throw new ResponseStatusException(
                    HttpStatus.GONE,
                    "This invitation has expired"
            );
        }

        session.setStatus(SessionStatus.REJECTED);

        // Remove invitation credentials.
        session.setInvitationTokenHash(null);
        session.setInvitationExpiresAt(null);

        sessionRepository.save(session);

        return new SessionStatusResponse(
                "Session invitation declined successfully",
                session.getId(),
                session.getStatus()
        );
    }
}
