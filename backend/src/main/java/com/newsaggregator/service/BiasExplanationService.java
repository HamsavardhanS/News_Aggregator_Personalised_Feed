package com.newsaggregator.service;

import com.newsaggregator.dto.BiasResponseDTO;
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
public class BiasExplanationService {

    private final ArticleRepository articleRepository;

    private static final Set<String> LOADED_WORDS = Set.of("shocking", "disaster", "radical", "corrupt", "destroy",
            "miracle", "stunning", "blast", "slam");

    public BiasResponseDTO analyzeAndExplain(Long articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found"));

        // Use stored keywords if available (Consistency with Card View)
        if (article.getBiasedKeywords() != null && !article.getBiasedKeywords().isEmpty()) {
            return BiasResponseDTO.builder()
                    .biasScore(article.getBiasScore() / 100.0) // Normalize to 0-1 if DTO expects that
                    .biasCategory(article.getBiasCategory())
                    .confidence(article.getBiasConfidence())
                    .detectedIndicators(article.getBiasedKeywords()) // Map keywords to indicators
                    .loadedWords(article.getBiasedKeywords())
                    .build();
        }

        return explainBias(article.getTitle() + " " + article.getDescription());
    }

    public BiasResponseDTO explainBias(String text) {
        List<String> words = Arrays.asList(text.toLowerCase().split("\\W+"));
        List<String> detectedIndicators = new ArrayList<>();
        List<String> loadedWordsFound = new ArrayList<>();

        double biasScore = 0.0; // 0.0 to 1.0 (1.0 = highly biased)

        // Check for Loaded Words
        for (String word : words) {
            if (LOADED_WORDS.contains(word)) {
                biasScore += 0.2;
                loadedWordsFound.add(word);
            }
        }

        // Check for exclamation abuse
        if (text.contains("!!!") || text.endsWith("!!")) {
            biasScore += 0.3;
            detectedIndicators.add("Excessive Punctuation");
        }

        // Check for ALL CAPS (heuristic: count uppercase words > 4 chars)
        long allCapsCount = Arrays.stream(text.split("\\s+"))
                .filter(w -> w.length() > 3 && w.matches("[A-Z]+"))
                .count();
        if (allCapsCount > 0) {
            biasScore += 0.2 * allCapsCount;
            detectedIndicators.add("Capitalization Emphasis");
        }

        biasScore = Math.min(1.0, biasScore);

        String category = "NEUTRAL";
        if (biasScore > 0.6)
            category = "HIGHLY_BIASED";
        else if (biasScore > 0.3)
            category = "OPINIONATED";

        return BiasResponseDTO.builder()
                .biasScore(biasScore)
                .biasCategory(category)
                .confidence(0.8) // heuristic confidence
                .detectedIndicators(detectedIndicators)
                .loadedWords(loadedWordsFound)
                .build();
    }
}
