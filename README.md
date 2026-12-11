# 城市休闲场馆在线预约与核销平台（后端）

一个面向城市休闲运动场馆（羽毛球、游泳、篮球、台球、攀岩等）的**在线预约 + 到店核销**平台后端。
用户在线选场次下单并获得核销码，商家/管理员到场核销，超时未核销自动释放名额，核销后用户可评价。

## 功能一览

| 角色 | 能做什么 |
|---|---|
| 游客（未登录） | 浏览场馆列表 / 分页搜索 / 场馆详情 / 场次 / 评价 |
| 普通用户（role=0） | 注册登录、预约场次、查看我的预约与核销码、取消预约、对已核销场馆发表评价 |
| 商家（role=1） | 核销台核销、管理**自己名下**的场馆与场次、查自己的核销记录与今日看板 |
| 管理员（role=2） | 全部能力 + 指派场馆归属商家 + 全平台看板与核销记录 |

## 技术栈

| 分类 | 选型 |
|---|---|
| 语言 / 运行时 | Java 17 |
| 框架 | Spring Boot 3.2.5（Web + Security） |
| 持久层 | MyBatis-Plus 3.5.7（含分页插件）+ MySQL 8+ |
| 认证 | JWT（jjwt 0.11.5，HS256）+ Spring Security 过滤器链 |
| 缓存 / 中间件 | Redis（已接入，当前用于后续限流/缓存扩展位） |
| 参数校验 | spring-boot-starter-validation（`@Valid`） |
| 接口文档 | Knife4j 4.5.0（OpenAPI 3） |
| 定时任务 | Spring `@Scheduled`（每分钟释放超时订单） |
| 其他 | Lombok、BCrypt 密码加密、统一 `Result` 响应包装、全局异常处理 |

## 架构

```mermaid
flowchart LR
    A["Vue3 前端<br/>Element Plus"] -->|HTTP + JWT| B["JwtFilter<br/>ThreadLocal userId + SecurityContext"]
    B --> C[Controller]
    C --> D[Service 业务层]
    D --> E["Mapper (MyBatis-Plus)"]
    E --> F[(MySQL<br/>venue_booking)]
    D -.-> G[(Redis<br/>扩展位)]
    H["ReservationTask<br/>每分钟"] --> D
```

预约主流程：

```mermaid
sequenceDiagram
    participant U as 用户
    participant S as ReservationService
    participant DB as MySQL
    U->>S: POST /reserve/create {sessionId}
    S->>DB: 查是否已有 status IN (0,1) 的同场次预约
    S->>DB: UPDATE session SET remain_quota-1 WHERE status=1 AND remain_quota>0 AND start_time>NOW()
    S->>DB: INSERT reservation (status=0, expire_time=now+30min)
    S->>DB: INSERT verify_code (UUID32)
    S->>DB: UPDATE reservation SET verify_code_id=?
    S-->>U: 返回核销码
    Note over S,DB: 30 分钟未核销 → 定时任务条件更新 status=2 并归还名额
```

## 目录结构

```
src/main/java/com/example/venue
├── common/        Result 统一响应、BizException 带状态码业务异常
├── config/        SecurityConfig、JwtFilter、MybatisPlusConfig、GlobalExceptionHandler、TaskConfig
├── controller/    User / Venue / Session / Reservation / Comment / Admin + ReservationTask
├── dto/           请求体（带 @Valid 校验注解）
├── entity/        6 张表的实体
├── mapper/        MyBatis-Plus Mapper（注解 SQL）
├── service/(impl) 业务接口与实现
├── util/          JwtUtil、CodeUtil、AuthUtil（角色与归属判定）
└── vo/            返回给前端的视图对象（ReservationVO / VenueDetailVO / StatsVO / ...）
src/main/resources
├── application.yml
└── db/schema.sql  建库建表脚本
docs/              改造过程文档与种子数据
```

## 快速开始

