package com.newsaggregator.service;

import com.newsaggregator.model.Article;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
@Slf4j
public class NlpAnalysisService {

    private final Random random = new Random();
    private static final Map<String, String> TOPIC_KEYWORDS = new HashMap<>();

    static {
        TOPIC_KEYWORDS.put("election", "POLITICS");
        TOPIC_KEYWORDS.put("senate", "POLITICS");
        TOPIC_KEYWORDS.put("congress", "POLITICS");
        TOPIC_KEYWORDS.put("biden", "POLITICS");
        TOPIC_KEYWORDS.put("trump", "POLITICS");
        TOPIC_KEYWORDS.put("policy", "POLITICS");

        TOPIC_KEYWORDS.put("nfl", "SPORTS");
        TOPIC_KEYWORDS.put("nba", "SPORTS");
        TOPIC_KEYWORDS.put("espn", "SPORTS");
        TOPIC_KEYWORDS.put("cricket", "SPORTS");
        TOPIC_KEYWORDS.put("football", "SPORTS");
        TOPIC_KEYWORDS.put("score", "SPORTS");

        TOPIC_KEYWORDS.put("apple", "TECHNOLOGY");
        TOPIC_KEYWORDS.put("google", "TECHNOLOGY");
        TOPIC_KEYWORDS.put("ai", "TECHNOLOGY");
        TOPIC_KEYWORDS.put("startup", "TECHNOLOGY");
        TOPIC_KEYWORDS.put("crypto", "TECHNOLOGY");
        TOPIC_KEYWORDS.put("spacex", "TECHNOLOGY");

        TOPIC_KEYWORDS.put("market", "ECONOMY");
        TOPIC_KEYWORDS.put("stock", "ECONOMY");
        TOPIC_KEYWORDS.put("inflation", "ECONOMY");
        TOPIC_KEYWORDS.put("bank", "ECONOMY");
        TOPIC_KEYWORDS.put("recession", "ECONOMY");

        TOPIC_KEYWORDS.put("war", "CRISIS");
        TOPIC_KEYWORDS.put("attack", "CRISIS");
        TOPIC_KEYWORDS.put("blast", "CRISIS");
        TOPIC_KEYWORDS.put("earthquake", "CRISIS");
    }

    public void analyzeArticle(Article article) {
        log.info("Running NLP Analysis for Article: {}", article.getTitle());

        // 1. Simulate API Latency
        try {
            // Thread.sleep(50); // Minimal delay
        } catch (Exception e) {
        }

        // 2. Determine Topic (Mock NLP)
        String topic = determineTopic(article.getTitle(), article.getDescription());
        article.setTopic(topic);
        log.info("NLP Topic: {}", topic);

        // 3. Determine Sentiment (Mock NLP with Confidence)
        double sentimentScore = 0.5 + (random.nextDouble() - 0.5) * 0.8; // Random lean
        String sentimentLabel = "NEUTRAL";
        if (sentimentScore > 0.6)
            sentimentLabel = "POSITIVE";
        if (sentimentScore < 0.4)
            sentimentLabel = "NEGATIVE";

        double sentimentConf = 0.7 + random.nextDouble() * 0.29; // 0.70 - 0.99

        article.setSentiment(sentimentLabel);
        article.setSentimentScore(sentimentScore);
        article.setSentimentConfidence(sentimentConf);
        log.info("NLP Sentiment: {} ({:.2f}) [Conf: {:.2f}]", sentimentLabel, sentimentScore, sentimentConf);

        // 4. Determine Bias (Mock NLP)
        String biasLabel = "CENTER";
        double rawBias = random.nextDouble();
        if (rawBias < 0.2)
            biasLabel = "LEFT";
        else if (rawBias > 0.8)
            biasLabel = "RIGHT";

        double biasConf = 0.6 + random.nextDouble() * 0.35; // 0.60 - 0.95

        article.setBiasCategory(biasLabel);
        article.setBiasScore(rawBias * 100);
        article.setBiasConfidence(biasConf);
        log.info("NLP Bias: {} ({:.2f}) [Conf: {:.2f}]", biasLabel, rawBias * 100, biasConf);

        log.info("--------------------------------------------------");
    }

    private String determineTopic(String title, String desc) {
        String text = (title + " " + desc).toLowerCase();
        for (Map.Entry<String, String> entry : TOPIC_KEYWORDS.entrySet()) {
            if (text.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return "GENERAL";
    }
}
