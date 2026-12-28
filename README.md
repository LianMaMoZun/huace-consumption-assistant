# 花策 Huace

个人消费管理与 AI 消费决策助手

花策面向个人日常收支、月度预算和耐用品资产管理，将实际业务数据与大模型工具调用结合，帮助用户理解消费情况，并在购买前评估一笔计划支出对收支与预算的影响。

## 功能概览

| 模块 | 已实现功能 |
| --- | --- |
| 总览 | 按月展示收入、支出、收支结余、支出分类及预算执行情况 |
| 收支记录 | 收入与支出新增、修改、删除、分类筛选、分页及按时间范围统计 |
| 月度预算 | 按月份设置、调整和删除预算，计算剩余额度、使用率与超支状态 |
| 物品资产 | 管理购买信息、持有天数及日均成本，支持分类查询、退役和恢复使用 |
| AI 消费助手 | 查询真实收支、预算、资产数据，模拟消费并提供分析建议 |

桌面端采用深色工作台布局，移动端使用适配后的导航和页面布局。前端由 Spring Boot 同源提供，直接调用项目 REST API。

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 4.1.2、Spring MVC |
| 持久层 | Spring Data JPA、Hibernate、MySQL |
| AI 应用 | Spring AI 2.0.3、DeepSeek、Tool Calling |
| 前端 | HTML、CSS、原生 JavaScript（ES Modules） |
| 校验与测试 | Jakarta Bean Validation、JUnit、Mockito、MockMvc |
| 构建及版本管理 | Maven Wrapper、Git、Gitee |

## 设计与实现

### 后端分层

`Controller` 接收 HTTP 请求并校验参数，`Service` 实现业务规则，`Repository` 负责查询及持久化，`Entity` 与数据库表映射，`DTO` 承载统计或查询结果。

业务接口使用 `ApiResponse<T>` 统一响应。全局异常处理器统一处理参数错误、业务异常和 AI 服务异常。

### 数据计算

- 金额使用 Java `BigDecimal`，预算使用率与日均成本按业务规则进行舍入。
- 收支结余 = 收入 − 支出。剩余预算 = 月度预算 − 实际支出。两者分别计算。
- 持有天数包含购买当日；已退役物品以退役日期为计算截止日。
- 消费模拟使用当前真实数据计算假设购买后的变化，不新增真实收支或资产记录。

### AI 工具调用

用户从网页提交问题，AI 服务调用 DeepSeek 模型，并根据需要使用注册的六个工具方法查询业务数据或执行消费模拟。

| 工具 | 方法数 | 能力 |
| --- | ---: | --- |
| ConsumptionQueryTools | 2 | 查询本月收支、分类支出 |
| BudgetQueryTools | 1 | 查询本月预算 |
| AssetQueryTools | 2 | 按分类或退役状态查询物品 |
| ConsumptionSimulationTools | 1 | 模拟计划消费对收支与预算的影响 |

AI 工具为只读查询与计算。异常处理沿原因链识别超时及上游 HTTP 错误，防止循环引用，使用预设消息向前端返回错误信息。

## 项目结构

```text
src/main/java/com/huace/
  common/         统一响应体
  controller/     REST API
  dto/            数据传输对象
  entity/         数据库实体
  exception/      自定义异常及全局处理器
  repository/     JPA 持久层
  service/        业务逻辑
  tools/          Spring AI 工具

src/main/resources/
  application.yaml    后端配置
  static/
    index.html       前端入口
    favicon.ico      站点图标
    huace/
      api.js         HTTP 请求封装
      app.js         页面及交互
      ui.js          通用 UI 与 Markdown 安全渲染
      styles.css     页面样式

src/test/java/com/huace/    自动化测试
http/                      HTTP 接口调试示例
sql/schema.sql             数据库初始化脚本
```

## 本地运行

### 1. 环境准备

