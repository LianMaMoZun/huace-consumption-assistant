package com.huace.service;

import com.huace.dto.MonthlyBudgetDTO;
import com.huace.entity.MonthlyBudget;
import com.huace.repository.MonthlyBudgetRepository;
import com.huace.repository.ConsumptionRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.*;

// 添加 Mockito 扩展注解
@ExtendWith(MockitoExtension.class)
/*告诉 JUnit 使用 Mockito 提供的扩展机制。这样 Mockito 就能在测试开始前处理 @Mock、@InjectMocks 等注解。否则，我们不能直接指望这些注解自动完成初始化。*/

class MonthlyBudgetServiceTest {

    // 创建模拟预算 Repository
    @Mock
    /* @Mock：创建一个模拟对象。
       正常情况下，Spring 会给 Service 注入真正的 Repository，Repository 再访问 MySQL。但我们现在只想测试 Service，不想真的连接数据库。*/
    private MonthlyBudgetRepository budgetRepository;

    // 创建模拟消费记录 Repository
    @Mock
    private ConsumptionRecordRepository recordRepository;

    // 创建被测试的 MonthlyBudgetService 对象
    @InjectMocks
    /* @InjectMocks：创建被测试对象。
       这次不模拟 Service。因为真正要测试的就是 Service 本身。   Mockito 会尝试将模拟的 Repository 注入 Service。*/
    private MonthlyBudgetService budgetService;

    // 创建测试预算对象，避免重复编写对象初始化代码
    private MonthlyBudget createBudget(Integer year, Integer month, String amount) {

        MonthlyBudget budget = new MonthlyBudget();

        budget.setBudgetYear(year);
        budget.setBudgetMonth(month);

        budget.setAmount(amount == null ? null : new BigDecimal(amount));

        return budget;
    }


    // 01. 新增月度预算
    @Test
    void saveBudget_shouldCreateNewBudget() {

        // Arrange：准备测试数据
        MonthlyBudget budget = createBudget(2026, 12, "1500.00");

        when(budgetRepository.findByBudgetYearAndBudgetMonth(2026, 12))
                .thenReturn(Optional.empty());

        when(budgetRepository.save(budget)).thenReturn(budget);

        // Act：执行真实业务方法
        MonthlyBudget result = budgetService.saveBudget(budget);

        // Assert：验证结果
        assertSame(budget, result);
        assertEquals(new BigDecimal("1500.00"), result.getAmount());
        assertEquals(2026, result.getBudgetYear());
        assertEquals(12, result.getBudgetMonth());

        verify(budgetRepository).save(budget);
    }

    // 02. 修改已有月份预算
    @Test
    void saveBudget_shouldUpdateExistingBudget() {

        MonthlyBudget oldBudget = createBudget(2026, 12, "1500.00");
        MonthlyBudget newBudget = createBudget(2026, 12, "2000.00");

        // 模拟数据库查询出来的实体具有主键
        ReflectionTestUtils.setField(oldBudget, "id", 1L);

        when(budgetRepository.findByBudgetYearAndBudgetMonth(2026, 12))
                .thenReturn(Optional.of(oldBudget));

        when(budgetRepository.save(oldBudget)).thenReturn(oldBudget);

        MonthlyBudget result = budgetService.saveBudget(newBudget);

        // 验证修改的是原有实体，主键和年月保持不变
        assertSame(oldBudget, result);
        assertEquals(1L, result.getId());
        assertEquals(2026, result.getBudgetYear());
        assertEquals(12, result.getBudgetMonth());
        assertEquals(new BigDecimal("2000.00"), result.getAmount());

        verify(budgetRepository).save(same(oldBudget));

        // 验证没有直接保存用户提交的新对象
        verify(budgetRepository, never()).save(same(newBudget));
    }



    // 03. 正常查询预算
    @Test
    void getBudget_shouldReturnBudget() {

        MonthlyBudget budget = createBudget(2026, 12, "1500.00");

        when(budgetRepository.findByBudgetYearAndBudgetMonth(2026, 12))
                .thenReturn(Optional.of(budget));

        MonthlyBudget result = budgetService.getBudget(2026, 12);

        assertSame(budget, result);
        assertEquals(new BigDecimal("1500.00"), result.getAmount());

        verify(budgetRepository)
                .findByBudgetYearAndBudgetMonth(2026, 12);
    }

