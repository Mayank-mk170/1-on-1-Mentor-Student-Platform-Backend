
package com.mentorplatform.service;

import com.mentorplatform.dto.request.MentorProfileRequest;
import com.mentorplatform.dto.request.StudentProfileRequest;

import com.mentorplatform.dto.response.MentorProfileResponse;
import com.mentorplatform.dto.response.StudentProfileResponse;

import com.mentorplatform.entity.User;
import com.mentorplatform.entity.MentorProfile;
import com.mentorplatform.entity.StudentProfile;

import com.mentorplatform.enums.UserRole;

import com.mentorplatform.repository.UserRepository;
import com.mentorplatform.repository.MentorProfileRepository;
import com.mentorplatform.repository.StudentProfileRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DateTimeException;
import java.time.ZoneId;

@Service
@Transactional
public class ProfileService {

    private final UserRepository userRepository;
    private final MentorProfileRepository mentorProfileRepository;
    private final StudentProfileRepository studentProfileRepository;

    public ProfileService(
            UserRepository userRepository,
            MentorProfileRepository mentorProfileRepository,
            StudentProfileRepository studentProfileRepository
    ) {
        this.userRepository = userRepository;
        this.mentorProfileRepository = mentorProfileRepository;
        this.studentProfileRepository = studentProfileRepository;
    }

    // =====================================
    // MENTOR PROFILE
    // =====================================

    public MentorProfileResponse saveMentorProfile(
            String email,
            MentorProfileRequest request
    ) {

        User user = getUserByEmail(email);

        checkRole(user, UserRole.MENTOR);

        MentorProfile profile = mentorProfileRepository
                .findByUser(user)
                .orElseGet(() -> {
                    MentorProfile newProfile = new MentorProfile();
                    newProfile.setUser(user);
                    return newProfile;
                });

        profile.setBio(request.bio());
        profile.setExpertise(request.expertise());
        profile.setYearsExperience(request.yearsExperience());
        profile.setHourlyRate(request.hourlyRate());
        profile.setProfilePicture(request.profilePicture());

        MentorProfile savedProfile =
                mentorProfileRepository.save(profile);

        return mapMentorResponse(savedProfile);
    }

    @Transactional(readOnly = true)
    public MentorProfileResponse getMentorProfile(String email) {

        User user = getUserByEmail(email);

        checkRole(user, UserRole.MENTOR);

        MentorProfile profile = mentorProfileRepository
                .findByUser(user)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Mentor profile not found"
                ));

        return mapMentorResponse(profile);
    }

    // =====================================
    // STUDENT PROFILE
    // =====================================

    public StudentProfileResponse saveStudentProfile(
            String email,
            StudentProfileRequest request
    ) {

        User user = getUserByEmail(email);

        checkRole(user, UserRole.STUDENT);

        StudentProfile profile = studentProfileRepository
                .findByUser(user)
                .orElseGet(() -> {
                    StudentProfile newProfile = new StudentProfile();
                    newProfile.setUser(user);
                    return newProfile;
                });

        profile.setBio(request.bio());
        profile.setInterests(request.interests());
        profile.setLearningGoals(request.learningGoals());
        profile.setSkillLevel(request.skillLevel());
        profile.setProfilePicture(request.profilePicture());

        StudentProfile savedProfile =
                studentProfileRepository.save(profile);

        return mapStudentResponse(savedProfile);
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getStudentProfile(String email) {

        User user = getUserByEmail(email);

        checkRole(user, UserRole.STUDENT);

        StudentProfile profile = studentProfileRepository
                .findByUser(user)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student profile not found"
                ));

        return mapStudentResponse(profile);
    }

    // =====================================
    // COMMON METHODS
    // =====================================

    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    private void checkRole(User user, UserRole requiredRole) {

        if (user.getRole() != requiredRole) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to access this profile"
            );
        }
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

    private StudentProfileResponse mapStudentResponse(
            StudentProfile profile
    ) {

        User user = profile.getUser();

        return new StudentProfileResponse(
                profile.getId(),
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                profile.getBio(),
                profile.getInterests(),
                profile.getLearningGoals(),
                profile.getSkillLevel(),
                profile.getProfilePicture(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }


    @Transactional
    public String updateMentorTimezone(
            String email,
            com.mentorplatform.dto.availability.MentorTimezoneRequest request
    ) {

        // Find the mentor using logged-in user's email
        MentorProfile mentorProfile =
                mentorProfileRepository.findByUser_Email(email)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Mentor profile not found"
                                )
                        );

        // Validate timezone
        ZoneId zoneId;

        try {
            zoneId = ZoneId.of(request.getTimezone());
        } catch (DateTimeException exception) {
            throw new IllegalArgumentException(
                    "Invalid timezone: " + request.getTimezone()
            );
        }

        // Update timezone
        mentorProfile.setTimezone(zoneId.getId());

        // Save updated profile
        mentorProfileRepository.save(mentorProfile);

        return mentorProfile.getTimezone();
    }

}
