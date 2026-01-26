package com.newsaggregator.controller;

import com.newsaggregator.dto.BiasResponseDTO;
import com.newsaggregator.dto.SentimentResponseDTO;
import com.newsaggregator.service.BiasExplanationService;
import com.newsaggregator.service.SentimentExplanationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
@Tag(name = "Deep Analysis", description = "Explainability for Sentiment & Bias")
public class AnalysisController {

    private final SentimentExplanationService sentimentService;
    private final BiasExplanationService biasService;

    @GetMapping("/sentiment/{articleId}")
    @Operation(summary = "Explain Article Sentiment", description = "Get detailed breakdown of positive/negative drivers")
    public SentimentResponseDTO getSentimentAnalysis(@PathVariable Long articleId) {
        return sentimentService.analyzeAndExplain(articleId);
    }

    @GetMapping("/bias/{articleId}")
    @Operation(summary = "Explain Article Bias", description = "Get detailed breakdown of loaded words and bias indicators")
    public BiasResponseDTO getBiasAnalysis(@PathVariable Long articleId) {
        return biasService.analyzeAndExplain(articleId);
    }
}
