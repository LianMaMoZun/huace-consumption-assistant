package com.huace.dto;

public class BudgetQueryResultDTO {

    // 是否已经设置预算
    private final boolean budgetConfigured;

    // 预算统计数据，未设置预算时为 null
    private final MonthlyBudgetDTO statistics;

    // 业务状态说明
    private final String message;

    // 构造方法
    public BudgetQueryResultDTO(
            boolean budgetConfigured,
            MonthlyBudgetDTO statistics,
            String message) {

        this.budgetConfigured = budgetConfigured;
        this.statistics = statistics;
        this.message = message;
    }

    //三个getter
    public boolean isBudgetConfigured() {
        return budgetConfigured;
    }

    public MonthlyBudgetDTO getStatistics() {
        return statistics;
    }

    public String getMessage() {
        return message;
    }
}