package com.newsaggregator.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_interactions", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "userId", "articleId", "type" })
})
public class UserInteraction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long articleId;

    @Enumerated(EnumType.STRING)
    private InteractionType type; // LIKE, SAVE

    private LocalDateTime createdAt;

    public enum InteractionType {
        LIKE, SAVE
    }
}
