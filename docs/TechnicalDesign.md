# 电商 ERP 数据自动化与飞书经营日报系统

> 技术方案文档 v0.2｜Codex 工程实现依据

## 项目名称

```text
电商 ERP 数据自动化与飞书经营日报系统
```

## 项目定位

本项目是一个用于程序员客栈作品展示的电商数据自动化 Demo，目标是展示：

```text
ERP / 店铺数据同步能力
订单、商品、库存、退款数据建模能力
库存预警与经营日报生成能力
飞书机器人推送能力
AI 经营问答扩展能力
```

第一版不追求生产级 SaaS，而是要做成一个**可运行、可截图、可录视频、可上传作品栏、可转化真实接单需求**的 Demo。这个方向也符合你前面文档里强调的“作品突出业务价值，而不是单纯展示代码量”的要求。

---

# 一、技术架构总览

## 1.1 架构模式

采用：

```text
前后端分离
单体后端应用
MySQL 持久化
本地 Mock ERP 数据源
飞书 Webhook 通知
规则版 AI 问答降级
```

不采用：

```text
微服务
复杂权限系统
多租户 SaaS
真实 ERP API
真实淘宝 / 天猫 API
复杂 AI Agent 编排
```

---

## 1.2 总体架构图

```mermaid
flowchart LR
    A[Vue3 前端页面] --> B[Spring Boot 后端 API]
    B --> C[MySQL 数据库]
    B --> D[Mock ERP 数据生成模块]
    B --> E[经营看板统计模块]
    B --> F[库存预警模块]
    B --> G[经营日报模块]
    B --> H[飞书通知模块]
    B --> I[AI 经营问答模块]
    H --> J[飞书机器人 Webhook]
```

---

## 1.3 核心业务闭环

```text
同步模拟 ERP 数据
↓
生成店铺、商品、订单、库存、退款数据
↓
经营看板展示核心指标
↓
库存规则识别低库存商品
↓
预警中心展示风险
↓
一键生成经营日报
↓
推送到飞书群
↓
AI 问答页面支持自然语言查看经营情况
```

---

# 二、技术栈选型

## 2.1 后端技术栈

```text
Java 17
Spring Boot 3.x
Spring Web
MyBatis Plus
MySQL 8
Maven
Lombok
Hutool
Knife4j / Swagger
Jackson
```

## 2.2 前端技术栈

```text
Vue 3
Vite
Element Plus
ECharts
Axios
Vue Router
Pinia，可选
TypeScript，可选
```

第一版建议：

```text
Vue3 + JavaScript 即可
```

不要因为 TypeScript 增加实现成本。

---

## 2.3 部署与运行

```text
Docker Compose 启动 MySQL
后端本地 Maven 启动
前端 npm / pnpm 启动
```

---

# 三、项目目录结构

## 3.1 总目录

```text
ecommerce-erp-feishu-demo
├── backend
├── frontend
├── docker-compose.yml
├── README.md
└── docs
```

---

## 3.2 后端目录结构

```text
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
    │   │   ├── DashboardController.java
    │   │   ├── SyncController.java
    │   │   ├── OrderController.java
    │   │   ├── ProductController.java
    │   │   ├── InventoryController.java
    │   │   ├── AlertController.java
    │   │   ├── ReportController.java
    │   │   ├── NotifyController.java
    │   │   └── AiAskController.java
    │   ├── entity
    │   ├── mapper
    │   ├── service
    │   ├── service/impl
    │   ├── dto
    │   ├── vo
    │   ├── enums
    │   ├── integration
    │   │   ├── feishu
    │   │   │   ├── FeishuClient.java
    │   │   │   └── FeishuMessageBuilder.java
    │   │   └── ai
    │   │       └── RuleBasedAiAskService.java
    │   └── mock
    │       ├── MockDataFactory.java
    │       └── MockErpSyncService.java
    └── resources
        ├── application.yml
        ├── db/schema.sql
        └── db/data.sql
```

