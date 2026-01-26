package com.newsaggregator.controller;

import com.newsaggregator.service.pipeline.NewsIngestionPipelineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.newsaggregator.service.IngestionNotificationService;

@RestController
@RequestMapping("/api/ingestion")
@RequiredArgsConstructor
@Tag(name = "Ingestion", description = "Manually trigger news ingestion")
public class IngestionController {

    private final NewsIngestionPipelineService ingestionPipeline;
    private final com.newsaggregator.service.TrendingService trendingService;
    private final IngestionNotificationService ingestionNotificationService;

    @PostMapping("/trigger")
    @Operation(summary = "Trigger Ingestion Pipeline", description = "Manually retrieve news and update trends immediately")
    public String triggerIngestion() {
        new Thread(() -> {
            ingestionPipeline.runIngestion();
            trendingService.updateTrends();
        }).start();
        return "Ingestion and Trend analysis triggered in background. Connect to /stream to see live logs.";
    }

    @PostMapping("/reprocess")
    @Operation(summary = "Reprocess All Articles", description = "Updates scores for all existing articles with new algorithms")
    public String reprocessAll() {
        new Thread(() -> {
            ingestionNotificationService.broadcast("Starting Reprocessing of ALL Articles...");
            try {
                // Fetch all articles
                // Note: In a real large-scale system, use pagination!
                // We'll trust the pipeline service to be injected here or just inject
                // Repository + Services
                // Wait, IngestionPipelineService doesn't expose reprocessing.
                // Let's create a temporary method here or better, add it to Pipeline Service.
                ingestionPipeline.reprocessAll();
                trendingService.updateTrends();
            } catch (Exception e) {
                ingestionNotificationService.broadcast("Reprocessing failed: " + e.getMessage());
            }
        }).start();
        return "Reprocessing triggered.";
    }

    @GetMapping("/stream")
    @Operation(summary = "Stream Ingestion Logs", description = "SSE Stream of ingestion events")
    public SseEmitter streamIngestion() {
        return ingestionNotificationService.subscribe();
    }
}
