package com.planease.model;

import java.time.LocalDate;

public class Supplier {
    private String name;
    private SupplierCategory category;
    private double fullPrice;
    private double depositAmount;        // 0 אם אין מקדמה
    private LocalDate dueDate;           // תאריך אחרון לתשלום מלא

    public Supplier(String name, SupplierCategory category, double fullPrice, double depositAmount, LocalDate dueDate) {
        this.name = name;
        this.category = category;
        this.fullPrice = fullPrice;
        this.depositAmount = Math.max(0, depositAmount);
        this.dueDate = dueDate;
    }

    // Getters
    public String getName() { return name; }
    public SupplierCategory getCategory() { return category; }
    public double getFullPrice() { return fullPrice; }
    public double getDepositAmount() { return depositAmount; }
    public LocalDate getDueDate() { return dueDate; }

    // Setters (אם תרצי עריכה בעתיד)
    public void setName(String name) { this.name = name; }
    public void setCategory(SupplierCategory category) { this.category = category; }
    public void setFullPrice(double fullPrice) { this.fullPrice = fullPrice; }
    public void setDepositAmount(double depositAmount) { this.depositAmount = Math.max(0, depositAmount); }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    // נגזרות
    public boolean isDepositPaid() { return depositAmount > 0.0; }
    public double getRemainingToPay() { return Math.max(0.0, fullPrice - depositAmount); }
}
