package com.newsaggregator.service;

import com.newsaggregator.model.Article;
import com.newsaggregator.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DuplicateDetectionService {

    private final ArticleRepository articleRepository;

    public List<Article> findRelatedArticles(Long articleId) {
        Article original = articleRepository.findById(articleId).orElse(null);
        if (original == null)
            return Collections.emptyList();

        List<Article> candidates = articleRepository.findAll();

        return candidates.stream()
                .filter(a -> !a.getId().equals(articleId))
                .filter(a -> isRelated(original, a))
                .sorted(Comparator.comparing(Article::getPublishedAt).reversed())
                .limit(5)
                .collect(Collectors.toList());
    }

    private boolean isRelated(Article original, Article candidate) {
        // Match by Primary Topic if available
        if (original.getPrimaryTopic() != null && candidate.getPrimaryTopic() != null) {
            if (original.getPrimaryTopic().equalsIgnoreCase(candidate.getPrimaryTopic())) {
                return true;
            }
        }

        // Match by Category AND Bias Category (to show similar perspective or just
        // coverage)
        // User asked for "coverage", best to show same category.
        if (original.getCategory() != null && original.getCategory().equalsIgnoreCase(candidate.getCategory())) {
            return true;
        }

        return false;
    }

}
