package com.huace.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity /*告诉 JPA：这个 Java 类是一个实体类，需要映射到数据库。没有它，Hibernate 就不会把这个类当作普通的 JPA 实体来管理。*/
@Table(name = "consumption_records") /*指定数据库表的名称。如果不写这个注解，JPA 会按照默认命名规则生成表名。我们现在明确指定为 consumption_records。*/
public class ConsumptionRecord {

    // 主键：每一笔消费记录的唯一编号
    @Id /*指定主键。主键就是每条数据的唯一身份证。即使两笔消费金额相同，它们的 id 也不同。*/
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    /*告诉 Hibernate：主键由数据库自动生成。在 MySQL 中通常对应 AUTO_INCREMENT。以后新增消费记录时，我们不需要自己手动指定 id。
    strategy 是 @GeneratedValue 的一个属性，用来指定主键生成策略。GenerationType.IDENTITY 是 JPA 提供的一种主键生成策略。
    它的含义是：使用数据库自身提供的自增机制生成主键。*/
    private Long id;

    // 消费金额
    @Column(nullable = false, precision = 12, scale = 2)
    /*用于控制数据库字段的属性。nullable = false：不允许为空。precision = 12：总共最多 12 位数字。scale = 2：小数部分最多 2 位。*/
    private BigDecimal amount;

    // 记录类型：收入或支出
    @Column(name = "record_type", nullable = false, length = 20)
    private String type;

    // 消费分类：餐饮、交通、购物等
    @Column(nullable = false, length = 50)
    private String category;

    // 消费备注
    @Column(length = 255)
    private String description;

    // 实际消费时间
    @Column(name = "transaction_time", nullable = false)
    private LocalDateTime transactionTime;

    // 支付方式
    @Column(name = "payment_method", length = 30)
    private String paymentMethod;

    // JPA 要求实体类提供无参构造方法
    public ConsumptionRecord() {
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTransactionTime() {
        return transactionTime;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setTransactionTime(LocalDateTime transactionTime) {
        this.transactionTime = transactionTime;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}