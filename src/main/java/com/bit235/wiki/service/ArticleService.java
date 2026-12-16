package com.bit235.wiki.service;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.ArticleRepository;
import com.bit235.wiki.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for {@link Article}. All article business rules live here:
 * input validation, assigning the category, stamping the created date and
 * keeping the list ordering consistent.
 */
@Service
public class ArticleService {

    /** Used by the home page preview (the brief asks for 120-150 characters). */
    public static final int PREVIEW_LENGTH = 150;

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;

    public ArticleService(ArticleRepository articleRepository, CategoryRepository categoryRepository) {
        this.articleRepository = articleRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Article> findAll() {
        return articleRepository.findAllByOrderByCreatedDateDesc();
    }

    /** Home page: only the newest few articles. */
    public List<Article> findRecentArticles(int limit) {
        return findAll().stream().limit(Math.max(limit, 0)).toList();
    }

    public List<Article> findByCategory(Long categoryId) {
        return articleRepository.findByCategoryIdOrderByCreatedDateDesc(categoryId);
    }

    /**
     * Search used by the Articles page and by a single category page.
     *
     * @param query      free text matched against the title, the content and the
     *                   category name (blank or null returns everything)
     * @param categoryId when given, only articles inside that category are searched
     */
    public List<Article> search(String query, Long categoryId) {
        List<Article> source = categoryId == null ? findAll() : findByCategory(categoryId);
        String keyword = query == null ? "" : query.trim().toLowerCase();
        if (keyword.isEmpty()) {
            return source;
        }
        return source.stream()
                .filter(article -> matches(article.getTitle(), keyword)
                        || matches(article.getContent(), keyword)
                        || (article.getCategory() != null && matches(article.getCategory().getName(), keyword)))
                .toList();
    }

    private boolean matches(String value, String keyword) {
        return value != null && value.toLowerCase().contains(keyword);
    }

    /**
     * Same search as {@link #search(String, Long)} but returns one page at a time.
     *
     * @param page     page number starting at 1 (out-of-range values are clamped)
     * @param pageSize how many articles each page holds
     */
    public PageResult<Article> searchPage(String query, Long categoryId, int page, int pageSize) {
        List<Article> all = search(query, categoryId);
        int total = all.size();
        int totalPages = Math.max(1, (int) Math.ceil(total / (double) Math.max(pageSize, 1)));
        int current = Math.min(Math.max(page, 1), totalPages);
        int from = Math.min((current - 1) * pageSize, total);
        int to = Math.min(from + pageSize, total);
        return new PageResult<>(all.subList(from, to), current, totalPages, total);
    }

    /**
     * Opens one article and adds one to its view counter.
     *
     * <p>Every visit to {@code /articles/{id}} goes through here, so the counter
     * lives in the service layer rather than in the controller.</p>
     */
    @Transactional
    public Article recordView(Long id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Article not found."));
        article.incrementViews();
        return articleRepository.save(article);
    }

    public Optional<Article> findById(Long id) {
        return id == null ? Optional.empty() : articleRepository.findById(id);
    }

    public long count() {
        return articleRepository.count();
    }

    /**
     * Creates (id == null) or updates (id != null) an article.
     *
     * @throws IllegalArgumentException when the title/content is invalid or the
     *                                  category does not exist
     */
    @Transactional
    public Article save(Long id, String title, String content, Long categoryId) {
        String cleanTitle = title == null ? "" : title.trim();
        if (cleanTitle.length() < 3) {
            throw new IllegalArgumentException("Title must be at least 3 characters long.");
        }
        if (cleanTitle.length() > 150) {
            throw new IllegalArgumentException("Title cannot be longer than 150 characters.");
        }

        String cleanContent = content == null ? "" : content.trim();
        if (cleanContent.length() < 20) {
            throw new IllegalArgumentException("Article content must be at least 20 characters long.");
        }

        Category category = categoryRepository.findById(categoryId == null ? -1L : categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Please choose a valid category."));

        Article article;
        if (id == null) {
            article = new Article();
            article.setCreatedDate(LocalDate.now());
        } else {
            article = articleRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Article not found."));
        }
        article.setTitle(cleanTitle);
        article.setContent(cleanContent);
        article.setCategory(category);
        return articleRepository.save(article);
    }

    /** Deletes one article; guarded so a missing id cannot crash the request. */
    public void delete(Long id) {
        Article article = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Article not found."));
        articleRepository.delete(article);
    }
}