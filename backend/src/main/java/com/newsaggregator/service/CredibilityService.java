package com.newsaggregator.service;

import com.newsaggregator.model.Article;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class CredibilityService {

    private static final Map<String, Double> SOURCE_REPUTATION = Map.ofEntries(
            Map.entry("bbc", 9.0),
            Map.entry("reuters", 9.5),
            Map.entry("ap", 9.5),
            Map.entry("guardian", 8.5),
            Map.entry("nytimes", 8.5),
            Map.entry("cnn", 7.0),
            Map.entry("fox", 6.0),
            Map.entry("techdaily", 7.5), // Mock
            Map.entry("financefear", 5.0), // Mock
            Map.entry("goodnews", 6.0), // Mock
            Map.entry("espn", 8.0),
            Map.entry("simplecast", 7.5));

    public void calculateCredibility(Article article) {
        // 1. Accuracy Component (Proxy: Source Reputation)
        double accuracy = getSourceReputation(article.getSourceName());

        // 2. Bias Neutrality (0-10)
        // Inverse of Bias Score (which is 0-100).
        // If Bias is 0, Neutrality is 10. If Bias is 100, Neutrality is 0.
        double biasNeutrality = Math.max(0, 10.0 - (article.getBiasScore() / 10.0));

        // 3. Non-Sensationalism (0-10)
        // We can infer this from Sentiment Intensity or re-use Bias Score if we don't
        // have a separate Sensational score.
        // BiasDetectionService adds +15 for CAPS/Punctuation and +10 for Sensational
        // words.
        // So Bias Score is actually a good proxy for Sensationalism too.
        // For variety, let's look at Sentiment Intensity.
        // Detailed Logic: Use Sentiment Confidence? No.
        // Let's use Bias Score again but weighted differently or assume strictly
        // sensational bias.
        // Actually, let's treat Non-Sensationalism as related to the presence of "All
        // Caps" or "Excess Punctuation" detected keywords.
        double nonSensational = calculateNonSensationalism(article);

        // Formula: Accuracy * 0.4 + BiasNeutrality * 0.3 + NonSensational * 0.3
        double finalScore = (accuracy * 0.4) + (biasNeutrality * 0.3) + (nonSensational * 0.3);

        article.setCredibilityScore(finalScore);
    }

    private double getSourceReputation(String sourceName) {
        if (sourceName == null)
            return 5.0;
        String normalized = sourceName.toLowerCase().replaceAll("[^a-z]", "");

        return SOURCE_REPUTATION.entrySet().stream()
                .filter(e -> normalized.contains(e.getKey()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(6.0); // Default for unknown sources
    }

    private double calculateNonSensationalism(Article article) {
        double score = 10.0;
        if (article.getBiasedKeywords() != null) {
            if (article.getBiasedKeywords().contains("ALL_CAPS"))
                score -= 3.0;
            if (article.getBiasedKeywords().contains("EXCESS_PUNCTUATION"))
                score -= 3.0;
            if (article.getBiasedKeywords().contains("CONFLICT"))
                score -= 1.0;
            // Sensational words are usually part of the keywords too
        }
        return Math.max(0, score);
    }
}
