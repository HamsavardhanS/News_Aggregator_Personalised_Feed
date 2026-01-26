package com.newsaggregator.controller;

import com.newsaggregator.model.Article;
import com.newsaggregator.repository.ArticleRepository;
import com.newsaggregator.service.PersonalizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
@Tag(name = "Articles", description = "Operations related to news articles")
public class ArticleController {

    private final ArticleRepository articleRepository;
    private final PersonalizationService personalizationService;

    @GetMapping("/feed")
    @Operation(summary = "Get Personalized Feed", description = "Returns articles ranked for the user")
    public List<Article> getFeed(@RequestParam Long userId, @RequestParam(defaultValue = "en") String lang) {
        // Returning raw feed for performance (Frontend handling UI language only)
        return personalizationService.getPersonalizedFeed(userId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Article by ID")
    public Article getArticle(@PathVariable Long id, @RequestParam(defaultValue = "en") String lang) {
        return articleRepository.findById(id).orElseThrow(() -> new RuntimeException("Article not found"));
    }

    @GetMapping("/search")
    @Operation(summary = "Search articles with filters")
    public List<Article> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String sentiment,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime fromDate,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime toDate,
            @RequestParam(defaultValue = "en") String lang) {

        if (keyword != null && keyword.isEmpty())
            keyword = null;
        if (category != null && category.isEmpty())
            category = null;
        if (sentiment != null && sentiment.isEmpty())
            sentiment = null;
        if (source != null && source.isEmpty())
            source = null;

        return articleRepository.findArticlesWithFilters(keyword, category, sentiment, source,
                fromDate, toDate);
    }

    @GetMapping("/recent")
    @Operation(summary = "Get Recent Articles", description = "Get latest 50 articles")
    public List<Article> getRecentArticles(@RequestParam(defaultValue = "en") String lang) {
        return articleRepository.findAll(org.springframework.data.domain.PageRequest.of(0, 50,
                org.springframework.data.domain.Sort.by("id").ascending())).getContent();
    }
}
