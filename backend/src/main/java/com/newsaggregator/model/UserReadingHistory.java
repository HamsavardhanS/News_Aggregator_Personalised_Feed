package com.newsaggregator.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_reading_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserReadingHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private Long articleId;

    private LocalDateTime readAt;

    private int readDurationSeconds;

    private boolean wasSaved;

    private boolean wasSkipped;

    @PrePersist
    protected void onCreate() {
        readAt = LocalDateTime.now();
    }
}
