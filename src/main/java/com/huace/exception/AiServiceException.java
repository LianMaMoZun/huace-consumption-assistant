package com.huace.exception;

public class AiServiceException extends RuntimeException {
    /* 思维：能不能定义一个专门表示 AI 服务异常的类型，让其他代码能够统一识别和处理 ‘AI 服务调用失败’ 异常？
                因为Java 规定，throw 抛出的对象必须属于 Throwable 类型或其子类型。因此，我们需要让自定义异常类继承 Java 已有的异常类。
            为什么选择 RuntimeException，而不是直接继承 Exception？
                因为我们希望 AI 服务异常属于非受检异常，不强制要求每一层调用者都编写 try-catch 或 throws，而是可以根据需要捕获，或者继续向外传播，
                最终交给全局异常处理器。而 Exception 里分为受检和非受检，其中 RuntimeException 属于非受检异常，比如非法参数异常 throw new  */

    private final AiErrorType errorType;

    // 构造方法一：主动抛出指定类型的异常
    public AiServiceException(AiErrorType errorType, String message) {
        super(message);
        this.errorType = errorType;
    }

    // 构造方法二：包装指定类型的异常
    public AiServiceException(AiErrorType errorType, String message, Throwable cause) {
    /* Throwable :Java 异常体系的根类。
       思维：为什么 cause 的类型是 Throwable？
                因为我们无法提前确定原始异常究竟是什么类型。
            接下来，我们再次检查父类是否已经提供了对应的功能。发现 RuntimeException 已经存在这样的构造方法：
                public RuntimeException(String message, Throwable cause)   所以写出构造二
            为什么要保留两个构造方法？
                因为我们存在两种不同的使用场景。
                    1.主动发现业务问题，没有原始异常需要保留	new AiServiceException(message)
                    2.捕获了其他异常，需要保留原始异常      	new AiServiceException(message, e)
                        而捕获到的 e 是为了给开发者定位异常进行修改所以写入这个参数。我们不仅可以提供自己定义的异常提示信息，还能够保留原始异常，
                        方便后续通过日志排查问题。这种做法称为异常包装（Exception Wrapping），保留下来的异常因果关系称为异常链。*/
        super(message, cause);
        this.errorType = errorType;
    }

    // 构造方法三：兼容原有代码
    public AiServiceException(String message) {
        this(AiErrorType.UNKNOWN, message);
    }

    // 构造方法四：兼容原有代码
    public AiServiceException(String message, Throwable cause) {
        this(AiErrorType.UNKNOWN, message, cause);
    }

    // 获取 AI 异常类型
    public AiErrorType getErrorType() {
        return errorType;
    }
}