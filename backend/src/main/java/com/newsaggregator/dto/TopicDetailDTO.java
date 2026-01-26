package com.newsaggregator.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class TopicDetailDTO {
    private String topicName;
    private String category;
    private Integer articleCount;
    private Double engagementScore; // Interactions or momentum
    private List<TopicArticleDTO> topArticles;
    private List<String> relatedTopics;
}
