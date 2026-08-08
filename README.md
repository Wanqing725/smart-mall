# smart-mall 企业级商城基础框架

基于 **单体架构、业务模块分包** 的企业级商城项目基础骨架，前后端分离。

## 技术栈

| 端 | 技术 |
| --- | --- |
| 后端 | Java 17 · Spring Boot 3.3.x · Maven · MyBatis-Plus · MySQL 8 · Redis · Spring Security · JWT · Validation · Knife4j · Lombok · Hutool |
| 前端 | Vue3 · Vite · Vue Router · Pinia · Axios · Element Plus · ECharts |

> 项目已完成认证、用户、商品、交易、AI 客服与后台管理等业务模块；MySQL、Redis 连接按环境在 `application-dev.yml` / `application-prod.yml` 中配置。

## 数据库设计

第一阶段共设计 26 张表，覆盖用户、商品、交易、优惠券、运营、RBAC 权限、AI（对话、提示词、模型配置）与登录审计等业务域：

- 设计文档（ER 关系、逐表字段/类型/主键/索引、设计原因、逻辑外键汇总）：[docs/database-design.md](docs/database-design.md)
- 建表 SQL（仅 CREATE TABLE，无初始化数据）：[sql/smart_mall.sql](sql/smart_mall.sql)

执行建表：

```bash
mysql -uroot -p < sql/smart_mall.sql
```

### 演示数据（可选）

仓库内置演示数据脚本，包含 4 大分类（手机数码 / 电脑办公 / 家用电器 / 服饰鞋包）、10 个品牌、20 个商品、22 个 SKU、19 张商品图片、4 张 Banner、3 条公告、3 张优惠券，可直接让首页与商品列表有真实数据：

```bash
mysql -uroot -p smart_mall < sql/seed.sql
```

> 演示数据使用 `89xxxxxxxxxxxxxxxx` 段雪花 ID，与业务运行时生成的主键不冲突；商品图片为 `picsum.photos` 占位图，可按需替换为本地 MinIO 图片地址。

## 目录结构

```text
smart-mall
├── backend/                                  # 后端（Spring Boot 单体）
│   ├── pom.xml                               # Maven 依赖
│   └── src
│       ├── main
│       │   ├── java/com/smartmall
│       │   │   ├── SmartMallApplication.java # 启动类
│       │   │   ├── common/                   # 通用模块
│       │   │   │   ├── api/                  # 统一响应：Result、PageResult
│       │   │   │   ├── constant/             # 常量：CommonConstant、SecurityConstant
│       │   │   │   ├── enums/                # 枚举：ResultCode、DeleteFlag、StatusEnum
│       │   │   │   ├── service/              # 基础服务接口：BaseService
│       │   │   │   ├── service/impl/         # 基础服务实现：BaseServiceImpl
│       │   │   │   ├── utils/                # 工具类：BeanCopyUtils
│       │   │   │   ├── validation/           # 校验分组：ValidationGroups
│       │   │   │   ├── model/                # 通用模型：BaseEntity、PageQuery
│       │   │   │   ├── exception/            # 断言工具：AssertUtil
│       │   │   │   ├── config/               # Jackson 全局配置
│       │   │   │   └── annotation/           # 自定义注解（预留）
│       │   │   ├── config/                   # 配置类：MyBatis-Plus、Knife4j、Redis
│       │   │   ├── security/                 # 安全模块
│       │   │   │   ├── SecurityConfig.java
│       │   │   │   ├── JwtTokenProvider.java
│       │   │   │   ├── JwtAuthenticationFilter.java
│       │   │   │   ├── JwtAuthenticationEntryPoint.java
│       │   │   │   └── JwtAccessDeniedHandler.java
│       │   │   ├── exception/                # 异常模块：业务异常、全局异常处理
│       │   │   └── user|product|category|cart|order|ai|admin
│       │   │       ├── controller/           # 控制器
│       │   │       ├── service/              # 服务接口
│       │   │       ├── service/impl/         # 服务实现
│       │   │       ├── mapper/               # MyBatis-Plus Mapper
│       │   │       ├── entity/               # 实体类
│       │   │       ├── dto/                  # 请求参数对象
│       │   │       └── vo/                   # 响应视图对象
│       │   └── resources
│       │       ├── application.yml           # 通用配置（端口、MyBatis-Plus、Knife4j 等）
│       │       ├── application-dev.yml       # 开发环境：MySQL、Redis、JWT
│       │       ├── application-prod.yml      # 生产环境：占位配置（环境变量注入）
│       │       └── mapper/                   # MyBatis XML 映射文件目录
│       └── test
└── frontend/                                 # 前端（Vue3 + Vite）
    ├── package.json
    ├── vite.config.js                        # 开发代理：/api -> localhost:8082
    └── src
        ├── main.js                           # 入口：Pinia、Router、Element Plus
        ├── App.vue
        ├── router/                           # 路由
        ├── stores/                           # Pinia 状态管理
        ├── api/                              # Axios 封装（JWT 拦截、Result 统一处理）
        ├── views/                            # 页面
        └── styles/                           # 全局样式
```