> 演示数据过期（场次都在过去）时，执行 `docs/refresh-demo-sessions.sql` 把场次整体平移到明天起 7 天，无需重灌数据。

### 1. 准备中间件

本机已装 MySQL 和 Redis 时直接用；否则用仓库根目录的 `docker-compose.yml`：

```bash
docker compose up -d
```

### 2. 建库建表 + 灌数据

```bash
mysql -uroot -p < src/main/resources/db/schema.sql
mysql -uroot -p --default-character-set=utf8mb4 < docs/seed-real-anqing.sql
```

> `schema.sql` 只负责结构；`seed-real-anqing.sql` 会先清空业务表再插入 20 家安庆场馆 + 420 个场次（保留 user 表）。**脚本末尾附带了 `category` 与 `merchant_id` 的回填 UPDATE，请勿删除。**

### 3. 演示账号

| 用户名 | 角色 | 说明 |
|---|---|---|
| `huanghui` | 管理员(2) | 全平台视角 |
| `shangjia` | 商家(1) | 名下 3 家场馆，用于演示数据隔离 |
| `zhangsan` / `ohyul` / `woojin` / `Louis` | 普通用户(0) | 走用户侧流程 |

> 密码为 BCrypt 密文，不在 SQL 里明文存放。**新账号请通过注册接口创建，再执行 `UPDATE user SET role=1 WHERE username='xxx'` 提权**（开发环境做法，生产应由管理员后台授权）。

### 4. 启动

```bash
# Windows
mvnw.cmd spring-boot:run
# macOS / Linux
./mvnw spring-boot:run
```

启动后：

- 业务接口：<http://localhost:8080>
- 接口文档：<http://localhost:8080/doc.html>

## 配置

`application.yml` 中的连接信息已改为**环境变量占位 + 本地默认值**，直接跑不用配任何变量；部署时用环境变量覆盖即可：

| 变量 | 默认值 | 说明 |
|---|---|---|
| `MYSQL_HOST` / `MYSQL_PORT` | `127.0.0.1` / `3306` | 数据库地址 |
| `MYSQL_USER` / `MYSQL_PASSWORD` | `root` / `123456` | 数据库账号 |
| `REDIS_HOST` / `REDIS_PORT` | `127.0.0.1` / `6379` | Redis 地址 |
| `JWT_SECRET` | 内置开发密钥 | **生产必须替换**，长度 ≥ 32 字节 |

## 接口清单

统一响应结构：`{ "code": 200, "msg": "success", "data": ... }`；业务失败 `code` 为 400 / 401 / 403 / 409 / 500。
除标注"公开"的接口外，其余需要在请求头带 `Authorization: <token>`（无 `Bearer` 前缀）。

### 用户

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| POST | `/user/register` | 公开 | 注册（用户名 3-20 位、密码 6-32 位、手机号 11 位） |
| POST | `/user/login` | 公开 | 登录，返回 `{ token, username, role }` |
| GET | `/user/me` | 登录 | 当前用户信息（不含密码） |

### 场馆 / 场次 / 评价

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| GET | `/venue/list` | 公开 | 全部营业中场馆（首页在用） |
| GET | `/venue/page?page=&size=&keyword=&category=` | 公开 | 分页 + 关键词 + 分类筛选 |
| GET | `/venue/detail/{id}` | 公开 | 详情：场馆 + 未来场次 + 评分均值 + 评价数 |
| GET | `/session/list/{venueId}` | 公开 | 该场馆可预约场次（status=1） |
| POST | `/comment/add` | 登录 + 已核销 | 发表评价（1-5 星） |
| GET | `/comment/list/{venueId}` | 公开 | 评价列表（含用户昵称） |

### 预约 / 核销

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| POST | `/reserve/create` | 登录 | 下单，返回核销码；同一用户同一场次不可重复预约 |
| GET | `/reserve/my` | 登录 | 我的预约（含场馆名、场次时间、核销码、状态） |
| POST | `/reserve/verify` | 商家/管理员 | 核销（原子 `UPDATE ... WHERE is_used=0`，并发安全） |
| POST | `/reserve/cancel/{id}` | 登录 | 取消预约（归还名额 + 作废核销码） |

