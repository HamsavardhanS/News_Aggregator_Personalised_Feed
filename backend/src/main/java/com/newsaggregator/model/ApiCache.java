package com.newsaggregator.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "api_cache")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiCache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String cacheKey;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String cacheValue; // JSON content

    private String source;

    private LocalDateTime expiresAt;

    private LocalDateTime createdAt;
}
