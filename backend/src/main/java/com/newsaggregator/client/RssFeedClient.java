package com.newsaggregator.client;

import com.newsaggregator.model.Article;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
@Slf4j
public class RssFeedClient {

    private static final List<String> RSS_URLS = List.of(
            // Global & General
            "http://feeds.bbci.co.uk/news/rss.xml",
            "https://rss.nytimes.com/services/xml/rss/nyt/HomePage.xml",
            "https://www.theguardian.com/world/rss",
            "http://rss.cnn.com/rss/cnn_topstories.rss",
            "https://feeds.npr.org/1001/rss.xml",
            "https://www.aljazeera.com/xml/rss/all.xml",

            // Tech & Science
            "https://feeds.simplecast.com/54nAGcIl", // Tech Daily
            "http://feeds.arstechnica.com/arstechnica/index",
            "https://www.wired.com/feed/rss",
            "https://www.theverge.com/rss/index.xml",
            "https://techcrunch.com/feed/",

            // Business
            "https://search.cnbc.com/rs/search/combinedcms/view.xml?partnerId=wrss01&id=10000664",
            "https://feeds.bloomberg.com/markets/news.rss",

            // Sports & Entertainment
            "https://www.espn.com/espn/rss/news",
            "https://api.foxsports.com/v1/rss?partnerKey=zBaFxRyGKCfxBagJG9b8pqLyndmvo7UU",
            "https://www.hollywoodreporter.com/feed/",

            // Politics & Opinion
            "https://moxie.foxnews.com/google-publisher/latest.xml",
            "https://thehill.com/feed/",
            "https://www.politico.com/rss/politicopicks.xml",

            // Multilingual (Verification)
            "https://feeds.bbci.co.uk/hindi/rss.xml", // Hindi
            "https://feeds.bbci.co.uk/tamil/rss.xml", // Tamil

            // Cinema & Culture
            "https://variety.com/feed/",
            "https://deadline.com/feed/",
            "https://www.indiewire.com/feed/",
            "https://www.cinemablend.com/rss/topic/news",
            "https://www.engadget.com/rss.xml");

    public List<Article> fetchArticles() {
        List<Article> articles = new ArrayList<>();

        for (String url : RSS_URLS) {
            try {
                SyndFeedInput input = new SyndFeedInput();
                SyndFeed feed = input.build(buildReader(url));

                String sourceName = feed.getTitle();

                for (SyndEntry entry : feed.getEntries()) {
                    // Limit to recent
                    articles.add(mapToArticle(entry, sourceName));
                }
            } catch (Exception e) {
                log.error("Failed to fetch RSS feed {}: {}", url, e.getMessage());
            }
        }
        return articles;
    }

    // Helper to allow timeout
    private XmlReader buildReader(String urlStr) throws Exception {
        java.net.URLConnection conn = new URL(urlStr).openConnection();
        conn.setConnectTimeout(5000); // 5 sec
        conn.setReadTimeout(5000); // 5 sec
        return new XmlReader(conn);
    }

    private Article mapToArticle(SyndEntry entry, String source) {
        String rawDesc = entry.getDescription() != null ? entry.getDescription().getValue() : "";
        String imageUrl = null;

        // 1. Check Enclosures (Standard RSS media)
        if (entry.getEnclosures() != null && !entry.getEnclosures().isEmpty()) {
            imageUrl = entry.getEnclosures().get(0).getUrl();
        }

        // 2. Fallback: Regex in description
        if (imageUrl == null) {
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("<img[^>]+src=\"([^\"]+)\"");
            java.util.regex.Matcher matcher = pattern.matcher(rawDesc);
            if (matcher.find()) {
                imageUrl = matcher.group(1);
            }
        }

        String desc = rawDesc.replaceAll("<[^>]*>", " ").trim();

        return Article.builder()
                .title(entry.getTitle())
                .description(desc)
                .imageUrl(imageUrl)
                .content(desc)
                .url(entry.getLink())
                .sourceName(source)
                .publishedAt(entry.getPublishedDate() != null
                        ? entry.getPublishedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                        : java.time.LocalDateTime.now())
                .language("en")
                .fetchedAt(java.time.LocalDateTime.now())
                .category("General") // Default, needs classifier
                .credibilityScore(7.5) // Default for known RSS
                .build();
    }
}
