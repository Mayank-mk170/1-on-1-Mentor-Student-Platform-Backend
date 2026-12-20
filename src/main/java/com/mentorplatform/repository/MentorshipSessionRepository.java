
package com.mentorplatform.repository;

import com.mentorplatform.entity.MentorshipSession;
import com.mentorplatform.entity.User;
import com.mentorplatform.enums.SessionStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface MentorshipSessionRepository
        extends JpaRepository<MentorshipSession, UUID> {

    // =====================================
    // FIND SESSIONS BY MENTOR
    // =====================================

    Page<MentorshipSession> findByMentor_Id(
            UUID mentorId,
            Pageable pageable
    );

    // =====================================
    // FIND SESSIONS BY STUDENT
    // =====================================

    Page<MentorshipSession> findByStudent_Id(
            UUID studentId,
            Pageable pageable
    );

    // =====================================
    // FIND SESSION BY OWNER
    // =====================================

    Optional<MentorshipSession> findByIdAndMentor(
            UUID sessionId,
            User mentor
    );

    Optional<MentorshipSession> findByIdAndStudent(
            UUID sessionId,
            User student
    );

    // =====================================
    // LOCK SESSION BY STUDENT AND SESSION ID
    // =====================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s
        FROM MentorshipSession s
        WHERE s.id = :sessionId
        AND s.student = :student
        """)
    Optional<MentorshipSession> findByIdAndStudentForUpdate(
            @Param("sessionId") UUID sessionId,
            @Param("student") User student
    );

    // =====================================
    // FIND SESSION BY INVITATION TOKEN HASH
    // =====================================

    Optional<MentorshipSession> findByInvitationTokenHash(
            String invitationTokenHash
    );

    // =====================================
    // LOCK SESSION BY INVITATION TOKEN HASH
    // =====================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s
        FROM MentorshipSession s
        WHERE s.invitationTokenHash = :tokenHash
        """)
    Optional<MentorshipSession> findByInvitationTokenHashForUpdate(
            @Param("tokenHash") String tokenHash
    );

    // =====================================
    // CHECK MENTOR BOOKING CONFLICT
    // =====================================

    boolean existsByMentorAndStatusInAndStartAtLessThanAndEndAtGreaterThan(
            User mentor,
            Collection<SessionStatus> statuses,
            Instant requestedEnd,
            Instant requestedStart
    );

    // =====================================
    // CHECK STUDENT BOOKING CONFLICT
    // =====================================

    boolean existsByStudentAndStatusInAndStartAtLessThanAndEndAtGreaterThan(
            User student,
            Collection<SessionStatus> statuses,
            Instant requestedEnd,
            Instant requestedStart
    );

    boolean existsByMentorAndStatusInAndStartAtLessThanAndEndAtGreaterThanAndIdNot(
            User mentor,
            Collection<SessionStatus> statuses,
            Instant requestedEnd,
            Instant requestedStart,
            UUID excludedSessionId
    );

    boolean existsByStudentAndStatusInAndStartAtLessThanAndEndAtGreaterThanAndIdNot(
            User student,
            Collection<SessionStatus> statuses,
            Instant requestedEnd,
            Instant requestedStart,
            UUID excludedSessionId
    );
}
