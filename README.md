# 花策 Huace

个人消费管理与 AI 消费决策助手

花策面向个人日常收支、月度预算和耐用品资产管理，将实际业务数据与大模型工具调用结合，帮助用户理解消费情况，并在购买前评估一笔计划支出对收支与预算的影响。

**项目仓库：** [Gitee](https://gitee.com/RuanYuZhao/huace-consumption-assistant) | [GitHub](https://github.com/LianMaMoZun/huace-consumption-assistant)

## 功能概览

| 模块 | 已实现功能 |
| --- | --- |
| 总览 | 按月展示收入、支出、收支结余、支出分类及预算执行情况 |
| 收支记录 | 收入与支出新增、修改、删除、分类筛选、分页及按时间范围统计 |
| 月度预算 | 按月份设置、调整和删除预算，计算剩余额度、使用率与超支状态 |
| 物品资产 | 管理购买信息、持有天数及日均成本，支持分类查询、退役和恢复使用 |
| AI 消费助手 | 查询真实收支、预算、资产数据，模拟消费并提供分析建议 |

桌面端采用深色工作台布局，移动端使用适配后的导航和页面布局。前端由 Spring Boot 同源提供，直接调用项目 REST API。

## 项目展示

### 总览工作台

![花策总览工作台](docs/screenshots/overview.png)

### 月度预算管理

![花策月度预算管理](docs/screenshots/budget.png)

### 物品资产管理

![花策物品资产管理](docs/screenshots/assets.png)

### AI 消费决策助手

![花策AI消费决策助手](docs/screenshots/ai.png)

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 4.1.4、Spring MVC |
| 持久层 | Spring Data JPA、Hibernate、MySQL |
| AI 应用 | Spring AI 2.0.4、DeepSeek、Tool Calling |
| 前端 | HTML、CSS、原生 JavaScript（ES Modules） |
| 校验与测试 | Jakarta Bean Validation、JUnit、Mockito、MockMvc |
| 构建及版本管理 | Maven Wrapper、Git、Gitee、GitHub |

## 设计与实现

### 系统架构

```text
        Web 前端（HTML / CSS / JavaScript）
                         |
                      REST API
                         |
                    Controller
                         |
          +--------------+--------------+
          |                             |
     业务 Service                   AI Service
          |                             |
      Repository                     Spring AI
          |                             |
        MySQL                     DeepSeek API
                                        |
                                   Tool Calling
                                        |
                            业务数据查询与消费模拟
```

项目采用前后端逻辑分离、同源部署的方式。Spring Boot 提供 REST API 和静态资源，业务模块采用分层架构，AI 模块通过 Spring AI 工具调用获取业务数据并完成消费分析。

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

### AI 数据隐私

使用 AI 问答时，后端会把本次问题发送给 DeepSeek API。若模型调用工具，相关结果也会提交给模型，可能包括当月收入与支出汇总、分类支出、预算金额及剩余额度、消费模拟结果，以及物品名称、价格、日期和备注。前端问答历史仅保留在当前页面，每次请求单独处理。

演示时请使用合成数据。避免在问题、物品名称和备注中填写姓名、账号、付款凭据或其他敏感信息。API Key 仅在后端使用。DeepSeek 对请求数据的处理受其 [开放平台隐私政策](https://cdn.deepseek.com/policies/zh-CN/deepseek-open-platform-privacy-policy.html) 和适用服务协议约束。正式对外提供服务前，应增加数据最小化、用户告知、权限控制和调用配额。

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
- MySQL 8.0.16 或更新版本（需支持 CHECK 约束与 `utf8mb4_0900_ai_ci` 排序规则）
- 可用的 DeepSeek API Key
- IDE（推荐 IntelliJ IDEA）或 Maven Wrapper

项目配置默认连接 `localhost:3306/huace`，使用数据库账号 `huace_app`。当前 Hibernate 配置为 `ddl-auto: none`，应用启动时不会自动创建业务表。

### 2. 初始化数据库

首次部署时，使用具有建库建表权限的 MySQL 账号在 DBeaver 或其他 SQL 客户端中执行 [sql/schema.sql](sql/schema.sql)。脚本会创建 `huace` 数据库和 `consumption_records`、`monthly_budgets`、`assets` 三张业务表。

脚本依据项目实际表结构整理，保留主键、字段类型、排序规则、联合唯一约束与 CHECK 约束；不包含用户的业务数据、账号密码或 API Key。如果数据库及同名表已经存在，脚本不会覆盖它们，也不会自动迁移旧有结构。

请在本地通过 MySQL 管理账号创建或确认应用账号 `huace_app`，并赋予其对 `huace` 库所需的查询与业务读写权限。真实密码仅通过环境变量传入。

### 3. 配置环境变量

| 环境变量 | 用途 |
| --- | --- |
| `HUACE_DB_PASSWORD` | 必填，应用专用 MySQL 账号的密码 |
| `HUACE_AI_API_KEY` | 必填，DeepSeek API Key，仅由后端读取 |
| `HUACE_SERVER_ADDRESS` | 可选，应用监听地址，默认 `127.0.0.1` |

如果数据库使用其他地址或账号，可通过 Spring Boot 环境变量 `SPRING_DATASOURCE_URL` 和 `SPRING_DATASOURCE_USERNAME` 覆盖本地默认值。使用应用专用账号，为其授予 `huace` 库必要的读写权限。

**Windows PowerShell 临时配置**

在启动应用的同一个 PowerShell 窗口执行下列命令。输入过程会遮蔽凭据，值只进入当前进程及其子进程的环境。

```powershell
$env:HUACE_DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host '数据库密码' -AsSecureString)).Password
$env:HUACE_AI_API_KEY = [System.Net.NetworkCredential]::new('', (Read-Host 'DeepSeek API Key' -AsSecureString)).Password
```

**IntelliJ IDEA 本地配置**

1. 复制项目根目录下的 `.env.example` 文件，并将副本命名为 `.env.local`。
2. 在 `.env.local` 中填写本机的 MySQL 数据库密码和 DeepSeek API Key。
3. 在 IDEA 中打开 `Run → Edit Configurations`，选择或创建 `HuaceApplication` 运行配置。
4. 在 `Environment variables` 中通过文件选择器加载 `.env.local`，不要重复填写内联凭据，并保持 `Store as project file` 未勾选。
5. 运行 `HuaceApplication`，确认应用启动成功。

`.env.local` 为本地明文配置文件，已通过 `.gitignore` 排除，不应提交至远程仓库或放入公开发布包。如果 IDEA 不支持加载环境文件，可使用上述 PowerShell 临时配置方式。

请勿在源码、Git 提交、日志、HTTP 示例或截图中写入真实密码和 API Key。

### 4. 启动应用

在 IDEA 中运行 `HuaceApplication`，或在已配置环境变量的 Windows PowerShell 中执行：

```powershell
.\mvnw.cmd spring-boot:run
```

启动后访问 [http://127.0.0.1:8080/](http://127.0.0.1:8080/)。

应用默认监听本机环回地址。在受控开发环境中，可通过 `HUACE_SERVER_ADDRESS` 显式指定其他地址。该设置只调整监听范围，不提供身份认证或权限控制。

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

HTTP 示例中的金额、物品、预算、交易备注和 AI 问题均为虚构测试数据。含写入或删除操作的请求请在独立的本地测试库执行。

## 测试与验收

### 最新验证结果（2026-12-29）

| 验证项目 | 验证结果 |
| --- | --- |
| Maven 项目构建 | 成功 |
| 自动化测试 | 103 项通过，0 失败、0 错误、0 跳过 |
| MySQL 集成验证 | 通过 |
| 主要业务接口验证 | 通过 |
| AI 模拟服务及 Tool Calling | 通过 |
| 已知依赖漏洞复扫（OSV） | 174 个依赖坐标，0 项匹配 |

集成测试采用独立 MySQL 环境、合成业务数据和本地 AI 模拟服务，不使用真实个人财务数据或付费 AI API。漏洞扫描结果仅代表本次检测范围。

在独立的测试数据库上初始化表结构，并通过 `SPRING_DATASOURCE_URL`、`SPRING_DATASOURCE_USERNAME` 和 `HUACE_DB_PASSWORD` 指向该数据库后，在 Windows PowerShell 中运行：
```
.\mvnw.cmd clean test
```

测试涵盖收支、预算、资产、消费模拟、AI 服务和接口错误响应。Spring 上下文测试会初始化数据库连接。AI 行为测试使用 Mock，可为测试进程设置占位的 `HUACE_AI_API_KEY`。

2026-12-28 已在本地完成总览展示、收支记录增删改、预算设置调整删除、资产管理退役恢复以及 AI 数据查询和模拟消费的主要功能联调。

## 当前版本的范围

V1.0 面向可信的本地个人使用。当前业务 API 缺少身份认证与权限校验，所有请求访问同一套业务数据。对外提供真实用户服务前，必须完成身份认证、按用户授权与数据隔离，并配置 HTTPS、请求限流和 AI 隐私控制。面试或项目展示请使用合成数据。

后续可根据使用情况完善交互、预算统计、会话管理和部署能力。

## 许可证

Copyright (c) 2026 阮予昭 (LianMaMoZun)

花策原创部分采用 GNU Affero General Public License 第 3 版，SPDX 标识为 `AGPL-3.0-only`。授权适用第 3 版，协议正文见 [LICENSE](LICENSE)。AGPL 允许商业使用。对通过网络与修改版交互的用户，应按协议第 13 条提供相应源码。

仓库中的 Maven Wrapper 3.3.4 脚本遵循 Apache License 2.0，随附上游 [LICENSE](third-party/maven-wrapper/LICENSE) 和 [NOTICE](third-party/maven-wrapper/NOTICE)。通过 Maven 取得的第三方依赖各自适用其上游许可。发布包含依赖的 JAR 或容器镜像时，需按实际组成保留相关许可、通知和适用的源码提供方式。

前端由 ChatGPT 协助制作。站点图标 `favicon.ico` 和 `huace/ui.js` 中的内联 SVG 随前端一同纳入版本管理。项目作者确认未另行下载第三方图标或素材。前端使用本地静态资源和系统字体。
