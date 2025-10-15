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

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;


@Controller
@RequestMapping("/event")
public class EventController {

    /** "Global" active event used by the single-event pages (report/guests/expenses/schedule). */
    public static Event event = new Event(
            "Default Venue",
            "defaultUser",
            LocalDate.now().plusDays(10),
            10000.0
    );

    private final EventsService eventsService;

    public EventController(EventsService eventsService) {
        this.eventsService = eventsService;
    }

    // ===== Create Event =====
    @GetMapping("/create")
    public String showCreateEventPage() { return "create-event"; }

    // Backward-compat route
    @GetMapping("/create-event")
    public String showCreateEventLegacy() { return "create-event"; }

    @PostMapping("/create")
    public String createEvent(@RequestParam String location,
                              @RequestParam("eventDate") String date,
                              @RequestParam double budget,
                              @RequestParam("ownerName") String username,
                              @RequestParam(name = "numberOfGuests", required = false) Integer numberOfGuests,
                              HttpSession session) {

        LocalDate eventDate = LocalDate.parse(date);
        event = new Event(location, username, eventDate, budget);
        // if (numberOfGuests != null) event.setExpectedGuests(numberOfGuests);

        // mark user as logged in & save event under user
        session.setAttribute("user", username);
        eventsService.addEvent(username, event);

        return "redirect:/event/report";
    }

    /** Switch the "active" event by index from the user's list (used from My Events actions). */
    // EventController.java
    @GetMapping("/switch/{index}")
    public String switchActiveEvent(@PathVariable int index,
                                    @RequestParam(value = "next", required = false) String next,
                                    HttpSession session) {
        String username = (String) session.getAttribute("user");
        if (username == null || username.isBlank()) return "redirect:/auth/login";
        Event selected = eventsService.getByIndex(username, index);
        if (selected != null) event = selected;

        if (next != null && !next.isBlank()) {
            // allow only known paths
            switch (next) {
                case "add-guest":   return "redirect:/event/add-guest";
                case "add-expense": return "redirect:/event/add-expense";
                case "report":      return "redirect:/event/report";
                case "guests":      return "redirect:/event/guests";
                case "expenses":    return "redirect:/event/expenses";
                case "checklist":   return "redirect:/checklist"; 
            }
        }
        return "redirect:/event/report";
    }


    // ===== Overview -> forward to report (single active event UX) =====
    @GetMapping("/overview")
    public String showEventOverview(Model model) {
        model.addAttribute("event", event);
        model.addAttribute("report", event.calculateReportData());
        return "event-report";
    }

    // ===== Guests =====
    @GetMapping("/guest") public String redirectGuestToGuests() { return "redirect:/event/guests"; }

    @GetMapping("/guests")
    public String showGuestList(Model model,
                                @RequestParam(value = "msg", required = false) String msg,
                                @RequestParam(value = "err", required = false) String err) {
        model.addAttribute("guests", event.getEvGuestList());
        model.addAttribute("msg", msg);
        model.addAttribute("err", err);
        return "guest-list";
    }

    @GetMapping("/add-guest")
    public String showAddGuestPage(Model model) {
        boolean eventHasPassed = !LocalDate.now().isBefore(event.getEvDate());
        model.addAttribute("eventHasPassed", eventHasPassed);
        try { model.addAttribute("statuses", RSVPStatus.values()); }
        catch (Throwable ignore) { model.addAttribute("statuses", new RSVPStatus[0]); }
        return "add-guest";
    }

    @PostMapping("/add-guest")
    public String addGuest(@RequestParam String name,
                           @RequestParam String email,
                           @RequestParam String phone,
                           @RequestParam(required = false) RSVPStatus status,
                           @RequestParam(name = "attended", required = false) Boolean attended) {

        if (status == null) {
            try { status = RSVPStatus.NO_RESPONSE; }
            catch (IllegalArgumentException e) { status = RSVPStatus.values()[0]; }
        }
        Guest guest = new Guest(name, email, phone, status);

        boolean eventHasPassed = !LocalDate.now().isBefore(event.getEvDate());
        if (Boolean.TRUE.equals(attended) && eventHasPassed) {
            guest.markAsAttended();
        }

        event.getEvGuestList().add(guest);
        return "redirect:/event/guests?msg=Guest+added";
    }

