package com.newsaggregator.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_preference")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String categoryWeights; // Stored as JSON string

    @Lob
    @Column(columnDefinition = "TEXT")
    private String sourceWeights; // Stored as JSON string

    private String sentimentPreference; // Renamed from preferredSentiment to match service usage

    private Double minCredibility;
    private Double maxBias;

    private String languagePreference;

    private Boolean showDuplicates;

    @ElementCollection
    private java.util.List<String> preferredTopics;

    private LocalDateTime lastUpdated;

    // Helper methods for Service layer (Mocking JSON parsing for simplicity)
    public java.util.List<String> getPreferredCategories() {
        if (categoryWeights == null)
            return java.util.Collections.emptyList();
        // Naive parse for demo: assume comma separated string for now or just return
        // empty if Complex JSON
        // Real impl would use ObjectMapper.
        return java.util.Arrays.asList(categoryWeights.split(","));
    }

    public java.util.List<String> getPreferredSources() {
        if (sourceWeights == null)
            return java.util.Collections.emptyList();
        return java.util.Arrays.asList(sourceWeights.split(","));
    }
}
