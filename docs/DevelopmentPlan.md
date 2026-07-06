# 电商 ERP 数据自动化与飞书经营日报系统

> Codex 分阶段执行 Prompt v0.2

本套 Prompt 用于控制 Codex 按阶段生成、验证、修正和继续。每次仅执行一个阶段，确认结果后再进入下一阶段。

## 总执行原则

你后续给 Codex 的顺序建议是：

```text
阶段 0：项目文档落库
阶段 1A：前端项目骨架 + Layout
阶段 1B：通用组件 + Mock 数据
阶段 1C：首页经营看板 + 数据同步页
阶段 1D：剩余业务页面
阶段 1E：视觉统一 + 自检 + 截图优化
阶段 2：后端骨架 + 数据库
阶段 3：模拟 ERP 数据同步
阶段 4：核心业务接口
阶段 5：预警 / 日报 / 飞书 / AI 问答
阶段 6：前后端联调
阶段 7：README / 演示文档 / 作品材料
阶段 8：自检、修 Bug、优化截图效果
```

每个阶段都要让 Codex 做三件事：

```text
1. 实现本阶段功能；
2. 运行或说明如何验证；
3. 输出本阶段完成情况和下一阶段建议。
```

不要让它自动进入下一阶段。

---

# 阶段 0：项目文档落库

这个阶段的作用是：先把你已经确认的 **PRD、页面原型文档、技术方案文档** 放进项目 `docs` 目录，后续 Codex 就能稳定引用，不容易跑偏。

## Prompt 0

```text
你是一个资深全栈工程师，请先不要写业务代码。

我正在做一个程序员客栈作品展示项目，项目名称为：

《电商 ERP 数据自动化与飞书经营日报系统》

项目目标：
做一个可运行、可截图、可录制演示视频、可上传到程序员客栈作品栏的电商数据自动化 Demo，展示 ERP/API 数据同步、订单库存管理、经营日报、飞书推送和 AI 经营问答能力。

请先创建项目基础目录：

ecommerce-erp-feishu-demo
├── backend
├── frontend
├── docs
└── README.md

请在 docs 目录下创建以下文档文件：

1. docs/PRD.md
2. docs/Prototype.md
3. docs/TechnicalDesign.md
4. docs/DevelopmentPlan.md

我会把已确认的 PRD、页面原型文档、技术方案文档内容粘贴给你，你需要整理进对应 Markdown 文件中。

本阶段不要写后端代码，不要写前端代码，不要生成数据库脚本，只做项目文档和目录结构初始化。

完成后请输出：
1. 创建了哪些文件；
2. 每个文件的用途；
3. 下一阶段建议。
```

你把前面确认的 PRD、页面原型文档 v0.2、技术方案文档 v0.2 粘进去后，让它整理成项目文档。

---

# 阶段 1：前端静态原型

阶段 1 拆为 5 个可独立执行和验收的小阶段。每次只执行一个 Prompt，完成启动验证和页面检查后再进入下一小阶段。本阶段始终只修改 `frontend`，不实现后端，不连接真实接口。

```text
阶段 1A：前端项目骨架 + Layout
阶段 1B：通用组件 + Mock 数据
阶段 1C：首页经营看板 + 数据同步页
阶段 1D：剩余业务页面
阶段 1E：视觉统一 + 自检 + 截图优化
```

## 阶段 1A：前端项目骨架 + Layout

本阶段只搭建框架和页面占位，不实现完整业务页面。

### Prompt 1A

```text
请基于 docs/Prototype.md，实现前端静态原型的第一阶段：项目骨架与基础布局。

本阶段只做 frontend，不实现 backend，不连接真实后端接口。

技术栈：
Vue3 + Vite + Element Plus + ECharts + Vue Router。

目标：
先创建一个可运行的前端项目，完成整体 Layout、路由、左侧菜单、顶部栏、基础样式变量。

请创建以下结构：

frontend
├── package.json
├── index.html
└── src
    ├── main.js
    ├── router/index.js
    ├── layout/MainLayout.vue
    ├── views
    │   ├── Dashboard.vue
    │   ├── SyncLog.vue
    │   ├── OrderList.vue
    │   ├── ProductInventory.vue
    │   ├── AlertCenter.vue
    │   ├── DailyReport.vue
    │   ├── NotifyRecord.vue
    │   └── AiAsk.vue
    └── styles
        └── variables.css

页面要求：
1. 使用左侧菜单 + 顶部栏 + 主内容区布局；
2. 左侧菜单包括：首页经营看板、数据同步、订单列表、商品库存、预警中心、经营日报、飞书通知、AI 经营问答；
3. 顶部栏显示：电商 ERP 数据自动化与飞书经营日报系统、v0.1 Demo、模拟 ERP 数据环境；
4. 每个页面先放一个基础 Page 占位，不需要完整业务内容；
5. 主色 #1677ff，背景 #f5f7fa；
6. 不要做登录权限；
7. 不要接后端接口；
8. 不要实现复杂状态管理。

验收标准：
1. npm install 可以成功；
2. npm run dev 可以启动；
3. 左侧菜单可以切换 8 个页面；
4. 整体布局不空白、不报错；
5. 页面宽度适合 1440px 截图。

完成后请输出：
1. 创建和修改的文件；
2. 启动命令；
3. 页面访问地址；
4. 如何验证；
5. 下一阶段建议。

不要自动进入下一阶段。
```

