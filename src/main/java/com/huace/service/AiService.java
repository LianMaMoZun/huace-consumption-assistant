package com.huace.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AiService {

    // ==================== 一、依赖注入 ====================

    // 1. 定义 ChatClient 成员变量
    private final ChatClient chatClient;
    /* private :封装成员变量，避免外部直接访问   final :初始化完成后，不允许重新赋值
        注意，final 限制的是引用变量重新赋值，而不是禁止调用 ChatClient 对象的方法。*/

    // 2. 编写 AiService 的构造器
    public AiService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }
    /* ChatClient.Builder :构建器类型,即构建工具，由 Spring AI 自动配置提供   Builder 属于构建器模式（Builder Pattern）。*/
    /* build() :创建 ChatClient   Spring AI 自动配置提供的是：ChatClient.Builder,而不是直接构建好的 ChatClient。*/


    // ==================== 二、基础 AI 问答 ====================

    public String ask(String question) {

        // 第一步：校验用户问题
        // 如果 question 为 null 或空白字符串
        if (question == null ||  question.isBlank()) {
            throw new IllegalArgumentException("用户问题不能为空");
        }

        // 第二步：调用大语言模型
        String answer = chatClient.prompt()
                .user(question)
                .call()
                .content();
        /* prompt() :开始构建模型请求   user(question)	 :设置用户提示词
        call() :指定同步、非流式调用(一次性完整生成)，返回类型为String  对比stream() ：流式调用(持续生成)，返回类型为Flux<String>
        content() :触发模型调用并提取文本  call() 本身并不会立即触发大模型调用，而是确定调用方式。真正的模型调用由 content() 等终结方法触发。*/

        // 第三步：返回 AI 生成的文本回答
        return answer;
    }
}