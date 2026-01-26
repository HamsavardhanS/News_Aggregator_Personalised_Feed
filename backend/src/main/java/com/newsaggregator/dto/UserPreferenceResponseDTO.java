package com.newsaggregator.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class UserPreferenceResponseDTO {
    private Long userId;
    private Map<String, Double> categoryWeights;
    private Map<String, Double> sourceWeights;
    private String preferredSentiment;
    private Double minCredibility;
    private Double maxBias;
    private String languagePreference;
    private Boolean showDuplicates;
    private java.util.List<String> preferredTopics;
    private LocalDateTime lastUpdated;
}
