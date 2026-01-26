package com.newsaggregator.service;

import com.newsaggregator.dto.SentimentResponseDTO;
import com.newsaggregator.model.Article;
import com.newsaggregator.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SentimentExplanationService {

    private final ArticleRepository articleRepository;

    // Duplicating specific lexicons here for explainability purposes (or can be
    // made public in shared file)
    private static final Set<String> POSITIVE_WORDS = Set.of("breakthrough", "victory", "success", "save", "gain",
            "happy", "bullish", "growth", "love", "win");
    private static final Set<String> NEGATIVE_WORDS = Set.of("crash", "panic", "disease", "death", "fail", "loss",
            "fear", "crisis", "war", "damage");

    public SentimentResponseDTO analyzeAndExplain(Long articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found"));

        // Use stored keywords if available (Consistency with Card View)
        if (article.getDrivingKeywords() != null && !article.getDrivingKeywords().isEmpty()) {
            return SentimentResponseDTO.builder()
                    .score(article.getSentimentScore())
                    .sentimentLabel(article.getSentiment())
                    .confidence(article.getSentimentConfidence())
                    .drivingKeywords(article.getDrivingKeywords())
                    .negationDetails("Derived from advanced analysis pipeline.")
                    .build();
        }

        return explainSentiment(article.getTitle() + " " + article.getDescription());
    }

    public SentimentResponseDTO explainSentiment(String text) {
        List<String> words = Arrays.asList(text.toLowerCase().split("\\W+"));
        List<String> drivingKeywords = new ArrayList<>();
        double score = 0;
        int hitCount = 0;

        for (String word : words) {
            if (POSITIVE_WORDS.contains(word)) {
                score += 1.0;
                drivingKeywords.add(word + " (+)");
                hitCount++;
            } else if (NEGATIVE_WORDS.contains(word)) {
                score -= 1.0;
                drivingKeywords.add(word + " (-)");
                hitCount++;
            }
        }

        // Normalize -10 to +10 roughly
        double normalizedScore = Math.max(-10, Math.min(10, score));
        String label = "NEUTRAL";
        if (normalizedScore > 2)
            label = "POSITIVE";
        else if (normalizedScore < -2)
            label = "NEGATIVE";

        double confidence = Math.min(1.0, hitCount * 0.15); // More hits = more confidence

        return SentimentResponseDTO.builder()
                .score(normalizedScore)
                .sentimentLabel(label)
                .confidence(confidence)
                .drivingKeywords(drivingKeywords)
                .negationDetails("No active negation detected (heuristic).") // Placeholder for complex logic
                .build();
    }
}
