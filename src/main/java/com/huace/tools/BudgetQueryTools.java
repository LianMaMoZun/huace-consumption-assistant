package com.huace.tools;

import com.huace.dto.BudgetQueryResultDTO;
import com.huace.dto.MonthlyBudgetDTO;
import com.huace.exception.BudgetNotConfiguredException;
import com.huace.service.MonthlyBudgetService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class BudgetQueryTools {

    private final MonthlyBudgetService monthlyBudgetService;

    public BudgetQueryTools(MonthlyBudgetService monthlyBudgetService) {
        this.monthlyBudgetService = monthlyBudgetService;
    }

    @Tool(description = """
        查询花策本月的预算执行情况。
        返回预算金额、实际支出、剩余预算、
        预算使用率以及是否超出预算。
        当用户询问本月预算、剩余可消费金额、
        预算使用情况或消费是否可能超出预算时使用此工具。
        """)
    public BudgetQueryResultDTO getCurrentMonthBudgetStatistics() {

        // 临时调试日志
        System.out.println("AI 工具调用：查询本月预算统计");

        try {
            // 尝试获取本月预算统计数据
            MonthlyBudgetDTO statistics = monthlyBudgetService.getMonthlyBudgetStatistics();

            // 查询成功，返回真实统计数据
            return new BudgetQueryResultDTO(true, statistics, "查询成功");

        } catch (BudgetNotConfiguredException e) {
            // 未设置预算，返回明确的业务状态
            return new BudgetQueryResultDTO(false, null, "本月尚未设置预算");
        }
    }




}

