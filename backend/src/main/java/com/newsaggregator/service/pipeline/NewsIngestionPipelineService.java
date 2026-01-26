package com.newsaggregator.service.pipeline;

import com.newsaggregator.client.NewsApiClient;
import com.newsaggregator.client.GuardianApiClient;
import com.newsaggregator.client.RssFeedClient;
import com.newsaggregator.model.Article;
import com.newsaggregator.service.NewsIngestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.newsaggregator.service.IngestionNotificationService;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NewsIngestionPipelineService {

    private final NewsApiClient newsApiClient;
    private final GuardianApiClient guardianApiClient;
    private final RssFeedClient rssClient;
    private final ArticleProcessingPipelineService processingPipeline;
    private final IngestionNotificationService notificationService;

    public void runIngestion() {
        log.info("Starting News Ingestion Pipeline...");
        notificationService.broadcast("Starting News Ingestion Pipeline...");
        List<Article> fetchedArticles = new ArrayList<>();
        boolean sourceSuccess = false;

        // 1. Try NewsAPI
        try {
            log.info("Fetching from NewsAPI...");
            notificationService.broadcast("Fetching from NewsAPI...");
            List<com.newsaggregator.dto.RawArticle> rawArticles = newsApiClient.fetchArticles();
            if (!rawArticles.isEmpty()) {
                fetchedArticles.addAll(rawArticles.stream().map(this::normalize).toList());
                notificationService.broadcast("Fetched " + rawArticles.size() + " articles from NewsAPI.");
                sourceSuccess = true;
            }
        } catch (Exception e) {
            log.error("NewsAPI failed", e);
            notificationService.broadcast("NewsAPI failed: " + e.getMessage());
        }

        // 2. Try Guardian API
        try {
            log.info("Fetching from Guardian API...");
            notificationService.broadcast("Fetching from Guardian API...");
            List<com.newsaggregator.dto.RawArticle> rawArticles = guardianApiClient.fetchArticles();
            if (!rawArticles.isEmpty()) {
                fetchedArticles.addAll(rawArticles.stream().map(this::normalize).toList());
                notificationService.broadcast("Fetched " + rawArticles.size() + " articles from Guardian.");
                sourceSuccess = true;
            }
        } catch (Exception e) {
            log.error("Guardian API failed", e);
            notificationService.broadcast("Guardian API failed: " + e.getMessage());
        }

        // 3. Try RSS Feeds
        try {
            log.info("Fetching from RSS Feeds...");
            notificationService.broadcast("Fetching from RSS Feeds (BBC, NYT, Guardian)...");
            List<Article> rssArticles = rssClient.fetchArticles();
            if (!rssArticles.isEmpty()) {
                fetchedArticles.addAll(rssArticles);
                log.info("Fetched {} articles from RSS.", rssArticles.size());
                notificationService.broadcast("Fetched " + rssArticles.size() + " articles from RSS sources.");
            }
        } catch (Exception e) {
            log.error("RSS Ingestion failed", e);
            notificationService.broadcast("Error fetching RSS: " + e.getMessage());
        }

        // 4. Fallback to Mock Data ONLY if absolutely nothing fetched
        if (fetchedArticles.isEmpty()) {
            log.warn("All live sources failed. Mock data is disabled for Live Mode to demonstrate real ingestion.");
            notificationService.broadcast("Live sources failed. Please check internet connection.");
            // mockIngestion.ingestMockData(); // DISABLED FOR REAL DEMO
            return;
        }

        notificationService
                .broadcast("Processing " + fetchedArticles.size() + " articles (Sentiment + Bias + Keywords)...");

        // 5. Process Articles
        int savedCount = 0;
        for (Article a : fetchedArticles) {
            try {
                // RE-CLASSIFY RSS/GENERAL Articles using the centralized logic
                // This ensures RSS feeds (defaulted to "General") get properly mapped
                if (a.getCategory() == null || "General".equalsIgnoreCase(a.getCategory())) {
                    String cleanTitle = a.getTitle() != null ? a.getTitle() : "";
                    String cleanDesc = a.getDescription() != null ? a.getDescription() : "";
                    a.setCategory(determineCategory(cleanTitle, a.getSourceName(), cleanDesc));
                }

                processingPipeline.processAndSave(a);
                savedCount++;
            } catch (Exception e) {
                log.error("Error processing article: " + a.getTitle(), e);
            }
        }

        log.info("Ingestion Pipeline Completed.");
        notificationService.broadcast("Ingestion Completed. Processed " + savedCount + " articles.");
    }

    private Article normalize(com.newsaggregator.dto.RawArticle raw) {
        String category = determineCategory(raw.getTitle(), raw.getSourceName(), raw.getDescription());

        return Article.builder()
                .title(raw.getTitle())
                .description(raw.getDescription() != null ? raw.getDescription() : "")
                .content(raw.getContent())
                .sourceName(raw.getSourceName())
                .url(raw.getUrl())
                .imageUrl(raw.getImageUrl())
                .author(raw.getAuthor())
                .publishedAt(raw.getPublishedAt())
                .fetchedAt(java.time.LocalDateTime.now())
                .externalId(raw.getExternalId())
                .language(raw.getLanguage())
                .category(category)
                .credibilityScore(getCredibility(raw.getSourceName()))
                .build();
    }

    private String determineCategory(String title, String source, String desc) {
        // Sanitize: Replace all whitespace/newlines with single space to ensure regex
        // '.' matches everything
        String safeTitle = title != null ? title : "";
        String safeSource = source != null ? source : "";
        String safeDesc = desc != null ? desc : "";

        String txt = (safeTitle + " " + safeSource + " " + safeDesc)
                .toLowerCase()
                .replaceAll("\\s+", " ");

        // 1. Source-based Hard Rules
        if (source != null) {
            String s = source.toLowerCase();
            if (s.contains("espn") || s.contains("sport") || s.contains("goal.com"))
                return "Sports";
            if (s.contains("tech") || s.contains("wired") || s.contains("verge") || s.contains("hacker")
                    || s.contains("gizmodo") || s.contains("techcrunch"))
                return "Technology";
            if (s.contains("bloomberg") || s.contains("cnbc") || s.contains("finance") || s.contains("forbes")
                    || s.contains("wsj") || s.contains("business insider"))
                return "Business";
            if (s.contains("entertainment") || s.contains("hollywood") || s.contains("variety")
                    || s.contains("deadline"))
                return "Entertainment";
            if (s.contains("nature") || s.contains("science") || s.contains("space.com") || s.contains("phys.org"))
                return "Science";
        }

        // 2. Keyword-based Classification
        // Politics
        if (txt.matches(
                ".*\\b(election|senate|biden|trump|congress|policy|government|parliament|minister|law|vote|democrat|republican|diplomatic|pm|president|white house|modi|g20|summit|campaign|candidate|governor|mayor|bill clinton|obama|bush|politics|constitution|supreme court)\\b.*"))
            return "Politics";

        // Sports
        if (txt.matches(
                ".*\\b(football|nba|nfl|soccer|cricket|olympic|tennis|golf|f1|racing|athlete|stadium|champion|tournament|league|match|score|team|ipl|world cup|medal|wnba|basketball|baseball|hockey|stewart|clark|reese|mvp|playoff|game)\\b.*"))
            return "Sports";

        // Technology
        if (txt.matches(
                ".*\\b(apple|google|microsoft|ai|software|crypto|tech|data|cyber|internet|device|app|startup|silicon valley|robot|chatgpt|openai|meta|browser|server|cloud|amazon|nvidia|intel|amd|linux|coding|developer|hack|algorithm)\\b.*"))
            return "Technology";

        // Business
        if (txt.matches(
                ".*\\b(market|stock|economy|inflation|bank|trade|finance|investment|revenue|profit|ceo|industry|shares|nasdaq|crypto|bitcoin|currency|startups|deal|shopping|price|sale|discount|wayfair|walmart|target|fed|recession|tax|budget)\\b.*"))
            return "Business";

        // Entertainment
        if (txt.matches(
                ".*\\b(movie|film|music|star|celebrity|actor|actress|hollywood|bollywood|director|box office|netflix|theater|drama|series|show|cinema|oscars|grammy|tv|hbo|disney|marvel|streaming|concert|album|song)\\b.*"))
            return "Entertainment";

        // Health
        if (txt.matches(
                ".*\\b(health|virus|doctor|study|cancer|vaccine|medicine|disease|hospital|patient|wellness|diet|covid|mental|fitness|therapy|medical|drug|pharma|brain|heart)\\b.*"))
            return "Health";

        // Science
        if (txt.matches(
                ".*\\b(space|nasa|universe|planet|discovery|lab|research|physics|biology|chemistry|climate|environment|energy|solar|moon|mars|scientist|telescope|fossil|evolution|galaxy|asteroid)\\b.*"))
            return "Science";

        // Lifestyle
        if (txt.matches(
                ".*\\b(travel|food|recipes|fashion|style|home|garden|parenting|relationships|culture|design|decor|luxury|vacation|tourism|hotel|restaurant|chef|kitchen|wear|clothing)\\b.*"))
            return "Lifestyle";

        // World (explicit map for international news keywords)
        if (txt.matches(
                ".*\\b(war|ukraine|gaza|un|china|russia|nato|peace|conflict|border|military|army|treaty|global|israel|palestine|hamas|iran|iraq|syria|afghanistan|terror)\\b.*"))
            return "Politics"; // Map 'World' news to Politics for now as we don't have a 'World' stream in
                               // Frontend list

        return "General";
    }

    public void reprocessAll() {
        processingPipeline.reprocessAll();
    }

    private double getCredibility(String source) {
        if (source == null)
            return 5.0;
        if (source.toLowerCase().contains("bbc") || source.toLowerCase().contains("guardian"))
            return 8.5;
        if (source.toLowerCase().contains("reuters"))
            return 9.0;
        return 6.0;
    }
}
