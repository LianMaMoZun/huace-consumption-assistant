package com.huace.exception;

import com.huace.common.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
/*属于 Spring MVC。作用是：让 Spring 将这个类作为全局 Controller 增强组件，能够集中处理多个 Controller 中发生的异常。
  以后增加预算、统计、AI 等模块时，也可以使用这套全局异常处理机制。@RestControllerAdvice 可以理解为：@ControllerAdvice + @ResponseBody。
        @ControllerAdvice：提供全局 Controller 增强能力。
        @ResponseBody：处理方法的返回值直接作为 HTTP 响应体。
  不需要自己 new 这个类,因为 @RestControllerAdvice 具有 Spring 组件的特性。Spring 启动时会扫描到它，并创建和管理对应的 Bean。
  与 @Service、@Repository 有相似之处。*/
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    /* Logger ：日志记录器的类型。它提供了一系列方法，让我们可以在程序中记录不同级别的日志。
       LoggerFactory 是一个日志工厂类。它可以帮助我们创建 Logger 对象。
            让 LoggerFactory 创建一个与 GlobalExceptionHandler 这个类关联的日志记录器，并将它交给变量 log。
       因为 Logger 是一个接口，我们通常不直接new对象。而是交给 LoggerFactory 帮我们获取对应的日志记录器。*/

    // 处理参数校验异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    /*告诉 Spring：这个方法负责处理指定类型的异常。表示 当发生 MethodArgumentNotValidException 异常时，交给当前方法处理。*/
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException ex) {
        /*  ex 是异常对象。Spring 会把发生的异常传递给这个参数。可以通过 ex 获取异常的详细信息。
            ResponseEntity表示一个完整的 HTTP 响应。
            为什么里面又套了一个 ApiResponse？因为我们希望 HTTP 响应体采用统一的数据格式。
            Void 和 void 不一样。  void：表示方法没有返回值。  Void：是 Java 中的一个类，可以作为泛型类型参数使用。
            Void 表示：表示一个位置不需要提供实际的返回值或业务数据。
            因为private T data； 是ApiResponse<T>的成员变量，且Void可作为泛型填充使用，即 表示当前统一响应不需要承载实际业务数据。。  */

        // 获取具体的参数校验错误信息
        String message = ex.getBindingResult().getFieldError().getDefaultMessage();
        /*  getBindingResult()获取参数校验结果  getFieldError()获取第一个字段校验错误  getDefaultMessage()获取该错误对应的提示信息*/

        // 返回 HTTP 400 和具体错误信息
        return ResponseEntity.badRequest().body(ApiResponse.<Void>failure(message));
        /* ResponseEntity.badRequest() 表示返回 HTTP 400 Bad Request。
        .body() 是 Spring 的 ResponseEntity 提供的方法。作用是：把指定的对象设置为 HTTP 响应体。*/
    }

    // 处理非法参数异常
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(IllegalArgumentException ex) {

        ApiResponse<Void> errorResponse = ApiResponse.failure(ex.getMessage());
        /*因为我们在 Service 中抛出异常时，已经设置了错误信息：throw new IllegalArgumentException("消费类型不正确");
          所以：ex.getMessage()就能获取：消费类型不正确。不需要再通过 getBindingResult() 获取。*/

        return ResponseEntity.badRequest().body(errorResponse);
    }

    // 处理必要请求参数缺失异常
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingParameterException(
            MissingServletRequestParameterException ex) {

        // 获取缺失的请求参数名称
        String parameterName = ex.getParameterName();

        // 构建异常提示信息
        String message = "缺少必要请求参数：" + parameterName;

        // 返回 HTTP 400 和统一失败响应
        return ResponseEntity.badRequest().body(ApiResponse.failure(message));
    }

    // 处理请求参数类型转换异常
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatchException(
            MethodArgumentTypeMismatchException ex) {

        return ResponseEntity.badRequest()
                .body(ApiResponse.failure(
                        "请求参数类型或格式错误：" + ex.getName()));
    }

    // 处理 AI 服务异常
    @ExceptionHandler(AiServiceException.class)
    public ResponseEntity<ApiResponse<Void>> handleAiServiceException(AiServiceException ex) {

        // 1. 获取 AI 异常类别
        AiErrorType errorType = ex.getErrorType();

        // 2. 根据异常类别确定 HTTP 响应状态码
        HttpStatus status = switch (errorType) {

            case AUTHENTICATION_FAILED, INSUFFICIENT_BALANCE -> HttpStatus.INTERNAL_SERVER_ERROR;

            case RATE_LIMITED, SERVICE_UNAVAILABLE, UNKNOWN -> HttpStatus.SERVICE_UNAVAILABLE;

            case TIMEOUT -> HttpStatus.GATEWAY_TIMEOUT;

            case EMPTY_RESPONSE -> HttpStatus.BAD_GATEWAY;
        };

        // 3. 记录安全的异常日志
        log.error("AI服务发生异常，类型：{}，提示：{}", errorType, ex.getMessage());
        /* {} 是 SLF4J 的日志占位符，用后面的参数填充。在当前版本中，我们仅记录自己定义的安全异常提示，避免直接输出第三方 API 的原始错误内容。*/

        // 4. 创建统一失败响应
        ApiResponse<Void> errorResponse = ApiResponse.failure(ex.getMessage());

        // 5. 返回对应的 HTTP 状态码和响应体
        return ResponseEntity.status(status).body(errorResponse);

        /* 503	Service Unavailable	服务暂时不可用*/
    }

    // 处理其他未预期异常
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpectedException(Exception ex) {

        log.error("服务器发生未预期异常", ex);
        /* ex 是 Spring 传递给异常处理方法的异常对象。里面包含异常类型、异常信息以及异常堆栈信息（Stack Trace）、异常发生时的调用位置。
                若不写ex，控制台只能看到我们自己写的这句话。若写ex，日志框架就能进一步输出异常堆栈（Stack Trace），帮助开发者定位错误发生的位置。
           log.error(...) ：表示以 ERROR 级别记录一条日志。意思是：当前发生了一个需要开发者关注的错误。
                将异常描述和异常堆栈记录到日志系统中，通常可以在 IDEA 控制台查看。*/

        // 创建统一失败响应
        ApiResponse<Void> errorResponse = ApiResponse.failure("服务器内部错误，请稍后重试");

        // 返回 HTTP 500 和失败响应
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        /* status()：设置 HTTP 状态码。 INTERNAL_SERVER_ERROR：HTTP 500。 body()：设置响应体。*/
    }




}

