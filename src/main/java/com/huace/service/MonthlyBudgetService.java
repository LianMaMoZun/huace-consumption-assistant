package com.huace.service;

import com.huace.dto.MonthlyBudgetDTO;
import com.huace.entity.MonthlyBudget;
import com.huace.exception.BudgetNotConfiguredException;
import com.huace.repository.MonthlyBudgetRepository;
import com.huace.repository.ConsumptionRecordRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Optional;
import java.math.RoundingMode;

@Service
public class MonthlyBudgetService {

    private final MonthlyBudgetRepository monthlyBudgetRepository;

    private final ConsumptionRecordRepository consumptionRecordRepository;

    public MonthlyBudgetService(
            MonthlyBudgetRepository monthlyBudgetRepository, ConsumptionRecordRepository consumptionRecordRepository) {

        this.monthlyBudgetRepository = monthlyBudgetRepository;
        this.consumptionRecordRepository = consumptionRecordRepository;
    }

    // 设置月度预算，已有预算则更新
    public MonthlyBudget saveBudget(MonthlyBudget budget) {

        // 判断预算对象是否为 null
        if (budget == null) {
            throw new IllegalArgumentException("预算不能为空");
        }

        // 禁止用户指定预算主键，避免非预期的数据更新
        if (budget.getId() != null) {
            throw new IllegalArgumentException("设置预算时不能指定主键ID");
        }
        /*
         * 1. 新建的预算对象在未设置 ID 和未保存到数据库时，其 ID 为 null，保存到数据库时由数据库自动生成主键。
         * 2. Service 根据年月判断新增或修改，Spring Data JPA 则根据ID决定持久化方式。比如ID为空时，认为其是新的实体。
         * 3. 若用户通过一些手段提交非空 ID，可能导致 JPA 将其作为已有实体进行合并，从而产生非预期的数据更新。
         */

        // 复用公共方法校验年份和月份
        validateYearAndMonth(budget.getBudgetYear(), budget.getBudgetMonth());

        // 获取预算金额
        BigDecimal amount = budget.getAmount();

        // 判断预算金额是否为 null
        if (amount == null) {
            throw new IllegalArgumentException("预算金额不能为空");
        }

        // 判断预算金额是否大于0
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("预算金额必须大于0");
        }

        Optional<MonthlyBudget> existingBudget = monthlyBudgetRepository.findByBudgetYearAndBudgetMonth(
                        budget.getBudgetYear(), budget.getBudgetMonth());
        /* 如果 Optional 中没有对象，直接调用 get() 会抛出 NoSuchElementException 异常。因此可以先判断再获取*/

        if (existingBudget.isPresent()) {
            /* isPresent() :判断 Optional 内部是否包含对象，返回 boolean 类型。查询到预算:true 没有查询到预算:false */

            MonthlyBudget oldBudget = existingBudget.get();
            /* 注意，existingBudget 本身是 Optional 对象，而 oldBudget 才是真正的 MonthlyBudget 实体对象。*/

            // 将用户提交的新金额设置到旧预算对象中
            oldBudget.setAmount(budget.getAmount());
            // 保存旧预算对象并返回
            return  monthlyBudgetRepository.save(oldBudget);
        } else {
            //保存新预算对象并返回
            return monthlyBudgetRepository.save(budget);
        }
    }

    // 根据年份和月份查询月度预算
    public MonthlyBudget getBudget(Integer year, Integer month) {
    /* 这里不需要返回 Optional<MonthlyBudget>。因为 Repository 负责查询数据，而 Service 负责根据查询结果进行业务判断。*/

        //参数校验
        validateYearAndMonth(year, month);

        // 调用 Repository 查询预算
        Optional<MonthlyBudget> budget = monthlyBudgetRepository.findByBudgetYearAndBudgetMonth(year, month);

        // 使用 orElseThrow() 处理查询结果
        return budget.orElseThrow(() -> new BudgetNotConfiguredException("该月份尚未设置预算"));
        /* orElseThrow() 的作用是：Optional 中存在对象：直接返回内部对象。 Optional 中不存在对象：抛出指定的异常。*/
    }

    // 根据年份和月份删除月度预算
    public void deleteBudget(Integer year, Integer month) {

        // 调用已有的 getBudget() 方法获取预算对象
        MonthlyBudget budget = getBudget(year, month);

        // 调用 Repository 的 delete() 方法删除预算
        monthlyBudgetRepository.delete(budget);
    }

    // 获取指定月份的预算统计
    public MonthlyBudgetDTO getBudgetStatistics(Integer year, Integer month) {

        // 获取预算对象及预算金额
        MonthlyBudget budget = getBudget(year, month);
        BigDecimal budgetAmount = budget.getAmount();

        // 确定月份的时间范围
        YearMonth yearMonth = YearMonth.of(year, month);

        LocalDateTime startTime = yearMonth.atDay(1).atStartOfDay();

        LocalDateTime endTime = yearMonth.atEndOfMonth().plusDays(1).atStartOfDay();

        // 查询该月份的实际支出\
        BigDecimal actualExpense = consumptionRecordRepository.sumAmountByTypeAndTimeRange("EXPENSE", startTime, endTime);

        // 计算剩余预算
        BigDecimal remainingAmount = budgetAmount.subtract(actualExpense);

        // 计算预算使用率
        BigDecimal usageRate = actualExpense.multiply(BigDecimal.valueOf(100)).divide(budgetAmount, 2, RoundingMode.HALF_UP);
        /* 注意，multiply() 接收的是 BigDecimal 类型的参数，因此不能直接写：a.multiply(100);
           RoundingMode 是 Java 提供的一个枚举类，用于指定数值舍入方式。  HALF_UP	四舍五入*/

        // 判断是否超出预算
        boolean overBudget = actualExpense.compareTo(budgetAmount) > 0;
        /* compareTo() 的返回值类型为 int。 a 小于 b	-1   a 等于 b	0   a 大于 b	  1*/

        return new MonthlyBudgetDTO(year,month,budgetAmount,actualExpense,remainingAmount,usageRate,overBudget);
    }

    // 获取当前月份的预算统计
    public MonthlyBudgetDTO getMonthlyBudgetStatistics() {

        // 获取当前年月
        YearMonth currentMonth  = YearMonth.now();

        // 提取年份和月份
        int year = currentMonth.getYear();
        int month = currentMonth.getMonthValue();
        /*  currentMonth.getYear()	        返回 int	2026
            currentMonth.getMonthValue()	返回 int	12
            currentMonth.getMonth()	        返回 Month（枚举类型）	DECEMBER
            虽然这两个数值获取方法返回的是 int，而 getBudgetStatistics() 接收的是 Integer，但 Java 可以通过自动装箱完成类型转换。*/

        // 调用已有统计方法并返回结果
        return getBudgetStatistics(year,month);
    }

    // 校验预算年份和月份
    private void validateYearAndMonth(Integer year, Integer month) {

        // 判断年份是否为 null
        if (year == null) {
            throw new IllegalArgumentException("预算年份不能为空");
        }

        // 判断月份是否为 null
        if (month == null) {
            throw new IllegalArgumentException("预算月份不能为空");
        }

        // 判断月份是否在 1～12 之间
        if (month < 1 || month > 12) {
            /* 使用 Integer，依然可以正常进行：month < 1 month > 12  因为Java 会自动拆箱转换为int。*/
            throw new IllegalArgumentException("预算月份必须在1～12之间");
        }
    }

}