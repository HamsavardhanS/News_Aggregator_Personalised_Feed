package com.newsaggregator.scheduler;

import com.newsaggregator.service.TrendingService;
import com.newsaggregator.service.pipeline.NewsIngestionPipelineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class IngestionScheduler {

    private final NewsIngestionPipelineService ingestionPipeline;
    private final TrendingService trendingService;

    @org.springframework.beans.factory.annotation.Value("${news.ingestion.enabled:true}")
    private boolean ingestionEnabled;

    // Run every 15 minutes
    @Scheduled(fixedRateString = "${news.ingestion.interval:900000}", initialDelay = 5000)
    public void scheduleIngestion() {
        if (!ingestionEnabled) {
            log.info("Ingestion disabled by property.");
            return;
        }
        log.info("Scheduled Ingestion Triggered");
        ingestionPipeline.runIngestion();
    }

    // Update trends every hour
    @Scheduled(fixedRate = 3600000)
    public void scheduleTrendUpdate() {
        log.info("Scheduled Trend Update Triggered");
        trendingService.updateTrends();
    }
}
