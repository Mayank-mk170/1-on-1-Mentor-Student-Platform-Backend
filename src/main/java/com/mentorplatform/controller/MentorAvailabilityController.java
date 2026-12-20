
package com.mentorplatform.controller;

import com.mentorplatform.dto.availability.MentorAvailabilityRequest;
import com.mentorplatform.dto.availability.MentorAvailabilityResponse;
import com.mentorplatform.service.MentorAvailabilityService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/availability")
@PreAuthorize("hasRole('MENTOR')")
public class MentorAvailabilityController {

    private final MentorAvailabilityService availabilityService;

    public MentorAvailabilityController(
            MentorAvailabilityService availabilityService
    ) {
        this.availabilityService = availabilityService;
    }

    // Create mentor availability
    @PostMapping
    public ResponseEntity<MentorAvailabilityResponse> createAvailability(
            Authentication authentication,
            @Valid @RequestBody MentorAvailabilityRequest request
    ) {

        String email = authentication.getName();

        MentorAvailabilityResponse response =
                availabilityService.createAvailability(email, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get logged-in mentor's availability
    @GetMapping("/my")
    public ResponseEntity<List<MentorAvailabilityResponse>> getMyAvailability(
            Authentication authentication
    ) {

        String email = authentication.getName();

        List<MentorAvailabilityResponse> response =
                availabilityService.getMyAvailability(email);

        return ResponseEntity.ok(response);
    }

    // Deactivate availability
    @DeleteMapping("/{availabilityId}")
    public ResponseEntity<Void> deactivateAvailability(
            Authentication authentication,
            @PathVariable UUID availabilityId
    ) {

        String email = authentication.getName();

        availabilityService.deactivateAvailability(
                email,
                availabilityId
        );

        return ResponseEntity.noContent().build();
    }
}
