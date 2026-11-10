package com.huace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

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
    @NotNull(message = "消费金额不能为空")
    /*属于Jakarta Validation message：这个注解提供的一个属性，用来设置校验失败时的提示信息。"消费金额不能为空"：赋给 message 属性的字符串值。
      可以理解为：给 @NotNull 设置一条自定义错误提示信息。与下方@Column(nullable = false, precision = 12, scale = 2)格式相同：
      @注解名称(属性名 = 属性值)   若不设置 message，注解仍然有效，只不过校验失败时使用它自带的默认提示信息。*/
    @Positive(message = "消费金额必须大于0")  //属于Jakarta Validation  @Positive 本身允许 null，所以需要 @NotNull 配合。
    @Column(nullable = false, precision = 12, scale = 2)
    /* @Column属于JPA用于控制数据库字段的属性。nullable = false：不允许为空。precision = 12：总共最多 12 位数字。scale = 2：小数部分最多 2 位。*/
    private BigDecimal amount;

    // 记录类型：收入或支出
    @Column(name = "record_type", nullable = false, length = 20)
    private String type;

    // 消费分类：餐饮、交通、购物等
    @NotBlank(message = "消费分类不能为空")
    /*@NotNull:只检查是不是 null  @NotEmpty:不能为 null，且长度不能为 0   @NotBlank:不能为 null、空字符串或纯空格*/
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