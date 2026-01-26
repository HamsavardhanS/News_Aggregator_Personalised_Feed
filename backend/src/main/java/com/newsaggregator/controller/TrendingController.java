package com.newsaggregator.controller;

import com.newsaggregator.model.TrendingTopic;
import com.newsaggregator.repository.TrendingTopicRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trending")
@RequiredArgsConstructor
@Tag(name = "Trending", description = "Operations related to trending topics")
public class TrendingController {

    private final TrendingTopicRepository trendingRepository;

    @GetMapping
    @Operation(summary = "Get Top 20 Trending Topics")
    public List<TrendingTopic> getTrends() {
        return trendingRepository.findAllByOrderByTrendingScoreDesc()
                .stream().limit(20).toList();
    }

    private final com.newsaggregator.service.TrendingService trendingService;

    @PostMapping("/trigger")
    @Operation(summary = "Manually Trigger Trend Update")
    public int triggerUpdate() {
        return trendingService.updateTrends();
    }
}
