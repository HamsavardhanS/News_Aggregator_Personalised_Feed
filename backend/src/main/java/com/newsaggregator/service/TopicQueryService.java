package com.newsaggregator.service;

import com.newsaggregator.dto.TopicArticleDTO;
import com.newsaggregator.dto.TopicDetailDTO;
import com.newsaggregator.model.Article;
import com.newsaggregator.model.TrendingTopic;
import com.newsaggregator.repository.ArticleRepository;
import com.newsaggregator.repository.TrendingTopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TopicQueryService {

        private final TrendingTopicRepository topicRepository;
        private final ArticleRepository articleRepository;

        public TopicDetailDTO getTopicDetails(String topicName) {
                TrendingTopic topic = topicRepository.findByTopic(topicName)
                                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                                                org.springframework.http.HttpStatus.NOT_FOUND,
                                                "Topic not found: " + topicName));

                List<Article> relatedArticles = articleRepository.searchArticles(topicName);

                List<TopicArticleDTO> topArticles = relatedArticles.stream()
                                .limit(10)
                                .map(this::mapToDTO)
                                .collect(Collectors.toList());

                return TopicDetailDTO.builder()
                                .topicName(topic.getTopic())
                                .category(topic.getCategory())
                                .articleCount(relatedArticles.size())
                                .engagementScore(topic.getTrendMomentum())
                                .topArticles(topArticles)
                                .relatedTopics(Collections.emptyList()) // Placeholder: implement correlation if needed
                                .build();
        }

        private TopicArticleDTO mapToDTO(Article article) {
                return TopicArticleDTO.builder()
                                .id(article.getId())
                                .title(article.getTitle())
                                .sourceName(article.getSourceName())
                                .publishedAt(article.getPublishedAt())
                                .sentimentScore(article.getSentimentScore())
                                .build();
        }

        public List<TopicArticleDTO> getArticlesForTopic(String topicName) {
                return articleRepository.searchArticles(topicName).stream()
                                .map(this::mapToDTO)
                                .collect(Collectors.toList());
        }
}
