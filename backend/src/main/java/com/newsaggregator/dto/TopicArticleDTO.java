package com.newsaggregator.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TopicArticleDTO {
    private Long id;
    private String title;
    private String sourceName;
    private LocalDateTime publishedAt;
    private Double sentimentScore;
}
