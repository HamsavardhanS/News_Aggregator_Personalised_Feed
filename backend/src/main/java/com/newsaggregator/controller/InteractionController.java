package com.newsaggregator.controller;

import com.newsaggregator.model.Article;
import com.newsaggregator.model.UserInteraction;
import com.newsaggregator.repository.ArticleRepository;
import com.newsaggregator.repository.UserInteractionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/interactions")
@RequiredArgsConstructor
@Tag(name = "Interactions", description = "Like and Save articles")
public class InteractionController {

    private final UserInteractionRepository interactionRepository;
    private final ArticleRepository articleRepository;
    private final com.newsaggregator.service.ReadingHistoryService readingHistoryService;

    @PostMapping("/{type}/{articleId}")
    @Operation(summary = "Toggle Like or Save")
    @Transactional
    public String toggleInteraction(@RequestParam Long userId, @PathVariable String type,
            @PathVariable Long articleId) {
        UserInteraction.InteractionType interactionType = UserInteraction.InteractionType.valueOf(type.toUpperCase());

        var existing = interactionRepository.findByUserIdAndArticleIdAndType(userId, articleId, interactionType);
        if (existing.isPresent()) {
            interactionRepository.delete(existing.get());
            return "Removed " + type;
        } else {
            interactionRepository.save(UserInteraction.builder()
                    .userId(userId)
                    .articleId(articleId)
                    .type(interactionType)
                    .createdAt(LocalDateTime.now())
                    .build());

            // If Like, also log as Read (History)
            if (interactionType == UserInteraction.InteractionType.LIKE) {
                try {
                    readingHistoryService.logRead(userId, articleId, 60); // Assume 60s engagement
                } catch (Exception ignored) {
                }
            }

            return "Added " + type;
        }
    }

    @GetMapping("/saved")
    @Operation(summary = "Get Saved Articles")
    public List<Article> getSavedArticles(@RequestParam Long userId) {
        List<Long> articleIds = interactionRepository.findByUserIdAndType(userId, UserInteraction.InteractionType.SAVE)
                .stream().map(UserInteraction::getArticleId).collect(Collectors.toList());
        return articleRepository.findAllById(articleIds);
    }

    @GetMapping("/status/{articleId}")
    public List<String> getInteractionStatus(@RequestParam Long userId, @PathVariable Long articleId) {
        return interactionRepository.findAll().stream()
                .filter(i -> i.getUserId().equals(userId) && i.getArticleId().equals(articleId))
                .map(i -> i.getType().name())
                .collect(Collectors.toList());
    }

    @GetMapping("/ids")
    public java.util.Map<String, List<Long>> getUserInteractionIds(@RequestParam Long userId) {
        List<Long> liked = interactionRepository.findByUserIdAndType(userId, UserInteraction.InteractionType.LIKE)
                .stream().map(UserInteraction::getArticleId).collect(Collectors.toList());
        List<Long> saved = interactionRepository.findByUserIdAndType(userId, UserInteraction.InteractionType.SAVE)
                .stream().map(UserInteraction::getArticleId).collect(Collectors.toList());
        return java.util.Map.of("liked", liked, "saved", saved);
    }
}
