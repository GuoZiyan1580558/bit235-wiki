package com.bit235.wiki.controller;

import com.bit235.wiki.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Admin console: category management (list + create + delete).
 *
 * <p>The complete CRUD workflow required by the brief is implemented for
 * Articles; categories only need listing and creation on top of that, but the
 * create page is what the report screenshots ask for.</p>
 */
@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/categories";
    }

    /** DELETE list: categories, showing which ones are still in use. */
    @GetMapping("/delete")
    public String deleteList(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/categories";
    }

    @GetMapping("/new")
    public String createForm() {
        return "admin/category-form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) String name,
                       @RequestParam(required = false) String description,
                       Model model,
                       RedirectAttributes redirect) {
        try {
            categoryService.create(name, description);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("name", name);
            model.addAttribute("description", description);
            return "admin/category-form";
        }
        redirect.addFlashAttribute("message", "Category created successfully.");
        return "redirect:/admin";
    }

    /** Deletes an empty category only; the service rejects categories with articles. */
    @PostMapping("/{id}/delete")
    public String delete(@org.springframework.web.bind.annotation.PathVariable Long id,
                         RedirectAttributes redirect) {
        try {
            categoryService.delete(id);
            redirect.addFlashAttribute("message", "Category deleted.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin";
    }
}