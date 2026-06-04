# 架构铁律（违反任何一条，代码直接废弃）

## [ARCH-001] 模块通信
- 禁止直接注入其他模块的 Mapper
- 必须通过 `XxxService` 接口调用

## [ARCH-002] 事务事件
- 跨模块写操作必须用 `@TransactionalEventListener(phase = AFTER_COMMIT)`
- 禁止使用 `@EventListener`

## [ARCH-003] 服务拆分
- 一个 ServiceImpl 注入超过 5 个依赖，或超过 3 个 Mapper，必须拆分
- 禁止上帝服务

## [ARCH-004] Controller 边界
- 只准做：参数校验 + 调 Service
- 禁止做：业务 if/else、金额计算、状态流转、try-catch 吞异常

## [DB-001] 数据规范
- 主键：BIGINT + 雪花算法（全表统一）
- 金额：DECIMAL(10,2)，禁止 Float/Double
- 状态：TINYINT + COMMENT 枚举值
- 时间：DATETIME
- 逻辑删除：is_deleted TINYINT DEFAULT 0
- 表名：小写下划线复数

## [API-001] 接口规范
- 前缀：`/api/v1/`
- 响应统一：`Result<T>` {code, msg, data, timestamp}
- GET 查、POST 增、PUT 改、DELETE 删

## [SEC-001] 安全
- 密码 BCrypt，日志绝不打印密码/Token
- 手机号脱敏：138****1234
- SQL 全部参数化，禁止字符串拼接
- 文件上传：服务端 MIME 二次校验 + 大小限制
