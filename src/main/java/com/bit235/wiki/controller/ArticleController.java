package com.bit235.wiki.controller;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.service.ArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

/**
 * Public (read-only) article pages. Editing happens in
 * {@link AdminArticleController}, which is protected by the login interceptor.
 */
@Controller
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /** "Articles" page: every article, newest first. */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("articles", articleService.findAll());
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