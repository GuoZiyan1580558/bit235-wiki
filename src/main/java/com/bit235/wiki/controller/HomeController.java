package com.bit235.wiki.controller;

import com.bit235.wiki.service.ArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller for the public home page.
 *
 * <p>Flow for the marker: browser GET "/" -> HomeController.home() ->
 * ArticleService.findRecentArticles() -> ArticleRepository ->
 * H2 database -> model -> "home" Thymeleaf template.</p>
 */
@Controller
public class HomeController {

    private final ArticleService articleService;

    public HomeController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/")
    public String home(Model model) {
        // Only the three newest articles are shown, each with a 150 character preview.
        model.addAttribute("recentArticles", articleService.findRecentArticles(3));
        model.addAttribute("previewLength", ArticleService.PREVIEW_LENGTH);
        return "home";
    }
}