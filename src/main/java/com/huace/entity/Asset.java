package com.huace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "assets")
public class Asset {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 物品名称
    @NotBlank(message = "物品名称不能为空")
    @Size(max = 100, message = "物品名称不能超过100个字符")
    @Column(nullable = false, length = 100)
    private String name;

    // 物品类别（选填）
    @Size(max = 50, message = "物品类别不能超过50个字符")
    @Column(length = 50)
    private String category;

    // 购买金额
    @NotNull(message = "购买金额不能为空")
    @Positive(message = "购买金额必须大于0")
    @Digits(integer = 10, fraction = 2,
            message = "购买金额最多允许10位整数和2位小数")
    @Column(name = "purchase_price", nullable = false,
            precision = 12, scale = 2)
    private BigDecimal purchasePrice;

    // 购买日期
    @NotNull(message = "购买日期不能为空")
    @PastOrPresent(message = "购买日期不能晚于今天")
    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;

    // 物品备注（选填）
    @Size(max = 500, message = "备注不能超过500个字符")
    @Column(length = 500)
    private String description;

    // 退役日期（为空表示尚未退役）
    @PastOrPresent(message = "退役日期不能晚于今天")
    @Column(name = "retirement_date")
    private LocalDate retirementDate;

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

    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setRetirementDate(LocalDate retirementDate) {
        this.retirementDate = retirementDate;
    }
}