## 阶段 1B：通用组件 + Mock 数据

本阶段建立组件和数据底座，避免后续页面重复实现。

### Prompt 1B

```text
请继续实现前端静态原型第二阶段：通用组件与 Mock 数据。

基于当前 frontend 项目继续开发，不要重建项目。

本阶段目标：
1. 抽象通用展示组件；
2. 准备页面需要的本地 mock 数据；
3. 为后续 8 个页面提供统一数据结构。

请新增以下文件：

src/components/PageHeader.vue
src/components/StatCard.vue
src/components/SectionCard.vue
src/components/StatusTag.vue
src/components/TrendChart.vue
src/mock/mockData.js

组件要求：

1. PageHeader
- 支持 title；
- 支持 description；
- 支持右侧 actions 插槽。

2. StatCard
- 支持 title、value、unit、trend；
- 支持 normal/success/warning/danger 类型。

3. SectionCard
- 白色卡片、圆角、轻微阴影；
- 支持 title 和默认 slot。

4. StatusTag
- 根据状态显示不同颜色；
- 支持订单状态、库存状态、预警等级、通知状态。

5. TrendChart
- 基于 ECharts；
- 支持 line 和 bar 两种类型；
- 支持 title、xAxis、seriesData。

mockData.js 中至少包含：
1. dashboardOverview
2. salesTrend
3. orderTrend
4. lowStockTop
5. latestAlerts
6. syncLogs
7. orders
8. inventories
9. alerts
10. dailyReports
11. notifyRecords
12. aiQuestions
13. aiAnswers

Mock 数据要求：
- 店铺包括天猫旗舰店、淘宝企业店、京东自营店、拼多多专营店、抖音小店、Shopify 独立站；
- 商品包括儿童保温杯、夏季短袖套装、学生书包、家用收纳盒、厨房置物架等；
- 库存中包含正常和低库存数据；
- 预警中包含库存不足、退款异常、同步失败；
- 日报内容接近真实老板日报。

视觉要求：
1. 卡片白底；
2. 圆角 10px；
3. 轻微阴影；
4. 状态标签颜色清晰；
5. 指标数字突出。

验收标准：
1. 项目能正常启动；
2. 所有组件可以被页面引用；
3. mockData.js 数据结构清晰；
4. 不出现控制台报错；
5. 不接真实后端接口。

完成后请输出：
1. 新增和修改的文件；
2. 每个组件用途；
3. Mock 数据结构说明；
4. 如何验证；
5. 下一阶段建议。

不要自动进入下一阶段。
```

## 阶段 1C：首页经营看板 + 数据同步页

首页和数据同步页是核心展示页面，本阶段优先做细。

### Prompt 1C

```text
请继续实现前端静态原型第三阶段：首页经营看板和数据同步页面。

基于当前 frontend 项目继续开发，不要重建项目。本阶段只使用 src/mock/mockData.js 中的本地 mock 数据，不接真实后端。

一、实现 Dashboard.vue

1. PageHeader
- 标题：首页经营看板
- 说明：汇总订单、退款、库存和预警数据，自动呈现今日经营情况
- 右侧按钮：同步模拟 ERP 数据、生成经营日报、刷新

2. 指标卡片区
- 今日销售额：¥36,800，较昨日 +12.5%
- 今日订单数：412 单，较昨日 +8.2%
- 今日退款额：¥2,300，退款率 6.2%
- 低库存商品：8 个，需优先处理
- 异常预警数：3 条，2 条高风险

3. 图表区
- 近 7 日销售额趋势折线图；
- 近 7 日订单量趋势柱状图。

4. 业务风险区
- Top 5 低库存商品；
- 最新异常预警。

5. 空状态
Mock 数据为空时显示：暂无经营数据，请先点击「同步模拟 ERP 数据」生成演示数据。

二、实现 SyncLog.vue

1. PageHeader
- 标题：数据同步
- 说明：模拟从 ERP / 店铺系统同步商品、订单、库存和退款数据
- 按钮：同步全部数据、同步订单、同步库存、刷新

2. 同步概览卡片
- 今日同步次数；
- 成功批次；
- 失败批次；
- 最近同步时间。

3. 同步日志表格
- 批次号；
- 同步类型；
- 状态；
- 总数；
- 成功；
- 失败；
- 耗时；
- 开始时间；
- 结束时间。

4. 状态标签
- SUCCESS：成功，绿色；
- FAILED：失败，红色；
- RUNNING：同步中，蓝色。

5. 点击「同步全部数据」
- 按钮 loading 1 秒；
- 弹出成功提示；
- 在同步日志表顶部插入一条 mock 成功记录；
- 不接真实接口。

视觉要求：
1. 首页必须适合作为程序员客栈作品封面截图；
2. 图表区域不能太空；
3. 表格字段不要过于拥挤；
4. 首页和数据同步页风格统一。

验收标准：
1. 首页所有模块展示正常；
2. ECharts 图表正常显示；
3. 数据同步页按钮交互正常；
4. 左侧菜单切换正常；
5. 页面无明显报错；
6. 适合 1440px 截图。

完成后请输出：
1. 修改了哪些文件；
2. 首页截图时应该展示哪些区域；
3. 数据同步页如何验收；
4. 暂未实现内容；
5. 下一阶段建议。

不要自动进入下一阶段。
```

