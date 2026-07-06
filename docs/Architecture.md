# 系统架构说明

## 1. 总体架构

系统采用前后端分离的单体架构，优先保证 Demo 易启动、易理解、易交付。前端只通过 REST API 访问后端；后端统一完成业务计算、数据持久化和外部集成。

```mermaid
flowchart LR
    U["运营/老板"] --> F["Vue 3 前端"]
    F -->|"REST JSON"| B["Spring Boot 后端"]
    B --> S["模拟 ERP 同步模块"]
    B --> D["经营分析与日报模块"]
    B --> A["预警与 AI 问答模块"]
    S --> M[("MySQL 8")]
    D --> M
    A --> M
    D -->|"Webhook"| FS["飞书机器人"]
    A -. "后续扩展" .-> L["大模型/Agent"]
```

当前版本不引入微服务、消息中间件和复杂权限系统，适合本地作品演示及中小型项目原型验证。

## 2. 模块划分

### 前端

| 模块 | 作用 |
| --- | --- |
| `src/api` | Axios 实例、统一响应解包、业务 API 封装 |
| `src/views` | 看板、同步、订单、库存、预警、日报、通知、AI 问答 |
| `src/components` | 页面标题、指标卡、区块卡、状态标签、趋势图 |
| `src/router` | 8 个业务页面路由 |
| `src/styles` | 主题色、背景、卡片和表格公共样式 |

### 后端

| 模块 | 作用 |
| --- | --- |
| `controller` | REST 接口、参数校验和统一返回 |
| `service` / `service.impl` | 同步、统计、预警、日报、通知和问答业务逻辑 |
| `mapper` / `entity` | MyBatis Plus 数据访问和 10 张业务表映射 |
| `mock` | 模拟店铺、商品、订单、库存和退款数据生成 |
| `integration/feishu` | 飞书文本消息构建与 Webhook 调用 |
| `common` | `ApiResponse`、分页对象、异常和错误码 |

### 数据库

核心表包括：`shop`、`product`、`inventory`、`order_main`、`order_item`、`refund_order`、`alert_record`、`daily_report`、`sync_log`、`notify_record`。

## 3. 核心数据流

```mermaid
sequenceDiagram
    participant User as 用户
    participant Web as 前端
    participant API as 后端
    participant DB as MySQL
    User->>Web: 点击同步模拟 ERP 数据
    Web->>API: POST /api/sync/mock-all
    API->>DB: Upsert 店铺/商品/库存
    API->>DB: Insert 订单/明细/退款
    API->>DB: 更新 sync_log
    API-->>Web: 返回同步批次结果
    Web->>API: 请求看板、订单、库存接口
    API->>DB: 聚合与分页查询
    API-->>Web: 返回实时经营数据
```

关键规则：

- 店铺编码和商品编码唯一，重复同步时更新；
- 订单号唯一，避免同一订单重复写入；
- 可售库存 = 当前库存 - 锁定库存；
- 低库存 = 可售库存 ≤ 安全库存；
- 建议补货量 = `max(近 7 日销量 × 2 - 可售库存, 0)`。

## 4. 飞书推送流程

```mermaid
flowchart TD
    R["选择经营日报"] --> B["构建飞书文本消息"]
    B --> C{"Webhook 已配置?"}
    C -->|"否"| F["写入 FAILED 通知记录"]
    C -->|"是"| W["调用飞书 Webhook"]
    W --> OK{"飞书返回成功?"}
    OK -->|"是"| S["标记日报已推送并写 SUCCESS 记录"]
    OK -->|"否"| F2["保留失败原因并写 FAILED 记录"]
    F --> E["接口正常返回，不抛 500"]
    F2 --> E
```

Webhook 未配置属于可演示的业务失败，不影响系统继续使用。

## 5. AI 问答降级流程

第一版不依赖真实大模型，通过关键词识别意图，并调用现有业务服务形成有数据依据的回答。

```mermaid
flowchart TD
    Q["用户经营问题"] --> I{"关键词意图识别"}
    I -->|"库存/补货"| LS["LOW_STOCK_ANALYSIS"]
    I -->|"经营/情况"| BO["BUSINESS_OVERVIEW"]
    I -->|"退款/异常"| RA["REFUND_ANALYSIS"]
    I -->|"日报"| BR["BOSS_REPORT"]
    I -->|"未识别"| UN["UNKNOWN + 推荐问题"]
    LS --> DATA["查询真实业务数据"]
    BO --> DATA
    RA --> DATA
    BR --> DATA
    DATA --> T["规则模板生成回答与关联数据"]
```

后续可在保持接口契约不变的情况下，将规则服务替换为大模型 Agent，并把库存、订单、日报查询封装为工具。
