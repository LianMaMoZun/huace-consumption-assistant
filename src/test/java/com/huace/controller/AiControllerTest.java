package com.huace.controller;

import com.huace.exception.AiErrorType;
import com.huace.exception.AiServiceException;
import com.huace.exception.GlobalExceptionHandler;
import com.huace.service.AiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AiControllerTest {

    private MockMvc mockMvc;

    private AiService aiService;

    @BeforeEach
    void setUp() {

        aiService = mock(AiService.class);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new AiController(aiService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // ==================== 一、正常问答接口测试 ====================

    @Test
    void shouldReturnSuccessWhenAiCallSucceeds()
            throws Exception {

        when(aiService.ask("如何规划预算？"))
                .thenReturn("建议合理规划预算");

        mockMvc.perform(
                        post("/api/ai/ask")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "question": "如何规划预算？"
                                }
                                """)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data")
                        .value("建议合理规划预算"));
    }

    // ==================== 二、非法参数测试 ====================

    @Test
    void shouldReturn400WhenQuestionIsBlank()
            throws Exception {

        mockMvc.perform(
                        post("/api/ai/ask")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "question": "   "
                                }
                                """)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message")
                        .value("用户问题不能为空"));

        verifyNoInteractions(aiService);
    }

    // ==================== 三、AI 服务异常测试 ====================

    @Test
    void shouldReturn503WhenAiCallFails()
            throws Exception {

        when(aiService.ask("分析我的消费"))
                .thenThrow(new AiServiceException(
                        "AI服务调用失败，请稍后重试"
                ));

        mockMvc.perform(
                        post("/api/ai/ask")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "question": "分析我的消费"
                                }
                                """)
                )
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message")
                        .value("AI服务调用失败，请稍后重试"))
                .andExpect(jsonPath("$.data")
                        .value(nullValue()));
    }

    // 验证不同AI异常类别对应的HTTP响应
    @ParameterizedTest
    @CsvSource({
            "AUTHENTICATION_FAILED, 500, AI服务认证失败，请检查API配置",
            "INSUFFICIENT_BALANCE, 500, AI服务账户余额不足，请检查账户余额",
            "RATE_LIMITED, 503, AI请求过于频繁，请稍后重试",
            "TIMEOUT, 504, AI请求超时，请稍后重试",
            "SERVICE_UNAVAILABLE, 503, AI服务暂时不可用，请稍后重试",
            "EMPTY_RESPONSE, 502, AI未返回有效回答，请稍后重试",
            "UNKNOWN, 503, AI服务调用失败，请稍后重试"
    })

    void shouldReturnCorrespondingStatusWhenAiCallFails(
            AiErrorType errorType,
            int expectedStatus,
            String message) throws Exception {

        when(aiService.ask("分析我的消费"))
                .thenThrow(new AiServiceException(errorType, message));

        mockMvc.perform(
                        post("/api/ai/ask")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "question": "分析我的消费"
                            }
                            """)
                )
                .andExpect(status().is(expectedStatus))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value(message))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }
}