## 阶段 1D：剩余业务页面

本阶段基于已有组件和 Mock 数据完成剩余 6 个业务页面。

### Prompt 1D

```text
请继续实现前端静态原型第四阶段：订单、库存、预警、日报、飞书通知、AI 经营问答页面。

基于当前 frontend 项目继续开发，不要重建项目。本阶段仍然只使用本地 mock 数据，不接真实后端接口。

一、实现 OrderList.vue
1. PageHeader：标题“订单列表”，说明“汇总展示多店铺订单数据，为经营分析和日报生成提供数据基础”；
2. 筛选区：店铺、平台、订单状态、日期范围、订单号、查询、重置；
3. 表格字段：订单号、店铺、平台、买家、订单金额、支付金额、状态、发货状态、支付时间；
4. 点击订单号打开右侧抽屉，展示订单基础信息和订单商品明细。

二、实现 ProductInventory.vue
1. PageHeader：标题“商品库存”，说明“根据当前库存、安全库存和近 7 日销量自动识别库存风险”；
2. 按钮：重新计算库存、生成库存预警、刷新；
3. 库存规则说明：
   可售库存 = 当前库存 - 锁定库存；
   低库存判断 = 可售库存 <= 安全库存；
   建议补货量 = max(近7日销量 × 2 - 可售库存, 0)；
4. 表格字段：商品编码、商品名称、仓库、当前库存、锁定库存、可售库存、安全库存、近7日销量、建议补货、状态；
5. 低库存行使用明显视觉标识，建议补货量加粗。

三、实现 AlertCenter.vue
1. PageHeader：标题“预警中心”，说明“自动识别低库存、退款异常和同步失败等经营风险”；
2. 按钮：生成预警、全部标记已读、刷新；
3. 统计卡片：高风险、中风险、低风险、待处理；
4. 表格字段：类型、等级、标题、内容、状态、创建时间、操作。

四、实现 DailyReport.vue
1. PageHeader：标题“经营日报”，说明“自动汇总销售、订单、退款、库存和异常预警，生成老板日报”；
2. 按钮：生成日报、推送飞书、复制日报；
3. 指标卡片：销售额、订单数、退款金额、低库存商品、异常预警；
4. 正文使用正式经营日报格式，包含日期、核心指标、经营摘要、风险提醒和经营建议；
5. 展示日报历史列表。

五、实现 NotifyRecord.vue
1. PageHeader：标题“飞书通知”，说明“记录经营日报、库存预警等消息的飞书推送结果”；
2. 按钮：测试飞书通知、刷新；
3. 未配置 Webhook 时提示：当前未配置飞书 Webhook，推送会生成失败记录，但不影响演示流程；
4. 表格字段：类型、渠道、标题、内容摘要、状态、失败原因、发送时间。

六、实现 AiAsk.vue
1. PageHeader：标题“AI 经营问答”，说明“基于订单、库存、退款和日报数据，支持自然语言查询经营情况”；
2. 常用问题：今天经营情况怎么样、今天哪些商品库存不足、退款金额是否异常、帮我生成今天的老板日报；
3. 输入区：文本输入框和提问按钮；
4. 回答区：展示 AI 回答文本；
5. 关联数据区：展示相关商品或经营数据表格。

交互要求：
1. 点击常用问题后自动填入问题并展示对应回答；
2. 未识别问题时返回建议问题列表；
3. 生成日报、推送飞书、生成预警等按钮使用 mock loading 和 message；
4. 所有页面保持企业级 SaaS 风格。

验收标准：
1. 6 个页面均可通过左侧菜单访问；
2. 表格、标签、按钮、卡片展示正常；
3. 订单详情抽屉可打开；
4. 日报页面适合截图；
5. AI 问答页面能体现智能体能力；
6. 不接真实后端；
7. 控制台无明显报错。

完成后请输出：
1. 修改了哪些文件；
2. 每个页面完成情况；
3. 页面截图建议；
4. 已知问题；
5. 下一阶段建议。

不要自动进入下一阶段。
```

## 阶段 1E：视觉统一 + 自检 + 截图优化

本阶段对前端静态原型进行最终收口，达到作品展示标准。

### Prompt 1E

