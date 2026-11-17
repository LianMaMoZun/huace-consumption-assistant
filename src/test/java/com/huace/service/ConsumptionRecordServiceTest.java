package com.huace.service;

import com.huace.entity.ConsumptionRecord;
import com.huace.repository.ConsumptionRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

@ExtendWith(MockitoExtension.class)
/*告诉 JUnit 使用 Mockito 提供的扩展机制。这样 Mockito 就能在测试开始前处理 @Mock、@InjectMocks 等注解。否则，我们不能直接指望这些注解自动完成初始化。*/

class ConsumptionRecordServiceTest {

    // 创建模拟的 Repository
    @Mock
    /* @Mock：创建一个模拟对象。
       正常情况下，Spring 会给 Service 注入真正的 Repository，Repository 再访问 MySQL。但我们现在只想测试 Service，不想真的连接数据库。*/
    private ConsumptionRecordRepository recordRepository;

    // 创建真正的 Service，并注入模拟 Repository
    @InjectMocks
    /* @InjectMocks：创建被测试对象。
       这次不模拟 Service。因为真正要测试的就是 Service 本身。   Mockito 会尝试将模拟的 Repository 注入 Service。*/
    private ConsumptionRecordService recordService;


    @Test
    void createRecord_shouldReturnSavedRecord_whenInputIsValid() {
        /* createRecord_shouldReturnSavedRecord_whenInputIsValid 方法名很长，这是有意设计的。它可以拆成三部分：
                createRecord	测试哪个方法
                shouldReturnSavedRecord	预期发生什么
                whenInputIsValid	在什么条件下
              这种命名方式能够让其他开发者一眼看懂测试目的。
           另外，测试方法通常遵循一个经典结构：
                - Arrange：准备测试数据。
                - Act：执行被测试的方法。
                - Assert：检查执行结果。
              也就是常说的 AAA 模式。*/

        // 1. 准备一笔合法的消费记录
        ConsumptionRecord record = new ConsumptionRecord();

        /*为什么测试时不需要设置 id？因为主键使用了：@GeneratedValue(strategy = GenerationType.IDENTITY)。正常情况下，MySQL 会自动生成 ID。
            而且实体类没有提供 setId() 方法。所以我们构造测试对象时，不需要设置 ID。*/
        record.setAmount(new BigDecimal("42.00"));
        /*为什么金额使用 BigDecimal？因为金额字段是：private BigDecimal amount;  42.00 是 double 类型，不能直接赋值给 BigDecimal。 */
        record.setType("EXPENSE");
        record.setCategory("餐饮");
        record.setDescription("JUnit自动化测试");
        record.setPaymentMethod("微信支付");
        /*注意，这里我们故意没有设置：record.setTransactionTime(...);因为我们就是想验证 Service 能否自动补充交易时间。*/

    }


}
