package com.newsaggregator.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "guardian")
public class GuardianApiProperties {
    private String baseUrl;
    private String apiKey;
    private int pageSize;
}
