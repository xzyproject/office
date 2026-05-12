# 制造企业办公用品管理系统（毕设）

前后端分离：Vue 3 + Vite 前端，Spring Boot SSM（SpringMVC + MyBatis）后端，MySQL 数据库。

## 系统总体架构（论文可直接引用）

浏览器访问 Vue 单页应用；页面通过 **HTTP + JSON** 调用后端 REST 接口。开发环境下 Vite 将 `/api` 代理到 Spring Boot 内置 Tomcat；生产环境由 Nginx 等对 `/api` 做反向代理。登录成功后前端保存 **JWT**，后续请求在 `Authorization: Bearer <token>` 中携带。持久化数据存放在 **MySQL**。

```mermaid
flowchart LR
  subgraph client [浏览器]
    SPA[Vue3 SPA]
  end
  subgraph server [后端 Java]
    MVC[SpringMVC Controller]
    SVC[Service]
    DAO[MyBatis Mapper]
  end
  DB[(MySQL)]

  SPA -->|JSON /api/*| MVC
  MVC --> SVC
  SVC --> DAO
  DAO --> DB
```

### 后端分层（SSM）简述

| 层 | 职责 |
|----|------|
| Controller | 接收 HTTP、参数校验、返回统一 JSON（`ApiResult`） |
| Service | 业务规则、事务（`@Transactional`）、状态流转 |
| Mapper + XML | SQL 与结果映射 |
| MySQL | 表结构见 `database/schema.sql` |

### 领用单状态流转

```mermaid
stateDiagram-v2
  [*] --> DRAFT: 员工保存草稿
  DRAFT --> PENDING: 提交审批
  PENDING --> APPROVED: 主管批准
  PENDING --> REJECTED: 主管驳回
  APPROVED --> FULFILLED: 确认发放并扣库存
```

## 主要 REST 接口一览

除登录外，均需在请求头携带：`Authorization: Bearer <token>`。成功时响应体为 `{ "code": 0, "message": "ok", "data": ... }`；失败时 `code` 非 0（如 401 未登录、403 无权限）。**当前实现未改 HTTP 状态码，错误时多为 200，以前端解析 `code` 为准**（若需严格 REST 可改为 `ResponseEntity` 返回 4xx/5xx）。

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/login` | 登录，请求体 `{"username","password"}`，返回 `token` 与 `user` |
| GET | `/api/auth/me` | 当前登录用户信息 |
| GET | `/api/departments` | 部门列表 |
| GET | `/api/categories` | 用品分类列表 |
| POST | `/api/categories` | 新增/更新分类，请求体 `{"id?","name","sortOrder"}`；**管理员/主管** |
| DELETE | `/api/categories/{id}` | 删除分类（分类下无用品）；**管理员/主管** |
| GET | `/api/items` | 用品目录（含分类名） |
| POST | `/api/items` | 新增/更新用品，请求体含 `categoryId,name,sku,unit,unitPrice,safetyStock,remark`；**管理员/主管** |
| DELETE | `/api/items/{id}` | 删除用品（无领用行引用）；**管理员/主管** |
| GET | `/api/inventory` | 库存视图 |
| POST | `/api/inventory/adjust` | 库存调整，请求体 `{"itemId","delta","note?"}`；**管理员/主管** |
| GET | `/api/requisitions` | 申请列表（员工仅本人；管理员/主管看全部） |
| GET | `/api/requisitions/{id}` | 申请详情（含明细行） |
| POST | `/api/requisitions` | 新建草稿，请求体 `{"deptId?","remark?","lines":[{"itemId","qtyRequested"}]}` |
| POST | `/api/requisitions/{id}/submit` | 草稿提交为待审批（本人） |
| POST | `/api/requisitions/{id}/approve` | 审批通过；可选请求体 `{"lines":[{"lineId","qtyApproved?"}],"approveNote?"}`；**管理员/主管** |
| POST | `/api/requisitions/{id}/reject` | 驳回；请求体 `{"note?"}`；**管理员/主管** |
| POST | `/api/requisitions/{id}/fulfill` | 确认发放并扣减库存；**管理员/主管** |
| POST | `/api/agent/chat` | 智能客服问答，请求体 `{"message":"..."}`，由 Java 后端转发到 Python Agent |
| GET | `/api/dashboard/summary` | 工作台统计：用品数、低库存数、待审批/已批准待发放数 |

## 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+（建议 LTS）
- MySQL 8.0+

## 1. 数据库

在 MySQL 中执行脚本创建库表及演示数据。脚本会创建（若不存在）并切换到数据库 **`graduation`**：

```bash
mysql -u root -p < database/schema.sql
```

后端 `backend/src/main/resources/office.properties` 中的 JDBC URL 需指向同一库名，例如：`jdbc:mysql://localhost:3306/graduation?...`。

默认演示账号（密码均为 `123456`）：

| 用户名   | 角色   | 说明       |
|----------|--------|------------|
| admin    | 管理员 | 全部权限   |
| manager  | 主管   | 审批、发放、基础维护 |
| staff1   | 员工   | 发起领用   |
| staff2   | 员工   | 发起领用   |

## 2. 后端配置与启动

编辑 `backend/src/main/resources/office.properties` 中的 JDBC 用户名、密码。

```bash
cd backend
mvn spring-boot:run
```

也可以先打包再运行：

```bash
cd backend
mvn package
java -jar target/office-supply-api.jar
```

服务默认：`http://127.0.0.1:8080`，REST 前缀为 `/api`。

## 3. 智能客服 Agent

智能客服由根目录 `agent` 下的 Python FastAPI 服务提供，Java 后端通过 `agent.base-url` 调用该服务，再统一暴露 `/api/agent/chat` 给前端。

### 3.1 创建 DeepSeek API Key

在 DeepSeek 开放平台创建 API Key。不要把真实 API Key 写入源码或提交到仓库。

### 3.2 启动 Python Agent

```bash
cd agent
pip install -r requirements.txt
copy .env.example .env
```

然后在 `.env` 中填写：

```text
DEEPSEEK_API_KEY=你的 DeepSeek API Key
DEEPSEEK_MODEL=deepseek-chat
```

启动服务：

```bash
uvicorn app:app --host 127.0.0.1 --port 8000
```

健康检查：

```bash
curl http://127.0.0.1:8000/health
```

期望返回：

```json
{"status":"ok"}
```

### 3.3 启动 Java 后端

确认 `backend/src/main/resources/office.properties` 中包含：

```properties
agent.base-url=http://127.0.0.1:8000
```

然后启动后端：

```bash
cd backend
mvn spring-boot:run
```

### 3.4 启动 Vue 前端并访问

```bash
cd frontend
npm install
npm run dev
```

登录系统后，在左侧菜单进入“智能客服”页面即可使用。

## 4. 前端启动

```bash
cd frontend
npm install
npm run dev
```

浏览器访问 Vite 提示的地址（一般为 `http://127.0.0.1:5173`）。开发环境下已将 `/api` 代理到 `8080`。

生产构建：

```bash
cd frontend
npm run build
```

将 `frontend/dist` 部署到 Nginx 等静态服务器时，需把 `/api` 反向代理到 Java 服务。

## 5. 功能说明（便于写论文）

- 用品分类、用品目录（SKU、单价、安全库存）
- 库存查询与手工调整（入库/出库）
- 领用申请：草稿 → 提交 → 主管审批 → 确认发放并扣库存
- 工作台统计：用品数量、低库存预警、待审批/待发放单数

设计规范摘要见 `design-system/制造企业办公用品管理系统/MASTER.md`（配色与字体等）。
