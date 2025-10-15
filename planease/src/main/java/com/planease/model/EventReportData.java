package com.planease.model;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class EventReportData {

    // --- Meta / Date ---
    public LocalDate eventDate;
    public boolean eventHasPassed;
    public long daysUntilEvent; // ספירה לאחור בימים (סטטית)

    // --- Expenses ---
    public Map<String, Double> expenseAmountByCategory = new HashMap<>();
    public Map<String, Integer> expenseCountByCategory = new HashMap<>();
    public double totalExpenses;
    public double totalBudget;
    public double remainingBudget;
    public double usedPercent;

    // --- Guests (before event) ---
    public int rsvpYes;
    public int rsvpNo;
    public int rsvpNoResponse;

    // --- Guests (after event) ---
    public int yes_and_came;
    public int yes_and_no_show;
    public int no_and_came;
    public int no_and_no_show;

    // --- Totals ---
    public int totalGuests;
    public int attendedGuests;
    public double attendanceRate;

    public EventReportData() {}
}
