package com.newsaggregator.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "articles", indexes = {
        @Index(name = "idx_pub_date", columnList = "publishedAt"),
        @Index(name = "idx_sentiment", columnList = "sentiment"),
        @Index(name = "idx_category", columnList = "category")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ID from external API (to check duplicates)
    @Column(columnDefinition = "VARCHAR(255)")
    private String externalId;

    @Column(columnDefinition = "TEXT")
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "LONGTEXT")
    private String content;

    private String sourceName;
    private String category;

    @Column(columnDefinition = "TEXT")
    private String url;

    @Column(columnDefinition = "TEXT")
    private String imageUrl;

    private String author;

    private LocalDateTime publishedAt;
    private LocalDateTime fetchedAt;

    private String language; // Stored as the code provided by Source API (e.g., "en", "ta")
    private String originalLanguage; // Explicitly for multi-lingual logic
    private String detectedLanguage; // Detected by Tika

    @Column(columnDefinition = "TEXT")
    private String originalTitle;

    @Column(columnDefinition = "TEXT")
    private String translatedTitle; // Always English if original was not

    @Column(columnDefinition = "LONGTEXT")
    private String originalContent; // Original text

    @Column(columnDefinition = "LONGTEXT")
    private String translatedContent; // English translation

    // POSITIVE, NEGATIVE, NEUTRAL
    private String sentiment; // This acts as sentimentLabel
    private double sentimentScore; // 0 to 1
    private double sentimentConfidence;

    private double biasScore; // 0 to 100
    // Very Low, Low, Medium, High, Very High (Rules) OR Left/Right/Center (NLP)
    private String biasCategory; // This acts as biasLabel
    private double biasConfidence;

    private String topic; // NLP Topic Classification

    private double credibilityScore; // 1 to 10

    private boolean isDuplicate;

    @ElementCollection
    private java.util.List<String> biasedKeywords;

    @ElementCollection
    private java.util.List<String> drivingKeywords; // Re-purposed primary keywords

    private String primaryTopic;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
