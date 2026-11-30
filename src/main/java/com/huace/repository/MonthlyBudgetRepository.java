package com.huace.repository;

import com.huace.entity.MonthlyBudget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MonthlyBudgetRepository extends JpaRepository<MonthlyBudget, Long> {
    /* JpaRepository 是 Spring Data JPA 提供的一个通用持久层接口，已经定义了许多常用的数据库操作方法。
       Spring Data JPA 会在运行时为我们的 Repository 接口创建代理对象，提供这些方法的具体实现。
       JpaRepository 的源码定义中包含两个泛型参数（下面省略了继承关系和方法）：
            public interface JpaRepository<T, ID> {
                    // ...
                }
       T	要操作的实体类类型	MonthlyBudget
       ID	实体类的主键类型	Long  */

    Optional<MonthlyBudget> findByBudgetYearAndBudgetMonth(Integer budgetYear, Integer budgetMonth);

}