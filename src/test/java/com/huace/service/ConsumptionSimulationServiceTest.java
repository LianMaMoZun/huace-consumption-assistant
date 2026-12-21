package com.huace.service;

import com.huace.dto.ConsumptionSimulationDTO;
import com.huace.dto.ConsumptionStatisticsDTO;
import com.huace.dto.MonthlyBudgetDTO;
import com.huace.exception.BudgetNotConfiguredException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsumptionSimulationServiceTest {

    // ==================== 一、依赖注入 ====================

    // 模拟收支 Service
    @Mock
    private ConsumptionRecordService consumptionRecordService;

    // 模拟月度预算 Service
    @Mock
    private MonthlyBudgetService monthlyBudgetService;

    // 真正需要测试的消费模拟 Service
    @InjectMocks
    private ConsumptionSimulationService consumptionSimulationService;

    // 当前统计年月
    private YearMonth currentMonth;


    // ==================== 二、公共测试方法 ====================

    // 每个测试方法执行前，获取当前年月
    @BeforeEach
    void setUp() {
        currentMonth = YearMonth.now();
    }

    // 模拟指定的本月收支数据
    private void mockConsumptionStatistics(String expense, String balance) {

        ConsumptionStatisticsDTO statistics =
                new ConsumptionStatisticsDTO(
                        new BigDecimal("5000.00"),
                        new BigDecimal(expense),
                        new BigDecimal(balance)
                );

        when(consumptionRecordService.getStatisticsByDateRange(
                currentMonth.atDay(1),
                currentMonth.atEndOfMonth()
        )).thenReturn(statistics);
    }

    // 模拟正常的本月收支及预算数据
    private void mockNormalData() {

        // 收入5000元，支出1000元，结余4000元
        mockConsumptionStatistics("1000.00", "4000.00");

        // 预算3000元，剩余2000元，使用率33.33%
        MonthlyBudgetDTO budgetStatistics =
                new MonthlyBudgetDTO(
                        currentMonth.getYear(),
                        currentMonth.getMonthValue(),
                        new BigDecimal("3000.00"),
                        new BigDecimal("1000.00"),
                        new BigDecimal("2000.00"),
                        new BigDecimal("33.33"),
                        false
                );

        when(monthlyBudgetService.getBudgetStatistics(
                currentMonth.getYear(),
                currentMonth.getMonthValue()
        )).thenReturn(budgetStatistics);
    }


    // ==================== 三、正常及边界场景测试 ====================

    // 01. 正常消费模拟
    @Test
    void simulateConsumption_shouldReturnCorrectResult() {

        // Arrange：准备模拟数据
        mockNormalData();

        // Act：模拟购买1500元的商品
        ConsumptionSimulationDTO result =
                consumptionSimulationService.simulateConsumption(
                        new BigDecimal("1500.00")
                );

        // Assert：验证基础信息
        assertEquals(currentMonth.getYear(), result.getYear());
        assertEquals(currentMonth.getMonthValue(), result.getMonth());
        assertEquals(new BigDecimal("1500.00"), result.getPurchaseAmount());

        // 验证收支信息
        assertEquals(new BigDecimal("5000.00"), result.getTotalIncome());
        assertEquals(new BigDecimal("1000.00"), result.getCurrentExpense());
        assertEquals(new BigDecimal("4000.00"), result.getCurrentBalance());
        assertEquals(new BigDecimal("2500.00"), result.getSimulatedExpense());
        assertEquals(new BigDecimal("2500.00"), result.getSimulatedBalance());

        // 验证预算信息
        assertTrue(result.isBudgetConfigured());
        assertEquals(new BigDecimal("3000.00"), result.getBudgetAmount());
        assertEquals(new BigDecimal("2000.00"), result.getCurrentRemainingAmount());
        assertEquals(new BigDecimal("500.00"), result.getSimulatedRemainingAmount());
        assertEquals(new BigDecimal("33.33"), result.getCurrentUsageRate());
        assertEquals(new BigDecimal("83.33"), result.getSimulatedUsageRate());
        assertEquals(Boolean.FALSE, result.getCurrentOverBudget());
        assertEquals(Boolean.FALSE, result.getSimulatedOverBudget());
    }


    // 02. 恰好用完预算
    @Test
    void simulateConsumption_shouldNotOverBudgetWhenEqual() {

        mockNormalData();

        ConsumptionSimulationDTO result =
                consumptionSimulationService.simulateConsumption(
                        new BigDecimal("2000.00")
                );

        // 支出恰好等于预算，不属于超支
        assertEquals(new BigDecimal("3000.00"), result.getSimulatedExpense());
        assertEquals(new BigDecimal("2000.00"), result.getSimulatedBalance());
        assertEquals(new BigDecimal("0.00"), result.getSimulatedRemainingAmount());
        assertEquals(new BigDecimal("100.00"), result.getSimulatedUsageRate());
        assertEquals(Boolean.FALSE, result.getSimulatedOverBudget());
    }


    // 03. 模拟购买后超支
    @Test
    void simulateConsumption_shouldReturnOverBudget() {

        mockNormalData();

        ConsumptionSimulationDTO result =
                consumptionSimulationService.simulateConsumption(
                        new BigDecimal("2500.00")
                );

        // 验证模拟后超支500元
        assertEquals(new BigDecimal("3500.00"), result.getSimulatedExpense());
        assertEquals(new BigDecimal("1500.00"), result.getSimulatedBalance());
        assertEquals(new BigDecimal("-500.00"), result.getSimulatedRemainingAmount());
        assertEquals(new BigDecimal("116.67"), result.getSimulatedUsageRate());
        assertEquals(Boolean.TRUE, result.getSimulatedOverBudget());
    }


    // 04. 小数金额精确计算
    @Test
    void simulateConsumption_shouldCalculateDecimalCorrectly() {

        mockNormalData();

        ConsumptionSimulationDTO result =
                consumptionSimulationService.simulateConsumption(
                        new BigDecimal("199.99")
                );

        // 验证金额精度及预算使用率的四舍五入
        assertEquals(new BigDecimal("1199.99"), result.getSimulatedExpense());
        assertEquals(new BigDecimal("3800.01"), result.getSimulatedBalance());
        assertEquals(new BigDecimal("1800.01"), result.getSimulatedRemainingAmount());
        assertEquals(new BigDecimal("40.00"), result.getSimulatedUsageRate());
        assertEquals(Boolean.FALSE, result.getSimulatedOverBudget());
    }


    // ==================== 四、特殊业务场景测试 ====================

    // 05. 本月未设置预算
    @Test
    void simulateConsumption_shouldReturnResultWhenBudgetNotConfigured() {

        // 模拟正常收支，但未设置预算
        mockConsumptionStatistics("1000.00", "4000.00");

        when(monthlyBudgetService.getBudgetStatistics(
                currentMonth.getYear(),
                currentMonth.getMonthValue()
        )).thenThrow(
                new BudgetNotConfiguredException("该月份尚未设置预算")
        );

        ConsumptionSimulationDTO result =
                consumptionSimulationService.simulateConsumption(
                        new BigDecimal("1500.00")
                );

        // 收支模拟结果仍然有效
        assertEquals(new BigDecimal("2500.00"), result.getSimulatedExpense());
        assertEquals(new BigDecimal("2500.00"), result.getSimulatedBalance());

        // 未设置预算，预算相关字段全部为 null
        assertFalse(result.isBudgetConfigured());
        assertNull(result.getBudgetAmount());
        assertNull(result.getCurrentRemainingAmount());
        assertNull(result.getSimulatedRemainingAmount());
        assertNull(result.getCurrentUsageRate());
        assertNull(result.getSimulatedUsageRate());
        assertNull(result.getCurrentOverBudget());
        assertNull(result.getSimulatedOverBudget());
    }


    // 06. 购买金额为 null
    @Test
    void simulateConsumption_shouldThrowWhenAmountIsNull() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> consumptionSimulationService.simulateConsumption(null)
        );

        assertEquals("购买金额必须大于0", exception.getMessage());

        // 验证非法参数不会触发任何业务数据查询
        verifyNoInteractions(
                consumptionRecordService,
                monthlyBudgetService
        );
    }


    // 07. 购买金额为0
    @Test
    void simulateConsumption_shouldThrowWhenAmountIsZero() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> consumptionSimulationService.simulateConsumption(
                        BigDecimal.ZERO
                )
        );

        assertEquals("购买金额必须大于0", exception.getMessage());

        verifyNoInteractions(
                consumptionRecordService,
                monthlyBudgetService
        );
    }


    // 08. 购买金额为负数
    @Test
    void simulateConsumption_shouldThrowWhenAmountIsNegative() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> consumptionSimulationService.simulateConsumption(
                        new BigDecimal("-100.00")
                )
        );

        assertEquals("购买金额必须大于0", exception.getMessage());

        verifyNoInteractions(
                consumptionRecordService,
                monthlyBudgetService
        );
    }


    // 09. 模拟购买前已经超支
    @Test
    void simulateConsumption_shouldRemainOverBudget() {

        // 当前已支出3500元，收支结余1500元
        mockConsumptionStatistics("3500.00", "1500.00");

        // 月度预算3000元，当前已经超支500元
        MonthlyBudgetDTO budgetStatistics =
                new MonthlyBudgetDTO(
                        currentMonth.getYear(),
                        currentMonth.getMonthValue(),
                        new BigDecimal("3000.00"),
                        new BigDecimal("3500.00"),
                        new BigDecimal("-500.00"),
                        new BigDecimal("116.67"),
                        true
                );

        when(monthlyBudgetService.getBudgetStatistics(
                currentMonth.getYear(),
                currentMonth.getMonthValue()
        )).thenReturn(budgetStatistics);

        // 在已经超支的情况下，再模拟消费100元
        ConsumptionSimulationDTO result =
                consumptionSimulationService.simulateConsumption(
                        new BigDecimal("100.00")
                );

        // 验证购买前后均处于超支状态
        assertEquals(Boolean.TRUE, result.getCurrentOverBudget());
        assertEquals(Boolean.TRUE, result.getSimulatedOverBudget());

        // 验证购买后超支600元
        assertEquals(new BigDecimal("3600.00"), result.getSimulatedExpense());
        assertEquals(new BigDecimal("1400.00"), result.getSimulatedBalance());
        assertEquals(new BigDecimal("-600.00"), result.getSimulatedRemainingAmount());
        assertEquals(new BigDecimal("120.00"), result.getSimulatedUsageRate());
    }
}