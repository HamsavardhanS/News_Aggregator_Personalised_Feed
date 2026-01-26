package com.newsaggregator.service;

import com.newsaggregator.model.TrendingTopic;
import com.newsaggregator.repository.ArticleRepository;
import com.newsaggregator.repository.TrendingTopicRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrendingService {

    private final ArticleRepository articleRepository;
    private final TrendingTopicRepository trendingRepository;

    @Scheduled(fixedRate = 900000) // Run every 15 minutes
    public int updateTrends() {
        log.info("Updating trends...");
        LocalDateTime now = LocalDateTime.now();

        // 1. Primary Strategy: High Quality Recent Articles
        // Relaxed criteria: 48h window, credibility > 5.0
        List<com.newsaggregator.model.Article> candidates = articleRepository.findRecentHighQualityArticles(
                5.0, now.minusHours(48), org.springframework.data.domain.PageRequest.of(0, 50));

        log.info("Found {} candidate articles for trending (Strategy: High Quality).", candidates.size());

        // 2. Fallback Strategy: Just Recent Articles (if strict quality filter returns
        // empty)
        if (candidates.isEmpty()) {
            log.warn("No high-quality trending candidates found. Falling back to most recent articles.");
            // Re-query with 0.0 credibility threshold
            candidates = articleRepository.findRecentHighQualityArticles(
                    0.0, now.minusHours(48), org.springframework.data.domain.PageRequest.of(0, 50)); // Increased limit
        }

        trendingRepository.deleteAll(); // Clear old trends

        if (candidates.isEmpty()) {
            log.info("No articles found to calculate trends. Waiting for ingestion.");
            return 0;
        }

        // Group by similar topics (Simple Logic: Same Category + Keyword Overlap would
        // be better,
        // but for now we map Top Articles as Trends directly to ensure mapping exists)
        int rank = 1;
        for (com.newsaggregator.model.Article a : candidates) {
            if (rank > 12)
                break; // Top 12

            saveTrend(a, rank);
            rank++;
        }
        return rank - 1;
    }

    private void saveTrend(com.newsaggregator.model.Article a, int rank) {
        TrendingTopic topic = TrendingTopic.builder()
                .topic(a.getTitle()) // THE HEADLINE is the trend
                .category(a.getCategory())
                .trendCategory(rank <= 3 ? "BREAKING" : "TOP STORY")
                .trendingScore(100.0 - rank) // Simple ranking score
                .trendMomentum(1.0 + (12 - rank) * 0.8) // Simulated momentum
                .articleCount24h(1)
                .lastUpdated(LocalDateTime.now())
                .build();

        trendingRepository.save(topic);
    }

    private Map<String, Long> countKeywords(List<String> titles) {
        Map<String, Long> counts = new HashMap<>();
        for (String t : titles) {
            Arrays.stream(t.toLowerCase().split("\\W+"))
                    .filter(w -> w.length() > 3)
                    .forEach(w -> counts.merge(w, 1L, Long::sum));
        }
        return counts;
    }
}
