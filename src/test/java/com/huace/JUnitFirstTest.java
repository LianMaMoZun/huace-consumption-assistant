package com.huace;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class JUnitFirstTest {

    @Test
    /* JUnit 提供的 @Test 注解。告诉 JUnit，这个方法是测试方法。*/
    void firstTest() {

        // 实际计算结果
        int actual = 2 + 3;

        // 判断实际结果是否符合预期
        assertEquals(5, actual);
        /*  JUnit 的 assertEquals() 方法。作用是：比较两个值是否相等。assertEquals(预期结果, 实际结果)
            assertEquals(5, actual);就是一个断言（Assertion）。断言的意思是：程序员对某个结果提出一个预期，然后让 JUnit 自动验证这个预期是否成立。
            除了 assertEquals()，JUnit 还有很多断言方法。*/
    }
}
