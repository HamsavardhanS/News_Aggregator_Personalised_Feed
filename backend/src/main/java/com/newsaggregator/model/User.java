package com.newsaggregator.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "users") // 'User' is a reserved keyword in some DBs
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    private String name;

    @Column(nullable = false)
    private String password;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @Column(name = "preferred_categories", columnDefinition = "TEXT")
    private String preferredCategoriesStr; // stored as CSV

    @Transient
    @com.fasterxml.jackson.annotation.JsonProperty("preferredCategories")
    private java.util.List<String> preferredCategories; // exposed as JSON array

    @Column(columnDefinition = "TEXT")
    private String favoriteSources; // JSON or CSV string

    private String languagePreference;

    private String phoneNumber;
    private java.time.LocalDate dateOfBirth;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PostLoad
    private void onLoad() {
        if (preferredCategoriesStr != null && !preferredCategoriesStr.isEmpty()) {
            preferredCategories = new java.util.ArrayList<>(java.util.Arrays.asList(preferredCategoriesStr.split(",")));
        } else {
            preferredCategories = new java.util.ArrayList<>();
        }
    }

    @PrePersist
    @PreUpdate
    protected void onSave() {
        updatedAt = LocalDateTime.now();
        if (createdAt == null)
            createdAt = LocalDateTime.now();

        if (preferredCategories != null) {
            preferredCategoriesStr = String.join(",", preferredCategories);
        }
    }
}
