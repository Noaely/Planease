package com.planease.model;

import java.time.LocalDate;

public class Expense {
    private String expenseDescription;
    private double expensePrice;
    private LocalDate expenseDate;
    private ExpenseCategory category;

    // 🔧 קונסטרקטור עם קטגוריה ותאריך אוטומטי
    public Expense(String description, double price, ExpenseCategory category) {
        this.expenseDescription = description;
        this.expensePrice = price;
        this.expenseDate = LocalDate.now(); // נקבע אוטומטית לתאריך של היום
        this.category = category;
    }

    // ✅ Getters
    public String getExpenseDescription() {
        return expenseDescription;
    }

    public double getExpensePrice() {
        return expensePrice;
    }

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public ExpenseCategory getCategory() {
        return category;
    }

    // ✅ Setters
    public void setExpensePrice(double newPrice) {
        this.expensePrice = newPrice;
    }

    public void setCategory(ExpenseCategory category) {
        this.category = category;
    }

    public void setExpenseDescription(String description) {
        this.expenseDescription = description;
    }

    // ✅ תצוגה ידידותית
    @Override
    public String toString() {
        return String.format(
            "Expense: %-15s | Amount: %-8.2f | Category: %-12s | Date: %s",
            expenseDescription, expensePrice, category.name(), expenseDate
        );
    }
}
