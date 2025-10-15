package com.planease.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.stream.Collectors;
import java.util.*;

public class Event {
    private String evLocation, ownerUsername;
    private LocalDate evDate;
    private double evBudget;
    private ArrayList<Guest> evGuestList = new ArrayList<>();
    private ArrayList<ScheduleItem> scheduleList = new ArrayList<>();
    private ArrayList<Expense> expenseList = new ArrayList<>();
    private ArrayList<Supplier> supplierList = new ArrayList<>();

    public Event(String evLocation, String ownerUsername, LocalDate evDate, double evBudget) {
        this.evLocation = evLocation;
        this.ownerUsername = ownerUsername;
        this.evDate = evDate;
        this.evBudget = evBudget;
    }

    // Getters
    public LocalDate getEvDate() { return evDate; }
    public String getEvLocation() { return evLocation; }
    public String getOwnerUsername() { return ownerUsername; }
    public ArrayList<Guest> getEvGuestList() { return evGuestList; }
    public ArrayList<ScheduleItem> getScheduleList() { return scheduleList; }
    public ArrayList<Expense> getExpenseList() { return expenseList; }
    public ArrayList<Supplier> getSupplierList() { return supplierList; }

    public double calculateTotalExpenses() {
        return expenseList.stream().mapToDouble(Expense::getExpensePrice).sum();
    }

    public double getRemainingBudget() {
        return evBudget - calculateTotalExpenses();
    }

    public double calculateAvgExpensePerGuest() {
        return evGuestList.isEmpty() ? 0 : calculateTotalExpenses() / evGuestList.size();
    }

    public Guest findGuestByPhone(String phone) {
        return evGuestList.stream()
            .filter(g -> g.getGuestPhoneNum().equals(phone))
            .findFirst()
            .orElse(null);
    }


    public Map<String, Integer> getExpenseCountByCategory() {
        Map<String, Integer> map = new HashMap<>();
        for (Expense e : expenseList) {
            String categoryName = e.getCategory().name();
            map.put(categoryName, map.getOrDefault(categoryName, 0) + 1);
        }
        return map;
    }

    public EventReportData calculateReportData() {
        EventReportData r = new EventReportData();

        // --- Meta / Date ---
        r.eventDate = this.getEvDate();
        LocalDate today = LocalDate.now();
        r.eventHasPassed = !today.isBefore(r.eventDate);
        r.daysUntilEvent = ChronoUnit.DAYS.between(today, r.eventDate);

        // --- Expenses ---
        r.expenseAmountByCategory.putAll(getExpensesByCategory());
        r.expenseCountByCategory.putAll(getExpenseCountByCategory());
        r.totalExpenses = calculateTotalExpenses();
        r.totalBudget = this.evBudget;
        r.remainingBudget = Math.max(0, r.totalBudget - r.totalExpenses);
        r.usedPercent = (r.totalBudget <= 0) ? 0.0 : (r.totalExpenses / r.totalBudget) * 100.0;

        // --- Guests ---
        r.totalGuests = evGuestList.size();
        for (Guest g : evGuestList) {
            RSVPStatus status = g.getGuestStatus();
            boolean attended = g.hasActuallyAttended();

            switch (status) {
                case ATTENDING -> r.rsvpYes++;
                case NOT_ATTENDING -> r.rsvpNo++;
                case NO_RESPONSE -> r.rsvpNoResponse++;
            }

            if (r.eventHasPassed) {
                if (status == RSVPStatus.ATTENDING && attended) r.yes_and_came++;
                else if (status == RSVPStatus.ATTENDING && !attended) r.yes_and_no_show++;
                else if (status != RSVPStatus.ATTENDING && attended) r.no_and_came++;
                else r.no_and_no_show++;
            }

            if (attended) r.attendedGuests++;
        }

        r.attendanceRate = (r.totalGuests == 0) ? 0.0 : (double) r.attendedGuests / r.totalGuests * 100.0;
        return r;
    }

    public Map<String, Double> getExpensesByCategory() {
    if (expenseList == null || expenseList.isEmpty()) {
        return Collections.emptyMap();
    }
    return expenseList.stream()
            .filter(Objects::nonNull)
            .collect(Collectors.groupingBy(
                e -> e.getCategory() != null ? e.getCategory().name() : "OTHER",
                Collectors.summingDouble(Expense::getExpensePrice)
            ));
}

// --- Suppliers aggregations ---

/** סה"כ מקדמות ששולמו לכל הספקים */
public double getSuppliersPaidTotal() {
    if (supplierList == null) return 0.0;
    return supplierList.stream().mapToDouble(Supplier::getDepositAmount).sum();
}

/** סה"כ שנותר לשלם לכל הספקים */
public double getSuppliersRemainingTotal() {
    if (supplierList == null) return 0.0;
    return supplierList.stream()
            .mapToDouble(s -> Math.max(0.0, s.getFullPrice() - s.getDepositAmount()))
            .sum();
}

/** מפת יתרה לפי ספק (לגרף עמודות) */
public Map<String, Double> getSuppliersRemainingBySupplier() {
    Map<String, Double> m = new LinkedHashMap<>();
    if (supplierList != null) {
        for (Supplier s : supplierList) {
            double remaining = Math.max(0.0, s.getFullPrice() - s.getDepositAmount());
            m.put(s.getName(), remaining);
        }
    }
    return m;
}

}