## 快速开始

### 方式一：Docker Compose 一键启动（推荐）

环境要求：Docker 与 Docker Compose。

```bash
cd backend && mvn clean package -DskipTests && cd ..
docker-compose up -d --build
```

启动后：

- 前端：<http://localhost:5174>
- 后端接口文档：<http://localhost:8082/doc.html>
- MinIO 控制台：<http://localhost:9001>（minioadmin / minioadmin）
- MySQL：`localhost:3306`（root / root，首次启动自动执行 `sql/smart_mall.sql` 建表）
- Redis：`localhost:6379`

> DeepSeek API Key 可通过环境变量 `DEEPSEEK_API_KEY` 覆盖（docker-compose 默认读取 `.env`）。

### 方式二：本地开发启动

### 后端

环境要求：JDK 17+、Maven 3.6+。

```bash
cd backend
mvn spring-boot:run
```

启动成功后访问接口文档：<http://localhost:8082/doc.html>

> 本地开发默认使用 `dev` 环境，需要 MySQL（root/root）、Redis（localhost:6379）、MinIO（localhost:9000）可用；
> 后端功能上 Redis / MinIO 暂不可用时仍有内存降级（Token 存储），但缓存与文件上传需对应服务就绪。

说明：

- 当前未访问数据库，MySQL / Redis 未启动也不影响项目启动；
- 默认激活 `dev` 环境；如需联调业务，请先在本机创建 `smart_mall` 数据库，并按需修改 `application-dev.yml` 中的数据库与 Redis 连接；
- 生产环境使用 `--spring.profiles.active=prod` 启动，并通过环境变量（`DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`REDIS_HOST`、`REDIS_PASSWORD`、`JWT_SECRET`）注入真实配置；
- JWT 密钥（`smartmall.jwt.secret`）仅为基础占位，生产环境务必替换。

### 前端

环境要求：Node.js 18+。

```bash
cd frontend
npm install
npm run dev
```

访问 <http://localhost:5174>。开发服务器已将 `/api` 前缀的请求代理到后端 `http://localhost:8082`（前缀原样转发）。

## 默认账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员（后台） | `admin` | `admin123` |
| 前台用户 | 通过 `/api/auth/register` 注册 | - |

管理员密码以 BCrypt 加密存储在 `admin_user` 表；正式环境请务必修改。

## 统一响应结构

所有接口统一返回 `Result<T>`：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null,
  "timestamp": 1723000000000
}
```

- `code = 200` 表示成功；`401` 未登录；`403` 无权限；`500` 系统异常；
- 业务异常通过 `BusinessException` 抛出，由全局异常处理器统一转换为 `Result` 返回。

## 安全说明

- Spring Security 采用无状态会话 + JWT 认证，`JwtAuthenticationFilter` 负责解析请求头 `Authorization: Bearer <token>`；
- 接口文档相关路径（`/doc.html`、`/v3/api-docs/**`、`/webjars/**` 等）已放行；
- 支持 `@PreAuthorize` 方法级权限控制，后续业务接口可直接使用。
