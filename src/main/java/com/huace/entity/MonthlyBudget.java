package com.huace.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Entity
@Table( /* @Table 是 JPA 提供的注解，用于描述实体类对应的数据库表及其相关结构。我们除了指定表名，还需要描述表的联合唯一约束，因此增加了uniqueConstraints*/
        name = "monthly_budgets", //name :约束名称
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_budget_year_month",
                        columnNames = {"budget_year", "budget_month"}
                )
        }
)
/* 联合唯一约束不是要求每个字段都不能重复，而是要求指定的多个字段的值组合不能重复。在我们的预算表中，就是年份与月份的组合不能重复。
   uniqueConstraints :声明表级唯一约束，接收注解数组   @UniqueConstraint :定义一个唯一约束   columnNames :参与唯一约束的数据库列名数组
       在 @Table 注解的源码定义中，uniqueConstraints 的类型是UniqueConstraint[] uniqueConstraints() default {};
       UniqueConstraint[] ：元素类型为 UniqueConstraint 的数组   uniqueConstraints() ：注解元素的名称   default ：默认值为空数组，即不额外声明唯一约束
            由于一张数据库表可能存在多个唯一约束，所以这里设计成了数组，而不是单个注解。
   每一个@UniqueConstraint注解表示一个唯一约束。它的两个主要参数的定义如下（省略其他源码）：String name() default "";String[] columnNames();
       name 是 String 类型，用于指定约束名称。   columnNames 是 String 数组，用于指定参与该约束的数据库列名。*/

public class MonthlyBudget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "预算年份不能为空")
    @Column(name = "budget_year", nullable = false)
    private Integer budgetYear;
    /* int 表示一个整数类型。是基本数据类型。默认值为0
            若使用 int：即使用户没有填写，Java 也会自动赋予默认值：budgetMonth = 0;这样就无法通过 @NotNull 判断用户究竟有没有填写这个字段。
            虽然 @Min(1) 仍然能够拦截0，但是它无法区分：-用户没有填写月份。 和 -用户主动填写了一个非法的0。
       Integer 表示一个整数对象。是引用数据类型（包装类）。默认值为null
            假设用户提交预算时，没有填写月份。若使用 Integer：那么没有赋值时：budgetMonth = null;
            我们就可以通过：@NotNull(message = "预算月份不能为空")检查出来。
       自动装箱：int 自动转换为 Integer。比如：int a = 2026; Integer b = a;
       自动拆箱：Integer 自动转换为 int。比如：Integer c = 2026; int d = c;*/

    @NotNull(message = "预算月份不能为空")
    @Min(value = 1, message = "预算月份不能小于1") /* @Min :限制数值的最小值，包含边界值。*/
    @Max(value = 12, message = "预算月份不能大于12")/* @Min 和 @Max 本身不会拒绝 null*/
    @Column(name = "budget_month", nullable = false)
    private Integer budgetMonth;

    @NotNull(message = "预算金额不能为空")
    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    @Digits(integer = 10, fraction = 2, message = "预算金额最多允许10位整数和2位小数")
    @Positive(message = "预算金额必须大于0")  //属于Jakarta Validation  @Positive 本身允许 null，所以需要 @NotNull 配合。
    /* integer：允许的最大整数位数。fraction：允许的最大小数位数。*/
    private BigDecimal amount;

    public MonthlyBudget() {
    }

    public void setBudgetYear(Integer budgetYear) {
        this.budgetYear = budgetYear;
    }

    public void setBudgetMonth(Integer budgetMonth) {
        this.budgetMonth = budgetMonth;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public Integer getBudgetYear() {
        return budgetYear;
    }

    public Integer getBudgetMonth() {
        return budgetMonth;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}