package com.bit235.wiki.service;

import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.ArticleRepository;
import com.bit235.wiki.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for {@link Category}. Keeps the controllers free of business
 * rules and hides the repository from the view layer.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;

    public CategoryService(CategoryRepository categoryRepository, ArticleRepository articleRepository) {
        this.categoryRepository = categoryRepository;
        this.articleRepository = articleRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    public Optional<Category> findById(Long id) {
        return id == null ? Optional.empty() : categoryRepository.findById(id);
    }

    /**
     * Creates a category after validating the input.
     *
     * @throws IllegalArgumentException when the name is too short or duplicated
     */
    public Category create(String name, String description) {
        String cleanName = name == null ? "" : name.trim();
        if (cleanName.length() < 2) {
            throw new IllegalArgumentException("Category name must be at least 2 characters long.");
        }
        if (cleanName.length() > 80) {
            throw new IllegalArgumentException("Category name cannot be longer than 80 characters.");
        }
        if (categoryRepository.findByName(cleanName).isPresent()) {
            throw new IllegalArgumentException("That category already exists.");
        }
        String cleanDescription = description == null ? "" : description.trim();
        return categoryRepository.save(new Category(cleanName, cleanDescription));
    }

    /** How many articles are inside a category (shown in the public list). */
    public long countArticles(Long categoryId) {
        return articleRepository.countByCategoryId(categoryId);
    }

    /**
     * Deletes an empty category. A category that still holds articles is kept
     * so the data stays consistent.
     *
     * @throws IllegalArgumentException when the category still has articles
     */
    public void delete(Long id) {
        Category category = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found."));
        if (articleRepository.countByCategoryId(category.getId()) > 0) {
            throw new IllegalArgumentException("Move or delete the articles in this category first.");
        }
        categoryRepository.delete(category);
    }
}