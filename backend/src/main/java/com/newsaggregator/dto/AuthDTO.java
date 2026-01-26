package com.newsaggregator.dto;

import lombok.Data;

import java.util.List;

public class AuthDTO {

    @Data
    public static class LoginRequest {
        private String email;
        private String password;
    }

    @Data
    public static class SignupRequest {
        private String name;
        private String email;
        private String password;
        // Preferences
        private List<String> preferredCategories;
        private String preferredSentiment; // POSITIVE, NEGATIVE, NEUTRAL
        private Double maxBias;
    }
}
