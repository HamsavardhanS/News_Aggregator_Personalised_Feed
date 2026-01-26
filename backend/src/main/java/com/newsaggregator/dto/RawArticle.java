package com.newsaggregator.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RawArticle {
    private String externalId;
    private String title;
    private String description;
    private String content;
    private String sourceName;
    private String author;
    private String url;
    private String imageUrl;
    private LocalDateTime publishedAt;
    private String language;
}
