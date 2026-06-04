# D54 安全审计报告

## 执行时间
2026-05-25 00:18 ~ 00:20

## 审计范围
SQL注入 / XSS / 越权 / 脱敏 / 文件上传 / API限流

---

## 1. SQL注入检查 ✅ 通过

**结论**: 未发现 SQL 字符串拼接。

所有数据库查询使用 MyBatis-Plus `LambdaQueryWrapper`，底层自动参数化为 `#{}` 占位符。无 `mapper.xml` 文件，无 `${}` 字符串拼接。

RateLimitAspect 中有字符串拼接 `"rate:" + uri + ":" + userId`，但这是 Redis key 拼接（非 SQL），不构成注入风险。

---

## 2. XSS / 输入校验 ✅ 通过

**结论**: 输入校验覆盖充分。

- DTO 层 @Valid 注解: 73 处
- Controller 层 @Valid 注解: 29 处
- 所有用户输入入口（@RequestBody/@RequestParam）均经过 @Valid + @NotNull/@NotBlank/@Size 校验

---

## 3. 越权检查 ✅ 通过

| 场景 | 预期 | 实际 | 结果 |
|------|------|------|------|
| 无Token → /v1/admin/dashboard | 401 | blocked | ✅ |
| 普通用户 → /v1/admin/dashboard | 403 | 403 | ✅ |
| 普通用户 → /v1/admin/roles | 403 | 403 | ✅ |
| 用户A → 查看用户B订单 | 404 | 404 | ✅ |
| 用户A → 取消用户B订单 | 404 | 404 | ✅ |
| 用户A → 评价用户B订单 | 404 | 404 | ✅ |

---

## 4. 脱敏检查 ⚠️ 需关注

| 项目 | 状态 | 说明 |
|------|------|------|
| 日志含 password | ✅ | 未发现 |
| 日志含 token | ✅ | 未发现 |
| VO 返回 password 字段 | ✅ | UserVO 不含 password |
| 手机号脱敏(138****1234) | ⚠️ | **未实现**。AddressVO/EmployeeVO/UserVO 中 phone 字段明文返回 |

**修复建议**: 在 VO 的 getPhone() 方法中脱敏，或创建 Jackson 序列化注解。

---

## 5. 文件上传 ⚠️ 需关注

**结论**: MinIO 预签名 URL 直传模式下，文件不经后端，但 `/v1/files/presigned-url` 接口**未校验文件类型**。

**修复建议**: 在 presigned-url 接口中校验 contentType 参数，白名单仅允许 `jpg|jpeg|png|gif|mp4|pdf`。

---

## 6. @RateLimit 覆盖 ⚠️ 不完整

| 接口 | @RateLimit | 说明 |
|------|------------|------|
| POST /v1/auth/register | ✅ 已有 | 60s内10次 |
| POST /v1/auth/login | ✅ 已有 | 60s内10次 |
| POST /v1/coupons/{id}/claim | ❌ **缺失** | 领券需防刷 |
| POST /v1/orders | ❌ **缺失** | 下单需防刷 |
| POST /v1/reviews | ❌ **缺失** | 评价需防刷 |

**修复建议**: 为领券、下单、评价接口添加 @RateLimit。

---

## 漏洞汇总

| # | 严重度 | 类别 | 描述 | 修复建议 |
|---|--------|------|------|----------|
| V1 | P2 | 脱敏 | 手机号明文返回 | VO getPhone() 脱敏 |
| V2 | P1 | 文件上传 | presigned-url 未校验文件类型 | contentType 白名单校验 |
| V3 | P1 | 限流 | 领券接口无 @RateLimit | 添加 @RateLimit(maxRequests=5, timeWindowSeconds=60) |
| V4 | P1 | 限流 | 下单接口无 @RateLimit | 添加 @RateLimit(maxRequests=20, timeWindowSeconds=60) |
| V5 | P2 | 限流 | 评价接口无 @RateLimit | 添加 @RateLimit(maxRequests=10, timeWindowSeconds=60) |

## 结论

- **P0 漏洞**: 0 个
- **P1 漏洞**: 3 个（V2/V3/V4）
- **P2 漏洞**: 2 个（V1/V5）
- **整体评级**: 安全基础良好，SQL注入/越权/日志脱敏均已正确实现
