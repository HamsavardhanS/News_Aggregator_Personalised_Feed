package com.newsaggregator.repository;

import com.newsaggregator.model.UserReadingHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserReadingHistoryRepository extends JpaRepository<UserReadingHistory, Long> {
    List<UserReadingHistory> findByUserIdOrderByReadAtDesc(Long userId);
}