    @GetMapping("/guest/{index}/edit")
    public String editGuest(@PathVariable int index, Model model) {
        List<Guest> list = event.getEvGuestList();
        if (index < 0 || index >= list.size()) {
            return "redirect:/event/guests?err=Guest+not+found";
        }
        model.addAttribute("guest", list.get(index));
        model.addAttribute("index", index);
        try { model.addAttribute("statuses", RSVPStatus.values()); }
        catch (Throwable ignore) { model.addAttribute("statuses", new RSVPStatus[0]); }
        return "edit-guest";
    }

    @PostMapping("/guest/{index}/update")
    public String updateGuest(@PathVariable int index,
                              @RequestParam String name,
                              @RequestParam String email,
                              @RequestParam String phone,
                              @RequestParam(required = false) RSVPStatus status) {
        List<Guest> list = event.getEvGuestList();
        if (index < 0 || index >= list.size()) {
            return "redirect:/event/guests?err=Guest+not+found";
        }
        Guest old = list.get(index);
        if (status == null) status = old.getGuestStatus();

        Guest updated = new Guest(name, email, phone, status);
        if (old.hasActuallyAttended()) updated.markAsAttended();

        list.set(index, updated);
        return "redirect:/event/guests?msg=Guest+updated";
    }

    @PostMapping("/guest/{index}/delete")
    public String deleteGuest(@PathVariable int index) {
        if (index < 0 || index >= event.getEvGuestList().size()) {
            return "redirect:/event/guests?err=Guest+not+found";
        }
        event.getEvGuestList().remove(index);
        return "redirect:/event/guests?msg=Guest+deleted";
    }

    @PostMapping("/guests/clear")
    public String clearAllGuests() {
        event.getEvGuestList().clear();
        return "redirect:/event/guests?msg=All+guests+cleared";
    }

    // ===== Expenses =====
    @GetMapping("/expenses")
    public String showExpenses(Model model,
                               @RequestParam(value = "msg", required = false) String msg,
                               @RequestParam(value = "err", required = false) String err) {
        model.addAttribute("expenses", event.getExpenseList());

        double remainingBudget = event.getRemainingBudget();
        model.addAttribute("remainingBudget", remainingBudget);

        double totalExpenses = event.getExpenseList()
                .stream()
                .mapToDouble(Expense::getExpensePrice)
                .sum();
        model.addAttribute("totalExpenses", totalExpenses);

        model.addAttribute("overBudget", remainingBudget < 0);
        model.addAttribute("msg", msg);
        model.addAttribute("err", err);
        return "expense-list";
    }

    @GetMapping("/add-expense")
    public String showAddExpensePage(Model model) {
        model.addAttribute("categories", ExpenseCategory.values());
        return "add-expense";
    }

    @PostMapping("/add-expense")
    public String addExpense(@RequestParam String description,
                             @RequestParam double price,
                             @RequestParam ExpenseCategory category) {
        Expense expense = new Expense(description, price, category);
        event.getExpenseList().add(expense);
        return "redirect:/event/expenses?msg=Expense+added";
    }

    @GetMapping("/expense/{index}/edit")
    public String editExpense(@PathVariable int index, Model model) {
        if (index < 0 || index >= event.getExpenseList().size()) {
            return "redirect:/event/expenses?err=Expense+not+found";
        }
        model.addAttribute("expense", event.getExpenseList().get(index));
        model.addAttribute("index", index);
        model.addAttribute("categories", ExpenseCategory.values());
        return "edit-expense";
    }

