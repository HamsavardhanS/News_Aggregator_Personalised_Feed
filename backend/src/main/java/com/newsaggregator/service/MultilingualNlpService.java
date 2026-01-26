package com.newsaggregator.service;

import com.newsaggregator.model.Article;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
@Slf4j
public class MultilingualNlpService {

    private final Random random = new Random();

    // Multilingual Topic Keywords (Simple Mock Strategy for Demo)
    private static final Map<String, String> MULTI_TOPICS = new HashMap<>();

    static {
        // Hindi
        MULTI_TOPICS.put("चुनाव", "POLITICS"); // Election
        MULTI_TOPICS.put("सरकार", "POLITICS"); // Government
        MULTI_TOPICS.put("क्रिकेट", "SPORTS"); // Cricket
        MULTI_TOPICS.put("बाजार", "ECONOMY"); // Market

        // Tamil
        MULTI_TOPICS.put("தேர்தல்", "POLITICS"); // Election
        MULTI_TOPICS.put("அரசியல்", "POLITICS"); // Politics
        MULTI_TOPICS.put("கிரிக்கெட்", "SPORTS"); // Cricket
        MULTI_TOPICS.put("பொருளாதாரம்", "ECONOMY"); // Economy

        // Spanish
        MULTI_TOPICS.put("elecciones", "POLITICS");
        MULTI_TOPICS.put("fútbol", "SPORTS");
        MULTI_TOPICS.put("economía", "ECONOMY");

        // French
        MULTI_TOPICS.put("élection", "POLITICS");
        MULTI_TOPICS.put("football", "SPORTS");
        MULTI_TOPICS.put("économie", "ECONOMY");
    }

    public void analyzeMultilingualArticle(Article article, String languageCode) {
        log.info("Running Multilingual NLP for language: {}", languageCode);

        // 1. Determine Topic (Multilingual Keyword Match)
        String topic = determineTopic(article.getTitle() + " " + article.getDescription());
        article.setTopic(topic);
        log.info("NLP Topic: {}", topic);

        // 2. Sentiment (Simulate Multilingual Model)
        // In a real system, we'd call an API like XLM-Roberta here.
        double sentimentScore = 0.5 + (random.nextDouble() - 0.5) * 0.8;
        String sentimentLabel = "NEUTRAL";
        if (sentimentScore > 0.6)
            sentimentLabel = "POSITIVE";
        if (sentimentScore < 0.4)
            sentimentLabel = "NEGATIVE";

        article.setSentiment(sentimentLabel);
        article.setSentimentScore(sentimentScore);
        article.setSentimentConfidence(0.85); // High confidence for demo
        log.info("NLP Sentiment: {} ({:.2f})", sentimentLabel, sentimentScore);

        // 3. Bias (Simulate Framing Analysis)
        String biasLabel = "CENTER";
        double rawBias = random.nextDouble();
        if (rawBias < 0.3)
            biasLabel = "LEFT";
        else if (rawBias > 0.7)
            biasLabel = "RIGHT";

        article.setBiasCategory(biasLabel);
        article.setBiasScore(rawBias * 100);
        article.setBiasConfidence(0.75);
        log.info("NLP Bias: {} ({:.2f})", biasLabel, rawBias * 100);
    }

    private String determineTopic(String text) {
        if (text == null)
            return "GENERAL";
        String lower = text.toLowerCase();

        for (Map.Entry<String, String> entry : MULTI_TOPICS.entrySet()) {
            if (lower.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return "GENERAL";
    }
}
