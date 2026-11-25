package com.huace.service;

import com.huace.dto.CategoryStatisticsDTO;
import com.huace.dto.ConsumptionStatisticsDTO;
import com.huace.entity.ConsumptionRecord;
import com.huace.repository.ConsumptionRecordRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ConsumptionRecordService {

    private final ConsumptionRecordRepository recordRepository;
    /*final 表示这个成员变量只能在规定的位置完成赋值，初始化后不能再指向另一个对象。
    final 限制的是变量保存的对象引用不能重新指向另一个对象，而不是禁止修改对象内部的数据*/

    public ConsumptionRecordService(
            ConsumptionRecordRepository recordRepository) {
        /*Spring 创建 ConsumptionRecordService 时，会找到对应的 Repository Bean，并通过构造方法传进来。
        因此，Service 不需要自己new ConsumptionRecordRepository();*/
        this.recordRepository = recordRepository;
    }

    //新增消费记录的方法
    public ConsumptionRecord createRecord(
            ConsumptionRecord record) {
        // 检查消费金额
        if (record.getAmount() == null ||
                record.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("消费金额必须大于0");
        }

        // 检查消费类型
        if (!"EXPENSE".equals(record.getType()) &&
                !"INCOME".equals(record.getType())) {
            throw new IllegalArgumentException("消费类型不正确");
        }

        // 检查消费分类
        if (record.getCategory() == null ||
                record.getCategory().isBlank()) {
            throw new IllegalArgumentException("消费分类不能为空");
        }

        // 如果没有提供消费时间，默认使用当前时间
        if (record.getTransactionTime() == null) {
            record.setTransactionTime(LocalDateTime.now());
        }

        return recordRepository.save(record);
        /*把传入的消费记录交给 Spring Data JPA 保存。它大致经历：Java 对象 → Hibernate → JDBC → MySQL。
            save() 会返回保存后的实体对象。对于新建记录，我们通常可以从返回对象中取得数据库生成的 id。*/
    }

    // 查询全部消费记录的方法
    public List<ConsumptionRecord> getAllRecords() {
        /*List<ConsumptionRecord>  它表示一个存放多个消费记录对象的列表
        如果数据库中没有任何消费记录，findAll() 会返回一个空的 List，而不是 null。*/

        return recordRepository.findAll();
    }

    // 分页查询消费记录
    public Page<ConsumptionRecord> getAllRecords(Pageable pageable) {
        /* Page<T>	分页查询结果	查到了哪些记录、总共多少条、多少页
           Pageable	分页请求参数	我要查第几页、每页几条、按什么排序
                Controller 把分页参数（比如 page=0 和 size=10 ）封装为 Pageable 对象*/

        // 调用 Repository 的分页查询方法
        return recordRepository.findAll(pageable);
        /* 返回的 recordRepository.findAll(pageable) 是一个包含页码、每页数量、排序要求的 Page<ConsumptionRecord>类型的对象。*/
    }

    // 根据消费类型分页查询
    public Page<ConsumptionRecord> getRecordsByType(
            String type, Pageable pageable) {

        // 调用 Repository 的 findByType() 方法
        return recordRepository.findByType(type, pageable);
    }

    // 根据消费分类分页查询
    public Page<ConsumptionRecord> getRecordsByCategory(
            String category, Pageable pageable) {

        // 在这里调用 Repository 的分类查询方法
        return recordRepository.findByCategory(category, pageable);
    }

    // 根据消费类型和分类组合分页查询
    public Page<ConsumptionRecord> getRecordsByTypeAndCategory(
            String type, String category, Pageable pageable) {

        // 在这里调用 Repository 的组合查询方法
        return recordRepository.findByTypeAndCategory(type, category, pageable);
    }

    // 根据 ID 查询单条消费记录
    public Optional<ConsumptionRecord> getRecordById(Long id) {
    /*Optional<ConsumptionRecord>：返回一个可能包含消费记录的 Optional。Java 使用 Optional 来表达这种可能存在、也可能不存在的结果。
      ID = 1，存在	Optional 中包含 ConsumptionRecord
      ID = 999，不存在	Optional.empty()*/

        return recordRepository.findById(id);
    }

    //修改消费记录
    public Optional<ConsumptionRecord> updateRecord(
            Long id,
            ConsumptionRecord updatedRecord) {

        // 1. 根据 ID 查询原来的记录
        Optional<ConsumptionRecord> result =
                recordRepository.findById(id);
        // 2. 判断记录是否存在，不存在就返回空 Optional
        if (result.isEmpty()) {
            return Optional.empty();
        }
        ConsumptionRecord existingRecord = result.get();


        //3.校验规则合法
        if (updatedRecord.getAmount() == null ||
                updatedRecord.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("消费金额必须大于0");
        }

        // 检查消费类型
        if (!"EXPENSE".equals(updatedRecord.getType()) &&
                !"INCOME".equals(updatedRecord.getType())) {
            throw new IllegalArgumentException("消费类型不正确");
        }

        // 检查消费分类
        if (updatedRecord.getCategory() == null ||
                updatedRecord.getCategory().isBlank()) {
            throw new IllegalArgumentException("消费分类不能为空");
        }

        /* 若用户没有提供新的交易时间：保留原来的时间。若用户提供了新的交易时间：使用用户提供的时间。*/
        if (updatedRecord.getTransactionTime() != null) {
            existingRecord.setTransactionTime(
                    updatedRecord.getTransactionTime()
            );
        }
        // 4. 取出原来的 ConsumptionRecord 对象 并新赋值
        existingRecord.setAmount(
                updatedRecord.getAmount()
        );

        existingRecord.setCategory(
                updatedRecord.getCategory()
        );

        existingRecord.setType(updatedRecord.getType());

        existingRecord.setDescription(
                updatedRecord.getDescription()
        );

        existingRecord.setPaymentMethod(
                updatedRecord.getPaymentMethod()
        );

        //5.保存
        return Optional.of(
                recordRepository.save(existingRecord)
        );
    }

    //删除消费记录
    public boolean deleteRecord(Long id) {

        if(recordRepository.existsById(id)) {
            /*作用：检查数据库中是否存在指定 ID 的记录。返回类型是 boolean：- true：存在。- false：不存在。*/
            recordRepository.deleteById(id);
            /*作用：根据 ID 删除数据库中的记录。这两个方法都由 Spring Data JPA 提供，不需要自己写 SQL。*/
            return true;
        }
        return false;
    }

    // 获取收支统计结果
    public ConsumptionStatisticsDTO getStatistics() {

        // 统计总收入
        BigDecimal totalIncome = recordRepository.sumAmountByType("INCOME");

        // 统计总支出
        BigDecimal totalExpense = recordRepository.sumAmountByType("EXPENSE");

        // 计算收支结余
        BigDecimal balance = totalIncome.subtract(totalExpense);

        // 封装并返回统计结果
        return new ConsumptionStatisticsDTO(totalIncome, totalExpense, balance);
        /*  a.subtract(b);相当于a-b */
    }

    // 按消费分类统计支出
    public List<CategoryStatisticsDTO> getExpenseStatisticsByCategory() {

        return recordRepository.getExpenseStatisticsByCategory();
    }
}