package com.huace.tools;

import com.huace.dto.CategoryStatisticsDTO;
import com.huace.dto.ConsumptionStatisticsDTO;
import com.huace.service.ConsumptionRecordService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Component  /* @Component :告诉 Spring：这个类需要交给 Spring 容器管理。这样 Spring 才能创建它，并且让其他类通过依赖注入使用它。
               Spring 创建该类对象时，会自动注入 ConsumptionRecordService。*/
public class ConsumptionQueryTools {

    // ==================== 一、依赖注入 ====================
    // 注入消费记录 Service
    private final ConsumptionRecordService consumptionRecordService;

    // 构造器注入
    public ConsumptionQueryTools(ConsumptionRecordService consumptionRecordService) {
        this.consumptionRecordService = consumptionRecordService;
    }

    // ==================== 二、AI 消费查询工具 ====================

    // 查询本月收支统计
    @Tool(description = """
        查询花策当前月份的真实收支统计数据。
        返回本月总收入、总支出和收支结余。
        当用户询问本月消费金额、收入、支出或收支结余时使用此工具。
        必须使用工具返回的真实数据进行分析，不得编造统计结果。
        """)
    /* @Tool :是 Spring AI 提供。它告诉 Spring AI：这个方法可以作为工具提供给大模型使用。
       description :是工具描述。为什么要写得这么详细？因为大模型需要根据工具描述判断：
            用户提出什么问题时应该调用它？它能够查询什么数据？返回的数据有什么用途？     描述越准确，模型越容易正确选择工具。
       注意：description 是给模型的指导，不是安全保证。真正的数据权限仍然需要后端控制。     */
    public ConsumptionStatisticsDTO getCurrentMonthStatistics() {

        // 临时调试：观察 AI 是否真正触发工具调用
        System.out.println("AI 工具调用：查询本月收支统计");

        // 调用原有的 Service 方法，获取本月收支统计
        return consumptionRecordService.getMonthlyStatistics();//Spring AI 可以将这个 DTO 序列化为 JSON，再交给大模型分析。
    }

    // 查询本月各消费分类的支出统计
    @Tool(description = """
        查询花策本月各消费分类的真实支出统计数据。
        返回消费分类、分类总支出和消费记录数量。
        当用户询问本月消费结构、某类消费金额、
        消费占比或主要支出类别时使用此工具。
        """)
    public List<CategoryStatisticsDTO> getCurrentMonthCategoryStatistics() {

        // 临时调试：验证工具是否被调用
        System.out.println("AI 工具调用：查询本月消费分类统计");

        // 第一步：获取当前年月
        YearMonth currentMonth = YearMonth.now();
        // 第二步：获取本月开始日期
        LocalDate startDate = currentMonth.atDay(1);
        // 第三步：获取本月结束日期
        LocalDate endDate = currentMonth.atEndOfMonth();
        // 第四步：调用原有 Service 方法并返回统计结果
        return consumptionRecordService.getExpenseStatisticsByCategoryAndDateRange(startDate, endDate);
    }



}
