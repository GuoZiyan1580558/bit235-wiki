package com.bit235.wiki.controller;

import com.bit235.wiki.service.ArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * The admin console landing page ("Manage articles").
 *
 * <p>Flow: browser GET /admin -> LoginInterceptor (session check) ->
 * AdminConsoleController -> ArticleService.findAll() -> ArticleRepository ->
 * H2 -> model -> "admin/articles" template.</p>
 */
@Controller
public class AdminConsoleController {

    private final ArticleService articleService;

    public AdminConsoleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /** READ: every article with Edit / Delete actions, plus the console buttons. */
    @GetMapping("/admin")
    public String console(Model model) {
        model.addAttribute("articles", articleService.findAll());
        return "admin/articles";
    }
}
