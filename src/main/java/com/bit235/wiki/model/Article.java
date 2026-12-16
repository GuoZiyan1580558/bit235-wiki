package com.bit235.wiki.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Model class representing one wiki article, e.g. "American Revolution".
 *
 * <p>Relationship: MANY articles belong to ONE category. The
 * {@code category_id} foreign key is stored in this table, which makes Article
 * the owning side of the relationship.</p>
 */
@Entity
@Table(name = "article")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Article heading shown in lists and on the article page. */
    @Column(nullable = false, length = 150)
    private String title;

    /** Full article body. The home page only shows the first ~150 characters. */
    @Column(nullable = false, length = 8000)
    private String content;

    /** Date the article was first created - displayed as "20 March 2023". */
    @Column(name = "created_date", nullable = false)
    private LocalDate createdDate;

    /** How many times a visitor has opened the article page (a tiny popularity counter). */
    @Column(nullable = false)
    private int views = 0;

    /** The single category this article belongs to (nullable = false enforced by service). */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /** Required by JPA and by the create-article form (starts empty). */
    public Article() {
    }

    public Article(String title, String content, LocalDate createdDate, Category category) {
        this.title = title;
        this.content = content;
        this.createdDate = createdDate;
        this.category = category;
    }

    /**
     * First {@code length} characters of the body, used for "Read more" previews.
     */
    public String preview(int length) {
        if (content == null) {
            return "";
        }
        if (content.length() <= length) {
            return content;
        }
        // Cut at the last whole word inside the limit, so the preview does not end
        // in the middle of a word (falls back to a hard cut for very long words).
        String cut = content.substring(0, length);
        int lastSpace = cut.lastIndexOf(' ');
        if (lastSpace > length / 2) {
            cut = cut.substring(0, lastSpace);
        }
        return cut.trim() + "...";
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    public int getViews() {
        return views;
    }

    public void setViews(int views) {
        this.views = views;
    }

    /** Called once per article-page visit by {@code ArticleService.recordView()}. */
    public void incrementViews() {
        this.views++;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}