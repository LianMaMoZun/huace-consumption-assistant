package com.huace.repository;

import com.huace.entity.ConsumptionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsumptionRecordRepository
        extends JpaRepository<ConsumptionRecord, Long> {
    /*JpaRepository 是 Spring Data JPA 提供的一个接口。它已经定义了大量常用的数据库操作方法。*/

}