- JDK 17
- MySQL 8.x（需支持 CHECK 约束与 utf8mb4_0900_ai_ci 排序规则）
- 可用的 DeepSeek API Key
- IDE（推荐 IntelliJ IDEA）或 Maven Wrapper

项目配置默认连接 `localhost:3306/huace`，使用数据库账号 `huace_app`。当前 Hibernate 配置为 `ddl-auto: none`，应用启动时不会自动创建业务表。

### 2. 初始化数据库

首次部署时，使用具有建库建表权限的 MySQL 账号在 DBeaver 或其他 SQL 客户端中执行 [sql/schema.sql](sql/schema.sql)。脚本会创建 `huace` 数据库和 `consumption_records`、`monthly_budgets`、`assets` 三张业务表。

脚本依据项目实际表结构整理，保留主键、字段类型、排序规则、联合唯一约束与 CHECK 约束；不包含用户的业务数据、账号密码或 API Key。如果数据库及同名表已经存在，脚本不会覆盖它们，也不会自动迁移旧有结构。

请在本地通过 MySQL 管理账号创建或确认应用账号 `huace_app`，并赋予其对 `huace` 库所需的查询与业务读写权限。真实密码仅通过环境变量传入。

### 3. 配置环境变量

在 IDEA 的应用运行配置中设置以下变量，或通过当前终端临时设置。

| 环境变量 | 用途 |
| --- | --- |
| `HUACE_DB_PASSWORD` | MySQL 数据库密码 |
| `HUACE_AI_API_KEY` | DeepSeek 接口密钥 |

不要在代码、Git 提交或截图中写入真实密码与 API Key。

### 4. 启动应用

在 IDEA 中运行 `HuaceApplication`，或在已配置环境变量的 Windows PowerShell 中执行：

```powershell
.\mvnw.cmd spring-boot:run
```

启动后打开 [http://localhost:8080/](http://localhost:8080/)。

前端静态资源已集成在项目中，无需单独安装 Node.js 或启动前端服务器。

## 主要 API

| 请求方法 | 接口 | 功能 |
| --- | --- | --- |
| GET | /api/health | 后端服务健康检查 |
| GET / POST | /api/records | 查询或新增收支记录 |
| GET / PUT / DELETE | /api/records/{id} | 查询、修改、删除指定记录 |
| GET | /api/records/statistics/monthly | 本月收支统计 |
| GET | /api/records/statistics/categories/range | 指定日期范围分类支出统计 |
| GET | /api/budgets/statistics | 指定年月预算统计 |
| GET / POST / DELETE | /api/budgets | 查询、设置或删除指定月预算 |
| GET / POST | /api/assets | 查询或新增物品资产 |
| GET / PUT / DELETE | /api/assets/{id} | 查询、编辑、删除指定物品 |
| PATCH | /api/assets/{id}/retire | 退役物品 |
| PATCH | /api/assets/{id}/restore | 恢复物品使用状态 |
| POST | /api/ai/ask | AI 消费问答及工具调用 |

接口的完整参数及调用示例参见 `http/` 目录。前端实际请求映射集中在 `src/main/resources/static/huace/api.js`。

## 测试与验收

完成数据库及环境变量配置后，在 Windows PowerShell 中运行：

```powershell
.\mvnw.cmd clean test
```

截至 2026-12-25，后端全量测试记录为 103 通过、0 失败、0 错误。测试涵盖收支、预算、资产、消费模拟、AI 服务及接口错误响应等业务场景。

2026-12-28 已在本地完成总览展示、收支记录增删改、预算设置调整删除、资产管理退役恢复以及 AI 数据查询和模拟消费的主要功能联调。

## 当前版本的范围

V1.0 面向可信的本地个人使用，暂未实现用户注册登录、多用户数据隔离和后端多轮对话记忆，因此不宜直接对公网开放。AI 回答属于消费分析辅助信息，建议结合实际需求判断。

后续可根据使用情况完善交互、预算统计、会话管理和部署能力。
