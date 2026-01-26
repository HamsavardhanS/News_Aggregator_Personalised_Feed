package com.newsaggregator.controller;

import com.newsaggregator.dto.AuthDTO;
import com.newsaggregator.model.User;
import com.newsaggregator.model.UserPreference;
import com.newsaggregator.repository.UserPreferenceRepository;
import com.newsaggregator.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Login and Signup")
public class AuthController {

        private final UserRepository userRepository;
        private final UserPreferenceRepository preferenceRepository;

        @PostMapping("/signup")
        @Operation(summary = "Register New User", description = "Creates user and sets initial preferences")
        public User signup(@RequestBody AuthDTO.SignupRequest request) {
                if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                        throw new RuntimeException("Email already in use");
                }

                // 1. Create User
                User user = User.builder()
                                .name(request.getName())
                                .email(request.getEmail())
                                .password(request.getPassword())
                                .preferredCategories(request.getPreferredCategories()) // Save to User entity as well
                                .createdAt(LocalDateTime.now())
                                .updatedAt(LocalDateTime.now())
                                .build();

                User savedUser = userRepository.save(user);

                // 2. Create Preferences
                UserPreference prefs = UserPreference.builder()
                                .userId(savedUser.getId())
                                .categoryWeights(String.join(",",
                                                request.getPreferredCategories() != null
                                                                ? request.getPreferredCategories()
                                                                : java.util.Collections.emptyList()))
                                .sentimentPreference(
                                                request.getPreferredSentiment() != null
                                                                ? request.getPreferredSentiment()
                                                                : "NEUTRAL")
                                .maxBias(request.getMaxBias() != null ? request.getMaxBias() : 0.5)
                                .minCredibility(5.0) // Default
                                .languagePreference("en")
                                .lastUpdated(LocalDateTime.now())
                                .build();

                preferenceRepository.save(prefs);

                return savedUser;
        }

        @PostMapping("/login")
        @Operation(summary = "User Login", description = "Simple password check")
        public User login(@RequestBody AuthDTO.LoginRequest request) {
                return userRepository.findByEmail(request.getEmail())
                                .filter(u -> u.getPassword().equals(request.getPassword()))
                                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        }
}
