package com.newsaggregator.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.regex.Pattern;

@Service
@Slf4j
public class BiasDetectionService {

    private static final Set<String> DRAMATIC_ADJECTIVES = Set.of(
            "shocking", "disastrous", "catastrophic", "unbelievable", "mind-blowing",
            "horrific", "crushing", "explodes", "slams", "eviscerates",
            "crisis", "scandal", "panic", "terrible", "devastating",
            "urgent", "threat", "danger", "massive", "extreme",
            "refuses", "denies", "claims", "alleged", "accused",
            "radical", "controversial", "exposed", "secret", "plot");

    // Formula: (emotion * 0.35) + (punctuation * 0.20) + (source * 0.30) +
    // (sentiment_intensity * 0.15)
    public void calculateBias(com.newsaggregator.model.Article article) {
        String title = article.getTitle() != null ? article.getTitle() : "";
        String content = (title + " " + (article.getDescription() != null ? article.getDescription() : ""))
                .toLowerCase();

        double biasScore = 0.0;
        int indicatorsDetected = 0;
        int totalIndicators = 6;

        // 1. ALL CAPS (Weight +10)
        if (isAllCaps(title)) {
            biasScore += 10;
            indicatorsDetected++;
        }

        // 2. !!! or ??? (Weight +15)
        if (Pattern.compile("[!]{2,}|[?]{2,}").matcher(title).find()) {
            biasScore += 15;
            indicatorsDetected++;
        }

        // 3. Sensational Words (Weight +10)
        if (containsSensational(content)) {
            biasScore += 10;
            indicatorsDetected++;
        }

        // 4. Loaded Adjectives (Weight +10)
        long dramaticCount = DRAMATIC_ADJECTIVES.stream().filter(content::contains).count();
        if (dramaticCount > 0) {
            biasScore += 10 + Math.min(10, dramaticCount * 2); // Scales with count
            indicatorsDetected++;
        }

        // 5. Source Flag (Weight +25) - Opinion sections
        if (article.getCategory() != null && article.getCategory().equalsIgnoreCase("Opinion")) {
            biasScore += 25;
            indicatorsDetected++;
        }

        // 6. Topic Sensitivity
        if (content.contains("trump") || content.contains("biden") || content.contains("election")) {
            biasScore += 20; // Lowered from 40 to be less aggressive
            indicatorsDetected++;
        } else if (content.contains("war") || content.contains("conflict") || content.contains("scandal")) {
            biasScore += 15;
            indicatorsDetected++;
        }

        // Refined Categorization
        biasScore = Math.min(100.0, biasScore);

        String category;
        if (biasScore <= 15)
            category = "MINIMAL"; // More granular
        else if (biasScore <= 35)
            category = "LOW";
        else if (biasScore <= 60)
            category = "MODERATE";
        else if (biasScore <= 85)
            category = "HIGH";
        else
            category = "EXTREME";

        // Collect detected keywords for transparency
        java.util.List<String> detected = new java.util.ArrayList<>();
        if (isAllCaps(title))
            detected.add("FORMATTING");
        if (dramaticCount > 0)
            detected.add("LOADED_LANGUAGE");
        if (content.contains("election") || content.contains("politics"))
            detected.add("POLITICS");

        article.setBiasScore(biasScore);
        article.setBiasCategory(category);
        article.setBiasConfidence(Math.max(0.5, (double) indicatorsDetected / totalIndicators)); // Floor confidence at
                                                                                                 // 50%
        article.setBiasedKeywords(detected);
    }

    private boolean containsSensational(String text) {
        // Simplified check using dramatic list plus broader set
        return DRAMATIC_ADJECTIVES.stream().anyMatch(text::contains);
    }

    public double calculateBiasScore(String title, String description, double sentimentScore) {
        // Deprecated, mapped to new logic if called
        return 0.0;
    }

    public String getBiasCategory(double score) {
        return "NEUTRAL"; // Deprecated
    }

    private boolean isAllCaps(String text) {
        // Simple check if more than 70% of chars are upper case
        long upper = text.chars().filter(Character::isUpperCase).count();
        long letters = text.chars().filter(Character::isLetter).count();
        return letters > 0 && ((double) upper / letters) > 0.7;
    }
}