```text
请继续执行前端静态原型第五阶段：视觉统一、自检和截图优化。

基于当前 frontend 项目继续优化，不要重建项目。

本阶段目标：
让前端静态原型达到程序员客栈作品展示截图标准。

一、视觉统一
1. 所有页面使用统一 PageHeader；
2. 所有卡片使用统一圆角、阴影、间距；
3. 所有状态标签颜色一致；
4. 所有表格高度、列宽、分页样式统一；
5. 所有按钮位置统一；
6. 页面背景统一为 #f5f7fa；
7. 主色统一为 #1677ff。

二、截图效果
1. 首页经营看板：指标卡片突出，趋势图完整，低库存 Top5 和最新预警清晰，可作为作品封面图；
2. 商品库存页：库存规则卡片清晰，低库存行明显，建议补货量突出；
3. 经营日报页：日报正文像正式老板日报，内容不拥挤，适合录视频展示；
4. AI 经营问答页：常用问题明显，回答区专业，关联数据清楚。

三、交互自检
1. 左侧菜单跳转是否正常；
2. 所有按钮点击是否有反馈；
3. loading 状态是否正常；
4. message 提示是否正常；
5. 订单详情抽屉是否正常；
6. AI 常用问题是否能展示回答；
7. 页面刷新后是否正常。

四、清理
1. 删除无用代码；
2. 删除无用依赖；
3. 修复控制台 warning；
4. 确保 npm run build 可以通过；
5. 补充 frontend/README.md，说明前端启动方式。

验收标准：
1. npm run dev 正常；
2. npm run build 正常；
3. 8 个页面均可访问；
4. 页面整体美观；
5. 适合 1440px 截图；
6. 不接后端也能完整演示前端原型。

完成后请输出：
1. 修复和优化了哪些内容；
2. 启动命令；
3. build 命令；
4. 推荐截图页面；
5. 当前仍未实现的内容；
6. 是否可以进入后端阶段。

不要自动进入下一阶段。
```

---

# 阶段 2：后端骨架 + 数据库

这个阶段开始做后端，但只做骨架、表结构、基础配置，不急着做复杂业务。

## Prompt 2

```text
请基于 docs/TechnicalDesign.md，实现 backend 后端骨架和数据库初始化。

本阶段只实现：
1. Spring Boot 后端项目；
2. MySQL 数据库配置；
3. schema.sql；
4. Entity / Mapper / Service / Controller 基础结构；
5. 通用返回对象；
6. 全局异常处理；
7. Swagger / Knife4j 接口文档配置；
8. docker-compose.yml 启动 MySQL。

技术栈：
Java 17
Spring Boot 3.x
Maven
MyBatis Plus
MySQL 8
Lombok
Hutool
Knife4j 或 Swagger

后端目录结构要求：

backend
├── pom.xml
└── src/main
    ├── java/com/demo/ecommerce
    │   ├── EcommerceApplication.java
    │   ├── common
    │   │   ├── ApiResponse.java
    │   │   ├── PageResult.java
    │   │   ├── BizException.java
    │   │   ├── ErrorCode.java
    │   │   └── GlobalExceptionHandler.java
    │   ├── config
    │   │   ├── SwaggerConfig.java
    │   │   └── FeishuProperties.java
    │   ├── controller
    │   ├── entity
    │   ├── mapper
    │   ├── service
    │   ├── service/impl
    │   ├── dto
    │   ├── vo
    │   ├── enums
    │   ├── integration
    │   └── mock
    └── resources
        ├── application.yml
        └── db/schema.sql

需要创建以下 10 张表：
1. shop
2. product
3. inventory
4. order_main
5. order_item
6. refund_order
7. alert_record
8. daily_report
9. sync_log
10. notify_record

请严格按照 docs/TechnicalDesign.md 中的表结构实现 schema.sql。

需要创建对应 Entity：
Shop
Product
Inventory
OrderMain
OrderItem
RefundOrder
AlertRecord
DailyReport
SyncLog
NotifyRecord

需要创建对应 Mapper：
ShopMapper
ProductMapper
InventoryMapper
OrderMainMapper
OrderItemMapper
RefundOrderMapper
AlertRecordMapper
DailyReportMapper
SyncLogMapper
NotifyRecordMapper

本阶段 Controller 可以先创建空壳或简单 health 接口，不需要实现复杂业务。

必须提供：
1. application.yml；
2. docker-compose.yml；
3. 统一返回 ApiResponse；
4. PageResult；
5. BizException；
6. GlobalExceptionHandler。

验收标准：
1. docker-compose up -d 可以启动 MySQL；
2. 后端可以启动；
3. 数据库表可以成功创建；
4. Swagger / Knife4j 可以访问；
5. 项目编译通过；
6. 不实现登录权限；
7. 不接真实 ERP API；
8. 不接真实飞书 Webhook；
9. 不做微服务。

完成后请输出：
1. 已创建和修改的文件；
2. 启动 MySQL 的命令；
3. 启动后端的命令；
4. Swagger 地址；
5. 数据库表是否创建成功；
6. 本阶段验收方式；
7. 下一阶段建议。

不要自动进入下一阶段。
```

---

# 阶段 3：模拟 ERP 数据同步

这个阶段实现真实可演示的数据生成能力，是整个项目的底座。

## Prompt 3

