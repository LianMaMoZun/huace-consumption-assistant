package com.huace.service;

import com.huace.entity.ConsumptionRecord;
import com.huace.repository.ConsumptionRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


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

    //测试一：合法消费记录能够正常创建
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

        // 2. 设置模拟 Repository 的返回行为
        when(recordRepository.save(record)).thenReturn(record);
        /* 它表达的意思是：当模拟的 Repository 收到 save(record) 调用时，就把 record 对象返回。
           基本语法：when(模拟对象.方法调用()).thenReturn(预先指定的返回值);
                when() 告诉 Mockito：我要规定某个方法的行为
                thenReturn() 告诉 Mockito：这个方法被调用时，应该返回什么
           when().thenReturn() 的核心作用：它不是执行真正的业务，而是提前规定模拟对象在被调用时应该如何响应。  */

        // 3. 执行真正的 Service 业务
        ConsumptionRecord savedRecord = recordService.createRecord(record);
        /* 注意：这里返回的是 Mockito 预先设置的对象，并没有真正保存到 MySQL。*/

        // 4. Assert：检查执行结果
        assertNotNull(savedRecord);
        /* assertNotNull() 是 JUnit 提供的断言方法。意思是：我预期 savedRecord 不应该是 null。如果它是 null，测试失败。*/
        assertEquals(new BigDecimal("42.00"), savedRecord.getAmount());/*意思是：我预期返回记录的金额应该是 42.00。*/
        assertEquals("EXPENSE", savedRecord.getType());
        assertEquals("餐饮", savedRecord.getCategory());

        // 检查交易时间是否自动生成
        assertNotNull(savedRecord.getTransactionTime());

        // 5. Verify：验证 Repository 是否调用了 save()
        verify(recordRepository).save(record);
        /* Verify 是 Mockito 的另一个方法。
                - verify(recordRepository)：我要验证这个模拟 Repository 的调用情况。
                - .save(record)：检查它是否调用过 save(record)。
           Mockito 默认要求这个方法恰好调用一次。因此，如果 Service 没有调用 save()，测试就会失败。*/
    }

    //测试二：负数金额被正确拦截
    @Test
    void createRecord_shouldThrowException_whenAmountIsNegative() {

        // 1. 准备一笔非法消费记录
        ConsumptionRecord record = new ConsumptionRecord();

        record.setAmount(new BigDecimal("-10.00"));

        // 2. 执行 Service，并检查是否抛出预期异常
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> recordService.createRecord(record));
        /* 基本语法：assertThrows(预期异常类型.class,() -> 被测试的方法() );
               assertThrows() ：断言某个操作会抛出异常
                IllegalArgumentException.class ：我预期出现的异常类型
                () -> ：Lambda 表达式，用来提供需要执行的操作
                recordService.createRecord(record) ：真正执行的业务方法
           这里有一个重要细节：assertThrows() 不只是检查异常，它还会执行 Lambda 表达式中的代码，并捕获执行过程中抛出的异常。
                如果没有抛出预期异常，测试就会失败。*/

        // 3. 检查异常信息是否正确
        assertEquals("消费金额必须大于0", exception.getMessage());
        /*这里测试的是 Service 中主动编写的金额校验逻辑，而不是 Entity 中的 @Positive 注解自动执行的校验。两者属于不同的校验场景。*/

        // 4. 验证非法金额没有被保存到数据库
        verify(recordRepository, never()).save(record);
        /* 基本语法：verify(模拟对象, never()).方法();
               它的意思是：检查 recordRepository 是否从来没有调用过 save(record)。*/
    }

    //测试三：非法消费类型被正确拦截
    @Test
    void createRecord_shouldThrowException_whenTypeIsInvalid() {

        // 1. 准备一笔非法消费记录
        ConsumptionRecord record = new ConsumptionRecord();

        record.setAmount(new BigDecimal("42.00"));
        record.setType("UNKNOWN");
        record.setCategory("餐饮");

        // 2. 执行 Service，并检查是否抛出预期异常
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> recordService.createRecord(record));
        /* 基本语法：assertThrows(预期异常类型.class,() -> 被测试的方法() );
               assertThrows() ：断言某个操作会抛出异常
                IllegalArgumentException.class ：我预期出现的异常类型
                () -> ：Lambda 表达式，用来提供需要执行的操作
                recordService.createRecord(record) ：真正执行的业务方法
           这里有一个重要细节：assertThrows() 不只是检查异常，它还会执行 Lambda 表达式中的代码，并捕获执行过程中抛出的异常。
                如果没有抛出预期异常，测试就会失败。*/

        // 3. 检查异常信息是否正确
        assertEquals("消费类型不正确", exception.getMessage());
        /*这里测试的是 Service 中主动编写的消费类型校验逻辑  */

        // 4. 验证非法消费类型没有触发 Repository 的保存操作
        verify(recordRepository, never()).save(record);
        /* 基本语法：verify(模拟对象, never()).方法();
               它的意思是：检查 recordRepository 是否从来没有调用过 save(record)。*/
    }

    //测试四：零元金额被正确拦截
    @Test
    void createRecord_shouldThrowException_whenAmountIsZero() {

        // Arrange：准备金额为 0 的消费记录
        ConsumptionRecord record = new ConsumptionRecord();

        record.setAmount(new BigDecimal("0.00"));

        // Act + Assert：检查是否抛出 IllegalArgumentException
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> recordService.createRecord(record));

        // Assert：检查异常信息是否为“消费金额必须大于0”
        assertEquals("消费金额必须大于0", exception.getMessage());

        // Verify：确认没有调用 Repository 的 save()
        verify(recordRepository, never()).save(record);
    }

    //测试五：空白分类被拦截
    @Test
    void createRecord_shouldThrowException_whenCategoryIsBlank() {

        // 1. 准备一笔非法消费记录
        ConsumptionRecord record = new ConsumptionRecord();

        record.setAmount(new BigDecimal("42.00"));
        record.setType("EXPENSE");
        record.setCategory("   ");

        // 2. 执行 Service，并检查是否抛出预期异常
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> recordService.createRecord(record));

        // 3. 检查异常信息是否正确
        assertEquals("消费分类不能为空", exception.getMessage());

        // 4. 验证空白消费分类没有触发 Repository 的保存操作
        verify(recordRepository, never()).save(record);
    }

    //测试六：查询全部
    @Test
    void getAllRecords_shouldReturnAllRecords() {

        // 1. Arrange：准备两笔消费记录
        ConsumptionRecord record1 = new ConsumptionRecord();
        record1.setCategory("餐饮");

        ConsumptionRecord record2 = new ConsumptionRecord();
        record2.setCategory("交通");

        // 2. 将两笔记录放入 List
        List<ConsumptionRecord> records = List.of(record1, record2);
        /* List.of()：Java 提供的静态工厂方法，可以快速创建一个不可修改的列表。*/

        // 3. 设置模拟 Repository 的查询返回结果
        when(recordRepository.findAll()).thenReturn(records);

        // 4. Act：调用真正的 Service
        List<ConsumptionRecord> result = recordService.getAllRecords();

        // 5. Assert：检查查询结果
        assertEquals(2, result.size());
        assertEquals("餐饮", result.get(0).getCategory());
        assertEquals("交通", result.get(1).getCategory());

        // 6. Verify：验证 Repository 的查询操作
        verify(recordRepository).findAll();
    }


    // ==================== 查询单条消费记录测试 ====================

    // 测试七：查询存在的消费记录
    @Test
    void getRecordById_shouldReturnRecord_whenIdExists() {

        // Arrange：准备模拟数据
        Long id = 1L;

        ConsumptionRecord record = new ConsumptionRecord();
        record.setAmount(new BigDecimal("42.00"));
        record.setCategory("餐饮");

        // 模拟 Repository 查询到记录
        when(recordRepository.findById(id))
                .thenReturn(Optional.of(record));

        // Act：执行查询
        Optional<ConsumptionRecord> result = recordService.getRecordById(id);

        // Assert：检查查询结果
        assertTrue(result.isPresent());
        assertEquals("餐饮", result.get().getCategory());
        assertEquals(new BigDecimal("42.00"), result.get().getAmount());

        // Verify：验证查询方法被调用
        verify(recordRepository).findById(id);
    }


    // 测试八：查询不存在的消费记录
    @Test
    void getRecordById_shouldReturnEmpty_whenIdNotExists() {

        // Arrange
        Long id = 999L;

        when(recordRepository.findById(id))
                .thenReturn(Optional.empty());

        // Act
        Optional<ConsumptionRecord> result = recordService.getRecordById(id);

        // Assert：检查是否为空
        assertTrue(result.isEmpty());

        // Verify
        verify(recordRepository).findById(id);
    }


    // ==================== 修改消费记录测试 ====================

    // 测试九：成功修改消费记录
    @Test
    void updateRecord_shouldReturnUpdatedRecord_whenIdExists() {

        // Arrange：准备数据库中原有的记录
        Long id = 1L;

        ConsumptionRecord existingRecord = new ConsumptionRecord();
        existingRecord.setAmount(new BigDecimal("20.00"));
        existingRecord.setType("EXPENSE");
        existingRecord.setCategory("餐饮");

        // 准备新的修改数据
        ConsumptionRecord updatedRecord = new ConsumptionRecord();
        updatedRecord.setAmount(new BigDecimal("99.00"));
        updatedRecord.setType("EXPENSE");
        updatedRecord.setCategory("交通");
        updatedRecord.setDescription("打车费用");

        // 模拟查询到原有记录
        when(recordRepository.findById(id))
                .thenReturn(Optional.of(existingRecord));

        // 模拟保存修改后的记录
        when(recordRepository.save(existingRecord))
                .thenReturn(existingRecord);

        // Act：执行修改
        Optional<ConsumptionRecord> result =
                recordService.updateRecord(id, updatedRecord);

        // Assert：检查修改结果
        assertTrue(result.isPresent());
        assertEquals(new BigDecimal("99.00"), result.get().getAmount());
        assertEquals("EXPENSE", result.get().getType());
        assertEquals("交通", result.get().getCategory());
        assertEquals("打车费用", result.get().getDescription());

        // Verify：确认查询和保存操作都被调用
        verify(recordRepository).findById(id);
        verify(recordRepository).save(existingRecord);
    }


    // 测试十：修改不存在的消费记录
    @Test
    void updateRecord_shouldReturnEmpty_whenIdNotExists() {

        // Arrange
        Long id = 999L;

        ConsumptionRecord updatedRecord = new ConsumptionRecord();
        updatedRecord.setAmount(new BigDecimal("99.00"));
        updatedRecord.setType("EXPENSE");
        updatedRecord.setCategory("交通");

        // 模拟数据库中不存在对应记录
        when(recordRepository.findById(id))
                .thenReturn(Optional.empty());

        // Act
        Optional<ConsumptionRecord> result =
                recordService.updateRecord(id, updatedRecord);

        // Assert
        assertTrue(result.isEmpty());

        // Verify：查询执行，但不能进行保存
        verify(recordRepository).findById(id);
        verify(recordRepository, never())
                .save(any(ConsumptionRecord.class));
    }


    // ==================== 删除消费记录测试 ====================

    // 测试十一：成功删除存在的消费记录
    @Test
    void deleteRecord_shouldReturnTrue_whenIdExists() {

        // Arrange
        Long id = 1L;

        // 模拟记录存在
        when(recordRepository.existsById(id))
                .thenReturn(true);

        // Act：执行删除
        boolean result = recordService.deleteRecord(id);

        // Assert：删除成功应返回 true
        assertTrue(result);

        // Verify：检查是否执行了删除
        verify(recordRepository).existsById(id);
        verify(recordRepository).deleteById(id);
    }


    // 测试十二：删除不存在的消费记录
    @Test
    void deleteRecord_shouldReturnFalse_whenIdNotExists() {

        // Arrange
        Long id = 999L;

        // 模拟记录不存在
        when(recordRepository.existsById(id))
                .thenReturn(false);

        // Act
        boolean result = recordService.deleteRecord(id);

        // Assert：删除失败应返回 false
        assertFalse(result);

        // Verify：不应该执行删除操作
        verify(recordRepository).existsById(id);
        verify(recordRepository, never()).deleteById(id);
    }

}
