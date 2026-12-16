package com.bit235.wiki.service;

import java.util.List;

/**
 * A very small paging helper.
 *
 * <p>Spring Data can return a {@code Page<>} object, but the wiki list is short
 * and this keeps the controller and the Thymeleaf template easy to read: the
 * model simply carries the slice plus the numbers needed to draw the pager.</p>
 *
 * @param items      the articles on the current page
 * @param page       the current page number, starting at 1
 * @param totalPages how many pages exist (never less than 1)
 * @param totalItems how many items matched the search
 */
public record PageResult<T>(List<T> items, int page, int totalPages, int totalItems) {

    public boolean hasPrevious() {
        return page > 1;
    }

    public boolean hasNext() {
        return page < totalPages;
    }

    /** Page numbers to render in the pager, 1..totalPages. */
    public List<Integer> pageNumbers() {
        return java.util.stream.IntStream.rangeClosed(1, totalPages).boxed().toList();
    }
}
