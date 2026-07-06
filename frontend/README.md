# 前端静态原型

电商 ERP 数据自动化与飞书经营日报系统的 Vue 3 静态演示前端。当前全部数据来自 `src/mock/mockData.js`，不连接后端或真实 ERP。

## 环境要求

- Node.js 20+
- npm 10+

## 启动开发环境

```bash
cd /Users/mac/Desktop/MY_PROJECT/ecommerce-erp-feishu-report/frontend
npm install
npm run dev
```

浏览器访问：<http://127.0.0.1:5173/dashboard>

请勿直接双击 `index.html`，Vite 项目需要通过开发服务器访问。

## 构建验证

```bash
npm run build
```

构建产物生成在 `frontend/dist/`。

## 演示页面

- 首页经营看板：`/dashboard`
- 数据同步：`/sync-log`
- 订单列表：`/orders`
- 商品库存：`/inventory`
- 预警中心：`/alerts`
- 经营日报：`/reports`
- 飞书通知：`/notifications`
- AI 经营问答：`/ai-ask`

## 当前边界

- 不包含登录、权限和多租户。
- 不连接真实 ERP、店铺或飞书 Webhook。
- AI 问答使用本地规则与 Mock 数据，不调用真实大模型。
