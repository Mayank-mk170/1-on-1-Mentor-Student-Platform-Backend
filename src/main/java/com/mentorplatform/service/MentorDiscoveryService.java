
package com.mentorplatform.service;

import com.mentorplatform.dto.response.MentorProfileResponse;
import com.mentorplatform.entity.MentorProfile;
import com.mentorplatform.entity.User;
import com.mentorplatform.repository.MentorProfileRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class MentorDiscoveryService {

    private final MentorProfileRepository mentorProfileRepository;

    public MentorDiscoveryService(
            MentorProfileRepository mentorProfileRepository
    ) {
        this.mentorProfileRepository = mentorProfileRepository;
    }

    // =====================================
    // SEARCH AND FILTER MENTORS
    // =====================================

    public Page<MentorProfileResponse> searchMentors(
            String keyword,
            BigDecimal minRate,
            BigDecimal maxRate,
            Pageable pageable
    ) {

        // Validate hourly rate range
        if (minRate != null && minRate.signum() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum rate cannot be negative"
            );
        }

        if (maxRate != null && maxRate.signum() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum rate cannot be negative"
            );
        }

        if (minRate != null && maxRate != null
                && minRate.compareTo(maxRate) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum rate cannot exceed maximum rate"
            );
        }

        // Normalize keyword
        if (keyword != null && keyword.isBlank()) {
            keyword = null;
        } else if (keyword != null) {
            keyword = keyword.trim();
        }

        // Search database
        Page<MentorProfile> profiles =
                mentorProfileRepository.searchMentors(
                        keyword,
                        minRate,
                        maxRate,
                        pageable
                );

        // Convert entities into response DTOs
        return profiles.map(this::mapMentorResponse);
    }

    // =====================================
    // GET INDIVIDUAL MENTOR
    // =====================================

    public MentorProfileResponse getMentorById(
            java.util.UUID mentorId
    ) {

        MentorProfile profile = mentorProfileRepository
                .findById(mentorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Mentor profile not found"
                ));

        return mapMentorResponse(profile);
    }

    // =====================================
    // RESPONSE MAPPING
    // =====================================

    private MentorProfileResponse mapMentorResponse(
            MentorProfile profile
    ) {

        User user = profile.getUser();

        return new MentorProfileResponse(
                profile.getId(),
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                profile.getBio(),
                profile.getExpertise(),
                profile.getYearsExperience(),
                profile.getHourlyRate(),
                profile.getProfilePicture(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}
