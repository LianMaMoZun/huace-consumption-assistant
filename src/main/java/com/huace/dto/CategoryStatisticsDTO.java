package com.huace.dto;

import java.math.BigDecimal;

public class CategoryStatisticsDTO {

    private String category;//分类的名字
    private BigDecimal totalAmount;//总金额
    private Long recordCount;//总次数
    /*为什么 recordCount 使用 Long，而不是 Integer?因为 JPQL 对聚合函数的返回值类型有明确规定。强制要求的 */

    public CategoryStatisticsDTO(
            String category,
            BigDecimal totalAmount,
            Long recordCount) {

        this.category = category;
        this.totalAmount = totalAmount;
        this.recordCount = recordCount;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Long getRecordCount() {
        return recordCount;
    }
}