---

## 3.3 前端目录结构

```text
frontend
├── package.json
├── index.html
└── src
    ├── main.js
    ├── router
    │   └── index.js
    ├── api
    │   ├── request.js
    │   ├── dashboard.js
    │   ├── sync.js
    │   ├── order.js
    │   ├── product.js
    │   ├── inventory.js
    │   ├── alert.js
    │   ├── report.js
    │   ├── notify.js
    │   └── ai.js
    ├── layout
    │   └── MainLayout.vue
    ├── views
    │   ├── Dashboard.vue
    │   ├── SyncLog.vue
    │   ├── OrderList.vue
    │   ├── ProductInventory.vue
    │   ├── AlertCenter.vue
    │   ├── DailyReport.vue
    │   ├── NotifyRecord.vue
    │   └── AiAsk.vue
    ├── components
    │   ├── PageHeader.vue
    │   ├── StatCard.vue
    │   ├── SectionCard.vue
    │   ├── StatusTag.vue
    │   └── TrendChart.vue
    └── styles
        └── variables.css
```

---

# 四、数据库设计

本项目使用 10 张核心表。

```text
shop             店铺表
product          商品表
inventory        库存表
order_main       订单主表
order_item       订单明细表
refund_order     退款表
alert_record     预警记录表
daily_report     经营日报表
sync_log         同步日志表
notify_record    通知记录表
```

---

## 4.1 shop 店铺表

```sql
CREATE TABLE shop (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  shop_code VARCHAR(64) NOT NULL COMMENT '店铺编码',
  shop_name VARCHAR(128) NOT NULL COMMENT '店铺名称',
  platform VARCHAR(64) NOT NULL COMMENT 'TAOBAO/TMALL/JD/PDD/DOUYIN/SHOPIFY',
  status TINYINT DEFAULT 1 COMMENT '1启用 0停用',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_shop_code (shop_code)
) COMMENT='店铺表';
```

---

## 4.2 product 商品表

```sql
CREATE TABLE product (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_code VARCHAR(64) NOT NULL COMMENT '商品编码',
  product_name VARCHAR(255) NOT NULL COMMENT '商品名称',
  category VARCHAR(128) COMMENT '商品类目',
  cost_price DECIMAL(10,2) DEFAULT 0 COMMENT '成本价',
  sale_price DECIMAL(10,2) DEFAULT 0 COMMENT '销售价',
  status TINYINT DEFAULT 1 COMMENT '1上架 0下架',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_product_code (product_code)
) COMMENT='商品表';
```

---

## 4.3 inventory 库存表

```sql
CREATE TABLE inventory (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_id BIGINT NOT NULL COMMENT '商品ID',
  warehouse_name VARCHAR(128) NOT NULL COMMENT '仓库名称',
  stock_qty INT DEFAULT 0 COMMENT '当前库存',
  locked_stock_qty INT DEFAULT 0 COMMENT '锁定库存',
  available_stock_qty INT DEFAULT 0 COMMENT '可售库存',
  safe_stock_qty INT DEFAULT 0 COMMENT '安全库存',
  recent_7d_sales INT DEFAULT 0 COMMENT '近7日销量',
  suggested_replenish_qty INT DEFAULT 0 COMMENT '建议补货量',
  warning_status VARCHAR(32) DEFAULT 'NORMAL' COMMENT 'NORMAL/LOW_STOCK',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_product_warehouse (product_id, warehouse_name)
) COMMENT='库存表';
```

---

## 4.4 order_main 订单主表

