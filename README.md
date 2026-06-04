# Pet Platform - 宠物服务 O2O 平台

[![CI](https://github.com/ph666-max/pet-platform/actions/workflows/ci.yml/badge.svg)](https://github.com/ph666-max/pet-platform/actions/workflows/ci.yml)

Spring Boot 3.2 + Vue 3 三端全栈项目，覆盖零售、服务预约、寄养三大业务线。

## 技术亮点

- **并发防超卖**：Redis Lua 原子扣减 + DB 唯一索引兜底 + 失败回滚 Redis
- **事件驱动解耦**：`@TransactionalEventListener(AFTER_COMMIT)` 确保事务一致性
- **支付网关抽象**：策略模式切换 Mock/微信支付，回调幂等处理
- **状态机驱动**：零售/服务/寄养三种订单独立状态流转，禁止非法跳转
- **RBAC 权限体系**：注解式鉴权 + 数据权限（员工门店隔离）
- **文件直传**：MinIO 预签名 URL，前端直传不经过后端

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.2 / MyBatis-Plus / Spring Security + JWT |
| 存储 | MySQL 8.0 / Redis 7 / MinIO |
| 消息 | RabbitMQ（延时队列：订单超时取消、优惠券过期） |
| 用户端 | Vue 3 + Element Plus + Pinia |
| 员工端 | Vue 3 + Element Plus + Pinia |
| 管理后台 | Vue 3 + Element Plus + ECharts |
| 部署 | Docker Compose + Nginx 反向代理 |

## 快速启动

```bash
# 1. 克隆项目
git clone https://github.com/your-username/pet-platform.git
cd pet-platform

# 2. 启动基础设施（MySQL + Redis + RabbitMQ + MinIO）
docker compose up -d mysql redis rabbitmq minio

# 3. 启动后端
cd pet-server
mvn spring-boot:run

# 4. 启动前端（新终端）
cd pet-user && npm install && npm run dev      # 用户端 → http://localhost:5173
cd pet-admin && npm install && npm run dev     # 管理后台 → http://localhost:5174
cd pet-employee && npm install && npm run dev  # 员工端 → http://localhost:5175
```

**一键部署（含 Nginx）：**
```bash
docker compose up -d
# 用户端: http://localhost
# 员工端: http://localhost/employee
# 管理后台: http://localhost/admin
# API 文档: http://localhost:8080/api/swagger-ui.html
```

## 项目结构

```
pet-platform/
├── pet-server/                    # Spring Boot 后端（按业务模块分包）
│   └── src/main/java/com/pet/
│       ├── common/                # 公共层（鉴权/异常/工具/注解）
│       │   ├── annotation/        #   @RateLimit @RequirePermission @OperationLog
│       │   ├── aspect/            #   AOP 切面实现
│       │   ├── config/            #   Security/Redis/RabbitMQ/WebSocket
│       │   ├── exception/         #   BizException + ErrorCode + 全局异常处理
│       │   └── util/              #   JWT / 雪花ID / MinIO
│       ├── module/
│       │   ├── user/              #   用户：注册登录/BCrypt/JWT/地址管理
│       │   ├── pet/               #   宠物：健康档案/疫苗历史/过敏史
│       │   ├── product/           #   商品：分类树/SKU/活体一宠一码
│       │   ├── order/             #   订单：状态机/购物车/雪花ID订单号
│       │   ├── payment/           #   支付：网关抽象/模拟支付/幂等回调/退款
│       │   ├── booking/           #   预约：Redis Lua防超卖/核销/完工照
│       │   ├── foster/            #   寄养：入住/每日日志/退房结算(超时费×1.5)
│       │   ├── schedule/          #   排班：模板→时段实例/Redis库存预初始化
│       │   ├── store/             #   门店+员工+角色权限
│       │   ├── marketing/         #   优惠券：满减/叠加规则/RabbitMQ过期清理
│       │   ├── review/            #   评价：星级+图文
│       │   ├── logistics/         #   配送：时间段选择/运费模板
│       │   ├── notification/      #   通知：WebSocket/短信/站内信
│       │   └── dashboard/         #   运营大屏：独立读模型，不直接查业务表
│       └── event/                 #   跨模块事件订阅（事务提交后触发）
├── pet-user/                      # 用户端 Vue 3
│   └── src/
│       ├── api/                   #   API 封装（按模块拆分）
│       ├── composables/           #   组合式函数（checkout 分层）
│       ├── stores/                #   Pinia 状态管理
│       └── views/                 #   页面：首页/商品/购物车/订单/预约/寄养/个人中心
├── pet-admin/                     # 管理后台 Vue 3
│   └── src/views/                 #   大屏/商品/订单/门店/员工/排班/优惠券/报表
├── pet-employee/                  # 员工端 Vue 3
│   └── src/views/                 #   任务看板/核销/寄养日志/订单管理
├── docker-compose.yml             # 服务编排
└── nginx.conf                     # 反向代理 + 三端路由
```

## 核心业务链路

```
零售：浏览(分类+品牌+价格区间筛选) → 加购 → 下单 → 选择配送时段 → 支付 → 发货/自提 → 评价
服务：选服务 → 选宠物 → 选门店/时段(Redis Lua扣减) → 到店核销 → 完工照 → 评价
寄养：预约入住 → 每日日志(饮食/排便/精神状态+视频) → 退房结算(日租×天数+超时费×1.5)
```

## 并发预约防超卖方案

```
┌─────────────┐    ┌──────────────────┐    ┌──────────────────┐
│  用户请求    │───→│ Redis Lua 原子扣减 │───→│ 成功? DB插入预约  │
└─────────────┘    └──────────────────┘    └──────────────────┘
                          │ 失败                  │ DuplicateKey
                          ▼                       ▼
                   直接返回"约满"           回滚Redis + 返回"已被抢占"

                   Redis不可用? → 降级，仅依赖DB唯一索引兜底
```

## API 文档

启动后端后访问 Swagger UI：http://localhost:8080/api/swagger-ui.html

## 测试

```bash
cd pet-server
mvn test

# 44 个测试用例覆盖：
# - 订单状态机（零售/服务/寄养三种类型流转校验）
# - 预约状态机（终态不可逆、跳级禁止）
# - BookingService 防超卖（Redis扣减/回滚/降级）
```

## 已知限制

- 支付：开发环境使用模拟支付，已预留微信支付网关接口
- 搜索：MySQL 全文索引，数据量 > 1 万时可迁移至 Elasticsearch
- 部署：单机 Docker Compose，非 K8s 集群

## License

MIT
