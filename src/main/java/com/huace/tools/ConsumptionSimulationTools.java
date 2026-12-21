package com.huace.tools;

import com.huace.dto.ConsumptionSimulationDTO;
import com.huace.service.ConsumptionSimulationService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ConsumptionSimulationTools {

    // 注入消费模拟 Service
    private final ConsumptionSimulationService consumptionSimulationService;

    // 构造器注入
    public ConsumptionSimulationTools(ConsumptionSimulationService consumptionSimulationService) {
        this.consumptionSimulationService = consumptionSimulationService;
    }

    // ==================== 二、消费模拟计算工具 ====================

    @Tool(description = """
        根据用户准备购买的商品金额，模拟本月收支和预算变化。
        返回模拟购买前后的支出、结余、剩余预算、
        预算使用率以及是否超支等数据。
        当用户询问某笔消费对本月收支或预算的影响时，
        应优先调用此工具获取精确计算结果。
        如果尚未设置预算，仍然返回收支模拟结果，
        预算相关数据为 null。
        此工具仅进行模拟计算，不修改任何业务数据。
        """)
    public ConsumptionSimulationDTO simulateConsumption(
            @ToolParam(description = "本次模拟购买金额，单位为元，必须大于0")
            BigDecimal purchaseAmount) {

        // 记录 AI 工具调用日志
        System.out.println("AI 工具调用：模拟消费，purchaseAmount=" + purchaseAmount);

        // 调用消费模拟 Service，返回精确计算结果
        return consumptionSimulationService.simulateConsumption(purchaseAmount);
    }

}