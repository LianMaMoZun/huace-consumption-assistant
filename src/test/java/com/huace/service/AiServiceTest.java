package com.huace.service;

import com.huace.exception.AiServiceException;
import com.huace.tools.AssetQueryTools;
import com.huace.tools.BudgetQueryTools;
import com.huace.tools.ConsumptionQueryTools;
import com.huace.tools.ConsumptionSimulationTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class AiServiceTest {

    @Mock
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock
    private ChatClient.CallResponseSpec responseSpec;

    @Mock
    private ConsumptionQueryTools consumptionQueryTools;

    @Mock
    private BudgetQueryTools budgetQueryTools;

    @Mock
    private AssetQueryTools assetQueryTools;

    @Mock
    private ConsumptionSimulationTools consumptionSimulationTools;

    private AiService aiService;

    @BeforeEach
    void setUp() {

        when(chatClientBuilder.build())
                .thenReturn(chatClient);

        aiService = new AiService(
                chatClientBuilder,
                consumptionQueryTools,
                budgetQueryTools,
                assetQueryTools,
                consumptionSimulationTools
        );
    }

    // 模拟正常的 AI 请求调用链
    private void mockAiCall() {

        when(chatClient.prompt())
                .thenReturn(requestSpec);

        when(requestSpec.system(anyString()))
                .thenReturn(requestSpec);

        when(requestSpec.user(anyString()))
                .thenReturn(requestSpec);

        when(requestSpec.tools(
                consumptionQueryTools,
                budgetQueryTools,
                assetQueryTools,
                consumptionSimulationTools
        )).thenReturn(requestSpec);

        when(requestSpec.call())
                .thenReturn(responseSpec);
    }

    // ==================== 一、正常问答测试 ====================

    @Test
    void shouldReturnAnswerWhenAiCallSucceeds() {

        mockAiCall();

        String expectedAnswer = "建议你合理规划本月预算";

        when(responseSpec.content())
                .thenReturn(expectedAnswer);

        String actualAnswer =
                aiService.ask("如何规划预算？");

        assertEquals(expectedAnswer, actualAnswer);
    }

    // ==================== 二、非法问题测试 ====================

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void shouldRejectInvalidQuestion(String question) {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> aiService.ask(question)
        );

        assertEquals(
                "用户问题不能为空",
                exception.getMessage()
        );

        // 验证非法问题没有触发 AI 调用
        verifyNoInteractions(chatClient);
    }

    // ==================== 三、AI 调用失败测试 ====================

    @Test
    void shouldThrowAiServiceExceptionWhenAiCallFails() {

        mockAiCall();

        RuntimeException originalException =
                new RuntimeException("模拟AI调用异常");

        when(responseSpec.content())
                .thenThrow(originalException);

        AiServiceException exception = assertThrows(
                AiServiceException.class,
                () -> aiService.ask("分析我的消费情况")
        );

        assertEquals(
                "AI服务调用失败，请稍后重试",
                exception.getMessage()
        );

        assertSame(
                originalException,
                exception.getCause()
        );
    }

    // ==================== 四、无效回答测试 ====================

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void shouldRejectInvalidAiAnswer(String answer) {

        mockAiCall();

        when(responseSpec.content())
                .thenReturn(answer);

        AiServiceException exception = assertThrows(
                AiServiceException.class,
                () -> aiService.ask("分析我的消费情况")
        );

        assertEquals(
                "AI未返回有效回答，请稍后重试",
                exception.getMessage()
        );

        // 主动发现异常，不存在原始异常
        assertNull(exception.getCause());
    }
}