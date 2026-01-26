package com.newsaggregator.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.newsaggregator.dto.UserPreferenceResponseDTO;
import com.newsaggregator.model.UserPreference;
import com.newsaggregator.repository.UserPreferenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserPreferenceService {

    private final UserPreferenceRepository repository;
    private final ObjectMapper objectMapper;

    public UserPreferenceResponseDTO getPreferences(Long userId) {
        UserPreference pref = repository.findByUserId(userId)
                .orElseGet(() -> createDefaultPreferences(userId));
        return mapToDTO(pref);
    }

    public UserPreferenceResponseDTO updatePreferences(Long userId, UserPreferenceResponseDTO dto) {
        UserPreference pref = repository.findByUserId(userId)
                .orElse(UserPreference.builder().userId(userId).build());

        try {
            if (dto.getCategoryWeights() != null)
                pref.setCategoryWeights(objectMapper.writeValueAsString(dto.getCategoryWeights()));
            if (dto.getSourceWeights() != null)
                pref.setSourceWeights(objectMapper.writeValueAsString(dto.getSourceWeights()));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializing preferences", e);
        }

        if (dto.getPreferredSentiment() != null)
            pref.setSentimentPreference(dto.getPreferredSentiment());
        if (dto.getMinCredibility() != null)
            pref.setMinCredibility(dto.getMinCredibility());
        if (dto.getMaxBias() != null)
            pref.setMaxBias(dto.getMaxBias());
        if (dto.getLanguagePreference() != null)
            pref.setLanguagePreference(dto.getLanguagePreference());
        if (dto.getShowDuplicates() != null)
            pref.setShowDuplicates(dto.getShowDuplicates());
        if (dto.getPreferredTopics() != null)
            pref.setPreferredTopics(dto.getPreferredTopics());

        pref.setLastUpdated(LocalDateTime.now());

        return mapToDTO(repository.save(pref));
    }

    private UserPreference createDefaultPreferences(Long userId) {
        return UserPreference.builder()
                .userId(userId)
                .minCredibility(5.0)
                .maxBias(0.8)
                .showDuplicates(false)
                .categoryWeights("{}")
                .sourceWeights("{}")
                .sentimentPreference("NEUTRAL")
                .languagePreference("en")
                .lastUpdated(LocalDateTime.now())
                .build();
    }

    private UserPreferenceResponseDTO mapToDTO(UserPreference pref) {
        Map<String, Double> catWeights = new HashMap<>();
        Map<String, Double> srcWeights = new HashMap<>();
        try {
            if (pref.getCategoryWeights() != null)
                catWeights = objectMapper.readValue(pref.getCategoryWeights(),
                        new TypeReference<Map<String, Double>>() {
                        });
            if (pref.getSourceWeights() != null)
                srcWeights = objectMapper.readValue(pref.getSourceWeights(), new TypeReference<Map<String, Double>>() {
                });
        } catch (JsonProcessingException e) {
            // Log error, return empty maps
        }

        return UserPreferenceResponseDTO.builder()
                .userId(pref.getUserId())
                .categoryWeights(catWeights)
                .sourceWeights(srcWeights)
                .preferredSentiment(pref.getSentimentPreference())
                .minCredibility(pref.getMinCredibility())
                .maxBias(pref.getMaxBias())
                .languagePreference(pref.getLanguagePreference())
                .showDuplicates(pref.getShowDuplicates())
                .preferredTopics(pref.getPreferredTopics())
                .lastUpdated(pref.getLastUpdated())
                .build();
    }
}
