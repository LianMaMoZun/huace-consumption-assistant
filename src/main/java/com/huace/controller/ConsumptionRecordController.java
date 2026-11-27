package com.huace.controller;

import com.huace.common.ApiResponse;
import com.huace.dto.CategoryStatisticsDTO;
import com.huace.dto.ConsumptionStatisticsDTO;
import com.huace.entity.ConsumptionRecord;
import com.huace.service.ConsumptionRecordService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
/*属于 Spring MVC。它告诉 Spring：这个类是一个处理 HTTP 请求的控制器，并且方法返回的内容默认作为响应体返回。
@RestController 可以理解为：@Controller + @ResponseBody
- @Controller：标记这是一个控制器。- @ResponseBody：将方法返回值直接写入 HTTP 响应体，而不是解析成网页视图。
因为希望返回 JSON 数据，而不是 HTML 网页*/
@RequestMapping("/api/records")
/*规定了当前 Controller 的统一路径前缀。*/
public class ConsumptionRecordController {

    private final ConsumptionRecordService recordService;
    /*为什么 Controller 需要一个 Service 对象？因为 Controller 不应该自己处理业务逻辑。它需要把接收到的请求交给 Service。*/

    public ConsumptionRecordController(
            ConsumptionRecordService recordService) {
        this.recordService = recordService;
    }

    //新增消费记录
    @PostMapping
    public ResponseEntity<ApiResponse<ConsumptionRecord>> create(@Valid @RequestBody ConsumptionRecord record) {
        /*外层泛型决定 HTTP 响应体是什么类型。内层泛型决定统一响应对象的 data 是什么类型。
        @Valid 作用是：告诉 Spring MVC，对接收到的 ConsumptionRecord 对象执行 Bean Validation 校验。
            如果校验失败，就会阻止请求继续进入正常的 Controller 方法处理流程。
            @Valid 类似于触发器，要求 Spring 执行@NotNull @Positive这些规则。
          @RequestBody ：Spring MVC 会通过消息转换器调用 Jackson，把 JSON 转换成 Java 对象。*/

        // 1. 调用 Service 新增消费记录
        ConsumptionRecord createdRecord = recordService.createRecord(record);

        // 2. 返回统一成功响应
        return ResponseEntity.ok(ApiResponse.success(createdRecord));
        /*返回 HTTP 200，并将统一响应对象放进响应体。*/
    }

    // 查询全部消费记录
    @GetMapping
    public ResponseEntity<ApiResponse<List<ConsumptionRecord>>> getAll() {

        List<ConsumptionRecord> records = recordService.getAllRecords();

        return ResponseEntity.ok(ApiResponse.success(records));
        /*返回 HTTP 200，并将统一响应对象放进响应体。*/
    }

