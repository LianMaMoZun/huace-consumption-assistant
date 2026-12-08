package com.huace.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AssetDTO {

    // 原始数据
    private Long id;
    private String name;
    private String category;
    private BigDecimal purchasePrice;
    private LocalDate purchaseDate;
    private String description;
    private LocalDate retirementDate;

    // 派生数据
    private long holdingDays;
    private BigDecimal dailyCost;
    private boolean retired;

    public AssetDTO(Long id,
                    String name,
                    String category,
                    BigDecimal purchasePrice,
                    LocalDate purchaseDate,
                    String description,
                    LocalDate retirementDate,
                    long holdingDays,
                    BigDecimal dailyCost,
                    boolean retired) {

        this.id = id;
        this.name = name;
        this.category = category;
        this.purchasePrice = purchasePrice;
        this.purchaseDate = purchaseDate;
        this.description = description;
        this.retirementDate = retirementDate;
        this.holdingDays = holdingDays;
        this.dailyCost = dailyCost;
        this.retired = retired;
    }


    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getRetirementDate() {
        return retirementDate;
    }

    public long getHoldingDays() {
        return holdingDays;
    }

    public BigDecimal getDailyCost() {
        return dailyCost;
    }

    public boolean isRetired() {
        return retired;
    }
}