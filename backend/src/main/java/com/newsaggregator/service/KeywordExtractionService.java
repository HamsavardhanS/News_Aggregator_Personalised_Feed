package com.newsaggregator.service;

import com.newsaggregator.model.KeywordIndex;
import com.newsaggregator.repository.KeywordIndexRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class KeywordExtractionService {

    private final KeywordIndexRepository keywordRepository;
    private final Set<String> stopwords = new HashSet<>();

    @PostConstruct
    public void loadStopwords() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new ClassPathResource("nlp/stopwords.txt").getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                stopwords.add(line.trim().toLowerCase());
            }
            log.info("Loaded {} stopwords.", stopwords.size());
        } catch (IOException e) {
            log.error("Failed to load stopwords", e);
        }
    }

    public void extractAndIndexKeywords(String text, String category) {
        if (text == null || text.isEmpty())
            return;

        Map<String, Long> wordCounts = Arrays.stream(text.toLowerCase().split("\\W+"))
                .filter(w -> w.length() > 2)
                .filter(w -> !stopwords.contains(w))
                .filter(w -> !isNumeric(w))
                .collect(Collectors.groupingBy(w -> w, Collectors.counting()));

        wordCounts.forEach((word, count) -> updateKeyword(word, count, category));
    }

    public java.util.List<String> extractKeywords(String text) {
        if (text == null || text.isEmpty())
            return Collections.emptyList();

        return Arrays.stream(text.toLowerCase().split("\\W+"))
                .filter(w -> w.length() > 3)
                .filter(w -> !stopwords.contains(w))
                .filter(w -> !isNumeric(w))
                .collect(Collectors.groupingBy(w -> w, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private void updateKeyword(String word, Long count, String category) {
        KeywordIndex index = keywordRepository.findByKeyword(word)
                .orElse(KeywordIndex.builder()
                        .keyword(word)
                        .category(category)
                        .type(determineType(word))
                        .frequencyTotal(0L)
                        .trendingRank(0.0)
                        .build());

        index.setFrequencyTotal(index.getFrequencyTotal() + count);
        index.setLastMentioned(LocalDateTime.now());
        index.setTrendingRank(index.getTrendingRank() + (count * 1.5)); // Boost rank

        keywordRepository.save(index);
    }

    private boolean isNumeric(String str) {
        return str.matches("-?\\d+(\\.\\d+)?");
    }

    private String determineType(String word) {
        // Simple Heuristics for type
        if (Set.of("usa", "china", "uk", "india", "europe", "war", "market").contains(word))
            return "TOPIC";
        return "GENERAL";
    }
}
