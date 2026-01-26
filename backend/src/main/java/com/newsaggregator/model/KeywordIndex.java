package com.newsaggregator.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "keyword_index")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KeywordIndex {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String keyword;

    private String category;

    // Type: PERSON, PLACE, TOPIC, EVENT
    private String type;

    private Long frequencyTotal;

    private LocalDateTime lastMentioned;

    private Double trendingRank;
}
