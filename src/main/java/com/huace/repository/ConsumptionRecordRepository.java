package com.huace.repository;

import com.huace.entity.ConsumptionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsumptionRecordRepository
        extends JpaRepository<ConsumptionRecord, Long> {

}