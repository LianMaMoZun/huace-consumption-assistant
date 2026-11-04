package com.huace.service;

import com.huace.entity.ConsumptionRecord;
import com.huace.repository.ConsumptionRecordRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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

}