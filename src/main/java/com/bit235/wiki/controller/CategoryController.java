package com.bit235.wiki.controller;

import com.bit235.wiki.model.Category;
import com.bit235.wiki.service.ArticleService;
import com.bit235.wiki.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * Public (read-only) category pages: the list of categories and the articles
 * inside one category.
 */
@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final ArticleService articleService;

    public CategoryController(CategoryService categoryService, ArticleService articleService) {
        this.categoryService = categoryService;
        this.articleService = articleService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "categories";
    }

    /**
     * A single category, e.g. /categories/2 - also the target of the category
     * link on an article. Supports the same search box as the Articles page.
     */
    @GetMapping("/{id}")
    public String view(@PathVariable Long id,
                       @RequestParam(required = false) String q,
                       Model model) {
        Optional<Category> category = categoryService.findById(id);
        if (category.isEmpty()) {
            return "redirect:/categories";
        }
        model.addAttribute("category", category.get());
        model.addAttribute("articles", articleService.search(q, id));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("query", q);
        model.addAttribute("activeCategoryId", id);
        return "category";
    }
}