```sql
CREATE TABLE order_main (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(64) NOT NULL COMMENT '订单编号',
  shop_id BIGINT NOT NULL COMMENT '店铺ID',
  buyer_nick VARCHAR(128) COMMENT '买家昵称，模拟数据',
  total_amount DECIMAL(10,2) DEFAULT 0 COMMENT '订单金额',
  pay_amount DECIMAL(10,2) DEFAULT 0 COMMENT '实付金额',
  order_status VARCHAR(32) COMMENT 'PAID/SHIPPED/FINISHED/CLOSED/REFUNDING',
  delivery_status VARCHAR(32) COMMENT 'WAIT_SHIP/SHIPPED/SIGNED',
  pay_time DATETIME COMMENT '支付时间',
  sync_batch_no VARCHAR(64) COMMENT '同步批次号',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_shop_id (shop_id),
  KEY idx_pay_time (pay_time)
) COMMENT='订单主表';
```

---

## 4.5 order_item 订单明细表

```sql
CREATE TABLE order_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL COMMENT '订单ID',
  product_id BIGINT NOT NULL COMMENT '商品ID',
  product_name VARCHAR(255) COMMENT '商品名称',
  quantity INT DEFAULT 1 COMMENT '购买数量',
  sale_price DECIMAL(10,2) DEFAULT 0 COMMENT '销售单价',
  cost_price DECIMAL(10,2) DEFAULT 0 COMMENT '成本价',
  total_amount DECIMAL(10,2) DEFAULT 0 COMMENT '明细金额',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_order_id (order_id),
  KEY idx_product_id (product_id)
) COMMENT='订单明细表';
```

---

## 4.6 refund_order 退款表

```sql
CREATE TABLE refund_order (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  refund_no VARCHAR(64) NOT NULL COMMENT '退款单号',
  order_no VARCHAR(64) NOT NULL COMMENT '订单编号',
  shop_id BIGINT NOT NULL COMMENT '店铺ID',
  refund_amount DECIMAL(10,2) DEFAULT 0 COMMENT '退款金额',
  refund_reason VARCHAR(255) COMMENT '退款原因',
  refund_status VARCHAR(32) COMMENT 'APPLYING/SUCCESS/CLOSED',
  refund_time DATETIME COMMENT '退款时间',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_refund_no (refund_no),
  KEY idx_order_no (order_no),
  KEY idx_refund_time (refund_time)
) COMMENT='退款表';
```

---

## 4.7 alert_record 预警记录表

```sql
CREATE TABLE alert_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  alert_type VARCHAR(64) NOT NULL COMMENT 'LOW_STOCK/REFUND_ABNORMAL/SYNC_FAIL/SALES_DROP',
  alert_level VARCHAR(32) NOT NULL COMMENT 'LOW/MIDDLE/HIGH',
  biz_id BIGINT COMMENT '关联业务ID',
  alert_title VARCHAR(255) COMMENT '预警标题',
  alert_content TEXT COMMENT '预警内容',
  status VARCHAR(32) DEFAULT 'PENDING' COMMENT 'PENDING/HANDLED/IGNORED',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_alert_type (alert_type),
  KEY idx_status (status)
) COMMENT='预警记录表';
```

---

## 4.8 daily_report 经营日报表

```sql
CREATE TABLE daily_report (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  report_date DATE NOT NULL COMMENT '日报日期',
  total_sales_amount DECIMAL(12,2) DEFAULT 0 COMMENT '销售额',
  total_order_count INT DEFAULT 0 COMMENT '订单数',
  refund_amount DECIMAL(12,2) DEFAULT 0 COMMENT '退款金额',
  low_stock_count INT DEFAULT 0 COMMENT '低库存商品数',
  abnormal_alert_count INT DEFAULT 0 COMMENT '异常预警数',
  report_summary TEXT COMMENT '经营摘要',
  business_suggestion TEXT COMMENT '经营建议',
  feishu_pushed TINYINT DEFAULT 0 COMMENT '是否已推送飞书',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_report_date (report_date)
) COMMENT='经营日报表';
```

---

## 4.9 sync_log 同步日志表

