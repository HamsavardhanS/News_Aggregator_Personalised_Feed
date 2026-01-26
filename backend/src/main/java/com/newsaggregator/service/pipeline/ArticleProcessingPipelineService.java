package com.newsaggregator.service.pipeline;

import com.newsaggregator.model.Article;
import com.newsaggregator.repository.ArticleRepository;
import com.newsaggregator.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ArticleProcessingPipelineService {

    private final ArticleRepository articleRepository;
    private final SentimentAnalysisService sentimentService;
    private final BiasDetectionService biasService;
    private final KeywordExtractionService keywordService;
    private final NlpAnalysisService nlpService;
    private final MultilingualNlpService multilingualService;
    private final CredibilityService credibilityService;

    // Tika Language Detector
    private final org.apache.tika.langdetect.optimaize.OptimaizeLangDetector languageDetector;

    public ArticleProcessingPipelineService(ArticleRepository articleRepository,
            SentimentAnalysisService sentimentService,
            BiasDetectionService biasService,
            KeywordExtractionService keywordService,
            NlpAnalysisService nlpService,
            MultilingualNlpService multilingualService,
            CredibilityService credibilityService) {
        this.articleRepository = articleRepository;
        this.sentimentService = sentimentService;
        this.biasService = biasService;
        this.keywordService = keywordService;
        this.nlpService = nlpService;
        this.multilingualService = multilingualService;
        this.credibilityService = credibilityService;

        // Initialize Tika
        this.languageDetector = new org.apache.tika.langdetect.optimaize.OptimaizeLangDetector();
        try {
            this.languageDetector.loadModels();
        } catch (Exception e) {
            log.error("Failed to load language models", e);
        }
    }

    public void processAndSave(Article rawArticle) {
        // 1. Exact URL Check
        if (articleRepository.existsByUrl(rawArticle.getUrl())) {
            log.debug("Duplicate URL skipped: {}", rawArticle.getUrl());
            return;
        }

        // 2. Fuzzy Title Deduplication
        if (isLikelyDuplicate(rawArticle)) {
            return;
        }

        // 3. Language Detection (Using Apache Tika)
        String detectedLang = "en";
        try {
            String textToDetect = rawArticle.getTitle() + " " + rawArticle.getDescription();
            org.apache.tika.language.detect.LanguageResult result = languageDetector.detect(textToDetect);
            detectedLang = result.getLanguage();
            log.info("Detected Language for '{}': {}", rawArticle.getTitle(), detectedLang);
        } catch (Exception e) {
            log.warn("Language detection failed, defaulting to 'en': {}", e.getMessage());
        }

        rawArticle.setOriginalLanguage(detectedLang);
        rawArticle.setDetectedLanguage(detectedLang);
        rawArticle.setOriginalTitle(rawArticle.getTitle());
        rawArticle.setOriginalContent(rawArticle.getDescription());
        rawArticle.setTranslatedTitle(rawArticle.getTitle());
        rawArticle.setTranslatedContent(rawArticle.getDescription());

        // 4. NLP Analysis Layer (Conditional Routing)
        try {
            if ("en".equalsIgnoreCase(detectedLang)) {
                // English Pipeline
                nlpService.analyzeArticle(rawArticle);
                if (rawArticle.getSentiment() == null) {
                    sentimentService.calculateSentiment(rawArticle);
                }
            } else {
                // Multilingual Pipeline
                multilingualService.analyzeMultilingualArticle(rawArticle, detectedLang);
            }
        } catch (Exception e) {
            log.error("NLP Analysis Failed: {}. Falling back to rule-based.", e.getMessage());
            sentimentService.calculateSentiment(rawArticle);
            biasService.calculateBias(rawArticle);
        }

        // 5. Credibility Calculation
        credibilityService.calculateCredibility(rawArticle);

        // 1b. Fallback Image Assignment (Guarantee 100% Images)
        if (rawArticle.getImageUrl() == null || rawArticle.getImageUrl().isEmpty()) {
            rawArticle.setImageUrl(getFallbackImage(rawArticle.getCategory()));
        }

        // 7. Save to get ID
        Article saved = articleRepository.save(rawArticle);

        // 8. Keyword Extraction (Indexer)
        keywordService.extractAndIndexKeywords(saved.getTitle() + " " + saved.getDescription(), saved.getCategory());
        saved.setDrivingKeywords(keywordService.extractKeywords(saved.getTitle() + " " + saved.getDescription()));

        articleRepository.save(saved);

        log.debug("Processed and Saved: {} [Sentinel: {}]", saved.getTitle(), saved.getSentiment());
    }

    private boolean isLikelyDuplicate(Article newArticle) {
        // Fetch recent titles (last 24h) to compare
        // In production, use a dedicated index or vector search.
        // For demo/hackathon, in-memory comparison of today's headlines is fast and
        // effective.
        java.time.LocalDateTime cutoff = java.time.LocalDateTime.now().minusHours(24);
        java.util.List<String> recentTitles = articleRepository.findTitlesSince(cutoff);

        String normalizedNew = normalizeTitle(newArticle.getTitle());

        for (String existingTitle : recentTitles) {
            String normalizedExisting = normalizeTitle(existingTitle);

            // Check Levenshtein / Similarity
            double similarity = calculateSimilarity(normalizedNew, normalizedExisting);

            if (similarity > 0.75) { // 75% match
                log.info("DUPLICATE ELIMINATED: New='{}' | Existing='{}' | Match={}%",
                        newArticle.getTitle(), existingTitle, (int) (similarity * 100));
                return true;
            }
        }
        return false;
    }

    private String normalizeTitle(String title) {
        if (title == null)
            return "";
        return title.toLowerCase().replaceAll("[^a-z0-9 ]", " ").trim();
    }

    /**
     * Calculates Jaccard Similarity for simple token matching
     */
    private double calculateSimilarity(String s1, String s2) {
        java.util.Set<String> set1 = new java.util.HashSet<>(java.util.Arrays.asList(s1.split("\\s+")));
        java.util.Set<String> set2 = new java.util.HashSet<>(java.util.Arrays.asList(s2.split("\\s+")));

        java.util.Set<String> intersection = new java.util.HashSet<>(set1);
        intersection.retainAll(set2);

        java.util.Set<String> union = new java.util.HashSet<>(set1);
        union.addAll(set2);

        if (union.isEmpty())
            return 0.0;
        return (double) intersection.size() / union.size();
    }

    private String getFallbackImage(String category) {
        if (category == null)
            return "https://images.unsplash.com/photo-1504711434969-e33886168f5c?auto=format&fit=crop&w=800&q=80"; // General
        switch (category.toLowerCase()) {
            case "technology":
                return "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=800&q=80";
            case "business":
                return "https://images.unsplash.com/photo-1591696205602-2f950c417cb9?auto=format&fit=crop&w=800&q=80";
            case "science":
                return "https://images.unsplash.com/photo-1532094349884-543bc11b234d?auto=format&fit=crop&w=800&q=80";
            case "health":
                return "https://images.unsplash.com/photo-1505751172876-fa1923c5c528?auto=format&fit=crop&w=800&q=80";
            case "sports":
                return "https://images.unsplash.com/photo-1461896836934-ffe607ba8211?auto=format&fit=crop&w=800&q=80";
            case "entertainment":
                return "https://images.unsplash.com/photo-1603190287605-e6ade32fa852?auto=format&fit=crop&w=800&q=80";
            default:
                return "https://images.unsplash.com/photo-1585829365295-ab7cd400c167?auto=format&fit=crop&w=800&q=80";
        }
    }

    public void reprocessAll() {
        // Implement if needed for backfill
    }
}
