package com.newsaggregator.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "trending_topics")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrendingTopic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String topic;

    private String category;

    private int articleCount1h;
    private int articleCount6h;
    private int articleCount24h;

    private double trendMomentum; // Calculated score of growth

    // BREAKING, SUSTAINED, EMERGING, DECLINING
    private String trendCategory; 

    private double trendingScore;

    // Average sentiment of articles in this topic
    private double sentimentPositive;
    private double sentimentNegative;
    private double sentimentNeutral;

    private LocalDateTime lastUpdated;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        lastUpdated = LocalDateTime.now();
    }
}
