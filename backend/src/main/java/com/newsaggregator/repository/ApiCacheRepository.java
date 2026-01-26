package com.newsaggregator.repository;

import com.newsaggregator.model.ApiCache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApiCacheRepository extends JpaRepository<ApiCache, Long> {
    Optional<ApiCache> findByCacheKey(String cacheKey);
}
