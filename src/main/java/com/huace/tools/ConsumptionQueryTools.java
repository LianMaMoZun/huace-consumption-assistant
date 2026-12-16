package com.huace.tools;

import com.huace.dto.ConsumptionStatisticsDTO;
import com.huace.service.ConsumptionRecordService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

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



}
