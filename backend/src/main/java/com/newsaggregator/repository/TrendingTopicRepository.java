package com.newsaggregator.repository;

import com.newsaggregator.model.TrendingTopic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TrendingTopicRepository extends JpaRepository<TrendingTopic, Long> {
    List<TrendingTopic> findAllByOrderByTrendingScoreDesc();

    Optional<TrendingTopic> findByTopic(String topic);
}
