package com.huace.service;

import com.huace.entity.ConsumptionRecord;
import com.huace.repository.ConsumptionRecordRepository;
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

    // 根据 ID 查询单条消费记录
    public Optional<ConsumptionRecord> getRecordById(Long id) {
    /*Optional<ConsumptionRecord>：返回一个可能包含消费记录的 Optional。Java 使用 Optional 来表达这种可能存在、也可能不存在的结果。
      ID = 1，存在	Optional 中包含 ConsumptionRecord
      ID = 999，不存在	Optional.empty()*/

        return recordRepository.findById(id);
    }

}