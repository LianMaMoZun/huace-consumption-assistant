package com.huace.controller;

import com.huace.common.ApiResponse;
import com.huace.dto.AiChatRequest;
import com.huace.service.AiService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    // ==================== 一、依赖注入 ====================

    // 1. 定义 AiService 成员变量
    // 使用 private final 修饰
    private final AiService aiService;

    // 2. 编写构造器
    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    // ==================== 二、基础 AI 问答接口 ====================

    // 接收用户问题并返回 AI 回答
    @PostMapping("/ask")
    public ResponseEntity<ApiResponse<String>> ask(
            @Valid @RequestBody AiChatRequest request) {

        // 1. 从 request 中获取用户提出的问题
        String question = request.getQuestion();

        // 2. 调用 AiService 的 ask() 方法
        // 将用户问题发送给大语言模型
        // 接收 AI 返回的回答
        String answer = aiService.ask(question);

        // 3. 封装并返回 HTTP 响应
        return ResponseEntity.ok(ApiResponse.success(answer));
    }
}