# 宠物服务 O2O 平台

Spring Boot 3.2 + Vue 3 三端宠物服务平台，支持零售下单、服务预约、寄养管理。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.2 + MyBatis-Plus + MySQL 8.0 |
| 缓存 | Redis 7 |
| 消息 | RabbitMQ 3 |
| 存储 | MinIO |
| 用户端 | Vue 3 + Vant 4 |
| 员工端 | Vue 3 + Element Plus |
| 管理端 | Vue 3 + Element Plus + ECharts |

## 快速启动

```bash
# 1. 启动全部服务
docker compose up -d

# 2. 验证
curl http://localhost/api/actuator/health
curl http://localhost/api/v1/products

# 3. 访问三端
# 用户端: http://localhost/user
# 员工端: http://localhost/employee
# 管理后台: http://localhost/admin
```

## 项目结构

```
bishe/
├── pet-server/          # Spring Boot 后端
│   ├── src/main/java/com/pet/
│   │   ├── common/      # 全局共享（config/util/exception/aspect）
│   │   ├── module/      # 业务模块（user/pet/product/order/...）
│   │   └── event/       # 跨模块事件订阅
│   └── contracts/       # API定义/SQL脚本/测试报告
├── pet-user/            # 用户端 H5
├── pet-employee/        # 员工端 Web
├── pet-admin/           # 管理后台 Web
├── docker-compose.yml   # Docker 服务编排
├── nginx.conf           # Nginx 反向代理
└── scripts/             # 初始化脚本
```

## API 文档

- Swagger UI: http://localhost:8080/api/swagger-ui.html
- OpenAPI Spec: `pet-server/contracts/api-v1-core.yaml`

## 核心业务链路

```
零售: 浏览 → 加购 → 下单 → 支付 → 配送 → 评价
服务: 选服务 → 预约时段 → 到店核销 → 完工照 → 评价
寄养: 入住登记 → 每日日志 → 退房结算(超时费×1.5)
```

## 安全措施

- BCrypt 密码加密
- JWT 鉴权（24h过期）
- RBAC 角色权限控制
- 数据权限（员工门店隔离）
- API 限流（@RateLimit）
- SQL 参数化查询（防注入）
- 文件上传 MIME 白名单校验
- 日志脱敏（无密码/Token明文）

## 已知限制

- 支付：模拟支付（开发环境），非真实微信/支付宝
- 搜索：MySQL 全文索引，未集成 Elasticsearch
- 部署：单机 Docker Compose，非 K8s 集群

## 许可证

MIT
