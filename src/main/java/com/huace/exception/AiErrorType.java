package com.huace.exception;

public enum AiErrorType {

    // API 认证失败
    AUTHENTICATION_FAILED,

    // API 账户余额不足
    INSUFFICIENT_BALANCE,

    // API 请求频率超限
    RATE_LIMITED,

    // AI 请求超时
    TIMEOUT,

    // AI 服务不可用
    SERVICE_UNAVAILABLE,

    // AI 返回无效回答
    EMPTY_RESPONSE,

    // 未知或尚未识别的异常
    UNKNOWN
}