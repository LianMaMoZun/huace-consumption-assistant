package com.huace.repository;

import com.huace.entity.ConsumptionRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsumptionRecordRepository extends JpaRepository<ConsumptionRecord, Long> {
    /* JpaRepository 是 Spring Data JPA 提供的一个接口。它已经定义了大量常用的数据库操作方法。
       save()、findById()、findAll() 等：Spring Data JPA 已经提供通用实现。
       findByType()、findByCategory() 等：Spring Data JPA 根据符合约定的方法名称解析查询。
       Hibernate：作为 JPA 的实现框架，负责底层实体映射、SQL 生成与数据库交互等工作。*/

    // 按消费类型分页查询
    Page<ConsumptionRecord> findByType(String type, Pageable pageable);
    /*  String type	：查询收入还是支出    Pageable pageable ：分页和排序要求
        返回的 Page<ConsumptionRecord> 则包含符合条件的当前页记录，以及分页统计信息。
        为什么只声明方法，不需要写方法体就能查询数据库？
           因为Spring Data JPA 会根据方法名称解析查询条件，并在运行时为接口提供实现。可以理解成让数据库执行类似下面的查询：
           SELECT * FROM consumption_records WHERE type = 'EXPENSE';
           实际执行时，Spring Data JPA 还会结合 Pageable 生成分页、排序所需的 SQL。 */

    //按消费具体分类分页查询
    Page<ConsumptionRecord> findByCategory(String category, Pageable pageable);

    //按类型与分类组合查询
    Page<ConsumptionRecord> findByTypeAndCategory(String type, String category, Pageable pageable);
    /* Spring Data JPA 会根据方法名生成相应的查询逻辑。含义就是：根据 type 和 category 两个条件同时查询记录。*/


}