```sql
CREATE TABLE sync_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  sync_type VARCHAR(64) NOT NULL COMMENT 'ALL/SHOP/PRODUCT/ORDER/INVENTORY/REFUND',
  batch_no VARCHAR(64) NOT NULL COMMENT '同步批次号',
  status VARCHAR(32) NOT NULL COMMENT 'RUNNING/SUCCESS/FAILED',
  total_count INT DEFAULT 0 COMMENT '总数量',
  success_count INT DEFAULT 0 COMMENT '成功数量',
  failed_count INT DEFAULT 0 COMMENT '失败数量',
  error_message TEXT COMMENT '错误信息',
  start_time DATETIME COMMENT '开始时间',
  end_time DATETIME COMMENT '结束时间',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_batch_no (batch_no),
  KEY idx_sync_type (sync_type)
) COMMENT='同步日志表';
```

---

## 4.10 notify_record 通知记录表

```sql
CREATE TABLE notify_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  notify_type VARCHAR(64) NOT NULL COMMENT 'DAILY_REPORT/LOW_STOCK/SYNC_FAIL',
  channel VARCHAR(32) NOT NULL COMMENT 'FEISHU',
  title VARCHAR(255) COMMENT '通知标题',
  content TEXT COMMENT '通知内容',
  status VARCHAR(32) DEFAULT 'PENDING' COMMENT 'PENDING/SUCCESS/FAILED',
  fail_reason TEXT COMMENT '失败原因',
  sent_at DATETIME COMMENT '发送时间',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_notify_type (notify_type),
  KEY idx_status (status)
) COMMENT='通知记录表';
```

---

# 五、枚举设计

## 5.1 平台枚举 PlatformEnum

```text
TAOBAO   淘宝
TMALL    天猫
JD       京东
PDD      拼多多
DOUYIN   抖音
SHOPIFY  Shopify
```

---

## 5.2 同步类型 SyncTypeEnum

```text
ALL
SHOP
PRODUCT
ORDER
INVENTORY
REFUND
```

---

## 5.3 同步状态 SyncStatusEnum

```text
RUNNING
SUCCESS
FAILED
```

---

## 5.4 订单状态 OrderStatusEnum

```text
PAID       已支付
SHIPPED    已发货
FINISHED   已完成
CLOSED     已关闭
REFUNDING  退款中
```

---

## 5.5 发货状态 DeliveryStatusEnum

```text
WAIT_SHIP  待发货
SHIPPED    已发货
SIGNED     已签收
```

---

## 5.6 预警类型 AlertTypeEnum

```text
LOW_STOCK         低库存
REFUND_ABNORMAL   退款异常
SYNC_FAIL         同步失败
SALES_DROP        销售下降，预留
```

---

## 5.7 预警等级 AlertLevelEnum

```text
LOW
MIDDLE
HIGH
```

---

## 5.8 通知状态 NotifyStatusEnum

```text
PENDING
SUCCESS
FAILED
```

---

# 六、核心接口设计

## 6.1 通用返回格式

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

