package com.newsaggregator.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "sources")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Source {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String name;

    private String country;
    private String language;
    private String category;

    // LEFT, CENTER, RIGHT, UNKNOWN
    private String biasLean; 

    private double credibilityScore; // 1-10

    private String type; // Major, Regional, Blog, Opinion

    private boolean isSensationalist;

    private int articleCount;

    private LocalDateTime lastArticleAt;
}
