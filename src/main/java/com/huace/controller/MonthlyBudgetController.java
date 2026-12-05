package com.huace.controller;

import com.huace.common.ApiResponse;
import com.huace.dto.MonthlyBudgetDTO;
import com.huace.entity.MonthlyBudget;
import com.huace.service.MonthlyBudgetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/budgets")
/* REST 是一种软件架构风格，RESTful API 则是遵循这种风格设计的接口。
   可以先简单理解为：使用统一的资源路径、HTTP 请求方式、请求参数和响应状态码，让前后端能够按照清晰的规则进行交互。
   RESTful 风格通常使用名词表示资源，通过 HTTP 请求方式比如 @PostMapping @GetMapping类似注解区分操作。
   Spring MVC 会根据请求路径和 HTTP 请求方式，将请求分配给对应的 Controller 方法。所以同一个 Controller 中可以存在多个相同路径的接口。*/

public class MonthlyBudgetController {

    // 声明 Service 成员变量
    private final MonthlyBudgetService monthlyBudgetService;

    // 编写构造方法，完成依赖注入
    public MonthlyBudgetController(MonthlyBudgetService monthlyBudgetService) {
        this.monthlyBudgetService = monthlyBudgetService;
    }

    // 设置月度预算
    @PostMapping
    public ResponseEntity<ApiResponse<MonthlyBudget>> saveBudget(@Valid @RequestBody MonthlyBudget budget) {
    /* 外层泛型决定 HTTP 响应体是什么类型。内层泛型决定统一响应对象的 data 是什么类型。
        @Valid 作用是：告诉 Spring MVC，对接收到的 MonthlyBudget 对象执行 Bean Validation 校验。
            如果校验失败，就会阻止请求继续进入正常的 Controller 方法处理流程。
            @Valid 类似于触发器，要求 Spring 执行@NotNull @Positive这些规则。
        @RequestBody ：Spring MVC 会通过消息转换器调用 Jackson，把 JSON 转换成 Java 对象。*/

        // 调用 Service 层设置预算，并接收返回值
        MonthlyBudget monthlyBudget = monthlyBudgetService.saveBudget(budget);

        // 封装统一响应并返回
        return ResponseEntity.ok(ApiResponse.success(monthlyBudget));
    }

    // 查询指定月份的预算
    @GetMapping
    public ResponseEntity<ApiResponse<MonthlyBudget>> getBudget(@RequestParam Integer year, @RequestParam Integer month) {

        // 调用 Service 查询预算
        MonthlyBudget monthlyBudget = monthlyBudgetService.getBudget(year, month);

        // 封装统一响应并返回
        return ResponseEntity.ok(ApiResponse.success(monthlyBudget));
    }

    // 删除指定月份的预算
    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> deleteBudget(@RequestParam Integer year, @RequestParam Integer month) {

        // 调用 Service 删除预算
        monthlyBudgetService.deleteBudget(year, month);

        // 返回统一成功响应
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // 获取指定月份的预算统计
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<MonthlyBudgetDTO>> getBudgetStatistics(@RequestParam Integer year, @RequestParam Integer month) {

        // 调用 Service 获取预算统计结果
        MonthlyBudgetDTO monthlyBudgetDTO = monthlyBudgetService.getBudgetStatistics(year, month);

        // 封装统一响应并返回
        return ResponseEntity.ok(ApiResponse.success(monthlyBudgetDTO));
    }

    // 获取当前月份的预算统计
    @GetMapping("/statistics/monthly")
    public ResponseEntity<ApiResponse<MonthlyBudgetDTO>> getMonthlyBudgetStatistics() {

        // 调用 Service 获取本月预算统计结果
        MonthlyBudgetDTO monthlyBudgetDTO = monthlyBudgetService.getMonthlyBudgetStatistics();

        // 封装统一响应并返回
        return ResponseEntity.ok(ApiResponse.success(monthlyBudgetDTO));
    }

}