分页返回格式：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "records": [],
    "total": 100,
    "pageNo": 1,
    "pageSize": 10
  }
}
```

---

# 6.2 Dashboard API

## GET /api/dashboard/overview

用途：获取首页经营概览。

返回字段：

```json
{
  "todaySalesAmount": 36800.00,
  "todayOrderCount": 412,
  "todayRefundAmount": 2300.00,
  "lowStockCount": 8,
  "alertCount": 3,
  "salesGrowthRate": 12.5,
  "orderGrowthRate": 8.2,
  "refundRate": 6.2
}
```

---

## GET /api/dashboard/sales-trend?days=7

返回：

```json
[
  {
    "date": "2026-07-01",
    "salesAmount": 32000.00
  }
]
```

---

## GET /api/dashboard/order-trend?days=7

返回：

```json
[
  {
    "date": "2026-07-01",
    "orderCount": 280
  }
]
```

---

## GET /api/dashboard/low-stock-top

返回 Top5 低库存商品。

```json
[
  {
    "productName": "儿童保温杯",
    "availableStockQty": 15,
    "safeStockQty": 30,
    "suggestedReplenishQty": 145
  }
]
```

---

## GET /api/dashboard/latest-alerts

返回最新 5 条预警。

```json
[
  {
    "alertType": "LOW_STOCK",
    "alertLevel": "HIGH",
    "alertTitle": "儿童保温杯库存不足",
    "createdAt": "2026-07-03 10:30:00"
  }
]
```

---

# 6.3 Sync API

## POST /api/sync/mock-all

用途：同步全部模拟 ERP 数据。

返回：

```json
{
  "batchNo": "B202607031030001",
  "syncType": "ALL",
  "status": "SUCCESS",
  "totalCount": 425,
  "successCount": 425,
  "failedCount": 0
}
```

业务要求：

```text
生成或更新 5 个店铺
生成或更新 50 个商品
生成 300 条订单
生成 50 条库存
生成 20 条退款
写入 sync_log
```

---

## GET /api/sync/logs

查询同步日志。

请求参数：

```text
pageNo
pageSize
syncType
status
```

---

# 6.4 Order API

## GET /api/orders

请求参数：

```text
pageNo
pageSize
shopId
platform
orderStatus
startDate
endDate
orderNo
```

返回字段：

```json
{
  "id": 1,
  "orderNo": "T202607030001",
  "shopName": "天猫旗舰店",
  "platform": "TMALL",
  "buyerNick": "user001",
  "totalAmount": 299.00,
  "payAmount": 299.00,
  "orderStatus": "PAID",
  "deliveryStatus": "SHIPPED",
  "payTime": "2026-07-03 09:30:00",
  "syncBatchNo": "B202607031030001"
}
```

---

## GET /api/orders/{id}

返回订单详情，包含订单主信息和订单明细。

---

# 6.5 Product / Inventory API

## GET /api/products

商品分页列表。

---

## GET /api/inventories

库存分页列表。

请求参数：

```text
pageNo
pageSize
productName
warehouseName
warningStatus
```

返回字段：

```json
{
  "id": 1,
  "productCode": "P001",
  "productName": "儿童保温杯",
  "warehouseName": "杭州仓",
  "stockQty": 20,
  "lockedStockQty": 5,
  "availableStockQty": 15,
  "safeStockQty": 30,
  "recent7dSales": 80,
  "suggestedReplenishQty": 145,
  "warningStatus": "LOW_STOCK"
}
```

---

## GET /api/inventories/low-stock

返回低库存商品列表。

---

## POST /api/inventories/recalculate

重新计算：

```text
可售库存
建议补货量
库存预警状态
```

---

# 6.6 Alert API

## POST /api/alerts/generate

用途：根据规则生成预警。

生成类型：

```text
LOW_STOCK
REFUND_ABNORMAL
SYNC_FAIL
```

要求：

```text
重复执行时避免生成大量重复预警
可以按 alert_type + biz_id + status=PENDING 做简单去重
```

---

## GET /api/alerts

请求参数：

```text
pageNo
pageSize
alertType
alertLevel
status
```

---

## POST /api/alerts/{id}/handle

用途：标记预警为已处理。

---

# 6.7 Report API

## POST /api/reports/generate?date=yyyy-MM-dd

用途：生成指定日期经营日报。

业务逻辑：

```text
查询当天销售额
查询当天订单数
查询当天退款金额
查询低库存商品数量
查询异常预警数量
生成经营摘要
生成经营建议
保存 daily_report
如果同一天日报已存在，则更新
```

返回：

```json
{
  "id": 1,
  "reportDate": "2026-07-03",
  "totalSalesAmount": 36800.00,
  "totalOrderCount": 412,
  "refundAmount": 2300.00,
  "lowStockCount": 8,
  "abnormalAlertCount": 3,
  "reportSummary": "今日整体销售表现稳定，订单量较昨日略有增长。",
  "businessSuggestion": "建议优先补货高周转低库存商品，并关注退款金额较高的商品。",
  "feishuPushed": 0
}
```

---

## GET /api/reports

查询日报列表。

---

## GET /api/reports/{id}

查询日报详情。

---

## POST /api/reports/{id}/push-feishu

推送日报到飞书。

要求：

```text
未配置 Webhook 时，不抛系统异常
写 notify_record，状态 FAILED
已配置 Webhook 时调用飞书接口
推送成功后 daily_report.feishu_pushed = 1
写 notify_record，状态 SUCCESS
```

---

# 6.8 Notify API

## GET /api/notifies

通知记录分页列表。

请求参数：

```text
pageNo
pageSize
notifyType
status
```

---

## POST /api/notifies/test-feishu

可选接口，用于测试飞书 Webhook。

---

# 6.9 AI Ask API

## POST /api/ai/ask

请求：

```json
{
  "question": "今天哪些商品库存不足？"
}
```

返回：

```json
{
  "intent": "LOW_STOCK_ANALYSIS",
  "answer": "当前有 8 个低库存商品，其中儿童保温杯、夏季短袖套装库存风险较高，建议优先补货。",
  "relatedData": []
}
```

第一版支持固定问题：

```text
今天经营情况怎么样？
今天哪些商品库存不足？
退款金额是否异常？
帮我生成今天的老板日报
```

---

# 七、核心业务规则

## 7.1 模拟 ERP 同步规则

### 数据规模

```text
店铺：5 个
商品：50 个
订单：300 条
库存：50 条
退款：20 条
```

### 生成规则

```text
订单时间分布在近 7 天
订单金额随机在 50 ~ 800 元
每个订单包含 1 ~ 3 个商品
库存中至少 20% 商品低于安全库存
退款金额占销售额约 5% ~ 15%
商品和店铺重复同步时更新
订单号重复时跳过
每次同步生成唯一 batchNo
```

---

## 7.2 库存规则

```text
可售库存 = 当前库存 - 锁定库存
```

```text
低库存判断 = 可售库存 <= 安全库存
```

```text
建议补货量 = max(近7日销量 × 2 - 可售库存, 0)
```

风险等级：

```text
可售库存 <= 安全库存 * 0.5 ：HIGH
可售库存 <= 安全库存 ：MIDDLE
其他：NORMAL
```

---

## 7.3 退款异常规则

```text
退款率 = 当日退款金额 / 当日销售额
```

```text
退款率 > 10%：生成 REFUND_ABNORMAL 预警
```

---

## 7.4 同步失败预警规则

如果同步日志中存在 FAILED 状态，生成：

```text
alert_type = SYNC_FAIL
alert_level = HIGH
biz_id = sync_log.id
```

---

## 7.5 日报生成规则

日报摘要模板：

```text
今日销售额为 {salesAmount} 元，订单数 {orderCount} 单，退款金额 {refundAmount} 元。
当前低库存商品 {lowStockCount} 个，异常预警 {alertCount} 条。
```

经营建议模板：

```text
1. 优先处理高周转低库存商品；
2. 关注退款金额较高的商品；
3. 检查同步失败记录，确保数据同步完整；
4. 可将日报推送到飞书，减少人工统计成本。
```

---

# 八、Service 设计

## 8.1 MockErpSyncService

职责：

```text
生成模拟店铺
生成模拟商品
生成模拟订单
生成模拟库存
生成模拟退款
写入同步日志
处理重复数据
返回同步结果
```

核心方法：

```java
SyncResultVO syncMockAll();

