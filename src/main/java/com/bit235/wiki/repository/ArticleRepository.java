package com.bit235.wiki.repository;

import com.bit235.wiki.model.Article;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository layer for {@link Article}.
 *
 * <p>The method names are parsed by Spring Data JPA into queries, e.g.
 * {@code findAllByOrderByCreatedDateDesc()} becomes
 * {@code SELECT * FROM article ORDER BY created_date DESC}.</p>
 */
public interface ArticleRepository extends JpaRepository<Article, Long> {

    /** Home page + admin list: newest articles first. */
    List<Article> findAllByOrderByCreatedDateDesc();

    /** Category page: every article inside one category, newest first. */
    List<Article> findByCategoryIdOrderByCreatedDateDesc(Long categoryId);

    /** Used before deleting a category so we never orphan any article. */
    long countByCategoryId(Long categoryId);
}