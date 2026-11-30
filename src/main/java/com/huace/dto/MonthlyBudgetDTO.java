package com.huace.dto;

import java.math.BigDecimal;

public class MonthlyBudgetDTO {

    private Integer budgetYear;
    private Integer budgetMonth;
    private BigDecimal budgetAmount;
    private BigDecimal actualExpense;
    private BigDecimal remainingAmount;
    private BigDecimal usageRate;
    private boolean overBudget;

    public MonthlyBudgetDTO(Integer budgetYear, Integer budgetMonth, BigDecimal budgetAmount, BigDecimal actualExpense, BigDecimal remainingAmount, BigDecimal usageRate, boolean overBudget) {
        this.budgetYear = budgetYear;
        this.budgetMonth = budgetMonth;
        this.budgetAmount = budgetAmount;
        this.actualExpense = actualExpense;
        this.remainingAmount = remainingAmount;
        this.usageRate = usageRate;
        this.overBudget = overBudget;
    }

    public Integer getBudgetYear() {
        return budgetYear;
    }

    public Integer getBudgetMonth() {
        return budgetMonth;
    }

    public BigDecimal getBudgetAmount() {
        return budgetAmount;
    }

    public BigDecimal getActualExpense() {
        return actualExpense;
    }

    public BigDecimal getRemainingAmount() {
        return remainingAmount;
    }

    public BigDecimal getUsageRate() {
        return usageRate;
    }

    public boolean isOverBudget() {
        return overBudget;
    }
}