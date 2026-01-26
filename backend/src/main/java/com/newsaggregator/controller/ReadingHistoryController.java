package com.newsaggregator.controller;

import com.newsaggregator.model.UserReadingHistory;
import com.newsaggregator.service.ReadingHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/reading-history")
@RequiredArgsConstructor
@Tag(name = "Reading History", description = "Track user reading habits")
public class ReadingHistoryController {

    private final ReadingHistoryService historyService;

    @PostMapping
    @Operation(summary = "Log Reading Activity")
    public UserReadingHistory logRead(@PathVariable Long userId, @RequestParam Long articleId,
            @RequestParam int duration) {
        return historyService.logRead(userId, articleId, duration);
    }

    @GetMapping
    @Operation(summary = "Get User Reading History")
    public List<UserReadingHistory> getHistory(@PathVariable Long userId) {
        return historyService.getUserHistory(userId);
    }

    @GetMapping("/articles")
    @Operation(summary = "Get User Reading History as Articles")
    public List<com.newsaggregator.model.Article> getHistoryArticles(@PathVariable Long userId) {
        return historyService.getUserHistoryArticles(userId);
    }
}