```text
请在已有 backend 基础上，实现模拟 ERP 数据同步能力。

本阶段目标：
实现 POST /api/sync/mock-all 和 GET /api/sync/logs，让系统可以生成模拟店铺、商品、订单、库存、退款数据，并记录同步日志。

需要实现的类：
1. MockDataFactory
2. MockErpSyncService
3. MockErpSyncServiceImpl
4. SyncController
5. SyncResultVO
6. SyncLogQueryDTO
7. SyncLogVO

接口要求：

1. POST /api/sync/mock-all

功能：
生成或更新模拟 ERP 数据。

数据规模：
- 店铺：5 个
- 商品：50 个
- 订单：300 条
- 库存：50 条
- 退款：20 条

生成规则：
1. 店铺包含淘宝、天猫、京东、拼多多、抖音、Shopify 等平台；
2. 商品名称要贴近电商真实场景，例如儿童保温杯、夏季短袖套装、学生书包等；
3. 订单时间分布在近 7 天；
4. 每个订单包含 1 到 3 个商品明细；
5. 订单金额随机在 50 到 800 元；
6. 库存中至少 20% 商品低于安全库存；
7. 退款金额占销售额约 5% 到 15%；
8. 每次同步生成唯一 batchNo；
9. 商品编码唯一，重复同步时更新；
10. 店铺编码唯一，重复同步时更新；
11. 订单号唯一，重复同步时跳过，不要无限重复插入同一批订单；
12. 每次同步写入 sync_log。

返回示例：
{
  "batchNo": "B202607031030001",
  "syncType": "ALL",
  "status": "SUCCESS",
  "totalCount": 425,
  "successCount": 425,
  "failedCount": 0
}

2. GET /api/sync/logs

支持分页查询同步日志。

请求参数：
- pageNo
- pageSize
- syncType
- status

返回字段：
- batchNo
- syncType
- status
- totalCount
- successCount
- failedCount
- errorMessage
- startTime
- endTime
- createdAt

业务要求：
1. 同步开始时写入 RUNNING 状态；
2. 同步成功后更新为 SUCCESS；
3. 如果出现异常，更新为 FAILED，并记录 errorMessage；
4. 即使模拟同步失败，也不能导致后端服务崩溃；
5. 同步失败场景可以先预留，不强制随机失败。

验收标准：
1. 后端启动后，调用 POST /api/sync/mock-all 可以生成数据；
2. shop 表有 5 条左右数据；
3. product 表有 50 条左右数据；
4. order_main 表有 300 条左右数据；
5. order_item 表有订单明细；
6. inventory 表有 50 条左右数据；
7. refund_order 表有 20 条左右数据；
8. sync_log 表有同步记录；
9. GET /api/sync/logs 可以查到同步记录；
10. 重复调用 mock-all 不会导致店铺和商品无限重复。

完成后请输出：
1. 修改了哪些文件；
2. 新增了哪些接口；
3. 如何用 curl 或 Swagger 验证；
4. 当前数据生成规则说明；
5. 下一阶段建议。

不要自动进入下一阶段。
```

---

# 阶段 4：核心业务接口

这个阶段实现看板、订单、商品库存等核心 API，供前端联调用。

## Prompt 4

```text
请在已有 backend 基础上，实现核心业务接口。

本阶段目标：
实现首页经营看板、订单列表、商品列表、库存列表、低库存查询和库存重算接口。

需要实现或补全以下 Controller / Service：
1. DashboardController / DashboardService
2. OrderController / OrderService
3. ProductController / ProductService
4. InventoryController / InventoryService

需要实现的接口：

一、Dashboard API

1. GET /api/dashboard/overview

返回：
- todaySalesAmount
- todayOrderCount
- todayRefundAmount
- lowStockCount
- alertCount
- salesGrowthRate
- orderGrowthRate
- refundRate

2. GET /api/dashboard/sales-trend?days=7

返回近 7 日销售额趋势。

3. GET /api/dashboard/order-trend?days=7

返回近 7 日订单数趋势。

4. GET /api/dashboard/low-stock-top

返回低库存 Top5 商品。

5. GET /api/dashboard/latest-alerts

返回最新 5 条预警。

二、Order API

1. GET /api/orders

支持分页和筛选：
- pageNo
- pageSize
- shopId
- platform
- orderStatus
- startDate
- endDate
- orderNo

返回字段：
- id
- orderNo
- shopName
- platform
- buyerNick
- totalAmount
- payAmount
- orderStatus
- deliveryStatus
- payTime
- syncBatchNo

2. GET /api/orders/{id}

返回订单详情和订单明细。

三、Product API

1. GET /api/products

支持分页查询商品。

四、Inventory API

1. GET /api/inventories

支持分页和筛选：
- pageNo
- pageSize
- productName
- warehouseName
- warningStatus

返回字段：
- productCode
- productName
- warehouseName
- stockQty
- lockedStockQty
- availableStockQty
- safeStockQty
- recent7dSales
- suggestedReplenishQty
- warningStatus

2. GET /api/inventories/low-stock

返回低库存商品。

3. POST /api/inventories/recalculate

重新计算：
- availableStockQty = stockQty - lockedStockQty
- suggestedReplenishQty = max(recent7dSales * 2 - availableStockQty, 0)
- warningStatus = LOW_STOCK or NORMAL

业务规则：
1. 今日指标按当天 pay_time 统计；
2. 近 7 日趋势按 pay_time 聚合；
3. 退款金额按 refund_time 统计；
4. 低库存判断：availableStockQty <= safeStockQty；
5. 如果没有数据，接口返回 0 或空列表，不要报错。

验收标准：
1. 先调用 /api/sync/mock-all 生成数据；
2. /api/dashboard/overview 能返回有意义的指标；
3. /api/dashboard/sales-trend 返回近 7 日销售趋势；
4. /api/orders 可以分页查看订单；
5. /api/orders/{id} 可以查看订单明细；
6. /api/inventories 可以查看库存；
7. /api/inventories/recalculate 可以更新库存状态；
8. /api/inventories/low-stock 可以返回低库存商品。

完成后请输出：
1. 修改了哪些文件；
2. 新增了哪些接口；
3. 每个接口的测试方式；
4. 是否存在已知问题；
5. 下一阶段建议。

不要自动进入下一阶段。
```

