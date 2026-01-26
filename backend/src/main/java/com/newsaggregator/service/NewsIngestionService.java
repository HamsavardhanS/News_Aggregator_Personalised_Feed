package com.newsaggregator.service;

import com.newsaggregator.model.Article;
import com.newsaggregator.repository.ArticleRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NewsIngestionService {

    private final ArticleRepository articleRepository;
    private final SentimentAnalysisService sentimentService;
    private final BiasDetectionService biasService;
    private final KeywordExtractionService keywordService;

    private final com.newsaggregator.repository.UserInteractionRepository interactionRepository;
    private final com.newsaggregator.repository.UserReadingHistoryRepository historyRepository;

    @PostConstruct
    public void ingestMockData() {
        // Clearing DB as requested to show new images
        try {
            // Cascade delete manually (since we store IDs)
            interactionRepository.deleteAll();
            historyRepository.deleteAll();
            articleRepository.deleteAll();
            System.out.println(">>> Database cleared successfully for fresh ingestion.");
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Could not clear all articles: " + e.getMessage());
        }

        // if (articleRepository.count() > 0) return; // Removed check to force ingest

        // Mock data disabled by user request for clean feed
        // createAndSaveArticle(
        // "AI Breakthrough: New Model Solves Cancer!",
        // "Researchers announce a stunning victory against disease using AI.",
        // "TechDaily", "Technology", "https://example.com/ai-cancer",
        // "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=800&q=80");

        // createAndSaveArticle(
        // "Market CRASH!!! Investors Panic!",
        // "The stock market plummeted today in a SHOCKING turn of events.",
        // "FinanceFear", "Business", "https://example.com/crash",
        // "https://images.unsplash.com/photo-1611974765270-ca125863436d?auto=format&fit=crop&w=800&q=80");

        // createAndSaveArticle(
        // "Local Cat Saves Fireman",
        // "A heartwarming story of a cat alerting a fireman to danger.",
        // "GoodNews", "Lifestyle", "https://example.com/cat",
        // "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?auto=format&fit=crop&w=800&q=80");
    }

    private void createAndSaveArticle(String title, String desc, String source, String cat, String url,
            String imageUrl) {
        double sentimentScore = sentimentService.calculateSentimentScore(title + " " + desc);
        double biasScore = biasService.calculateBiasScore(title, desc, sentimentScore);

        Article article = Article.builder()
                .title(title)
                .description(desc)
                .sourceName(source)
                .category(cat)
                .url(url)
                .imageUrl(imageUrl)
                .sentimentScore(sentimentScore)
                .sentiment(sentimentService.getSentimentLabel(sentimentScore))
                .biasScore(biasScore)
                .biasCategory(biasService.getBiasCategory(biasScore))
                .credibilityScore(8.0)
                .build();

        articleRepository.save(article);

        // Index keywords
        keywordService.extractAndIndexKeywords(title + " " + desc, cat);
    }
}
