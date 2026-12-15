package com.huace.dto;

import jakarta.validation.constraints.NotBlank;

public class AiChatRequest {

    // 用户提出的问题
    @NotBlank(message = "用户问题不能为空")
    private String question;

    // 获取用户问题
    public String getQuestion() {
        return question;
    }

    // 设置用户问题
    public void setQuestion(String question) {
        this.question = question;
    }
}