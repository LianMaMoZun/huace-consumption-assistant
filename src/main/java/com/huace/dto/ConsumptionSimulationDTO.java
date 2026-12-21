package com.huace.dto;

import java.math.BigDecimal;

/**
 * 消费模拟结果 DTO
 * 用于封装模拟购买前后的收支及预算数据
 */
public class ConsumptionSimulationDTO {

    // ==================== 一、基础信息 ====================

    // 统计年份
    private final Integer year;

    // 统计月份
    private final Integer month;

    // 本次模拟购买的商品金额
    private final BigDecimal purchaseAmount;


    // ==================== 二、收支信息 ====================

    // 本月总收入
    private final BigDecimal totalIncome;

    // 模拟购买前的实际总支出
    private final BigDecimal currentExpense;

    // 模拟购买前的收支结余
    private final BigDecimal currentBalance;

    // 模拟购买后的总支出
    private final BigDecimal simulatedExpense;

    // 模拟购买后的收支结余
    private final BigDecimal simulatedBalance;


    // ==================== 三、预算信息 ====================

    // 本月是否已经设置预算
    private final boolean budgetConfigured;

    // 本月设置的预算总金额
    private final BigDecimal budgetAmount;

    // 模拟购买前的剩余预算金额
    private final BigDecimal currentRemainingAmount;

    // 模拟购买后的剩余预算金额
    private final BigDecimal simulatedRemainingAmount;

    // 模拟购买前的预算使用率（百分比）
    private final BigDecimal currentUsageRate;

    // 模拟购买后的预算使用率（百分比）
    private final BigDecimal simulatedUsageRate;

    // 模拟购买前是否已经超支（null 表示无法判断）
    private final Boolean currentOverBudget;

    // 模拟购买后是否会超支（null 表示无法判断）
    private final Boolean simulatedOverBudget;


    // ==================== 四、全参数构造器 ====================

    public ConsumptionSimulationDTO(
            Integer year,
            Integer month,
            BigDecimal purchaseAmount,
            BigDecimal totalIncome,
            BigDecimal currentExpense,
            BigDecimal currentBalance,
            BigDecimal simulatedExpense,
            BigDecimal simulatedBalance,
            boolean budgetConfigured,
            BigDecimal budgetAmount,
            BigDecimal currentRemainingAmount,
            BigDecimal simulatedRemainingAmount,
            BigDecimal currentUsageRate,
            BigDecimal simulatedUsageRate,
            Boolean currentOverBudget,
            Boolean simulatedOverBudget) {

        this.year = year;
        this.month = month;
        this.purchaseAmount = purchaseAmount;

        this.totalIncome = totalIncome;
        this.currentExpense = currentExpense;
        this.currentBalance = currentBalance;
        this.simulatedExpense = simulatedExpense;
        this.simulatedBalance = simulatedBalance;

        this.budgetConfigured = budgetConfigured;
        this.budgetAmount = budgetAmount;
        this.currentRemainingAmount = currentRemainingAmount;
        this.simulatedRemainingAmount = simulatedRemainingAmount;
        this.currentUsageRate = currentUsageRate;
        this.simulatedUsageRate = simulatedUsageRate;
        this.currentOverBudget = currentOverBudget;
        this.simulatedOverBudget = simulatedOverBudget;
    }


    // ==================== 五、Getter 方法 ====================

    public Integer getYear() {
        return year;
    }

    public Integer getMonth() {
        return month;
    }

    public BigDecimal getPurchaseAmount() {
        return purchaseAmount;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public BigDecimal getCurrentExpense() {
        return currentExpense;
    }

    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public BigDecimal getSimulatedExpense() {
        return simulatedExpense;
    }

    public BigDecimal getSimulatedBalance() {
        return simulatedBalance;
    }

    public boolean isBudgetConfigured() {
        return budgetConfigured;
    }

    public BigDecimal getBudgetAmount() {
        return budgetAmount;
    }

    public BigDecimal getCurrentRemainingAmount() {
        return currentRemainingAmount;
    }

    public BigDecimal getSimulatedRemainingAmount() {
        return simulatedRemainingAmount;
    }

    public BigDecimal getCurrentUsageRate() {
        return currentUsageRate;
    }

    public BigDecimal getSimulatedUsageRate() {
        return simulatedUsageRate;
    }

    public Boolean getCurrentOverBudget() {
        return currentOverBudget;
    }

    public Boolean getSimulatedOverBudget() {
        return simulatedOverBudget;
    }
}