---

# 阶段 5：预警、日报、飞书、AI 问答

这个阶段把完整业务闭环补齐。

## Prompt 5

```text
请在已有 backend 基础上，实现预警、经营日报、飞书通知和 AI 经营问答能力。

本阶段目标：
跑通完整闭环：
同步数据 → 生成预警 → 生成经营日报 → 推送飞书 → AI 问答分析。

需要实现或补全：
1. AlertController / AlertService
2. ReportController / ReportService
3. NotifyController / NotifyService
4. FeishuClient
5. FeishuMessageBuilder
6. AiAskController / AiAskService
7. RuleBasedAiAskService

一、预警接口

1. POST /api/alerts/generate

生成以下预警：
- LOW_STOCK
- REFUND_ABNORMAL
- SYNC_FAIL

规则：
- LOW_STOCK：availableStockQty <= safeStockQty
- REFUND_ABNORMAL：当日退款金额 / 当日销售额 > 10%
- SYNC_FAIL：sync_log 中存在 FAILED 状态

去重要求：
重复执行时，不要生成大量重复预警。
可以按 alert_type + biz_id + status=PENDING 做简单去重。

2. GET /api/alerts

支持分页和筛选：
- pageNo
- pageSize
- alertType
- alertLevel
- status

3. POST /api/alerts/{id}/handle

将预警标记为 HANDLED。

二、经营日报接口

1. POST /api/reports/generate?date=yyyy-MM-dd

逻辑：
- 查询当天销售额
- 查询当天订单数
- 查询当天退款金额
- 查询低库存商品数量
- 查询异常预警数量
- 生成 reportSummary
- 生成 businessSuggestion
- 保存 daily_report
- 同一天日报已存在则更新

2. GET /api/reports

分页查询日报列表。

3. GET /api/reports/{id}

查询日报详情。

三、飞书推送接口

1. POST /api/reports/{id}/push-feishu

逻辑：
- 查询日报；
- 构建飞书文本消息；
- 如果 feishu.webhook 为空，不抛 500，写 notify_record，状态 FAILED，失败原因“飞书 Webhook 未配置”；
- 如果 feishu.webhook 已配置，调用飞书 Webhook；
- 推送成功后 daily_report.feishu_pushed = 1；
- 写 notify_record，状态 SUCCESS。

2. GET /api/notifies

分页查询通知记录。

3. POST /api/notifies/test-feishu

可选，用于测试飞书通知。

四、AI 经营问答接口

1. POST /api/ai/ask

请求：
{
  "question": "今天哪些商品库存不足？"
}

第一版不接真实大模型，使用规则模板。

支持问题：
- 今天经营情况怎么样？
- 今天哪些商品库存不足？
- 退款金额是否异常？
- 帮我生成今天的老板日报

意图识别：
- 包含“库存”“不足”“补货” → LOW_STOCK_ANALYSIS
- 包含“经营”“情况”“今天” → BUSINESS_OVERVIEW
- 包含“退款”“异常” → REFUND_ANALYSIS
- 包含“老板日报”“日报” → BOSS_REPORT
- 其他 → UNKNOWN

返回：
{
  "intent": "LOW_STOCK_ANALYSIS",
  "answer": "当前有 8 个低库存商品，其中儿童保温杯库存风险较高，建议优先补货。",
  "relatedData": []
}

五、飞书配置

application.yml 增加：
feishu:
  webhook: ""

验收标准：
1. 调用 /api/alerts/generate 可以生成库存预警；
2. 重复调用不会疯狂重复生成预警；
3. 调用 /api/reports/generate 可以生成日报；
4. 同一天重复生成日报时更新原记录；
5. 未配置飞书 Webhook 时，推送日报不会 500，并写入 FAILED 通知记录；
6. 配置飞书 Webhook 后，可以推送文本消息；
7. /api/notifies 可以查看通知记录；
8. /api/ai/ask 可以回答固定问题；
9. 无真实大模型 Key 时系统仍能演示。

完成后请输出：
1. 修改了哪些文件；
2. 新增了哪些接口；
3. 飞书 Webhook 如何配置；
4. AI 问答目前支持哪些问题；
5. 完整演示流程；
6. 下一阶段建议。

不要自动进入下一阶段。
```

