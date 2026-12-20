
package com.mentorplatform.repository;

import com.mentorplatform.entity.MentorAvailability;
import com.mentorplatform.entity.MentorProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MentorAvailabilityRepository
        extends JpaRepository<MentorAvailability, UUID> {

    // Find all availability slots of a mentor
    List<MentorAvailability> findByMentorProfile(
            MentorProfile mentorProfile
    );

    // Find active availability slots of a mentor
    List<MentorAvailability> findByMentorProfileAndActiveTrue(
            MentorProfile mentorProfile
    );

    // Find active availability slots for a specific day
    List<MentorAvailability> findByMentorProfileAndDayOfWeekAndActiveTrue(
            MentorProfile mentorProfile,
            DayOfWeek dayOfWeek
    );

    // Check whether an active slot already exists at this start time
    boolean existsByMentorProfileAndDayOfWeekAndStartTimeAndActiveTrue(
            MentorProfile mentorProfile,
            DayOfWeek dayOfWeek,
            LocalTime startTime
    );

    // Original duplicate-checking method (includes inactive slots)
    boolean existsByMentorProfileAndDayOfWeekAndStartTime(
            MentorProfile mentorProfile,
            DayOfWeek dayOfWeek,
            LocalTime startTime
    );

    // Find a slot by ID only if it belongs to the specified mentor
    Optional<MentorAvailability> findByIdAndMentorProfile(
            UUID id,
            MentorProfile mentorProfile
    );
}
