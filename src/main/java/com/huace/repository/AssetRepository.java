package com.huace.repository;

import com.huace.entity.Asset;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetRepository extends JpaRepository<Asset, Long> {

    // 按物品类别分页查询
    Page<Asset> findByCategory(String category, Pageable pageable);

    // 分页查询尚未退役的物品
    Page<Asset> findByRetirementDateIsNull(Pageable pageable);

    // 分页查询已经退役的物品
    Page<Asset> findByRetirementDateIsNotNull(Pageable pageable);

}
