# 主要 API 文档

## 通用约定

- 基础地址：`http://localhost:8080`
- 数据格式：JSON
- 分页参数：`pageNo` 默认 1，`pageSize` 默认 10、最大 100
- Swagger UI：<http://localhost:8080/swagger-ui.html>

统一响应：

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

## Dashboard API

| 方法 | 路径 | 说明 | 参数 |
| --- | --- | --- | --- |
| GET | `/api/dashboard/overview` | 今日销售、订单、退款、库存和预警指标 | 无 |
| GET | `/api/dashboard/sales-trend` | 销售额趋势 | `days=7`，范围 1～30 |
| GET | `/api/dashboard/order-trend` | 订单量趋势 | `days=7`，范围 1～30 |
| GET | `/api/dashboard/low-stock-top` | 低库存 Top 5 | 无 |
| GET | `/api/dashboard/latest-alerts` | 最新 5 条预警 | 无 |

## Sync API

| 方法 | 路径 | 说明 | 参数 |
| --- | --- | --- | --- |
| POST | `/api/sync/mock-all` | 生成/更新模拟 ERP 数据并记录同步日志 | 无 |
| GET | `/api/sync/logs` | 分页查询同步日志 | `pageNo`、`pageSize`、`syncType`、`status` |

同步结果包含 `batchNo`、`syncType`、`status`、`totalCount`、`successCount`、`failedCount`。

## Order API

| 方法 | 路径 | 说明 | 参数 |
| --- | --- | --- | --- |
| GET | `/api/orders` | 分页筛选订单 | `shopId`、`platform`、`orderStatus`、`startDate`、`endDate`、`orderNo` |
| GET | `/api/orders/{id}` | 查询订单基础信息和商品明细 | 路径参数 `id` |

日期格式为 `yyyy-MM-dd`，平台示例：`TMALL`、`TAOBAO`、`JD`、`PDD`、`DOUYIN`、`SHOPIFY`。

## Product API

| 方法 | 路径 | 说明 | 参数 |
| --- | --- | --- | --- |
| GET | `/api/products` | 分页查询商品 | `productName`、`category`、`status` |

## Inventory API

| 方法 | 路径 | 说明 | 参数 |
| --- | --- | --- | --- |
| GET | `/api/inventories` | 分页查询库存 | `productName`、`warehouseName`、`warningStatus` |
| GET | `/api/inventories/low-stock` | 查询全部低库存商品 | 无 |
| POST | `/api/inventories/recalculate` | 重算可售库存、补货量和预警状态 | 无 |

## Alert API

| 方法 | 路径 | 说明 | 参数 |
| --- | --- | --- | --- |
| POST | `/api/alerts/generate` | 生成低库存、退款异常、同步失败预警 | 无 |
| GET | `/api/alerts` | 分页查询预警 | `alertType`、`alertLevel`、`status` |
| POST | `/api/alerts/{id}/handle` | 将预警标记为 `HANDLED` | 路径参数 `id` |

预警类型：`LOW_STOCK`、`REFUND_ABNORMAL`、`SYNC_FAIL`。系统按“类型 + 业务 ID + PENDING”去重。

## Report API

| 方法 | 路径 | 说明 | 参数 |
| --- | --- | --- | --- |
| POST | `/api/reports/generate` | 生成或更新指定日期日报 | 可选 `date=yyyy-MM-dd`，默认当天 |
| GET | `/api/reports` | 分页查询日报 | `pageNo`、`pageSize` |
| GET | `/api/reports/{id}` | 查询日报详情 | 路径参数 `id` |
| POST | `/api/reports/{id}/push-feishu` | 推送日报并写通知记录 | 路径参数 `id` |

同一天重复生成会更新原日报，不会新增多条重复记录。

## Notify API

| 方法 | 路径 | 说明 | 参数 |
| --- | --- | --- | --- |
| GET | `/api/notifies` | 分页查询通知记录 | `notifyType`、`status` |
| POST | `/api/notifies/test-feishu` | 发送飞书测试文本 | JSON：`{"message":"测试内容"}` |

Webhook 为空时返回 `FAILED` 业务结果，并保存失败原因，不抛服务端异常。

## AI API

`POST /api/ai/ask`

请求：

```json
{ "question": "今天哪些商品库存不足？" }
```

响应数据：

```json
{
  "intent": "LOW_STOCK_ANALYSIS",
  "answer": "当前有 10 个低库存商品……",
  "relatedData": []
}
```

支持意图：`BUSINESS_OVERVIEW`、`LOW_STOCK_ANALYSIS`、`REFUND_ANALYSIS`、`BOSS_REPORT`、`UNKNOWN`。

## 快速验证

```bash
curl http://localhost:8080/api/health
curl -X POST http://localhost:8080/api/sync/mock-all
curl http://localhost:8080/api/dashboard/overview
curl -X POST http://localhost:8080/api/alerts/generate
curl -X POST "http://localhost:8080/api/reports/generate"
curl -X POST http://localhost:8080/api/ai/ask \
  -H "Content-Type: application/json" \
  -d '{"question":"今天经营情况怎么样？"}'
```
