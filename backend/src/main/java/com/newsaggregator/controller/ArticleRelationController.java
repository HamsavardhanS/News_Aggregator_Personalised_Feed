package com.newsaggregator.controller;

import com.newsaggregator.model.Article;
import com.newsaggregator.service.DuplicateDetectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
@Tag(name = "Relations", description = "Find related or duplicate articles")
public class ArticleRelationController {

    private final DuplicateDetectionService duplicateService;

    @GetMapping("/{articleId}/related")
    @Operation(summary = "Get Related Articles", description = "Find articles with similar content/title")
    public List<Article> getRelatedArticles(@PathVariable Long articleId) {
        return duplicateService.findRelatedArticles(articleId);
    }
}