    @PostMapping("/expense/{index}/update")
    public String updateExpense(@PathVariable int index,
                                @RequestParam String description,
                                @RequestParam double price,
                                @RequestParam ExpenseCategory category) {
        if (index < 0 || index >= event.getExpenseList().size()) {
            return "redirect:/event/expenses?err=Expense+not+found";
        }
        Expense updated = new Expense(description, price, category);
        event.getExpenseList().set(index, updated);
        return "redirect:/event/expenses?msg=Expense+updated";
    }

    @PostMapping("/expense/{index}/delete")
    public String deleteExpense(@PathVariable int index) {
        if (index < 0 || index >= event.getExpenseList().size()) {
            return "redirect:/event/expenses?err=Expense+not+found";
        }
        event.getExpenseList().remove(index);
        return "redirect:/event/expenses?msg=Expense+deleted";
    }

    @PostMapping("/expenses/clear")
    public String clearAllExpenses() {
        event.getExpenseList().clear();
        return "redirect:/event/expenses?msg=All+expenses+cleared";
    }

    // ===== Schedule =====
    @PostMapping("/add-schedule")
    public String addScheduleItem(@RequestParam String description,
                                  @RequestParam String time) {
        LocalTime localTime = LocalTime.parse(time);
        ScheduleItem item = new ScheduleItem(description, localTime);
        event.getScheduleList().add(item);
        return "redirect:/event/schedule";
    }

    @GetMapping("/schedule")
    public String showSchedule(Model model) {
        model.addAttribute("schedule", event.getScheduleList());
        return "schedule";
    }

    // ===== Report =====
   @GetMapping("/report")
    public String eventReport(Model model) {
        if (event == null) {
            return "redirect:/event/create";
        }

        EventReportData report = event.calculateReportData();

        // הוצאות לפי קטגוריה (לפאי)
        model.addAttribute("expenseAmountByCategory", event.getExpensesByCategory());

        // ===== SUPPLIERS to model =====
        model.addAttribute("suppliers", event.getSupplierList());
        model.addAttribute("suppliersPaid", event.getSuppliersPaidTotal());
        model.addAttribute("suppliersRemaining", event.getSuppliersRemainingTotal());
        model.addAttribute("suppliersRemainingBySupplier", event.getSuppliersRemainingBySupplier());

        // נתוני אירוע + דוח
        model.addAttribute("event", event);
        model.addAttribute("report", report);

        return "event-report";
    }

    // ===== Suppliers =====
    @GetMapping("/suppliers")
    public String showSuppliers(Model model,
                                @RequestParam(value = "msg", required = false) String msg,
                                @RequestParam(value = "err", required = false) String err) {
        model.addAttribute("suppliers", event.getSupplierList());
        model.addAttribute("msg", msg);
        model.addAttribute("err", err);
        return "suppliers-list";
    }

    @GetMapping("/add-supplier")
    public String showAddSupplierPage(Model model) {
        model.addAttribute("categories", SupplierCategory.values());
        return "add-supplier";
    }

    @PostMapping("/add-supplier")
    public String addSupplier(@RequestParam String name,
                            @RequestParam SupplierCategory category,
                            @RequestParam double fullPrice,
                            @RequestParam(name = "depositAmount", required = false, defaultValue = "0") double depositAmount,
                            @RequestParam("dueDate") String dueDateStr) {
        java.time.LocalDate dueDate = java.time.LocalDate.parse(dueDateStr);
        Supplier s = new Supplier(name, category, fullPrice, depositAmount, dueDate);
        event.getSupplierList().add(s);
        return "redirect:/event/suppliers?msg=Supplier+added";
    }

    @PostMapping("/supplier/{index}/delete")
    public String deleteSupplier(@PathVariable int index) {
        if (index < 0 || index >= event.getSupplierList().size()) {
            return "redirect:/event/suppliers?err=Supplier+not+found";
        }
        event.getSupplierList().remove(index);
        return "redirect:/event/suppliers?msg=Supplier+deleted";
    }

