package com.newsaggregator.repository;

import com.newsaggregator.model.Article;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

        boolean existsByUrl(String url);

        List<Article> findByCategory(String category, Pageable pageable);

        @Query("SELECT a FROM Article a WHERE lower(a.title) LIKE lower(concat('%', :keyword, '%')) OR lower(a.description) LIKE lower(concat('%', :keyword, '%'))")
        List<Article> searchArticles(@Param("keyword") String keyword);

        @Query("SELECT a FROM Article a WHERE a.credibilityScore >= :minCredibility AND a.publishedAt > :afterDate ORDER BY a.publishedAt DESC")
        List<Article> findRecentHighQualityArticles(@Param("minCredibility") double minCredibility,
                        @Param("afterDate") LocalDateTime afterDate,
                        Pageable pageable);

        @Query("SELECT a.title FROM Article a WHERE a.publishedAt > :since")
        List<String> findTitlesSince(@Param("since") LocalDateTime since);

        @Query("SELECT a FROM Article a WHERE " +
                        "(:keyword IS NULL OR lower(a.title) LIKE lower(concat('%', :keyword, '%')) OR lower(a.description) LIKE lower(concat('%', :keyword, '%'))) AND "
                        +
                        "(:category IS NULL OR lower(a.category) LIKE lower(concat('%', :category, '%'))) AND " +
                        "(:sentiment IS NULL OR a.sentiment = :sentiment) AND " +
                        "(:source IS NULL OR lower(a.sourceName) LIKE lower(concat('%', :source, '%'))) AND " +
                        "(:fromDate IS NULL OR a.publishedAt >= :fromDate) AND " +
                        "(:toDate IS NULL OR a.publishedAt <= :toDate)")
        List<Article> findArticlesWithFilters(
                        @Param("keyword") String keyword,
                        @Param("category") String category,
                        @Param("sentiment") String sentiment,
                        @Param("source") String source,
                        @Param("fromDate") LocalDateTime fromDate,
                        @Param("toDate") LocalDateTime toDate);
}