---

# 阶段 6：前后端联调

这个阶段把第一阶段的前端 mock 数据替换成真实后端接口。

## Prompt 6

```text
请开始前后端联调。

当前项目已经有：
1. frontend 静态原型；
2. backend 后端接口；
3. MySQL 数据库；
4. 模拟 ERP 数据同步接口；
5. 看板、订单、库存、预警、日报、通知、AI 问答接口。

本阶段目标：
将 frontend 中的 mock 数据逐步替换为真实 API 调用，同时保留必要的空状态和错误提示。

需要完成：

一、前端 API 封装

在 frontend/src/api 下实现：
1. request.js
2. dashboard.js
3. sync.js
4. order.js
5. product.js
6. inventory.js
7. alert.js
8. report.js
9. notify.js
10. ai.js

后端基础地址：
默认 http://localhost:8080
可以通过 .env 配置 VITE_API_BASE_URL。

二、页面联调

1. Dashboard.vue
- 接入 /api/dashboard/overview
- 接入 /api/dashboard/sales-trend
- 接入 /api/dashboard/order-trend
- 接入 /api/dashboard/low-stock-top
- 接入 /api/dashboard/latest-alerts
- “同步模拟 ERP 数据”按钮调用 /api/sync/mock-all

2. SyncLog.vue
- 接入 /api/sync/logs
- 同步按钮调用 /api/sync/mock-all

3. OrderList.vue
- 接入 /api/orders
- 订单详情接入 /api/orders/{id}

4. ProductInventory.vue
- 接入 /api/inventories
- 接入 /api/inventories/recalculate
- 接入 /api/inventories/low-stock

5. AlertCenter.vue
- 接入 /api/alerts
- 生成预警调用 /api/alerts/generate
- 处理预警调用 /api/alerts/{id}/handle

6. DailyReport.vue
- 接入 /api/reports
- 生成日报调用 /api/reports/generate
- 推送飞书调用 /api/reports/{id}/push-feishu

7. NotifyRecord.vue
- 接入 /api/notifies

8. AiAsk.vue
- 接入 /api/ai/ask

三、错误与空状态

要求：
1. 后端未启动时页面有错误提示；
2. 无数据时提示“请先同步模拟 ERP 数据”；
3. 接口 loading 状态明显；
4. 操作成功后有 Element Plus message 提示；
5. 操作失败后有明确错误提示；
6. 不出现页面崩溃。

四、联调演示链路

需要保证下面链路跑通：

1. 启动 MySQL；
2. 启动 backend；
3. 启动 frontend；
4. 打开首页；
5. 点击同步模拟 ERP 数据；
6. 首页出现经营指标；
7. 查看订单列表；
8. 查看商品库存；
9. 点击重新计算库存；
10. 进入预警中心生成预警；
11. 进入经营日报生成日报；
12. 推送飞书；
13. 查看通知记录；
14. 进入 AI 经营问答提问。

验收标准：
1. npm run dev 能访问前端；
2. 后端接口都能正常调用；
3. 前端不再只依赖 mock 数据；
4. 页面仍然保持原型文档中的视觉效果；
5. 完整演示链路可以跑通；
6. 无飞书 Webhook 时，仍可完整演示；
7. 无大模型 Key 时，AI 问答仍可演示。

完成后请输出：
1. 修改了哪些文件；
2. 前后端启动命令；
3. 完整演示步骤；
4. 已知问题；
5. 下一阶段建议。

不要自动进入下一阶段。
```

---

# 阶段 7：README、文档、作品材料

这个阶段让 Codex 补齐工程文档，不负责程序员客栈最终营销文案。最终营销文案我再帮你优化。

## Prompt 7

