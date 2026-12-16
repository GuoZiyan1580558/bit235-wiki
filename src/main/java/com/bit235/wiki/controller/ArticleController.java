package com.bit235.wiki.controller;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.service.ArticleService;
import com.bit235.wiki.service.CategoryService;
import com.bit235.wiki.service.PageResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;



/**
 * Public (read-only) article pages. Editing happens in
 * {@link AdminArticleController}, which is protected by the login interceptor.
 */
@Controller
@RequestMapping("/articles")
public class ArticleController {

    /** Articles per page on the public list (six fits the guide layout nicely). */
    public static final int PAGE_SIZE = 6;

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
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        PageResult<Article> result = articleService.searchPage(q, category, page, PAGE_SIZE);
        model.addAttribute("articles", result.items());
        model.addAttribute("currentPage", result.page());
        model.addAttribute("totalPages", result.totalPages());
        model.addAttribute("totalItems", result.totalItems());
        model.addAttribute("pageNumbers", result.pageNumbers());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("query", q);
        model.addAttribute("activeCategoryId", category);
        return "articles";
    }

    /** Single article page: title, created date, category link and full text. */
    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        try {
            // Also counts the visit, so the page can show "12 views".
            model.addAttribute("article", articleService.recordView(id));
        } catch (IllegalArgumentException ex) {
            // Unknown id: send the visitor back to the list instead of showing an error page.
            return "redirect:/articles";
        }
        return "article";
    }
}
