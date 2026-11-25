package com.huace.dto;

import java.math.BigDecimal;

public class ConsumptionStatisticsDTO {
    /* 为什么不用list而用DTO？
            因为list返回值是依靠元素的索引区分含义，返回的都是数据内容而没有对应的属性名字；而DTO返回值依靠明确的属性名称区分含义，有数据和对应属性名。
            使用list由于其中的数据类型不同，就可能需要使用：List<Object>，这样不仅失去了明确的元素类型，读取数据时还可能需要进行强制类型转换，增加代码出错的风险；
            而使用 DTO，可以直接定义很多不同类型的变量.
            List：保存一组具有相同业务含义的数据。比如：早餐¥15.50水费¥17.50 ；
            DTO：封装共同描述一个业务结果的不同属性。比如：总收入¥0.00总支出¥83.50收支结余-¥83.50
            List 是一种集合数据结构，DTO 是一种对象设计思想，两者可以结合使用。
       为什么只编写 Getter，不编写 Setter？
            因为这些数据由 Service 层计算完成后，通过构造方法一次性传入。创建对象后，我们只需要读取统计结果，不需要再修改它们，因此暂时不需要 Setter。
       为什么不编写无参构造方法？
            之前的 Entity 需要无参构造方法，是因为 JPA 需要能够创建实体对象。
            但这个 DTO 由我们自己在 Service 中通过有参构造方法创建，并且只用于向客户端返回数据。
            Jackson 可以通过 Getter 方法读取数据并转换成 JSON，所以当前场景不需要无参构造方法。
       为什么没有任何 Spring 注解？
            因为这个 DTO 不需要由 Spring 容器管理，也不需要由 JPA 管理。它只是一个用于封装统计结果的普通 Java 对象。*/

    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal balance;

    public ConsumptionStatisticsDTO(
            BigDecimal totalIncome,
            BigDecimal totalExpense,
            BigDecimal balance) {

        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.balance = balance;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}