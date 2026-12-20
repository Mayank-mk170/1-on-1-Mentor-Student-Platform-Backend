
package com.mentorplatform.controller;

import com.mentorplatform.dto.response.MentorProfileResponse;
import com.mentorplatform.service.MentorDiscoveryService;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/mentors")
@Validated
public class MentorDiscoveryController {

    private final MentorDiscoveryService mentorDiscoveryService;

    public MentorDiscoveryController(
            MentorDiscoveryService mentorDiscoveryService
    ) {
        this.mentorDiscoveryService = mentorDiscoveryService;
    }

    // =====================================
    // SEARCH AND FILTER MENTORS
    // =====================================

    @GetMapping
    public ResponseEntity<Page<MentorProfileResponse>> searchMentors(

            @RequestParam(required = false)
            String keyword,

            @RequestParam(required = false)
            @DecimalMin(value = "0.0")
            BigDecimal minRate,

            @RequestParam(required = false)
            @DecimalMin(value = "0.0")
            BigDecimal maxRate,

            @RequestParam(defaultValue = "0")
            @Min(0)
            int page,

            @RequestParam(defaultValue = "10")
            @Min(1)
            @Max(50)
            int size,

            @RequestParam(defaultValue = "hourlyRate")
            String sortBy,

            @RequestParam(defaultValue = "asc")
            String direction
    ) {

        // Allow only supported sorting fields
        if (!sortBy.equals("hourlyRate")
                && !sortBy.equals("yearsExperience")
                && !sortBy.equals("createdAt")) {

            throw new IllegalArgumentException(
                    "Invalid sorting field"
            );
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Sort direction must be 'asc' or 'desc'"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        Page<MentorProfileResponse> mentors =
                mentorDiscoveryService.searchMentors(
                        keyword,
                        minRate,
                        maxRate,
                        pageable
                );

        return ResponseEntity.ok(mentors);
    }

    // =====================================
    // GET INDIVIDUAL MENTOR
    // =====================================

    @GetMapping("/{mentorId}")
    public ResponseEntity<MentorProfileResponse> getMentorById(
            @PathVariable UUID mentorId
    ) {

        MentorProfileResponse response =
                mentorDiscoveryService.getMentorById(mentorId);

        return ResponseEntity.ok(response);
    }
}