    // 04. 查询不存在的预算
    @Test
    void getBudget_shouldThrowWhenBudgetNotFound() {

        when(budgetRepository.findByBudgetYearAndBudgetMonth(2026, 12))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.getBudget(2026, 12)
        );

        assertEquals("该月份尚未设置预算", exception.getMessage());
    }


    // 05. 正常删除预算
    @Test
    void deleteBudget_shouldDeleteBudget() {

        MonthlyBudget budget = createBudget(2026, 12, "1500.00");

        when(budgetRepository.findByBudgetYearAndBudgetMonth(2026, 12))
                .thenReturn(Optional.of(budget));

        budgetService.deleteBudget(2026, 12);

        verify(budgetRepository).delete(budget);
    }

    // 06. 删除不存在的预算
    @Test
    void deleteBudget_shouldThrowWhenBudgetNotFound() {

        when(budgetRepository.findByBudgetYearAndBudgetMonth(2026, 12))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.deleteBudget(2026, 12)
        );

        // 查询失败时不应该执行删除操作
        verify(budgetRepository, never()).delete(any());
    }



    // 07. 查询预算时传入非法年月
    @Test
    void getBudget_shouldRejectInvalidYearAndMonth() {

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.getBudget(null, 12)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.getBudget(2026, null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.getBudget(2026, 0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.getBudget(2026, 13)
        );

        // 参数不合法时，不应该调用 Repository
        verifyNoInteractions(budgetRepository, recordRepository);
    }

    // 08. 预算对象为空
    @Test
    void saveBudget_shouldRejectNullBudget() {

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.saveBudget(null)
        );

        verifyNoInteractions(budgetRepository, recordRepository);
    }

    // 09. 设置预算时传入非法年月
    @Test
    void saveBudget_shouldRejectInvalidYearAndMonth() {

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.saveBudget(
                        createBudget(null, 12, "1500.00"))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.saveBudget(
                        createBudget(2026, null, "1500.00"))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.saveBudget(
                        createBudget(2026, 0, "1500.00"))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.saveBudget(
                        createBudget(2026, 13, "1500.00"))
        );

        verifyNoInteractions(budgetRepository, recordRepository);
    }

    // 10. 预算金额为空
    @Test
    void saveBudget_shouldRejectNullAmount() {

        MonthlyBudget budget = createBudget(2026, 12, null);

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.saveBudget(budget)
        );

        verifyNoInteractions(budgetRepository, recordRepository);
    }

    // 11. 预算金额为零或负数
    @Test
    void saveBudget_shouldRejectNonPositiveAmount() {

        MonthlyBudget zeroBudget = createBudget(2026, 12, "0.00");
        MonthlyBudget negativeBudget = createBudget(2026, 12, "-100.00");

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.saveBudget(zeroBudget)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.saveBudget(negativeBudget)
        );

        verifyNoInteractions(budgetRepository, recordRepository);
    }

    // 12. 禁止用户提交非空主键
    @Test
    void saveBudget_shouldRejectProvidedId() {

        MonthlyBudget budget = createBudget(2026, 12, "1500.00");

        // 模拟用户提交的对象携带主键ID
        ReflectionTestUtils.setField(budget, "id", 1L);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.saveBudget(budget)
        );

        assertEquals(
                "设置预算时不能指定主键ID",
                exception.getMessage()
        );

        verifyNoInteractions(budgetRepository, recordRepository);
    }


    // 模拟指定月份的预算和实际支出
    private void mockStatistics(
            YearMonth yearMonth,
            String budgetAmount,
            String actualExpense) {

        int year = yearMonth.getYear();
        int month = yearMonth.getMonthValue();

        MonthlyBudget budget = createBudget(year, month, budgetAmount);

        LocalDateTime startTime =
                yearMonth.atDay(1).atStartOfDay();

        LocalDateTime endTime =
                yearMonth.plusMonths(1).atDay(1).atStartOfDay();

        // 模拟预算查询结果
        when(budgetRepository.findByBudgetYearAndBudgetMonth(year, month))
                .thenReturn(Optional.of(budget));

        // 模拟该月份实际支出金额
        when(recordRepository.sumAmountByTypeAndTimeRange(
                "EXPENSE", startTime, endTime))
                .thenReturn(new BigDecimal(actualExpense));
    }

    // 统一验证预算统计结果，避免重复编写断言
    private void assertStatistics(
            MonthlyBudgetDTO result,
            int year,
            int month,
            String budgetAmount,
            String actualExpense,
            String remainingAmount,
            String usageRate,
            boolean overBudget) {

        assertEquals(year, result.getBudgetYear());
        assertEquals(month, result.getBudgetMonth());

        assertEquals(
                new BigDecimal(budgetAmount),
                result.getBudgetAmount()
        );

        assertEquals(
                new BigDecimal(actualExpense),
                result.getActualExpense()
        );

        assertEquals(
                new BigDecimal(remainingAmount),
                result.getRemainingAmount()
        );

        assertEquals(
                new BigDecimal(usageRate),
                result.getUsageRate()
        );

        assertEquals(overBudget, result.isOverBudget());
    }


    // 13. 没有实际支出
    @Test
    void getBudgetStatistics_shouldHandleZeroExpense() {

        mockStatistics(
                YearMonth.of(2026, 12), "2000.00", "0.00");

        MonthlyBudgetDTO result =
                budgetService.getBudgetStatistics(2026, 12);

        assertStatistics(
                result, 2026, 12,
                "2000.00", "0.00",
                "2000.00", "0.00", false
        );
    }

    // 14. 实际支出未达到预算
    @Test
    void getBudgetStatistics_shouldHandleUnderBudget() {

        mockStatistics(
                YearMonth.of(2026, 12), "2000.00", "1200.00");

        MonthlyBudgetDTO result =
                budgetService.getBudgetStatistics(2026, 12);

        assertStatistics(
                result, 2026, 12,
                "2000.00", "1200.00",
                "800.00", "60.00", false
        );
    }

    // 15. 实际支出恰好达到预算
    @Test
    void getBudgetStatistics_shouldHandleExactBudget() {

        mockStatistics(
                YearMonth.of(2026, 12), "2000.00", "2000.00");

        MonthlyBudgetDTO result =
                budgetService.getBudgetStatistics(2026, 12);

        assertStatistics(
                result, 2026, 12,
                "2000.00", "2000.00",
                "0.00", "100.00", false
        );
    }

    // 16. 实际支出超过预算
    @Test
    void getBudgetStatistics_shouldHandleOverBudget() {

        mockStatistics(
                YearMonth.of(2026, 12), "2000.00", "2500.00");

        MonthlyBudgetDTO result =
                budgetService.getBudgetStatistics(2026, 12);

        assertStatistics(
                result, 2026, 12,
                "2000.00", "2500.00",
                "-500.00", "125.00", true
        );
    }

    // 17. 验证预算使用率的四舍五入
    @Test
    void getBudgetStatistics_shouldRoundUsageRate() {

        mockStatistics(
                YearMonth.of(2026, 12), "1500.00", "1000.00");

        MonthlyBudgetDTO result =
                budgetService.getBudgetStatistics(2026, 12);

        assertStatistics(
                result, 2026, 12,
                "1500.00", "1000.00",
                "500.00", "66.67", false
        );
    }

    // 18. 统计不存在的预算
    @Test
    void getBudgetStatistics_shouldThrowWhenBudgetNotFound() {

        when(budgetRepository.findByBudgetYearAndBudgetMonth(2026, 12))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.getBudgetStatistics(2026, 12)
        );

        // 预算不存在时，不应该继续查询实际支出
        verifyNoInteractions(recordRepository);
    }

    // 19. 统计预算时传入非法月份
    @Test
    void getBudgetStatistics_shouldRejectInvalidMonth() {

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.getBudgetStatistics(2026, 13)
        );

        verifyNoInteractions(budgetRepository, recordRepository);
    }


    // 20. 正常获取当前月份预算统计
    @Test
    void getMonthlyBudgetStatistics_shouldReturnCurrentMonthStatistics() {

        YearMonth currentMonth = YearMonth.now();

        mockStatistics(currentMonth, "2000.00", "500.00");

        MonthlyBudgetDTO result =
                budgetService.getMonthlyBudgetStatistics();

        assertStatistics(
                result,
                currentMonth.getYear(),
                currentMonth.getMonthValue(),
                "2000.00", "500.00",
                "1500.00", "25.00", false
        );
    }
}