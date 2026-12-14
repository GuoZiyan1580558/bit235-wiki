package com.bit235.wiki.repository;

import com.bit235.wiki.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository layer for {@link Category}.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** Newest-added categories are not ordered, so sort by name for the UI. */
    List<Category> findAllByOrderByNameAsc();

    /** Used to stop duplicate category names being saved. */
    Optional<Category> findByName(String name);
}