package com.planease.controller;

import com.planease.model.Event;
import com.planease.model.Guest;
import com.planease.model.Expense;
import com.planease.model.ScheduleItem;
import com.planease.model.Supplier;
import com.planease.model.EventReportData;
import com.planease.model.SeatingPlan;
import com.planease.service.*;

import com.planease.model.RSVPStatus;
import com.planease.model.ExpenseCategory;
import com.planease.model.SupplierCategory;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/seating")
public class SeatingController {

    private final EventsService eventsService;
    private final SeatingService seatingService;

    public SeatingController(EventsService eventsService, SeatingService seatingService) {
        this.eventsService = eventsService;
        this.seatingService = seatingService;
    }

    /**
     * דף בחירת אירוע (אם יש אירוע קרוב – ננתב אליו אוטומטית)
     */
    @GetMapping
    public String chooseEvent(@RequestParam(required = false) String username, Model model) {
        if (username == null || username.isBlank()) {
            username = "demo"; // החליפי למשתמש מה־Session/Principal אם יש
        }

        Event next = eventsService.findNextUpcoming(username);
        if (next != null) {
            int idx = eventsService.listByUser(username).indexOf(next);
            return "redirect:/seating/" + idx + "?username=" + username;
        }

        model.addAttribute("events", eventsService.listByUser(username));
        model.addAttribute("username", username);
        return "seating/choose-event";
    }

    /**
     * צפייה ויצירת תכנית ישיבה לאירוע לפי אינדקס.
     * פרמטרים: seatsPerTable (ברירת מחדל 10), onlyConfirmed (ברירת מחדל true)
     */
    @GetMapping("/{eventIndex}")
    public String viewPlan(@PathVariable int eventIndex,
                           @RequestParam(defaultValue = "10") int seatsPerTable,
                           @RequestParam(defaultValue = "true") boolean onlyConfirmed,
                           @RequestParam(required = false) String username,
                           Model model) {

        if (username == null || username.isBlank()) username = "demo";
        Event event = eventsService.getByIndex(username, eventIndex);

        if (event == null) {
            model.addAttribute("error", "אירוע לא נמצא");
            return "seating/error";
        }

        List<Guest> guests = safeGuests(event.getEvGuestList());
        if (onlyConfirmed) {
            guests = filterConfirmedIfSupported(guests);
        }

        // חשוב: קורא לשירות שיש אצלך בפרויקט
        // הנחתי מתודה בשם createPlan; אם אצלך השם/החתימה שונים—שני פה לשם הנכון.
        // מטרת המתודה: לקבל רשימת אורחים + קיבולת שולחן -> להחזיר SeatingPlan.
        SeatingPlan plan = seatingService.createPlan(guests, seatsPerTable);

        model.addAttribute("event", event);
        model.addAttribute("plan", plan);
        model.addAttribute("tables", plan != null ? plan.getTables() : List.of());
        model.addAttribute("seatsPerTable", seatsPerTable);
        model.addAttribute("onlyConfirmed", onlyConfirmed);
        model.addAttribute("username", username);
        model.addAttribute("eventIndex", eventIndex);
        return "seating/plan";
    }

    /**
     * כפתור "Generate" ליצירה מחדש עם פרמטרים אחרים
     */
    @PostMapping("/{eventIndex}/generate")
    public String regenerate(@PathVariable int eventIndex,
                             @RequestParam(defaultValue = "10") int seatsPerTable,
                             @RequestParam(defaultValue = "true") boolean onlyConfirmed,
                             @RequestParam(required = false) String username) {
        if (username == null || username.isBlank()) username = "demo";
        return "redirect:/seating/" + eventIndex +
                "?username=" + username +
                "&seatsPerTable=" + seatsPerTable +
                "&onlyConfirmed=" + onlyConfirmed;
    }

    // ---------- helpers ----------

    private List<Guest> safeGuests(List<Guest> in) {
        return (in == null) ? new ArrayList<>() : new ArrayList<>(in);
    }

    /**
     * אם יש לך ב-Guest שדה סטטוס (למשל RSVPStatus) – סנני כאן.
     * אם אין—הפונקציה לא מסננת (מחזירה את כולם).
     */
    private List<Guest> filterConfirmedIfSupported(List<Guest> guests) {
        List<Guest> out = new ArrayList<>();
        for (Guest g : guests) {
            if (g == null) continue;

            // דוגמאות לאפשרויות—שני למה שקיים אצלך במודל:
            // 1) enum RSVPStatus עם ATTENDING:
            // if (g.getGuestStatus() == RSVPStatus.ATTENDING) out.add(g);

            // 2) מחרוזת:
            // if ("ATTENDING".equalsIgnoreCase(g.getStatus())) out.add(g);

            // 3) אם אין סטטוס—אל תסנני:
            out.add(g);
        }
        return out;
    }
}
