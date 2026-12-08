package com.huace.service;

import com.huace.dto.AssetDTO;
import com.huace.entity.Asset;
import com.huace.repository.AssetRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class AssetService {

    private final AssetRepository assetRepository;

    public AssetService(AssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }

    // 校验物品购买日期与退役日期
    private void validateDates(LocalDate purchaseDate, LocalDate retirementDate) {

        LocalDate today = LocalDate.now();

        // 1. 判断购买日期是否为空
        if(purchaseDate == null) {throw new IllegalArgumentException("购买日期不可为空");}

        // 2. 判断购买日期是否晚于今天
        if(purchaseDate.isAfter(today)) {throw new IllegalArgumentException("购买日期不可晚于今天");}

        // 3. 如果退役日期不为空
        if(retirementDate != null) {
            // 判断退役日期是否晚于今天
            if(retirementDate.isAfter(today)) {throw new IllegalArgumentException("退役日期不可晚于今天");}
            // 判断退役日期是否早于购买日期
            if(retirementDate.isBefore(purchaseDate)) {throw new IllegalArgumentException("退役日期不可早于购买日期");}
        }
    }

    // 计算物品持有天数
    private long calculateHoldingDays(LocalDate purchaseDate, LocalDate retirementDate) {

        // 1. 声明截止日期变量
        LocalDate endDate;

        // 2. 根据退役日期是否为空，确定截止日期
        if(retirementDate == null) {
            endDate = LocalDate.now();
        }
        else {
            endDate = retirementDate;
        }

        // 3. 计算持有天数并返回
        return ChronoUnit.DAYS.between(purchaseDate, endDate) + 1;
        /* 基本语法：long days = ChronoUnit.DAYS.between(startDate, endDate);
                ChronoUnit :Java 提供的时间单位枚举  DAYS :以天为计算单位  between() :计算两个时间之间相差多少个指定单位
                startDate :起始日期  endDate :结束日期  long :返回值类型*/
    }

    // 计算日均持有成本
    private BigDecimal calculateDailyCost(BigDecimal purchasePrice, long holdingDays) {

        // 计算日均成本，保留两位小数，四舍五入
        return purchasePrice.divide(BigDecimal.valueOf(holdingDays),2, RoundingMode.HALF_UP);
    }

    // 将 Asset 实体对象转换为 AssetDTO
    private AssetDTO convertToDTO(Asset asset) {

        // 获取后续业务计算需要的原始数据
        BigDecimal purchasePrice = asset.getPurchasePrice();
        LocalDate purchaseDate = asset.getPurchaseDate();
        LocalDate retirementDate = asset.getRetirementDate();

        // 1. 校验购买日期与退役日期
        validateDates(purchaseDate, retirementDate);

        // 2. 计算持有天数
        long holdingDays = calculateHoldingDays(purchaseDate, retirementDate);

        // 3. 计算日均持有成本
        BigDecimal dailyCost = calculateDailyCost(purchasePrice, holdingDays);

        // 4. 判断物品是否退役
        boolean retired = retirementDate != null;

        // 5. 封装并返回 AssetDTO
        return new AssetDTO(
                asset.getId(),
                asset.getName(),
                asset.getCategory(),
                purchasePrice,
                purchaseDate,
                asset.getDescription(),
                retirementDate,
                holdingDays,
                dailyCost,
                retired
        );
    }


}