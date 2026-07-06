# 电商 ERP 数据自动化与飞书经营日报系统

## 项目简介

一个面向中小电商团队的数据自动化 Demo：模拟从 ERP/店铺同步商品、订单、库存和退款数据，自动形成经营看板、风险预警和老板日报，并支持飞书推送与规则式 AI 经营问答。

项目按照真实交付流程设计，可运行、可截图、可录制演示视频，主要用于程序员客栈作品展示，也可作为 ERP/API 集成类项目的基础工程。

## 业务背景

淘宝、天猫及跨境电商团队的数据通常分散在店铺后台、ERP、仓储和售后系统中。运营人员需要反复导出、合并和核对数据，老板难以及时掌握销售、退款、库存和异常情况。

本项目通过统一数据模型和自动化流程解决以下问题：

## 解决的问题

- 多平台订单、商品和库存数据分散，缺少统一视图；
- 经营日报依赖人工汇总，耗时且容易出错；
- 低库存、退款异常、同步失败不能及时发现；
- 经营数据停留在系统中，无法主动触达负责人；
- 没有大模型 Key 时，智能问答 Demo 无法稳定演示。

## 技术栈

| 层级 | 技术 |
| --- | --- |
| 前端 | Vue 3、Vite、Element Plus、ECharts、Vue Router、Axios |
| 后端 | Java 17、Spring Boot 3.4、MyBatis Plus、Maven、Lombok、Hutool |
| 数据库 | MySQL 8、Docker Compose |
| 接口文档 | SpringDoc OpenAPI、Swagger UI、Knife4j |
| 外部集成 | 飞书机器人 Webhook |
| AI | 规则式意图识别与模板回答，预留大模型/Agent 扩展 |

## 功能清单

- 模拟 ERP 全量同步：店铺、商品、订单、订单明细、库存和退款；
- 经营看板：今日指标、近 7 日趋势、低库存 Top 5、最新预警；
- 订单管理：分页筛选和订单明细抽屉；
- 库存管理：库存风险识别、低库存查询、建议补货量计算；
- 预警中心：低库存、退款异常、同步失败预警及去重处理；
- 经营日报：按日期生成/更新日报，输出经营摘要与建议；
- 飞书通知：推送日报、测试通知、记录成功或失败结果；
- AI 经营问答：经营概览、库存不足、退款异常、老板日报；
- 完整前后端联调：加载、空状态和后端不可用错误提示。

## 项目结构

```text
ecommerce-erp-feishu-report/
├── backend/                         # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/demo/ecommerce/
│       │   ├── controller/          # REST API
│       │   ├── service/             # 业务服务
│       │   ├── mapper/              # MyBatis Plus Mapper
│       │   ├── entity/              # 数据库实体
│       │   ├── integration/feishu/  # 飞书客户端与消息构建
│       │   └── mock/                # 模拟 ERP 数据工厂
│       └── resources/db/schema.sql
├── frontend/                        # Vue 3 前端
│   ├── src/api/                     # API 请求封装
│   ├── src/components/              # 通用展示组件
│   ├── src/views/                   # 8 个业务页面
│   └── .env.example
├── docs/                            # 产品、架构、演示与部署文档
├── docker-compose.yml               # MySQL 8
└── README.md
```

## 快速启动

### 1. 环境要求

- JDK 17（不要使用 JDK 25 编译 Lombok 项目）；
- Maven 3.8+；
- Node.js 18+、npm 9+；
- Docker Desktop 或兼容的 Docker 环境。

### 2. 启动 MySQL

在项目根目录执行：

```bash
docker compose up -d
docker compose ps
```

默认数据库：`ecommerce_demo`，用户名/密码：`root/root`，端口：`3306`。首次创建容器时会自动执行 `backend/src/main/resources/db/schema.sql`。

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

或先打包再运行：

```bash
mvn clean package -DskipTests
java -jar target/ecommerce-erp-feishu-report-0.1.0.jar
```

访问：

- 健康检查：<http://localhost:8080/api/health>
- Swagger UI：<http://localhost:8080/swagger-ui.html>
- OpenAPI JSON：<http://localhost:8080/v3/api-docs>

### 4. 启动前端

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

访问：<http://127.0.0.1:5173>

默认后端地址为 `http://localhost:8080`，可在 `frontend/.env` 中修改：

```env
VITE_API_BASE_URL=http://localhost:8080
```

修改环境变量后需要重启 Vite。

## 飞书 Webhook 配置

在飞书群中添加“自定义机器人”，复制 Webhook 地址，然后在启动后端前设置：

```bash
export FEISHU_WEBHOOK="https://open.feishu.cn/open-apis/bot/v2/hook/你的标识"
mvn spring-boot:run
```

也可以直接修改 `backend/src/main/resources/application.yml`，但不建议把真实 Webhook 提交到代码仓库。未配置 Webhook 时，推送接口不会报 500，而会写入一条 `FAILED` 通知记录，保证演示链路完整。

## 推荐演示流程

1. 打开首页，介绍系统覆盖销售、退款、库存和异常管理；
2. 点击“同步模拟 ERP 数据”，生成完整演示数据；
3. 查看经营指标、趋势图和低库存 Top 5；
4. 打开订单列表并查看一笔订单详情；
5. 打开商品库存，执行库存重算；
6. 在预警中心生成预警，展示重复执行去重；
7. 生成今日经营日报；
8. 推送飞书；未配置 Webhook 时展示失败记录容错；
9. 查看飞书通知记录；
10. 在 AI 经营问答中点击常用问题。

两分钟录屏脚本见 [docs/DemoGuide.md](docs/DemoGuide.md)，截图建议见 [docs/ScreenshotList.md](docs/ScreenshotList.md)。

## 常见问题

### 后端连接数据库失败

先执行 `docker compose ps`，确认 `ecommerce-demo-mysql` 状态为 healthy；检查本机 3306 端口是否被其他 MySQL 占用。

### Maven 编译时大量 Lombok getter/setter 缺失

通常是 Maven 使用了错误的 JDK。执行 `mvn -version`，确认 Java version 为 17，并正确设置 `JAVA_HOME`。

### 前端提示“无法连接后端服务”

确认后端已启动在 8080 端口，并检查 `VITE_API_BASE_URL`。修改 `.env` 后重新执行 `npm run dev`。

### 数据库表没有重新初始化

Docker 初始化脚本只在数据卷首次创建时执行。开发环境如需完全重建，可在确认不需要旧数据后执行 `docker compose down -v`，再执行 `docker compose up -d`。

### 飞书推送显示失败

未配置 Webhook 时这是预期的降级演示；配置后请检查机器人地址、群权限和网络连通性。

## 后续扩展方向

- 接入聚水潭、旺店通、领星等真实 ERP；
- 接入淘宝/天猫、Shopify 等开放平台；
- 支持 Excel/CSV 导入与字段映射；
- 将日报和预警同步到飞书多维表格；
- 接入大模型，升级为可调用工具的经营分析 Agent；
- 支持老板、运营、采购、仓储等多角色日报；
- 增加竞品价格、活动和商品表现监控。

详细规划见 [docs/ExtensionPlan.md](docs/ExtensionPlan.md)。

## 相关文档

- [系统架构](docs/Architecture.md)
- [API 清单](docs/API.md)
- [本地部署](docs/Deployment.md)
- [演示脚本](docs/DemoGuide.md)
- [截图清单](docs/ScreenshotList.md)
- [扩展规划](docs/ExtensionPlan.md)
- [PRD](docs/PRD.md) / [页面原型](docs/Prototype.md) / [技术方案](docs/TechnicalDesign.md)
