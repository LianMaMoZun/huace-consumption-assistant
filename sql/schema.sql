-- 花策 Huace V1.0
-- 根据 2026-12-28 的实际 MySQL 表结构整理。
-- 只创建缺少的数据库和表；不删除数据、不修改已有表、不写入账号或密钥。

CREATE DATABASE IF NOT EXISTS `huace`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `huace`;

-- 日常收入与支出记录
CREATE TABLE IF NOT EXISTS `consumption_records` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `amount` decimal(12,2) NOT NULL,
    `record_type` varchar(20) NOT NULL,
    `category` varchar(50) NOT NULL,
    `description` varchar(255) DEFAULT NULL,
    `transaction_time` datetime(6) NOT NULL,
    `payment_method` varchar(30) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 月度预算；同一自然年月只允许一条预算记录
CREATE TABLE IF NOT EXISTS `monthly_budgets` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `budget_year` int NOT NULL,
    `budget_month` int NOT NULL,
    `amount` decimal(12,2) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_budget_year_month` (`budget_year`, `budget_month`),
    CONSTRAINT `chk_budget_amount` CHECK ((`amount` > 0)),
    CONSTRAINT `chk_budget_month` CHECK ((`budget_month` BETWEEN 1 AND 12))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 耐用品资产；退役日期为空表示仍在使用
CREATE TABLE IF NOT EXISTS `assets` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
    `category` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `purchase_price` decimal(12,2) NOT NULL,
    `purchase_date` date NOT NULL,
    `description` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `retirement_date` date DEFAULT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `chk_asset_purchase_price` CHECK ((`purchase_price` > 0)),
    CONSTRAINT `chk_asset_retirement_date` CHECK (((`retirement_date` IS NULL) OR (`retirement_date` >= `purchase_date`)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
