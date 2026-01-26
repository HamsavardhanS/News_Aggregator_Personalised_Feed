package com.newsaggregator.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class KeywordDTO {
    private String keyword;
    private String category;
    private Long frequency;
    private Double trendingScore;
}
