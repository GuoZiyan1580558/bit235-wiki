package com.bit235.wiki.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Model class representing a wiki category, e.g. "History".
 *
 * <p>Relationship: ONE category contains MANY articles. The owning side of the
 * relationship is {@link Article#getCategory()}, because the foreign key lives
 * in the article table. {@code mappedBy} therefore points at the "category"
 * field inside Article.</p>
 */
@Entity
@Table(name = "category")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Category name shown to the user, e.g. "History". Must be unique. */
    @Column(nullable = false, unique = true, length = 80)
    private String name;

    /** Short description of what belongs in this category. */
    @Column(length = 400)
    private String description;

    /**
     * All articles inside this category. LAZY loading keeps the query cheap;
     * open-in-view is enabled so Thymeleaf can still read the list.
     */
    @OneToMany(mappedBy = "category")
    private List<Article> articles = new ArrayList<>();

    /** Required by JPA. */
    protected Category() {
    }

    public Category(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Article> getArticles() {
        return articles;
    }

    public void setArticles(List<Article> articles) {
        this.articles = articles;
    }
}