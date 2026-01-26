package com.newsaggregator.service;

import com.newsaggregator.model.UserReadingHistory;
import com.newsaggregator.repository.UserReadingHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReadingHistoryService {

    private final UserReadingHistoryRepository historyRepository;
    private final com.newsaggregator.repository.ArticleRepository articleRepository;
    private final com.newsaggregator.repository.UserPreferenceRepository preferenceRepository;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();

    public UserReadingHistory logRead(Long userId, Long articleId, int duration) {
        UserReadingHistory history = UserReadingHistory.builder()
                .userId(userId)
                .articleId(articleId)
                .readDurationSeconds(duration)
                .build();
        UserReadingHistory saved = historyRepository.save(history);

        // LEARNING LOOP: Update user preferences
        updatePreferences(userId, articleId);

        return saved;
    }

    private void updatePreferences(Long userId, Long articleId) {
        try {
            com.newsaggregator.model.Article article = articleRepository.findById(articleId).orElse(null);
            if (article == null)
                return;

            preferenceRepository.findByUserId(userId).ifPresent(prefs -> {
                try {
                    // Update Category Weights
                    String category = article.getCategory();
                    if (category != null) {
                        List<String> currentCats = new java.util.ArrayList<>(prefs.getPreferredCategories());
                        if (!currentCats.contains(category)) {
                            currentCats.add(category); // Simple logic: Add to preferred if read
                            // In real app, we'd use weight map JSON
                            prefs.setCategoryWeights(String.join(",", currentCats));
                            preferenceRepository.save(prefs);
                        }
                    }
                } catch (Exception e) {
                    // Ignore parsing errors for now
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<UserReadingHistory> getUserHistory(Long userId) {
        return historyRepository.findByUserIdOrderByReadAtDesc(userId);
    }

    public List<com.newsaggregator.model.Article> getUserHistoryArticles(Long userId) {
        List<UserReadingHistory> history = historyRepository.findByUserIdOrderByReadAtDesc(userId);

        // Distinct article IDs while preserving order (most recent first)
        List<Long> articleIds = history.stream()
                .map(UserReadingHistory::getArticleId)
                .distinct()
                .limit(50) // Limit to 50 recent
                .toList();

        if (articleIds.isEmpty())
            return List.of();

        // Fetch articles
        List<com.newsaggregator.model.Article> articles = articleRepository.findAllById(articleIds);

        // Re-sort to match history order
        java.util.Map<Long, com.newsaggregator.model.Article> map = articles.stream()
                .collect(java.util.stream.Collectors.toMap(com.newsaggregator.model.Article::getId, a -> a));

        return articleIds.stream()
                .map(map::get)
                .filter(java.util.Objects::nonNull)
                .toList();
    }
}
