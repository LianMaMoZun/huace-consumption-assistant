package com.huace.exception;

// 专门表示尚未设置预算的业务异常
public class BudgetNotConfiguredException extends IllegalArgumentException {

    public BudgetNotConfiguredException(String message) {
        super(message);//调用父类构造方法，传入异常信息
    }
}