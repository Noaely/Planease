package com.planease.controller;

import com.planease.service.EventsService;
import jakarta.servlet.http.HttpSession;
import com.planease.model.Event;
import com.planease.model.EventReportData;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final EventsService eventsService;

    public HomeController(EventsService eventsService) {
        this.eventsService = eventsService;
    }

    @GetMapping({"/", "/index"})
    public String home(Model model, HttpSession session) {
        String username = (String) session.getAttribute("user");
        boolean loggedIn = (username != null && !username.isBlank());
        model.addAttribute("loggedIn", loggedIn);

        Event upcoming = null;
        EventReportData report = null;

        if (loggedIn) {
            upcoming = eventsService.findNextUpcoming(username);
            if (upcoming == null && EventController.event != null) {
                // fallback to global event if owned by same user
                if (username.equalsIgnoreCase(EventController.event.getOwnerUsername())) {
                    upcoming = EventController.event;
                }
            }
        }

        if (upcoming != null) {
            report = upcoming.calculateReportData();
            model.addAttribute("guestsEmpty",
                    upcoming.getEvGuestList() == null || upcoming.getEvGuestList().isEmpty());
            model.addAttribute("expensesEmpty",
                    upcoming.getExpenseList() == null || upcoming.getExpenseList().isEmpty());
        }

        model.addAttribute("event", upcoming);
        model.addAttribute("report", report);

        return "index";
    }
}
