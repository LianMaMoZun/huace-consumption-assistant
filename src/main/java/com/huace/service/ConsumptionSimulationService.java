package com.huace.service;

import com.huace.dto.ConsumptionSimulationDTO;
import com.huace.dto.ConsumptionStatisticsDTO;
import com.huace.dto.MonthlyBudgetDTO;
import com.huace.exception.BudgetNotConfiguredException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;

@Service
public class ConsumptionSimulationService {

    // ==================== 一、依赖注入 ====================

    // 收支管理 Service，用于获取真实收支数据
    private final ConsumptionRecordService consumptionRecordService;

    // 月度预算 Service，用于获取真实预算数据
    private final MonthlyBudgetService monthlyBudgetService;

    // 构造器注入
    public ConsumptionSimulationService(ConsumptionRecordService consumptionRecordService, MonthlyBudgetService monthlyBudgetService) {
        this.consumptionRecordService = consumptionRecordService;
        this.monthlyBudgetService = monthlyBudgetService;
    }

    public ConsumptionSimulationDTO simulateConsumption(BigDecimal purchaseAmount){
        // 校验模拟购买金额
        if (purchaseAmount == null || purchaseAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("购买金额必须大于0");
        }

        // 获取当前年月，例如 2026-12
        YearMonth currentMonth = YearMonth.now();

        // 获取当前年份，例如 2026
        int year = currentMonth.getYear();

        // 获取当前月份，例如 12
        int month = currentMonth.getMonthValue();

        // 获取本月第一天
        LocalDate startDate = currentMonth.atDay(1);

        // 获取本月最后一天
        LocalDate endDate = currentMonth.atEndOfMonth();

        // 查询本月真实收支统计数据
        ConsumptionStatisticsDTO statistics = consumptionRecordService.getStatisticsByDateRange(startDate, endDate);

        // 本月总收入
        BigDecimal totalIncome = statistics.getTotalIncome();

        // 当前总支出
        BigDecimal currentExpense = statistics.getTotalExpense();

        // 当前收支结余
        BigDecimal currentBalance = statistics.getBalance();

        // 计算模拟购买后的总支出
        BigDecimal simulatedExpense = currentExpense.add(purchaseAmount);

        // 计算模拟购买后的收支结余
        BigDecimal simulatedBalance = totalIncome.subtract(simulatedExpense);

        try {
            // 查询本月预算统计数据
            MonthlyBudgetDTO budgetStatistics = monthlyBudgetService.getBudgetStatistics(year, month);

            // 月度预算总金额
            BigDecimal budgetAmount = budgetStatistics.getBudgetAmount();

            // 模拟购买前的剩余预算
            BigDecimal currentRemainingAmount = budgetStatistics.getRemainingAmount();

            // 模拟购买前的预算使用率
            BigDecimal currentUsageRate = budgetStatistics.getUsageRate();

            // 模拟购买前是否已经超支
            Boolean currentOverBudget = budgetStatistics.isOverBudget();

            // 计算模拟购买后的剩余预算
            BigDecimal simulatedRemainingAmount =
                    budgetAmount.subtract(simulatedExpense);

            // 计算模拟购买后的预算使用率（保留两位小数，四舍五入）
            BigDecimal simulatedUsageRate =
                    simulatedExpense.multiply(BigDecimal.valueOf(100)).divide(budgetAmount, 2, RoundingMode.HALF_UP);

            // 判断模拟购买后是否超支
            Boolean simulatedOverBudget = simulatedExpense.compareTo(budgetAmount) > 0;

            // 封装完整的消费模拟结果
            return new ConsumptionSimulationDTO(
                    // 基础信息
                    year,
                    month,
                    purchaseAmount,

                    // 收支信息
                    totalIncome,
                    currentExpense,
                    currentBalance,
                    simulatedExpense,
                    simulatedBalance,

                    // 预算信息
                    true,
                    budgetAmount,
                    currentRemainingAmount,
                    simulatedRemainingAmount,
                    currentUsageRate,
                    simulatedUsageRate,
                    currentOverBudget,
                    simulatedOverBudget
            );

        } catch (BudgetNotConfiguredException e) {

            // 未设置预算，仍然返回有效的收支模拟结果
            return new ConsumptionSimulationDTO(
                    // 基础信息
                    year,
                    month,
                    purchaseAmount,

                    // 收支信息
                    totalIncome,
                    currentExpense,
                    currentBalance,
                    simulatedExpense,
                    simulatedBalance,

                    // 预算信息
                    false,  // 尚未设置预算
                    null,   // 预算总金额
                    null,   // 当前剩余预算
                    null,   // 模拟后剩余预算
                    null,   // 当前预算使用率
                    null,   // 模拟后预算使用率
                    null,   // 当前是否超支
                    null    // 模拟后是否超支
            );
        }
    }

}