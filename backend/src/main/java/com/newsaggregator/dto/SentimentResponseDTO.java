package com.newsaggregator.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SentimentResponseDTO {
    private Double score;
    private String sentimentLabel;
    private Double confidence;
    private List<String> drivingKeywords;
    private String negationDetails;
}