    @PostMapping("/suppliers/clear")
    public String clearAllSuppliers() {
        event.getSupplierList().clear();
        return "redirect:/event/suppliers?msg=All+suppliers+cleared";
    }


    // ===== Demo Seed / Reset =====
    @GetMapping("/seed-demo")
    public String seedDemo(HttpSession session) {
        LocalDate date = LocalDate.now().plusDays(30);
        event = new Event("Dan Panorama Tel Aviv", "demoUser", date, 25000.0);

        event.getEvGuestList().clear();
        event.getExpenseList().clear();
        event.getScheduleList().clear();

        RSVPStatus yes    = RSVPStatus.ATTENDING;
        RSVPStatus no     = RSVPStatus.NOT_ATTENDING;
        RSVPStatus noResp = RSVPStatus.NO_RESPONSE;

        event.getEvGuestList().add(new Guest("Alice Levi",   "alice@example.com", "050-1111111", yes));
        event.getEvGuestList().add(new Guest("Ben Cohen",    "ben@example.com",   "050-2222222", no));
        event.getEvGuestList().add(new Guest("Dana Azulay",  "dana@example.com",  "050-3333333", noResp));
        event.getEvGuestList().add(new Guest("Eyal Mor",     "eyal@example.com",  "050-4444444", yes));
        event.getEvGuestList().add(new Guest("Galit Ron",    "galit@example.com", "050-5555555", noResp));
        event.getEvGuestList().add(new Guest("Hila Shani",   "hila@example.com",  "050-6666666", yes));
        event.getEvGuestList().add(new Guest("Idan Peretz",  "idan@example.com",  "050-7777777", no));
        event.getEvGuestList().add(new Guest("Jonathan Y.",  "jon@example.com",   "050-8888888", noResp));
        event.getEvGuestList().add(new Guest("Keren Tal",    "keren@example.com", "050-9999999", yes));
        event.getEvGuestList().add(new Guest("Lior Amir",    "lior@example.com",  "050-0000000", no));

        event.getExpenseList().add(new Expense("Venue Rental", 12000.0, ExpenseCategory.VENUE));
        event.getExpenseList().add(new Expense("Catering",      6500.0,  ExpenseCategory.FOOD));
        event.getExpenseList().add(new Expense("DJ Services",   1800.0,  ExpenseCategory.MUSIC));
        event.getExpenseList().add(new Expense("Decor Setup",    950.0,  ExpenseCategory.DECORATIONS));
        event.getExpenseList().add(new Expense("Photography",   1700.0,  ExpenseCategory.PHOTOS));
        event.getExpenseList().add(new Expense("Wedding Rings", 2000.0,  ExpenseCategory.RINGS));

        event.getScheduleList().add(new ScheduleItem("Guest Arrival", LocalTime.parse("18:30")));
        event.getScheduleList().add(new ScheduleItem("Ceremony",      LocalTime.parse("19:30")));
        event.getScheduleList().add(new ScheduleItem("Dinner",        LocalTime.parse("20:30")));
        event.getScheduleList().add(new ScheduleItem("Party",         LocalTime.parse("21:30")));

        // save demo user/session + add to list
        session.setAttribute("user", "demoUser");
        eventsService.addEvent("demoUser", event);

        return "redirect:/event/guests?msg=Demo+loaded";
    }

    @GetMapping("/seed-reset")
    public String seedReset() {
        event = new Event("Default Venue", "defaultUser",
                LocalDate.now().plusDays(10), 10000.0);
        event.getEvGuestList().clear();
        event.getExpenseList().clear();
        event.getScheduleList().clear();
        return "redirect:/event/overview?msg=Reset+done";
    }

    @GetMapping("/my-events")
    public String myEvents(Model model, HttpSession session) {
        String username = (String) session.getAttribute("user");
        if (username == null || username.isBlank()) {
            return "redirect:/auth/login";
        }
        List<Event> events = eventsService.listByUser(username);
        model.addAttribute("events", events);
        return "my-events";
    }



}
