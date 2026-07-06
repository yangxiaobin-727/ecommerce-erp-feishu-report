# 部署与启动说明

## 1. 本地部署拓扑

| 服务 | 默认地址/端口 |
| --- | --- |
| 前端 Vite | `http://127.0.0.1:5173` |
| 后端 Spring Boot | `http://localhost:8080` |
| MySQL | `localhost:3306` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |

建议启动顺序：MySQL → 后端 → 前端。

## 2. MySQL Docker Compose

在项目根目录执行：

```bash
docker compose up -d
docker compose ps
docker compose logs mysql
```

默认配置：

```text
数据库：ecommerce_demo
用户名：root
密码：root
端口：3306
容器：ecommerce-demo-mysql
```

首次创建数据卷时，`schema.sql` 会通过 Docker 初始化目录执行；Spring Boot 启动时也会以幂等方式执行表结构脚本。

停止服务：

```bash
docker compose down
```

仅在确认可以删除本地演示数据时，才使用：

```bash
docker compose down -v
```

## 3. 后端启动

确认 JDK：

```bash
java -version
mvn -version
```

两处都应显示 Java 17。启动开发服务：

```bash
cd backend
mvn spring-boot:run
```

打包启动：

```bash
mvn clean package -DskipTests
java -jar target/ecommerce-erp-feishu-report-0.1.0.jar
```

数据库配置可通过环境变量覆盖：

```bash
export DB_URL="jdbc:mysql://localhost:3306/ecommerce_demo?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false"
export DB_USERNAME=root
export DB_PASSWORD=root
export SERVER_PORT=8080
```

## 4. 前端启动

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

`frontend/.env`：

```env
VITE_API_BASE_URL=http://localhost:8080
```

生产构建检查：

```bash
npm run build
npm run preview
```

## 5. 飞书 Webhook

```bash
export FEISHU_WEBHOOK="https://open.feishu.cn/open-apis/bot/v2/hook/你的标识"
cd backend
mvn spring-boot:run
```

注意：

- Webhook 属于敏感配置，不要提交到 Git；
- 环境变量在进程启动时读取，修改后需要重启后端；
- 未配置时推送会生成 `FAILED` 通知记录，仍可完成作品演示；
- 配置后可先调用 `POST /api/notifies/test-feishu` 验证连通性。

## 6. 常见启动问题

### Docker 未启动

现象：`Cannot connect to the Docker daemon`。先启动 Docker Desktop，再执行 `docker compose up -d`。

### 3306 端口冲突

本机已有 MySQL 时，可停止本机服务，或调整 `docker-compose.yml` 的宿主机端口，并同步修改 `DB_URL`。

### 后端数据库连接被拒绝

执行 `docker compose ps`，等待健康状态为 `healthy`；检查数据库账号密码和 URL。

### Lombok 编译失败

如果出现大量 `getXxx/setXxx` 找不到，通常是 Maven 实际运行在 JDK 25。设置 JDK 17：

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
mvn -version
```

### 前端跨域或无法连接

后端允许 `localhost:5173` 和 `127.0.0.1:5173`。确认端口未修改；如果部署到其他域名，应相应调整后端 `CorsConfig`。

### 页面没有业务数据

这不是故障。打开首页点击“同步模拟 ERP 数据”，或调用：

```bash
curl -X POST http://localhost:8080/api/sync/mock-all
```

### 修改 `.env` 后不生效

Vite 只在启动时读取环境变量，停止并重新执行 `npm run dev`。
