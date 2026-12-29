# 花策 V1.0 · 前端接入

前端采用 HTML、CSS 和原生 JavaScript ES Modules，资源位于 `src/main/resources/static/`。Spring Boot 同源提供页面和 API，可以随应用一起启动，无需额外安装 Node.js 或配置跨域。

## 安装与运行

1. 按 [README 的本地运行说明](README.md#本地运行) 初始化数据库并配置环境变量。
2. 在 IDEA 中启动 `HuaceApplication`，或运行 README 中的 Maven Wrapper 命令。
3. 在浏览器打开 `http://127.0.0.1:8080/`。

注意：当前后端没有登录、权限校验及多用户数据隔离，第一版只适合在可信的本地环境运行，勿直接暴露到公网。

## 页面与真实接口

| 页面 | 主要功能 | 接口 |
| --- | --- | --- |
| 总览 | 按月看收支、支出分类、预算执行、最新收支 | /api/records/statistics/range、/api/records/statistics/categories/range、/api/budgets/statistics、/api/records |
| 收支记录 | 先填金额，选择收支类型和分类，备注可选；查询、分页、增删改 | /api/records |
| 月度预算 | 选择月份；设置、调整、删除及查看预算执行 | /api/budgets |
| 物品资产 | 新增、编辑、分页、分类和退役筛选、退役与恢复、删除 | /api/assets |
| AI 消费助手 | 以问题调用已有 AI 接口；安全渲染回答、显示后端异常提示 | /api/ai/ask |

分类筛选按完整类别名称查询。物品的分类筛选与退役筛选是后端已有的不同接口。AI 请求为独立问答，前端本页显示的历史不传给模型；刷新后问答显示记录清空。消费模拟通过 AI 工具调用完成，未虚构独立计算接口。

AI 数据传输范围和对外部署条件见 [README](README.md#ai-数据隐私)。使用合成数据验证页面，公开截图前检查收支、预算、资产备注和设备信息。
