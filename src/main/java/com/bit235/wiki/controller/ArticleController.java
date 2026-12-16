package com.bit235.wiki.controller;

import com.bit235.wiki.model.Article;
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
 * Public (read-only) article pages. Editing happens in
 * {@link AdminArticleController}, which is protected by the login interceptor.
 */
@Controller
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public ArticleController(ArticleService articleService, CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    /**
     * "Articles" page: every article, newest first.
     *
     * <p>Both filters are optional, so the same URL serves three cases:
     * /articles, /articles?q=oop and /articles?category=2&q=test.</p>
     */
    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Long category,
                       Model model) {
        model.addAttribute("articles", articleService.search(q, category));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("query", q);
        model.addAttribute("activeCategoryId", category);
        return "articles";
    }

    /** Single article page: title, created date, category link and full text. */
    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Optional<Article> article = articleService.findById(id);
        if (article.isEmpty()) {
            // Unknown id: send the visitor back to the list instead of showing an error page.
            return "redirect:/articles";
        }
        model.addAttribute("article", article.get());
        return "article";
    }
}
