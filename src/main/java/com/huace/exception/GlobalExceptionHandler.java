package com.huace.exception;

import com.huace.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
/*属于 Spring MVC。作用是：让 Spring 将这个类作为全局 Controller 增强组件，能够集中处理多个 Controller 中发生的异常。
  以后增加预算、统计、AI 等模块时，也可以使用这套全局异常处理机制。@RestControllerAdvice 可以理解为：@ControllerAdvice + @ResponseBody。
        @ControllerAdvice：提供全局 Controller 增强能力。
        @ResponseBody：处理方法的返回值直接作为 HTTP 响应体。
  不需要自己 new 这个类,因为 @RestControllerAdvice 具有 Spring 组件的特性。Spring 启动时会扫描到它，并创建和管理对应的 Bean。
  与 @Service、@Repository 有相似之处。*/
public class GlobalExceptionHandler {
    // 处理参数校验异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    /*告诉 Spring：这个方法负责处理指定类型的异常。表示 当发生 MethodArgumentNotValidException 异常时，交给当前方法处理。*/
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException ex) {
        /*  ex 是异常对象。Spring 会把发生的异常传递给这个参数。你可以通过 ex 获取异常的详细信息。
            ResponseEntity表示一个完整的 HTTP 响应。
            为什么里面又套了一个 ApiResponse？因为我们希望 HTTP 响应体采用统一的数据格式。
            Void 和 void 不一样。  void：表示方法没有返回值。  Void：是 Java 中的一个类，可以作为泛型类型参数使用。
            Void 表示：表示一个位置不需要提供实际的返回值或业务数据。
            因为private T data； 是ApiResponse<T>的成员变量，且Void可作为泛型填充使用，即 Void data  让data 无返回值。  */

        // 获取具体的参数校验错误信息
        String message = ex.getBindingResult().getFieldError().getDefaultMessage();
        /*  getBindingResult()获取参数校验结果  getFieldError()获取第一个字段校验错误  getDefaultMessage()获取该错误对应的提示信息*/

        // 返回 HTTP 400 和具体错误信息
        return ResponseEntity.badRequest().body(ApiResponse.<Void>failure(message));
        /* ResponseEntity.badRequest() 表示返回 HTTP 400 Bad Request。
        .body() 是 Spring 的 ResponseEntity 提供的方法。作用是：把指定的对象设置为 HTTP 响应体。*/
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(IllegalArgumentException ex) {

        ApiResponse<Void> errorResponse = ApiResponse.failure(ex.getMessage());
        /*因为我们在 Service 中抛出异常时，已经设置了错误信息：throw new IllegalArgumentException("消费类型不正确");
          所以：ex.getMessage()就能获取：消费类型不正确。不需要再通过 getBindingResult() 获取。*/

        return ResponseEntity.badRequest().body(errorResponse);
    }
}