void syncShops(String batchNo);

void syncProducts(String batchNo);

void syncOrders(String batchNo);

void syncInventories(String batchNo);

void syncRefunds(String batchNo);
```

---

## 8.2 DashboardService

职责：

```text
统计首页指标
统计销售趋势
统计订单趋势
查询低库存 Top5
查询最新预警
```

核心方法：

```java
DashboardOverviewVO getOverview();

List<SalesTrendVO> getSalesTrend(Integer days);

List<OrderTrendVO> getOrderTrend(Integer days);

List<LowStockVO> getLowStockTop();

List<LatestAlertVO> getLatestAlerts();
```

---

## 8.3 InventoryService

职责：

```text
库存列表查询
低库存查询
重新计算可售库存
重新计算建议补货量
更新库存预警状态
```

核心方法：

```java
PageResult<InventoryVO> pageInventories(InventoryQueryDTO query);

List<InventoryVO> listLowStock();

void recalculateInventory();
```

---

## 8.4 AlertService

职责：

```text
生成库存预警
生成退款异常预警
生成同步失败预警
查询预警列表
标记已处理
```

核心方法：

```java
void generateAlerts();

void generateLowStockAlerts();

void generateRefundAbnormalAlert();

void generateSyncFailAlerts();

void handleAlert(Long id);
```

---

## 8.5 ReportService

职责：

```text
生成经营日报
查询日报列表
查询日报详情
构建飞书推送文本
更新飞书推送状态
```

核心方法：

```java
DailyReportVO generateReport(LocalDate date);

