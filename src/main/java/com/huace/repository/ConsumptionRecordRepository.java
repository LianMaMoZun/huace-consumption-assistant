package com.huace.repository;

import com.huace.dto.CategoryStatisticsDTO;
import com.huace.entity.ConsumptionRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface ConsumptionRecordRepository extends JpaRepository<ConsumptionRecord, Long> {
    /* JpaRepository 是 Spring Data JPA 提供的一个接口。它已经定义了大量常用的数据库操作方法。
       save()、findById()、findAll() 等：Spring Data JPA 已经提供通用实现。
       findByType()、findByCategory() 等：Spring Data JPA 根据符合约定的方法名称解析查询。
       Hibernate：作为 JPA 的实现框架，负责底层实体映射、SQL 生成与数据库交互等工作。*/

    // 按消费类型分页查询
    Page<ConsumptionRecord> findByType(String type, Pageable pageable);
    /*  String type	：查询收入还是支出    Pageable pageable ：分页和排序要求
        返回的 Page<ConsumptionRecord> 则包含符合条件的当前页记录，以及分页统计信息。
        为什么只声明方法，不需要写方法体就能查询数据库？
           因为Spring Data JPA 会根据方法名称解析查询条件，并在运行时为接口提供实现。可以理解成让数据库执行类似下面的查询：
           SELECT * FROM consumption_records WHERE record_type = 'EXPENSE';
           实际执行时，Spring Data JPA 还会结合 Pageable 生成分页、排序所需的 SQL。 */

    //按消费具体分类分页查询
    Page<ConsumptionRecord> findByCategory(String category, Pageable pageable);

    //按类型与分类组合查询
    Page<ConsumptionRecord> findByTypeAndCategory(String type, String category, Pageable pageable);
    /* Spring Data JPA 会根据方法名生成相应的查询逻辑。含义就是：根据 type 和 category 两个条件同时查询记录。*/

    // 根据消费类型统计总金额
    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM ConsumptionRecord r WHERE r.type = :type")
    /* @Query ：指定自定义查询语句。
            默认使用 JPQL。JPQL 全称为 Java Persistence Query Language，即 Java 持久化查询语言。
            它的语法与 SQL 非常相似，但查询的是 Java 实体及其属性，而不是直接使用数据库表名和字段名。
       r.type ：ConsumptionRecord 实体中的 type 属性
       :type  是JPQL 中的命名参数。为什么使用 :type，而不是直接写 EXPENSE？因为我们希望一个方法同时满足收入和支出的统计需求，避免重复编写两个查询方法。
       冒号 : 是 JPQL 中声明命名参数的语法标记。
       SUM() ：是SQL 提供的一个聚合函数。作用是对符合条件的记录中，某个字段的数值进行求和。
       COALESCE() ：是 SQL 提供的函数，作用是：按照参数顺序，返回第一个不为 NULL 的值。如果所有参数都是 NULL，则返回 NULL。
       FROM ConsumptionRecord r ：在声明别名。
            这是 JPQL 语言规定的语法：FROM 实体类名称 别名   。也可以显式使用 AS：FROM ConsumptionRecord AS r*/

    BigDecimal sumAmountByType(@Param("type") String type);
    /* BigDecimal	返回统计后的总金额。（因为我们现在查询的不是消费记录对象，而是所有符合条件的消费记录的金额之和。）
       sumAmountByType	自定义方法名称
    @Param("type")	：告诉 Spring Data JPA：把后面 Java 形参接收到的值，绑定到 JPQL 中名为 :type 的参数上。
    String type	接收收入或支出类型
    */

    // 按消费分类统计支出金额及消费次数
    @Query("""
        SELECT NEW com.huace.dto.CategoryStatisticsDTO(r.category,SUM(r.amount),COUNT(r))
        FROM ConsumptionRecord r
        WHERE r.type = 'EXPENSE'
        GROUP BY r.category
        ORDER BY SUM(r.amount) DESC
        """)
    /*  """是 Java 的文本块（Text Block）语法。无需多次手动用 +""+ 进行拼接注意：文本块开始的三个双引号后面必须换行。
        构造器表达式，也属于 DTO 投影查询的一种方式。基本语法：SELECT NEW 完整类名(参数1, 参数2, 参数3) FROM 实体名称 别名
            注意，并不是 MySQL 在创建 Java 对象，而是 Hibernate 获取数据库查询结果之后，根据构造器表达式创建 DTO。
            构造器表达式有四个使用条件：
                - 必须使用 DTO 的完整类名，例如 com.huace.dto.CategoryStatisticsDTO。
                - DTO 必须具有与查询表达式相匹配的构造方法。
                - 查询参数的数量、顺序和类型必须与构造方法匹配。
                - 每个分组对应一个 DTO 对象，多组结果可以通过 List 返回。*/
    List<CategoryStatisticsDTO> getExpenseStatisticsByCategory();
    /* Repository 如何直接返回 List？这次不需要我们自己编写循环，也不需要手动调用 new CategoryStatisticsDTO()。
       MySQL 返回四行统计结果,Hibernate根据 SELECT NEW 调用构造方法,创建四个 DTO 对象,之后Spring Data JPA 返回查询结果List<CategoryStatisticsDTO>*/

    // 根据消费类型和时间范围统计总金额
    @Query("""
        SELECT COALESCE(SUM(r.amount), 0)
        FROM ConsumptionRecord r
        WHERE r.type = :type
        AND r.transactionTime >= :startTime
        AND r.transactionTime < :endTime
        """)
    BigDecimal sumAmountByTypeAndTimeRange(
            @Param("type") String type,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    // 按时间范围统计各消费分类的支出金额及次数
    @Query("""
        SELECT NEW com.huace.dto.CategoryStatisticsDTO(r.category,SUM(r.amount),COUNT(r))
        FROM ConsumptionRecord r
        WHERE r.type = 'EXPENSE'
        AND r.transactionTime >= :startTime
        AND r.transactionTime < :endTime
        GROUP BY r.category
        ORDER BY SUM(r.amount) DESC
        """)
    List<CategoryStatisticsDTO> getExpenseStatisticsByCategoryAndTimeRange(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
            /* 在 Spring Data JPA 中，@Param 用于将 Repository 方法的形参绑定到 JPQL 或原生 SQL 查询语句中的命名参数。
               @RequestParam 是 Spring MVC 提供的注解，用于将 HTTP 请求参数绑定到 Controller 方法的形参上。*/
}