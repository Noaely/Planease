package com.planease.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {

    // --- Register ---
    @GetMapping("/register")
    public String showRegister(Model model) {
        return "auth/register"; // templates/auth/register.html
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String username,
                             @RequestParam String email,
                             @RequestParam String password,
                             HttpSession session) {
        // MVP: שומרות שם משתמש בסשן
        session.setAttribute("user", username);
        return "redirect:/"; // <<< היה redirect:/home
    }

    // --- Login ---
    @GetMapping("/login")
    public String showLogin(Model model) {
        return "auth/login"; // templates/auth/login.html
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session) {
        // MVP: מאשר כל צמד (ללא DB)
        session.setAttribute("user", username);
        return "redirect:/"; // <<< היה redirect:/home
    }

    // --- Logout ---
    @PostMapping("/logout")
    public String doLogout(HttpSession session) {
        try { session.invalidate(); } catch (Exception ignore) {}
        return "redirect:/"; // <<< היה redirect:/home
    }

    // אופציונלי: שכחתי סיסמה — כדי שהקישור לא יחזיר 404
    @GetMapping("/forgot")
    public String forgot() {
        return "auth/forgot"; // אם אין קובץ, הסירי את הקישור מה-Login
    }
}
