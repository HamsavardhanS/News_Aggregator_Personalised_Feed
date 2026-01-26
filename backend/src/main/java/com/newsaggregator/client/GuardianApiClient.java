package com.newsaggregator.client;

import com.newsaggregator.config.GuardianApiProperties;
import com.newsaggregator.dto.RawArticle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class GuardianApiClient {

    private final GuardianApiProperties properties;
    private final RestTemplate restTemplate = new RestTemplate();

    public List<RawArticle> fetchArticles() {
        if ("dummy_key".equals(properties.getApiKey())) {
            log.info("Guardian API key is not configured. Skipping.");
            return Collections.emptyList();
        }

        try {
            String url = UriComponentsBuilder.fromHttpUrl(properties.getBaseUrl())
                    .queryParam("api-key", properties.getApiKey())
                    .queryParam("page-size", properties.getPageSize())
                    .queryParam("show-fields", "headline,trailText,bodyText,thumbnail,byline")
                    .toUriString();

            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response != null) {
                Map<String, Object> responseBody = (Map<String, Object>) response.get("response");
                if (responseBody != null && "ok".equals(responseBody.get("status"))) {
                    List<Map<String, Object>> results = (List<Map<String, Object>>) responseBody.get("results");
                    if (results != null) {
                        return results.stream().map(this::mapToRawArticle).toList();
                    }
                }
            }
        } catch (Exception e) {
            log.error("Failed to fetch from Guardian API: {}", e.getMessage());
        }
        return Collections.emptyList();
    }

    private RawArticle mapToRawArticle(Map<String, Object> data) {
        Map<String, Object> fields = (Map<String, Object>) data.get("fields");
        String title = (String) data.get("webTitle");
        String url = (String) data.get("webUrl");
        String dateStr = (String) data.get("webPublicationDate");

        String description = "";
        String content = "";
        String author = "";
        String imageUrl = "";

        if (fields != null) {
            description = (String) fields.get("trailText");
            content = (String) fields.get("bodyText");
            author = (String) fields.get("byline");
            imageUrl = (String) fields.get("thumbnail");
        }

        LocalDateTime publishedAt = LocalDateTime.now();
        if (dateStr != null) {
            try {
                publishedAt = LocalDateTime.parse(dateStr, DateTimeFormatter.ISO_DATE_TIME);
            } catch (Exception ignored) {
            }
        }

        return RawArticle.builder()
                .title(title)
                .description(description)
                .content(content)
                .sourceName("The Guardian")
                .author(author)
                .url(url)
                .imageUrl(imageUrl)
                .publishedAt(publishedAt)
                .externalId(url)
                .language("en")
                .build();
    }
}
