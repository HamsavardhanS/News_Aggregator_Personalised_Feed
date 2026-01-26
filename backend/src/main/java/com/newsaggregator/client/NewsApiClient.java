package com.newsaggregator.client;

import com.newsaggregator.config.NewsApiProperties;
import com.newsaggregator.dto.RawArticle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NewsApiClient {

    private final NewsApiProperties properties;
    private final RestTemplate restTemplate = new RestTemplate();
    private final com.newsaggregator.repository.ApiCacheRepository cacheRepository;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();

    public List<RawArticle> fetchArticles() {
        String cacheKey = "newsapi_top_headlines_" + properties.getCountry();

        // 1. Try Cache first
        java.util.Optional<com.newsaggregator.model.ApiCache> cached = cacheRepository.findByCacheKey(cacheKey);
        if (cached.isPresent()) {
            // Check if not expired
            if (cached.get().getExpiresAt() != null && cached.get().getExpiresAt().isAfter(LocalDateTime.now())) {
                try {
                    // Deserialize cached JSON
                    Map<String, Object> response = objectMapper.readValue(cached.get().getCacheValue(), Map.class);
                    if (response != null) {
                        List<Map<String, Object>> articles = (List<Map<String, Object>>) response.get("articles");
                        if (articles != null)
                            return articles.stream().map(this::mapToRawArticle).toList();
                    }
                } catch (Exception e) {
                    log.error("Cache deserialization failed", e);
                }
            }
        }

        if ("dummy_key".equals(properties.getApiKey())) {
            log.info("NewsAPI key is not configured. Skipping.");
            return Collections.emptyList();
        }

        try {
            String url = UriComponentsBuilder.fromHttpUrl(properties.getBaseUrl())
                    .queryParam("apiKey", properties.getApiKey())
                    .queryParam("country", properties.getCountry())
                    .queryParam("pageSize", properties.getPageSize())
                    .toUriString();

            String jsonResponse = restTemplate.getForObject(url, String.class); // Get as String for caching

            if (jsonResponse != null) {
                // 2. Save to Cache
                com.newsaggregator.model.ApiCache newCache = cached.orElse(new com.newsaggregator.model.ApiCache());
                newCache.setCacheKey(cacheKey);
                newCache.setCacheValue(jsonResponse);
                newCache.setSource("NewsAPI");
                newCache.setExpiresAt(LocalDateTime.now().plusMinutes(15));
                newCache.setCreatedAt(LocalDateTime.now());
                cacheRepository.save(newCache);

                Map<String, Object> response = objectMapper.readValue(jsonResponse, Map.class);
                if (response != null && "ok".equals(response.get("status"))) {
                    List<Map<String, Object>> articles = (List<Map<String, Object>>) response.get("articles");
                    if (articles != null) {
                        return articles.stream().map(this::mapToRawArticle).toList();
                    }
                }
            }
        } catch (Exception e) {
            log.error("Failed to fetch from NewsAPI: {}", e.getMessage());
        }
        return Collections.emptyList();
    }

    private RawArticle mapToRawArticle(Map<String, Object> data) {
        Map<String, Object> source = (Map<String, Object>) data.get("source");
        String sourceName = source != null ? (String) source.get("name") : "NewsAPI";

        String publishedAtStr = (String) data.get("publishedAt");
        LocalDateTime publishedAt = LocalDateTime.now();
        if (publishedAtStr != null) {
            try {
                publishedAt = LocalDateTime.parse(publishedAtStr, DateTimeFormatter.ISO_DATE_TIME);
            } catch (Exception ignored) {
            }
        }

        return RawArticle.builder()
                .title((String) data.get("title"))
                .description((String) data.get("description"))
                .content((String) data.get("content"))
                .sourceName(sourceName)
                .author((String) data.get("author"))
                .url((String) data.get("url"))
                .imageUrl((String) data.get("urlToImage"))
                .publishedAt(publishedAt)
                .externalId((String) data.get("url")) // URL is a good unique ID
                .language(detectLanguage((String) data.get("title")))
                .build();
    }

    private String detectLanguage(String text) {
        if (text == null)
            return "en";
        // Simple heuristic: if text contains Devanagari script, it's Hindi
        for (char c : text.toCharArray()) {
            if (Character.UnicodeBlock.of(c) == Character.UnicodeBlock.DEVANAGARI) {
                return "hi";
            }
            if (Character.UnicodeBlock.of(c) == Character.UnicodeBlock.TAMIL) {
                return "ta";
            }
            if (Character.UnicodeBlock.of(c) == Character.UnicodeBlock.TELUGU) {
                return "te";
            }
        }
        return "en"; // Default to English if no strong signal
    }
}