PageResult<DailyReportVO> pageReports(ReportQueryDTO query);

DailyReportVO getReportDetail(Long id);

String buildReportText(DailyReport report);

void markFeishuPushed(Long reportId);
```

---

## 8.6 NotifyService

职责：

```text
推送飞书
记录通知结果
查询通知记录
```

核心方法：

```java
NotifyResultVO pushReportToFeishu(Long reportId);

void saveNotifySuccess(String title, String content);

void saveNotifyFailed(String title, String content, String failReason);
```

---

## 8.7 AiAskService

职责：

```text
识别用户问题意图
查询相关数据
生成模板回答
返回关联数据
```

核心方法：

```java
AiAskResponseVO ask(AiAskRequestDTO request);

String detectIntent(String question);

AiAskResponseVO answerLowStock();

AiAskResponseVO answerOverview();

AiAskResponseVO answerRefundAbnormal();

AiAskResponseVO answerBossReport();
```

---

# 九、飞书集成设计

## 9.1 配置

```yaml
feishu:
  webhook: ""
```

---

## 9.2 FeishuClient

职责：

```text
封装飞书 Webhook 调用
隐藏 HTTP 调用细节
返回成功或失败结果
```

伪代码：

```java
public boolean sendTextMessage(String content) {
    if (webhook is blank) {
        throw new BizException("飞书 Webhook 未配置");
    }

    POST webhook:
    {
      "msg_type": "text",
      "content": {
        "text": content
      }
    }
}
```

注意：

```text
FeishuClient 可以抛异常
NotifyService 必须捕获异常并写 notify_record
不能让飞书失败影响日报生成
```

---

# 十、AI 问答降级设计

## 10.1 第一版不接真实大模型

原因：

```text
避免依赖 API Key
避免大模型调用失败影响 Demo
方便本地演示
```

---

## 10.2 意图识别规则

```text
包含「库存」「不足」「补货」 → LOW_STOCK_ANALYSIS
包含「经营」「情况」「今天」 → BUSINESS_OVERVIEW
包含「退款」「异常」 → REFUND_ANALYSIS
包含「老板日报」「日报」 → BOSS_REPORT
否则 → UNKNOWN
```

---

## 10.3 未识别问题返回

```text
暂不支持该问题。你可以尝试：
1. 今天经营情况怎么样？
2. 今天哪些商品库存不足？
3. 退款金额是否异常？
4. 帮我生成今天的老板日报。
```

---

# 十一、异常处理设计

## 11.1 统一错误码

```text
0       success
400     参数错误
404     数据不存在
500     系统异常
10001   请先同步模拟数据
10002   请先生成经营日报
10003   飞书 Webhook 未配置
10004   AI 问题暂不支持
```

---

## 11.2 统一异常返回

```json
{
  "code": 10002,
  "message": "请先生成经营日报",
  "data": null
}
```

---

## 11.3 特殊异常处理

| 场景             | 处理                         |
| -------------- | -------------------------- |
| 无数据生成日报        | 返回“请先同步模拟数据”               |
| 日报不存在推送飞书      | 返回“请先生成经营日报”               |
| 飞书 Webhook 未配置 | 通知记录标记 FAILED              |
| 同步失败           | 写 sync_log，生成 SYNC_FAIL 预警 |
| AI 问题未识别       | 返回建议问题列表                   |

---

# 十二、配置文件设计

## application.yml

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ecommerce_demo?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver

  sql:
    init:
      mode: always
      schema-locations: classpath:db/schema.sql

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      id-type: auto

feishu:
  webhook: ""

springdoc:
  swagger-ui:
    path: /swagger-ui.html
```

