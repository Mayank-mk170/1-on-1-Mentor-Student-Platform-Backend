
package com.mentorplatform.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class RoleTestController {

    // Only mentors can access this endpoint
    @GetMapping("/mentor")
    @PreAuthorize("hasRole('MENTOR')")
    public Map<String, String> mentorAccess() {
        return Map.of(
                "message", "Welcome Mentor!",
                "access", "MENTOR"
        );
    }

    // Only students can access this endpoint
    @GetMapping("/student")
    @PreAuthorize("hasRole('STUDENT')")
    public Map<String, String> studentAccess() {
        return Map.of(
                "message", "Welcome Student!",
                "access", "STUDENT"
        );
    }

    // Both roles can access this endpoint
    @GetMapping("/common")
    @PreAuthorize("hasAnyRole('MENTOR', 'STUDENT')")
    public Map<String, String> commonAccess() {
        return Map.of(
                "message", "Welcome to Mentor Platform!"
        );
    }
}
