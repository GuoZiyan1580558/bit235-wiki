package com.bit235.wiki.controller;

import com.bit235.wiki.model.Admin;
import com.bit235.wiki.service.AdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * Handles login, registration and logout.
 *
 * <p>Session handling: on a successful login the username is stored in the
 * HTTP session under {@code loggedInAdmin}. Because a session survives across
 * requests, the admin stays logged in while browsing. Logout invalidates the
 * whole session.</p>
 */
@Controller
public class AuthController {

    /** Key used in the session and in Thymeleaf (${session.loggedInAdmin}). */
    public static final String SESSION_ADMIN = "loggedInAdmin";

    private final AdminService adminService;

    public AuthController(AdminService adminService) {
        this.adminService = adminService;
    }

    /** Shows the login form. */
    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute(SESSION_ADMIN) != null) {
            return "redirect:/admin/articles";
        }
        return "login";
    }

    /** Checks the credentials and starts the session. */
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        Optional<Admin> admin = adminService.login(username, password);
        if (admin.isEmpty()) {
            // Deliberately vague message: never reveal whether the user or the password was wrong.
            model.addAttribute("error", "Invalid username or password.");
            model.addAttribute("username", username);
            return "login";
        }
        session.setAttribute(SESSION_ADMIN, admin.get().getUsername());
        return "redirect:/admin/articles";
    }

    /** Shows the registration form. */
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    /** Creates a new admin account (password stored as a BCrypt hash). */
    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           Model model) {
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "The two passwords do not match.");
            model.addAttribute("username", username);
            return "register";
        }
        try {
            adminService.register(username, password);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("username", username);
            return "register";
        }
        return "redirect:/login?registered";
    }

    /** Ends the session so admin pages are no longer accessible. */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/?loggedOut";
    }
}