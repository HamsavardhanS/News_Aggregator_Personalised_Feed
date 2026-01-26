package com.newsaggregator.repository;

import com.newsaggregator.model.KeywordIndex;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface KeywordIndexRepository extends JpaRepository<KeywordIndex, Long> {
    Optional<KeywordIndex> findByKeyword(String keyword);
}
