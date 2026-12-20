
package com.mentorplatform.service;

import com.mentorplatform.dto.availability.MentorAvailabilityRequest;
import com.mentorplatform.dto.availability.MentorAvailabilityResponse;
import com.mentorplatform.entity.MentorAvailability;
import com.mentorplatform.entity.MentorProfile;
import com.mentorplatform.repository.MentorAvailabilityRepository;
import com.mentorplatform.repository.MentorProfileRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MentorAvailabilityService {

    private final MentorAvailabilityRepository availabilityRepository;
    private final MentorProfileRepository mentorProfileRepository;

    public MentorAvailabilityService(
            MentorAvailabilityRepository availabilityRepository,
            MentorProfileRepository mentorProfileRepository
    ) {
        this.availabilityRepository = availabilityRepository;
        this.mentorProfileRepository = mentorProfileRepository;
    }

    // Create mentor availability
    @Transactional
    public MentorAvailabilityResponse createAvailability(
            String email,
            MentorAvailabilityRequest request
    ) {

        MentorProfile mentorProfile = getMentorProfile(email);

        // Check for duplicate starting time
        boolean alreadyExists =
                availabilityRepository
                        .existsByMentorProfileAndDayOfWeekAndStartTime(
                                mentorProfile,
                                request.getDayOfWeek(),
                                request.getStartTime()
                        );

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "An availability slot with this starting time already exists"
            );
        }

        // Check for overlapping active slots
        List<MentorAvailability> existingSlots =
                availabilityRepository
                        .findByMentorProfileAndDayOfWeekAndActiveTrue(
                                mentorProfile,
                                request.getDayOfWeek()
                        );

        for (MentorAvailability slot : existingSlots) {

            boolean overlaps =
                    request.getStartTime().isBefore(slot.getEndTime())
                            && request.getEndTime().isAfter(slot.getStartTime());

            if (overlaps) {
                throw new IllegalArgumentException(
                        "This availability slot overlaps with an existing slot"
                );
            }
        }

        MentorAvailability availability = new MentorAvailability();

        availability.setMentorProfile(mentorProfile);
        availability.setDayOfWeek(request.getDayOfWeek());
        availability.setStartTime(request.getStartTime());
        availability.setEndTime(request.getEndTime());
        availability.setActive(true);

        MentorAvailability saved =
                availabilityRepository.save(availability);

        return mapToResponse(saved);
    }

    // Get all availability slots of logged-in mentor
    @Transactional(readOnly = true)
    public List<MentorAvailabilityResponse> getMyAvailability(
            String email
    ) {

        MentorProfile mentorProfile = getMentorProfile(email);

        return availabilityRepository
                .findByMentorProfile(mentorProfile)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Deactivate availability slot
    @Transactional
    public void deactivateAvailability(
            String email,
            UUID availabilityId
    ) {

        MentorProfile mentorProfile = getMentorProfile(email);

        MentorAvailability availability =
                availabilityRepository
                        .findByIdAndMentorProfile(
                                availabilityId,
                                mentorProfile
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Availability slot not found"
                                )
                        );

        availability.setActive(false);

        availabilityRepository.save(availability);
    }

    // Find mentor profile using email
    private MentorProfile getMentorProfile(String email) {

        return mentorProfileRepository
                .findByUser_Email(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Mentor profile not found"
                        )
                );
    }

    // Convert entity into response DTO
    private MentorAvailabilityResponse mapToResponse(
            MentorAvailability availability
    ) {

        return new MentorAvailabilityResponse(
                availability.getId(),
                availability.getDayOfWeek(),
                availability.getStartTime(),
                availability.getEndTime(),
                availability.isActive(),
                availability.getCreatedAt(),
                availability.getUpdatedAt()
        );
    }
}
