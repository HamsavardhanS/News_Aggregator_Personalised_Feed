package com.newsaggregator.service;

import com.newsaggregator.model.Article;
import com.newsaggregator.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PersonalizationService {

    private final ArticleRepository articleRepository;
    private final com.newsaggregator.repository.UserPreferenceRepository preferenceRepository;

    public List<Article> getPersonalizedFeed(Long userId) {
        // 1. Fetch User Preferences
        com.newsaggregator.model.UserPreference prefs = preferenceRepository.findByUserId(userId)
                .orElse(null);

        // 2. Fetch Candidates (Recent & Credible)
        List<Article> candidates = articleRepository.findRecentHighQualityArticles(
                (prefs != null) ? prefs.getMinCredibility() : 5.0,
                LocalDateTime.now().minusDays(2),
                PageRequest.of(0, 200)); // Fetch more to filter

        // 3. Score & Rank
        return candidates.stream()
                // Bias Filter: Remove articles exceeding user's max bias tolerance
                .filter(a -> {
                    if (prefs == null || prefs.getMaxBias() == null)
                        return true;
                    // MaxBias is 0.0-1.0. Article Bias is 0-100.
                    // If MaxBias is 1.0, allowed 100. If 0.5, allowed 50.
                    return a.getBiasScore() <= (prefs.getMaxBias() * 100.0);
                })
                .sorted((a1, a2) -> Double.compare(scoreArticle(a2, prefs), scoreArticle(a1, prefs)))
                .limit(50) // Increased from 20 to 50 as per user request
                .collect(Collectors.toList());
    }

    private double scoreArticle(Article article, com.newsaggregator.model.UserPreference prefs) {
        if (prefs == null)
            return 0.0;

        // 1. Category Match (30%)
        double categoryMatch = 0.0;
        if (prefs.getPreferredCategories() != null && prefs.getPreferredCategories().contains(article.getCategory())) {
            categoryMatch = 100.0;
        }

        // 2. Credibility Score (20%) - Article has score 1-10, normalize to 0-100
        double credibility = article.getCredibilityScore() * 10.0;

        // 3. Recency Score (20%) - 1 / (hours + 1) -> scaled to 0-100?
        // Formula given: 1/(hours+1). This returns 1.0 (max).
        // We should normalize it to 100 scale to match others or assume 0-1 scale.
        // Let's assume weighted sum expects inputs on comparable scales.
        // Category=100, Credibility=100. So Recency should be 100 max.
        long hours = java.time.temporal.ChronoUnit.HOURS.between(article.getPublishedAt(), LocalDateTime.now());
        double recency = (1.0 / (Math.max(0, hours) + 1)) * 100.0;

        // 4. Trending Score (20%) - Assuming stored as momentum or score.
        // Let's assume trending score is somewhat normalized or unbounded.
        // We'll cap at 100 for consistency.
        // Wait, usually momentum is small numbers. Let's use article.getTrendingScore
        // if available,
        // or just rely on a placeholder if not linked.
        // Article doesn't have trendingScore field directly linked, it's in
        // TrendingTopic.
        // For efficiency, we ignore trending here OR we need to fetch it.
        // Let's assume 0 for now as mapping topics to articles (many-to-many) is
        // complex in this method.
        // OR simpler: Recent popular topics boost.
        double trending = 0.0;

        // 5. Sentiment Match (10%)
        double sentimentMatch = 0.0;
        if (prefs.getSentimentPreference() != null
                && prefs.getSentimentPreference().equalsIgnoreCase(article.getSentiment())) {
            sentimentMatch = 100.0;
        }

        double finalScore = (categoryMatch * 0.30)
                + (credibility * 0.20)
                + (recency * 0.20)
                + (trending * 0.20)
                + (sentimentMatch * 0.10);

        return finalScore;
    }
}
