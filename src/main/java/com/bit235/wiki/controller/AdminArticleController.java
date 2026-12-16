package com.bit235.wiki.controller;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.service.ArticleService;
import com.bit235.wiki.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Admin console: full CRUD workflow for ARTICLES
 * (list -> create -> edit -> delete confirmation -> delete).
 *
 * <p>Every URL below starts with /admin, so {@code LoginInterceptor} blocks it
 * until an admin has logged in.</p>
 */
@Controller
@RequestMapping("/admin/articles")
public class AdminArticleController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public AdminArticleController(ArticleService articleService, CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    /** READ: every article with Edit / Delete actions. */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("articles", articleService.findAll());
        return "admin/articles";
    }

    /** DELETE list: every article with a red Delete button. */
    @GetMapping("/delete")
    public String deleteList(Model model) {
        model.addAttribute("articles", articleService.findAll());
        return "admin/delete-articles";
    }

    /** CREATE form: an empty article plus the category drop-down. */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("article", new Article());
        model.addAttribute("categories", categoryService.findAll());
        return "admin/article-form";
    }

    /** UPDATE form: the existing article pre-filled. */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        return articleService.findById(id)
                .map(article -> {
                    model.addAttribute("article", article);
                    model.addAttribute("categories", categoryService.findAll());
                    return "admin/article-form";
                })
                .orElseGet(() -> {
                    redirect.addFlashAttribute("message", "That article no longer exists.");
                    return "redirect:/admin";
                });
    }

    /** CREATE + UPDATE: one handler for both, decided by the hidden id field. */
    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id,
                       @RequestParam(required = false) String title,
                       @RequestParam(required = false) String content,
                       @RequestParam(required = false) Long categoryId,
                       Model model,
                       RedirectAttributes redirect) {
        try {
            articleService.save(id, title, content, categoryId);
        } catch (IllegalArgumentException ex) {
            // Re-render the form with the error and the values the admin typed.
            Article formArticle = new Article();
            formArticle.setTitle(title);
            formArticle.setContent(content);
            model.addAttribute("article", formArticle);
            model.addAttribute("articleId", id);
            model.addAttribute("selectedCategoryId", categoryId);
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("error", ex.getMessage());
            return "admin/article-form";
        }
        redirect.addFlashAttribute("message", id == null ? "Article created successfully." : "Article updated successfully.");
        return "redirect:/admin";
    }

    /** DELETE step 1: confirmation page ("Are you sure..."). */
    @GetMapping("/{id}/delete")
    public String confirmDelete(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        return articleService.findById(id)
                .map(article -> {
                    model.addAttribute("article", article);
                    return "admin/delete-article";
                })
                .orElseGet(() -> {
                    redirect.addFlashAttribute("message", "That article no longer exists.");
                    return "redirect:/admin";
                });
    }

    /** DELETE step 2: the actual removal (POST only, so a link cannot delete data). */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            articleService.delete(id);
            redirect.addFlashAttribute("message", "Article deleted.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin";
    }

    /** Small helper used by the tests / future pages. */
    public List<Article> allArticles() {
        return articleService.findAll();
    }
}