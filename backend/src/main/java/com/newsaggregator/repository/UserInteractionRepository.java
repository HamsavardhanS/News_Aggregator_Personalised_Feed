package com.newsaggregator.repository;

import com.newsaggregator.model.UserInteraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserInteractionRepository extends JpaRepository<UserInteraction, Long> {
    List<UserInteraction> findByUserIdAndType(Long userId, UserInteraction.InteractionType type);

    Optional<UserInteraction> findByUserIdAndArticleIdAndType(Long userId, Long articleId,
            UserInteraction.InteractionType type);

    void deleteByUserIdAndArticleIdAndType(Long userId, Long articleId, UserInteraction.InteractionType type);
}
