package com.bit235.wiki.controller;

import com.bit235.wiki.service.AdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Admin console: managing administrator accounts (list, add, delete).
 *
 * <p>Every URL starts with /admin, so {@code LoginInterceptor} blocks it until
 * an administrator has signed in.</p>
 */
@Controller
@RequestMapping("/admin")
public class AdminUserController {

    private final AdminService adminService;

    public AdminUserController(AdminService adminService) {
        this.adminService = adminService;
    }

    /** READ: every administrator account, with the current one marked. */
    @GetMapping("/users")
    public String list(HttpSession session, Model model) {
        model.addAttribute("admins", adminService.findAll());
        model.addAttribute("currentUsername", session.getAttribute(AuthController.SESSION_ADMIN));
        return "admin/users";
    }

    /** The "Add Admin" form. */
    @GetMapping("/register")
    public String registerPage() {
        return "admin/register";
    }

    /** Creates another administrator account (password stored as a BCrypt hash). */
    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           Model model,
                           RedirectAttributes redirect) {
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "The two passwords do not match.");
            model.addAttribute("username", username);
            return "admin/register";
        }
        try {
            adminService.register(username, password);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("username", username);
            return "admin/register";
        }
        redirect.addFlashAttribute("message", "Administrator account created.");
        return "redirect:/admin/users";
    }

    /** DELETE step 1: confirmation page ("Are you sure..."). */
    @GetMapping("/users/{id}/delete")
    public String confirmDelete(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        return adminService.findById(id)
                .map(account -> {
                    model.addAttribute("account", account);
                    return "admin/confirm-delete-user";
                })
                .orElseGet(() -> {
                    redirect.addFlashAttribute("message", "That account no longer exists.");
                    return "redirect:/admin/users";
                });
    }

    /** The "change my password" form. */
    @GetMapping("/account")
    public String accountPage() {
        return "admin/account";
    }

    /** Changes the password of the account that is currently signed in. */
    @PostMapping("/account")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 HttpSession session,
                                 Model model,
                                 RedirectAttributes redirect) {
        String username = (String) session.getAttribute(AuthController.SESSION_ADMIN);
        try {
            adminService.changePassword(username, currentPassword, newPassword, confirmPassword);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "admin/account";
        }
        redirect.addFlashAttribute("message", "Password changed successfully.");
        return "redirect:/admin/users";
    }

    /** DELETE step 2: the actual removal (POST only; your own account is protected). */
    @PostMapping("/users/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        try {
            adminService.delete(id, (String) session.getAttribute(AuthController.SESSION_ADMIN));
            redirect.addFlashAttribute("message", "Account deleted.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }
}
