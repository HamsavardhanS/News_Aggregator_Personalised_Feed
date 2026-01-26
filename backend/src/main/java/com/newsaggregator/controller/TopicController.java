package com.newsaggregator.controller;

import com.newsaggregator.dto.TopicArticleDTO;
import com.newsaggregator.dto.TopicDetailDTO;
import com.newsaggregator.service.TopicQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/topics")
@RequiredArgsConstructor
@Tag(name = "Topics", description = "Deep dive into trending topics")
public class TopicController {

    private final TopicQueryService topicService;

    @GetMapping("/{topicName}")
    @Operation(summary = "Get Topic Details", description = "Aggregate stats and summary for a topic")
    public TopicDetailDTO getTopicDetails(@PathVariable String topicName) {
        return topicService.getTopicDetails(topicName);
    }

    @GetMapping("/{topicName}/articles")
    @Operation(summary = "Get Topic Articles", description = "List all articles under a topic")
    public List<TopicArticleDTO> getTopicArticles(@PathVariable String topicName) {
        return topicService.getArticlesForTopic(topicName);
    }
}