    // 分页查询消费记录
    @GetMapping(params = {"page", "size"})
    /* 表示这个方法匹配带有 page 和 size 两个查询参数的 GET 请求。*/
    public ResponseEntity<ApiResponse<Page<ConsumptionRecord>>> getPage(
            @RequestParam("page") int page,
            @RequestParam("size") int size,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "category", required = false) String category) {
        /* @RequestParam("page") int page ：从 URL 的查询参数中提取值。
           @PathVariable Long id ：从 URL 路径中提取参数
               对比一下： @RequestParam	/api/records?page=2	page = 2
                        @PathVariable	/api/records/5	id = 5
           value = "type"	指定从 URL 中读取名为 type 的参数
           required = false ：表示 type 不是必填参数，但只表示参数可以缺省，并不代表 type 可以是任意非法值。
                如果请求没有包含 type：GET /api/records?page=0&size=10。那么 type 默认是 null。
           后面的String type 是形参，接收value的值。
                流程是 ： 1.HTTP 请求 ： ?type=EXPENSE
                         2. Spring MVC 读取 value = "type"，寻找 URL 中名称为 type 的参数
                         3.赋值给 Java 形参 ：String type = "EXPENSE";*/

        // 限制单页查询的最大记录数量
        if (size > 100) {
            throw new IllegalArgumentException("每页最多只能查询100条消费记录");
        }

        // 校验消费类型是否合法
        if (type != null && !"EXPENSE".equals(type) && !"INCOME".equals(type)) {
            /*  !"EXPENSE".equals(type) 而不是： !type.equals("EXPENSE")
                    把固定字符串放在前面，即使 type 为 null，调用 .equals() 也不会产生空指针异常。*/

            throw new IllegalArgumentException("消费类型只能是EXPENSE或INCOME");
        }

        // 校验消费分类不能是空白字符串
        if (category != null) {

            category = category.strip();  /*strip()：删除字符串最前面和最后面的空白字符，但保留字符串中间的内容。*/

            if (category.isEmpty()) {
                throw new IllegalArgumentException("消费分类不能为空");
            }
        }

        // 1. 根据前端传来的页码和每页数量，创建分页请求对象
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "transactionTime"));
        /* PageRequest 是 Spring Data 提供的分页请求实现类。PageRequest.of() 根据页码和每页数量创建一个 Pageable 对象。
           Spring Data 提供了 Sort 类，用于指定排序规则。
              Sort.by()	：创建排序规则  Sort.Direction.DESC ：降序，从大到小  "transactionTime" ：按交易时间属性排序
              DESC 理解为 Descending（降序）。相反，ASC 是 Ascending（升序）。  */

        // 2. 调用 Service 的分页查询方法
        Page<ConsumptionRecord> result;

        if (type == null && category == null) {

            // ① 两个参数都没有：查询全部
            result = recordService.getAllRecords(pageable);

        } else if (type != null && category == null) {

            // ② 只有 type：按收入/支出类型查询
            result = recordService.getRecordsByType(type, pageable);

        } else if (type == null && category != null) {

            // ③ 只有 category：按分类查询
            result = recordService.getRecordsByCategory(category, pageable);

        } else {

            // ④ 两个参数都有：组合查询
            result = recordService.getRecordsByTypeAndCategory(type, category , pageable);

        }

        // 3. 返回统一响应
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // 根据 ID 查询单条消费记录
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ConsumptionRecord>> getById(@PathVariable Long id) {
        /*@PathVariable:Spring MVC 注解，提取 URL 路径中的变量   @PathVariable 可以让 URL 中的 1 自动传入 Java 方法的 id 参数。
         Spring MVC 会把 URL 中的 "1" 转换成 Long 类型的值，然后传给 getById() 方法。*/

        Optional<ConsumptionRecord> result = recordService.getRecordById(id);

        if (result.isEmpty()) {
        /*isEmpty() 是 Java Optional 提供的方法。意思是：判断 Optional 中是否没有值。
        - 如果为空：返回 true。
        - 如果有值：返回 false。*/
            ApiResponse<ConsumptionRecord> errorResponse = ApiResponse.failure("未找到对应的消费记录");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            /*  ResponseEntity 表示一个 HTTP 响应，可以指定状态码、响应头和响应体
                HttpStatus.NOT_FOUND :是 Spring 提供的 HTTP 状态码枚举值，代表：404 Not Found
                ResponseEntity.status(...) :作用是指定 HTTP 响应的状态码。
                .body(errorResponse) :将刚刚创建的统一失败响应对象放入 HTTP 响应体。
            */
        }

        return ResponseEntity.ok(ApiResponse.success(result.get()));
        /*result.get()是 Java Optional 的方法。作用是：从 Optional 中取出实际的 ConsumptionRecord 对象。
          ResponseEntity.ok(...)它是 Spring 提供的方法。作用是构建一个：- HTTP 状态码为 200 ; OK- 响应体包含指定数据的响应。
          查询成功，把这条消费记录作为 HTTP 响应体返回给客户端。随后 Spring MVC 会通过 Jackson 将消费记录对象转换成 JSON。*/
    }

    //修改消费记录
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ConsumptionRecord>> update(
            @PathVariable Long id, @Valid @RequestBody ConsumptionRecord record) {

        // 1. 调用 Service 的 updateRecord()
        Optional<ConsumptionRecord> updatedRecord = recordService.updateRecord(id, record);
        // 2. 判断 Optional 是否为空
        if (updatedRecord.isEmpty()) {
        /*isEmpty() 是 Java Optional 提供的方法。意思是：判断 Optional 中是否没有值。
        - 如果为空：返回 true。
        - 如果有值：返回 false。*/
            ApiResponse<ConsumptionRecord> errorResponse = ApiResponse.failure("未找到对应的消费记录，无法完成修改");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            /*ResponseEntity 表示一个 HTTP 响应，可以指定状态码、响应头和响应体    */
        }
        return ResponseEntity.ok(ApiResponse.success(updatedRecord.get()));
    }

    //删除消费记录
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        boolean deleted = recordService.deleteRecord(id);
        if(deleted)
            return ResponseEntity.ok(ApiResponse.<Void>success(null));
        ApiResponse<Void> errorResponse = ApiResponse.failure("未找到对应的消费记录，无法完成删除");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    // 获取收支统计结果
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<ConsumptionStatisticsDTO>> getStatistics() {

        ConsumptionStatisticsDTO statistics = recordService.getStatistics();

        return ResponseEntity.ok(ApiResponse.success(statistics));
    }

    // 获取各分类的支出统计结果
    @GetMapping("/statistics/categories")
    public ResponseEntity<ApiResponse<List<CategoryStatisticsDTO>>> getExpenseStatisticsByCategory() {

        List<CategoryStatisticsDTO> statistics = recordService.getExpenseStatisticsByCategory();

        return ResponseEntity.ok(ApiResponse.success(statistics));
    }

    // 根据日期范围获取收支统计结果
    @GetMapping("/statistics/range")
    public ResponseEntity<ApiResponse<ConsumptionStatisticsDTO>> getStatisticsByDateRange(

            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
            /* @RequestParam("startDate") :接收 HTTP 请求中的 startDate 参数
               @DateTimeFormat 是 Spring 提供的日期时间格式化注解，指定日期时间数据的解析和格式化规则。将 HTTP 请求中的日期字符串转换成 Java 日期对象。
               iso = DateTimeFormat.ISO.DATE :使用 ISO 日期格式，例如 2026-11-01。ISO 是国际标准化组织的英文简称。
                    Spring 提供了以下几种常用的 ISO 日期时间格式：
                        ISO.DATE	2026-11-01
                        ISO.TIME	14:30:00
                        ISO.DATE_TIME	2026-11-01T14:30:00 */

        ConsumptionStatisticsDTO statistics = recordService.getStatisticsByDateRange(startDate, endDate);

        return ResponseEntity.ok(ApiResponse.success(statistics));
    }

    // 根据日期范围获取分类支出统计
    @GetMapping("/statistics/categories/range")
    public ResponseEntity<ApiResponse<List<CategoryStatisticsDTO>>> getExpenseStatisticsByCategoryAndDateRange(

            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<CategoryStatisticsDTO> statistics = recordService.getExpenseStatisticsByCategoryAndDateRange(startDate, endDate);

        return ResponseEntity.ok(ApiResponse.success(statistics));
    }

    // 获取本月收支统计
    @GetMapping("/statistics/monthly")
    public ResponseEntity<ApiResponse<ConsumptionStatisticsDTO>> getMonthlyStatistics() {

        ConsumptionStatisticsDTO statistics = recordService.getMonthlyStatistics();

        return ResponseEntity.ok(ApiResponse.success(statistics));
    }

}