---

# 十三、docker-compose.yml

```yaml
version: "3.8"

services:
  mysql:
    image: mysql:8.0
    container_name: ecommerce-demo-mysql
    restart: always
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: ecommerce_demo
      TZ: Asia/Shanghai
    ports:
      - "3306:3306"
    command:
      --default-authentication-plugin=mysql_native_password
      --character-set-server=utf8mb4
      --collation-server=utf8mb4_unicode_ci
```

---

# 十四、开发边界与约束

Codex 实现时必须遵守：

```text
1. 不做登录权限。
2. 不做用户管理。
3. 不做角色权限。
4. 不做微服务。
5. 不接真实 ERP API。
6. 不接真实淘宝 / 天猫 API。
7. 不做复杂多租户。
8. 不做复杂 Agent 编排。
9. AI 问答必须支持无 API Key 运行。
10. 飞书 Webhook 未配置时系统仍可完整演示。
11. 所有页面优先满足截图展示。
12. README 必须写清楚启动步骤。
```

---

# 十五、后端实现验收标准

## 15.1 基础启动验收

```text
后端可以启动
MySQL 可以启动
schema.sql 可以创建表
Swagger / Knife4j 可以访问
接口统一返回 ApiResponse
```

---

## 15.2 数据同步验收

```text
POST /api/sync/mock-all 可以生成数据
shop 有 5 条左右
product 有 50 条左右
order_main 有 300 条左右
inventory 有 50 条左右
refund_order 有 20 条左右
sync_log 有同步记录
重复执行不会导致商品和店铺无限重复
```

---

## 15.3 看板验收

```text
GET /api/dashboard/overview 返回核心指标
GET /api/dashboard/sales-trend 返回近 7 日销售额
GET /api/dashboard/order-trend 返回近 7 日订单数
GET /api/dashboard/low-stock-top 返回低库存商品
GET /api/dashboard/latest-alerts 返回最新预警
```

---

## 15.4 库存预警验收

```text
POST /api/inventories/recalculate 可以重算库存状态
GET /api/inventories/low-stock 可以返回低库存商品
POST /api/alerts/generate 可以生成库存预警
重复生成不会产生大量重复预警
```

---

## 15.5 日报验收

```text
POST /api/reports/generate 可以生成日报
同一天重复生成时更新原日报
日报包含摘要和经营建议
GET /api/reports 可以查看日报列表
GET /api/reports/{id} 可以查看详情
```

---

## 15.6 飞书验收

```text
未配置 webhook 时，推送接口不报 500
notify_record 写入 FAILED
失败原因为飞书 Webhook 未配置

配置 webhook 时，能发送文本消息
notify_record 写入 SUCCESS
daily_report.feishu_pushed 更新为 1
```

---

## 15.7 AI 问答验收

```text
POST /api/ai/ask 支持固定问题
库存问题能返回低库存商品
经营问题能返回 dashboard 总结
退款问题能返回退款率分析
老板日报问题能返回日报摘要
未知问题返回建议问题列表
```

---

# 十六、技术方案文档结论

这份技术方案的核心目标是：

```text
让 Codex 能按工程结构实现代码；
让后端、前端、数据库、接口边界清晰；
让系统保持展示型 Demo 的轻量边界；
让后续真实客户项目可以平滑扩展到 ERP/API 对接、自动报表、飞书推送和 AI Agent。
```

