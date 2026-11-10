package com.huace.controller;

import com.huace.entity.ConsumptionRecord;
import com.huace.service.ConsumptionRecordService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ConsumptionRecord create(
            @Valid @RequestBody ConsumptionRecord record) {
        /*@Valid 作用是：告诉 Spring MVC，对接收到的 ConsumptionRecord 对象执行 Bean Validation 校验。
            如果校验失败，就会阻止请求继续进入正常的 Controller 方法处理流程。
            @Valid 类似于触发器，要求 Spring 执行@NotNull @Positive这些规则。
          @RequestBody ：Spring MVC 会通过消息转换器调用 Jackson，把 JSON 转换成 Java 对象。*/

        return recordService.createRecord(record);
        /*返回的对象不仅包含用户提交的数据，还包含数据库生成的 ID 和 Service 补充的时间。
          所以，新增方法的return语句，是为了让客户端知道这笔数据最终保存成了什么样子。
          假如用void 不返回对象，不代表不保存数据。但是这样有一个问题：用户虽然成功新增了数据，却不知道数据库给这笔记录分配了什么 ID，
          也无法直接获得最终保存的数据。*/
    }

    // 查询全部消费记录
    @GetMapping
    public List<ConsumptionRecord> getAll() {

        return recordService.getAllRecords();
    }

    // 根据 ID 查询单条消费记录
    @GetMapping("/{id}")
    public ResponseEntity<ConsumptionRecord> getById(
            @PathVariable Long id) {
        /*@PathVariable:Spring MVC 注解，提取 URL 路径中的变量   @PathVariable 可以让 URL 中的 1 自动传入 Java 方法的 id 参数。
         Spring MVC 会把 URL 中的 "1" 转换成 Long 类型的值，然后传给 getById() 方法。*/

        Optional<ConsumptionRecord> result = recordService.getRecordById(id);

        if (result.isEmpty()) {
        /*isEmpty() 是 Java Optional 提供的方法。意思是：判断 Optional 中是否没有值。
        - 如果为空：返回 true。
        - 如果有值：返回 false。*/
            return ResponseEntity.notFound().build();
            /*ResponseEntity 表示一个 HTTP 响应，可以指定状态码、响应头和响应体     .notFound() 选择 HTTP 404 Not Found 状态
              .build()	构建不含响应体的响应对象*/
        }

        return ResponseEntity.ok(result.get());
        /*result.get()是 Java Optional 的方法。作用是：从 Optional 中取出它包含的实际对象。
          ResponseEntity.ok(...)它是 Spring 提供的方法。作用是构建一个：- HTTP 状态码为 200 ; OK- 响应体包含指定数据的响应。
          查询成功，把这条消费记录作为 HTTP 响应体返回给客户端。随后 Spring MVC 会通过 Jackson 将消费记录对象转换成 JSON。*/
    }

    //修改消费记录
    @PutMapping("/{id}")
    public ResponseEntity<ConsumptionRecord> update(
            @PathVariable Long id,
            @Valid @RequestBody ConsumptionRecord record) {

        // 1. 调用 Service 的 updateRecord()
        Optional<ConsumptionRecord> updatedRecord = recordService.updateRecord(id, record);
        // 2. 判断 Optional 是否为空
        if (updatedRecord.isEmpty()) {
        /*isEmpty() 是 Java Optional 提供的方法。意思是：判断 Optional 中是否没有值。
        - 如果为空：返回 true。
        - 如果有值：返回 false。*/
            return ResponseEntity.notFound().build();
            /*ResponseEntity 表示一个 HTTP 响应，可以指定状态码、响应头和响应体     .notFound() 选择 HTTP 404 Not Found 状态
              .build()	构建不含响应体的响应对象*/
        }
        return ResponseEntity.ok(updatedRecord.get());
    }

    //删除消费记录
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean deleted = recordService.deleteRecord(id);
        if(deleted) {
            return ResponseEntity.noContent().build();  /*如果删除成功，返回 HTTP 204。注意：204 表示操作成功，但是不返回响应体。*/
        }
        return ResponseEntity.notFound().build();  /*如果删除失败，返回 404*/
    }

}