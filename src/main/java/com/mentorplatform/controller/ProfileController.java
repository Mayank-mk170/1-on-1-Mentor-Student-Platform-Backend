
package com.mentorplatform.controller;

import com.mentorplatform.dto.request.MentorProfileRequest;
import com.mentorplatform.dto.request.StudentProfileRequest;

import com.mentorplatform.dto.response.MentorProfileResponse;
import com.mentorplatform.dto.response.StudentProfileResponse;

import com.mentorplatform.service.ProfileService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    // =====================================
    // MENTOR PROFILE
    // =====================================

    @PostMapping("/mentor")
    public ResponseEntity<MentorProfileResponse> saveMentorProfile(
            @Valid @RequestBody MentorProfileRequest request,
            Authentication authentication
    ) {

        MentorProfileResponse response =
                profileService.saveMentorProfile(
                        authentication.getName(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/mentor")
    public ResponseEntity<MentorProfileResponse> getMentorProfile(
            Authentication authentication
    ) {

        MentorProfileResponse response =
                profileService.getMentorProfile(
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

    // =====================================
    // STUDENT PROFILE
    // =====================================

    @PostMapping("/student")
    public ResponseEntity<StudentProfileResponse> saveStudentProfile(
            @Valid @RequestBody StudentProfileRequest request,
            Authentication authentication
    ) {

        StudentProfileResponse response =
                profileService.saveStudentProfile(
                        authentication.getName(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/student")
    public ResponseEntity<StudentProfileResponse> getStudentProfile(
            Authentication authentication
    ) {

        StudentProfileResponse response =
                profileService.getStudentProfile(
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }


    @PatchMapping("/mentor/timezone")
    @PreAuthorize("hasRole('MENTOR')")
    public ResponseEntity<Map<String, String>> updateMentorTimezone(
            Authentication authentication,
            @Valid @RequestBody com.mentorplatform.dto.availability.MentorTimezoneRequest request
    ) {

        String email = authentication.getName();

        String timezone = profileService.updateMentorTimezone(
                email,
                request
        );

        return ResponseEntity.ok(
                Map.of(
                        "message", "Mentor timezone updated successfully",
                        "timezone", timezone
                )
        );
    }

}
