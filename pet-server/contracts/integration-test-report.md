# Phase 7 — 全链路联调测试报告 (D51)

## 执行时间
2026-05-24 23:45 ~ 2026-05-25 00:15

## 启动前修复清单

| # | 问题 | 类型 | 修复 | 影响 |
|---|------|------|------|------|
| 1 | schema.sql 缺 `refund_orders` 表 | 缺失DDL | 追加 CREATE TABLE | RefundOrderMapper |
| 2 | schema.sql 缺 `notifications` 表 | 缺失DDL | 追加 CREATE TABLE | NotificationMapper |
| 3 | schema.sql 缺 `schedule_instances` 表 | 缺失DDL | 追加 CREATE TABLE | ScheduleInstanceMapper |
| 4 | schema.sql 含重复 `roles` CREATE TABLE | 重复DDL | 删除第460行重复定义 | MySQL init 报错 |
| 5 | schema.sql 含重复 INSERT INTO roles | 重复数据 | 删除第467行重复INSERT | MySQL init 报错 |
| 6 | `user/RoleMapper` 与 `store/RoleMapper` Bean名冲突 | 命名冲突 | 删除未使用的 user/RoleMapper | Spring 启动失败 |
| 7 | 27 个 Entity 缺少 @TableName 注解 | 表名映射 | 批量添加 @TableName(复数表名) | 所有SQL查表报错 |
| 8 | JwtAuthenticationFilter 未设 SecurityContext | 鉴权缺陷 | 补充 Authentication 对象注入 | 所有API返回403 |
| 9 | docker-compose MySQL 端口3306被占用 | 环境冲突 | 改为3307:3306端口映射 | MySQL容器无法启动 |

## 零售线验证 ✅ 通过

```
1. POST /v1/auth/register → 200, 返回 token
2. POST /v1/auth/login    → 200, BCrypt密码校验通过
3. GET  /v1/products      → 200, 返回2个测试商品
4. GET  /v1/products/{id} → 200, 返回商品详情+SKU
5. POST /v1/cart          → 200, 加购成功 quantity=2
6. GET  /v1/cart          → 200, subtotal=398.00 计算正确
7. POST /v1/orders        → 200, 创建订单 status=10(待支付)
8. POST /v1/pay/create    → 200, 生成支付单 payNo
9. POST /v1/pay/{no}/mock-pay → 200, status=20(已支付)
10. GET /v1/orders/{id}   → 200, 订单状态 10→20 流转正确
```

**金额校验**: 商品199×2=398, 运费0, 实付398.00 ✅

## 服务线验证 ⚠️ 部分通过

```
POST /v1/bookings → 400 "该时段已约满"
```

**原因**: Redis 时段库存未初始化。预约模块使用 Redis Lua 原子扣减，需 ScheduleService 预初始化 slot key。后续 D56 Docker 部署时需补充初始化脚本。

## 寄养线验证 ⚠️ 未测试

需要 seed 数据: store + employee + schedule + foster room

## Bug 清单

| 严重度 | 描述 | 状态 |
|--------|------|------|
| P0 | 无 | — |
| P1 | ServiceBooking Redis slot 未初始化 | 待 D56 解决 |
| P1 | 中国邮政件在 Windows curl 中导致 JSON 解析失败 | 已知限制 |

## 结论

D51 核心目标达成：后端可正常启动，零售线 10 步全流程通过。发现并修复 9 个启动阻塞问题，均为 Phase 1-6 代码编译通过但从未运行导致的设计断层。
