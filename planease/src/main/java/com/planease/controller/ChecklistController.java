package com.planease.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// אם את רוצה להשתמש ב-Event הפעיל ה"גלובלי" כפי שקיים אצלך:
import static com.planease.controller.EventController.event;

@Controller
public class ChecklistController {

    @GetMapping("/checklist")
    public String showChecklist(HttpSession session, Model model) {
        // הבטחת התחברות
        String user = (String) session.getAttribute("user");
        if (user == null || user.isBlank()) {
            return "redirect:/auth/login";
        }

        // אפשר להעביר את האירוע הפעיל לטמפלט (אם תרצי להציג מידע מהאירוע בראש הדף)
        model.addAttribute("event", event);

        return "checklist"; // נטען templates/checklist.html
    }
}