```text
请为项目补齐 README 和 docs 文档。

本阶段目标：
让项目不仅能运行，还能作为程序员客栈作品展示项目被理解。

需要补充或完善：

1. README.md
2. docs/Architecture.md
3. docs/DemoGuide.md
4. docs/ScreenshotList.md
5. docs/API.md
6. docs/Deployment.md
7. docs/ExtensionPlan.md

README.md 需要包含：

1. 项目名称
2. 项目简介
3. 业务背景
4. 解决的问题
5. 技术栈
6. 功能清单
7. 项目结构
8. 启动步骤
9. MySQL 启动方式
10. 后端启动方式
11. 前端启动方式
12. 飞书 Webhook 配置方式
13. 演示流程
14. 常见问题
15. 后续扩展方向

docs/Architecture.md 需要包含：
1. 系统架构说明
2. 模块划分
3. 数据流说明
4. 飞书推送流程
5. AI 问答降级流程

docs/DemoGuide.md 需要包含完整演示脚本：
1. 打开首页
2. 同步模拟 ERP 数据
3. 查看经营看板
4. 查看订单
5. 查看库存
6. 生成预警
7. 生成经营日报
8. 推送飞书
9. 查看通知记录
10. AI 经营问答

docs/ScreenshotList.md 需要列出建议截图：
1. 首页经营看板
2. 数据同步日志
3. 订单列表
4. 商品库存
5. 预警中心
6. 经营日报
7. 飞书通知记录
8. AI 经营问答

docs/API.md 需要整理主要接口：
1. Dashboard API
2. Sync API
3. Order API
4. Inventory API
5. Alert API
6. Report API
7. Notify API
8. AI API

docs/Deployment.md 需要说明：
1. 本地部署
2. MySQL Docker Compose
3. 后端启动
4. 前端启动
5. 飞书 Webhook 配置
6. 常见启动问题

docs/ExtensionPlan.md 需要说明后续真实项目可扩展方向：
1. 聚水潭 / 旺店通 / 领星 ERP 接入
2. 淘宝 / 天猫 / Shopify 开放平台接口接入
3. Excel / CSV 导入
4. 飞书多维表格
5. AI 经营分析 Agent
6. 多角色日报
7. 竞品数据监控

验收标准：
1. README 能让别人按步骤启动项目；
2. DemoGuide 能指导录制 2 分钟视频；
3. ScreenshotList 能指导上传程序员客栈作品截图；
4. API 文档清晰；
5. 扩展方向和真实接单场景关联明确。

完成后请输出：
1. 新增和修改的文档；
2. 项目启动步骤摘要；
3. 推荐演示步骤；
4. 推荐截图清单；
5. 下一阶段建议。

不要自动进入下一阶段。
```

---

# 阶段 8：自检、修 Bug、优化截图效果

最后阶段让 Codex 做全项目自检。

## Prompt 8

```text
请对整个项目进行一次完整自检、修复和展示优化。

本阶段目标：
确保项目适合作为程序员客栈作品展示，能启动、能演示、能截图、能录视频。

请按以下顺序检查：

一、启动检查

1. docker-compose up -d 是否能启动 MySQL；
2. backend 是否能启动；
3. frontend 是否能启动；
4. 前端是否能访问后端接口；
5. Swagger / Knife4j 是否可访问。

二、核心链路检查

请检查以下链路是否能跑通：

1. 打开首页；
2. 点击同步模拟 ERP 数据；
3. 首页指标刷新；
4. 订单列表有数据；
5. 商品库存有数据；
6. 库存低于安全库存的商品有明显标识；
7. 生成预警；
8. 生成经营日报；
9. 推送飞书；
10. 通知记录有成功或失败记录；
11. AI 经营问答可以回答固定问题。

三、页面展示检查

请检查：
1. 首页是否适合作品封面截图；
2. 指标卡片是否美观；
3. 图表是否正常展示；
4. 表格是否过于拥挤；
5. 状态标签是否清晰；
6. 日报正文是否像正式经营日报；
7. AI 问答页面是否能体现智能体能力；
8. 无数据状态是否友好；
9. 后端报错时前端是否有提示。

四、代码检查

请检查：
1. 是否有明显未使用代码；
2. 是否有硬编码错误；
3. 是否有接口路径不一致；
4. 是否有字段名不一致；
5. 是否有前后端类型不匹配；
6. 是否有启动说明缺失；
7. 是否有 mock 数据残留影响联调。

五、修复要求

如果发现问题，请直接修复。

但不要新增以下功能：
1. 登录权限；
2. 多租户；
3. 微服务；
4. 真实 ERP API；
5. 真实淘宝 API；
6. 复杂大模型 Agent；
7. 支付、发货、售后完整流程。

六、最终输出

请输出：
1. 修复了哪些问题；
2. 当前项目如何启动；
3. 完整演示流程；
4. 推荐截图页面；
5. 当前仍然存在的限制；
6. 后续可扩展建议。
```

---

# 你接下来该怎么用

你现在不要一次性全部丢给 Codex。

建议你这样执行：

```text
第 1 次：Prompt 0，创建项目和文档
第 2 次：Prompt 1A，只做前端项目骨架和 Layout
第 3 次：Prompt 1B，只做通用组件和 Mock 数据
第 4 次：Prompt 1C，只做首页经营看板和数据同步页
第 5 次：Prompt 1D，只做剩余 6 个业务页面
第 6 次：Prompt 1E，只做视觉统一、自检和截图优化
第 7 次：Prompt 2，只做后端骨架和数据库
第 8 次：Prompt 3，只做模拟 ERP 数据同步
第 9 次：Prompt 4，只做核心业务接口
第 10 次：Prompt 5，只做预警、日报、飞书、AI
第 11 次：Prompt 6，做前后端联调
第 12 次：Prompt 7，补 README 和项目文档
第 13 次：Prompt 8，整体自检和展示优化
```

每次 Codex 完成后，应检查结果摘要、启动验证和验收标准，确认通过后再进入下一阶段。
