package com.newsaggregator.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;

@Service
@Slf4j
public class SentimentAnalysisService {

    private final Set<String> positiveWords = new HashSet<>();
    private final Set<String> negativeWords = new HashSet<>();

    @PostConstruct
    public void loadLexicons() {
        loadLexicon("lexicon/positive.txt", positiveWords);
        loadLexicon("lexicon/negative.txt", negativeWords);
        log.info("Loaded {} positive and {} negative words.", positiveWords.size(), negativeWords.size());
    }

    private void loadLexicon(String path, Set<String> targetSet) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new ClassPathResource(path).getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                targetSet.add(line.trim().toLowerCase());
            }
        } catch (IOException e) {
            log.error("Failed to load lexicon: " + path, e);
        }
    }

    public void calculateSentiment(com.newsaggregator.model.Article article) {
        String title = article.getTitle() != null ? article.getTitle() : "";
        String content = article.getDescription() != null ? article.getDescription() : ""; // Using description as
                                                                                           // content proxy

        double[] titleScores = analyzeText(title);
        double[] contentScores = analyzeText(content);

        // score = (positive_title_words * 2) + (positive_content_words * 1)
        // - (negative_title_words * 2.5) - (negative_content_words * 1.5)
        // News is naturally negative; we boost negative detection to ensure we catch
        // it,
        // but we also need a "safe zone" for neutral.
        double rawScore = (titleScores[0] * 2.0) + (contentScores[0] * 1.0)
                - (titleScores[1] * 2.5) - (contentScores[1] * 1.5);

        // Thresholds - Stricter "Positive"
        String sentiment;
        if (rawScore > 0.0) // Any net positive is positive, but...
            sentiment = "POSITIVE";
        else if (rawScore < -0.5) // Slight negative tolerance before flagging
            sentiment = "NEGATIVE";
        else
            sentiment = "NEUTRAL";

        // Refinement: If it's effectively 0, force Neutral
        if (Math.abs(rawScore) < 0.1)
            sentiment = "NEUTRAL";

        // Normalized Score: |score| / totalWords
        double totalMeaningfulWords = titleScores[2] + contentScores[2];
        double sentimentScore = (totalMeaningfulWords > 0) ? (Math.abs(rawScore) / totalMeaningfulWords) : 0.0;
        sentimentScore = Math.min(1.0, sentimentScore); // Cap at 1.0

        // Confidence: (positiveWords + negativeWords) / totalWords
        double totalHits = titleScores[0] + titleScores[1] + contentScores[0] + contentScores[1];
        double totalWords = title.split("\\W+").length + content.split("\\W+").length;
        double confidence = (totalWords > 0) ? (totalHits / totalWords) : 0.0;

        article.setSentiment(sentiment);
        article.setSentimentScore(sentimentScore);
        article.setSentimentConfidence(confidence);
    }

    // Returns [posCount, negCount, meaningfulWordCount]
    private double[] analyzeText(String text) {
        if (text == null || text.isEmpty())
            return new double[] { 0, 0, 0 };

        String[] words = text.toLowerCase().split("\\W+");
        double posCount = 0;
        double negCount = 0;

        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            if (word.length() < 3)
                continue;

            boolean isPos = isMatch(word, positiveWords);
            boolean isNeg = isMatch(word, negativeWords);

            // "not good" -> treat "good" as negative
            // "not bad" -> treat "bad" as positive
            if (i > 0) {
                String prev = words[i - 1];
                if (Set.of("not", "no", "never", "don't").contains(prev)) {
                    if (isPos) {
                        isPos = false;
                        isNeg = true;
                    } // not good -> negative
                    else if (isNeg) {
                        isNeg = false;
                        isPos = true;
                    } // not bad -> positive
                }
            }

            if (isPos)
                posCount++;
            if (isNeg)
                negCount++;
        }
        return new double[] { posCount, negCount, words.length };
    }

    private boolean isMatch(String word, Set<String> lexicon) {
        if (lexicon.contains(word))
            return true;
        // Simple stemming
        if (word.endsWith("s") && lexicon.contains(word.substring(0, word.length() - 1)))
            return true;
        if (word.endsWith("ed") && lexicon.contains(word.substring(0, word.length() - 2)))
            return true;
        if (word.endsWith("ing") && lexicon.contains(word.substring(0, word.length() - 3)))
            return true;
        return false;
    }

    // Deprecated old method, keeping for compatibility if needed or removing
    public double calculateSentimentScore(String text) {
        return analyzeText(text)[0] - analyzeText(text)[1]; // simplified
    }

    public String getSentimentLabel(double score) {
        // Only for compatibility
        return score > 0 ? "POSITIVE" : "NEGATIVE";
    }
}
