package com.newsaggregator.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "newsapi")
public class NewsApiProperties {
    private String baseUrl;
    private String apiKey;
    private String country;
    private int pageSize;
}