### 管理端（`/admin`）

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| GET | `/admin/venues/mine` | 商家/管理员 | 我的场馆（管理员=全部） |
| POST | `/admin/venue` | 商家/管理员 | 新增/修改场馆（`id` 为空=新增） |
| DELETE | `/admin/venue/{id}` | 商家/管理员 | 删除场馆（有场次时拒绝） |
| GET | `/admin/sessions?venueId=` | 商家/管理员 | 场馆全部场次（含停售） |
| POST | `/admin/session` | 商家/管理员 | 新增/修改场次（总配额不得小于已预约数） |
| DELETE | `/admin/session/{id}` | 商家/管理员 | 删除场次（有有效预约时拒绝） |
| GET | `/admin/stats/today` | 商家/管理员 | 今日看板（预约/核销/超时/取消/核销率/热门 Top5） |
| GET | `/admin/verify/page?page=&size=&venueId=` | 商家/管理员 | 核销记录分页 |
| GET | `/admin/users/merchants` | 管理员 | 商家账号列表（指派归属用） |

## 数据库（venue_booking，6 张表）

| 表 | 关键字段 | 说明 |
|---|---|---|
| `user` | `role`(0/1/2)、`password`(BCrypt)、`uk_username` | 账号与角色 |
| `venue` | `category`、`merchant_id`、`status` | 场馆；`merchant_id` 为空=平台直营 |
| `session` | `venue_id`、`start_time`、`total_quota`、`remain_quota`、`status` | 场次与余量 |
| `reservation` | `user_id`、`session_id`、`status`(0待核销/1已核销/2超时/3取消)、`expire_time` | 订单 |
| `verify_code` | `code`(唯一)、`reservation_id`、`is_used`(0/1/2) | 核销码，2=已作废 |
| `comment` | `user_id`、`venue_id`、`rating`、`content` | 评价，需已核销订单 |

## 关键设计说明

1. **防超卖**：扣减用条件更新 `UPDATE session SET remain_quota=remain_quota-1 WHERE id=? AND status=1 AND remain_quota>0 AND start_time>NOW()`，靠影响行数判断，不依赖"先查后改"。
2. **状态机幂等**：核销、取消、超时释放全部是 `UPDATE ... WHERE status=旧值` 条件更新，并发下只有一个请求能改成功，避免重复归还名额。
3. **超时释放**：`@Scheduled(fixedRate=60000)` 每分钟扫一批 `status=0 AND expire_time<=now()`，抢到状态才归还名额并作废核销码。
4. **越权防护**：`AuthUtil` 统一判定角色；商家只能操作 `merchant_id = 自己 id` 的场馆及其场次，接口层与数据层双重限制。
5. **参数校验**：DTO 上 `@Valid` + 全局异常处理器把校验错误翻译成 `{"code":400,"msg":"第一条错误"}`。

## 已知限制 / 后续规划

- 无支付与价格：当前预约免费占位，30 分钟未核销即释放（相当于"支付窗口"的占位实现）。
- 核销码为 32 位 UUID，人工输入不友好；前端已提供二维码为主、手输为辅。
- 定时任务为单机 `@Scheduled`，多实例部署需换成分布式调度（如 ShedLock）。
- Redis 已接入但仅作扩展位，尚未承担缓存/限流。
- 无单元测试与 CI；账号提权依赖手工 SQL（生产应做后台授权）。
- 评论不支持图片与分页（当前一次返回该场馆全部评价）。

## 相关文档

- `docs/schema` 见 `src/main/resources/db/schema.sql`
- 改造过程与方案：`docs/优化方案.md`、`docs/保姆级改造教程.md`、`docs/后端优化方案-求职向-v2.md`、`docs/收尾实施教程-安庆版.md`