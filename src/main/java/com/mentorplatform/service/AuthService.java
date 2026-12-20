
package com.mentorplatform.service;

import com.mentorplatform.dto.request.LoginRequest;
import com.mentorplatform.dto.request.RegisterRequest;
import com.mentorplatform.dto.response.LoginResponse;
import com.mentorplatform.dto.response.RegisterResponse;
import com.mentorplatform.entity.MentorProfile;
import com.mentorplatform.entity.User;
import com.mentorplatform.repository.MentorProfileRepository;
import com.mentorplatform.repository.UserRepository;
import com.mentorplatform.security.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final MentorProfileRepository mentorProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            MentorProfileRepository mentorProfileRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.mentorProfileRepository = mentorProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // =========================
    // USER REGISTRATION
    // =========================

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Check duplicate email
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        // Create user
        User user = new User();

        user.setFullName(request.fullName().trim());
        user.setEmail(email);

        // Encrypt password using BCrypt
        user.setPassword(
                passwordEncoder.encode(request.password())
        );

        user.setRole(request.role());

        // Save user
        User savedUser = userRepository.save(user);

        // Automatically create mentor profile
        if ("MENTOR".equals(savedUser.getRole().name())) {

            MentorProfile mentorProfile = new MentorProfile();

            mentorProfile.setUser(savedUser);
            mentorProfile.setTimezone("Asia/Kolkata");

            mentorProfileRepository.save(mentorProfile);
        }

        // Return safe response
        return new RegisterResponse(
                "Registration successful",
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getRole()
        );
    }

    // =========================
    // USER LOGIN
    // =========================

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Find user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        // Verify password
        boolean passwordMatches =
                passwordEncoder.matches(
                        request.password(),
                        user.getPassword()
                );

        if (!passwordMatches) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // Generate JWT token
        String token = jwtService.generateToken(user);

        // Return login response including user ID
        return new LoginResponse(
                "Login successful",
                user.getId(),
                token,
                user.getEmail(),
                user.getRole()
        );
    }
}
