package com.newsaggregator.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class BiasResponseDTO {
    private Double biasScore;
    private String biasCategory;
    private Double confidence;
    private List<String> detectedIndicators;
    private List<String> loadedWords;
}
