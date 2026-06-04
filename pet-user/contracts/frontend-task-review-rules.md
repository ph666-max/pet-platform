# 前端任务卡审查规则 v1.0

> 版本：1.0 | 生效日期：2026-05-26
> 适用范围：`pet-user` 所有前端任务卡

---

## 一、核心问题与根治原则

### 核心问题

前端写页面，后端写接口，12 天后发现字段对不上、状态机冲突、联调爆炸。

### 根治方案：契约驱动开发（CDC）

| 原则 | 执行方式 | 违反后果 |
|------|---------|---------|
| **契约先行** | 每张前端卡的"输入契约"必须引用 `contracts/` 下已冻结文件，且带版本哈希 | 无契约引用，卡片直接驳回 |
| **Mock 即契约** | 前端 Mock 数据必须从 `api-contract.json` 的示例 Response 复制，禁止编造字段 | 编造字段导致联调时结构对不上 |
| **每卡必验** | 每张卡验收标准必须包含"契约一致性验证" | 无验证项，卡片视为未完成 |
| **双卡一联** | 每完成 2 张前端卡，必须产出 1 份"接口冒烟测试报告" | 未产出报告，后续卡片阻塞 |
| **状态机同源** | 所有状态判断必须引用 `contracts/frontend-state-machine.md`，禁止组件内硬编码 | 与后端状态流转冲突，代码废弃 |

---

## 二、前端任务卡标准结构（11 个必填项）

每张前端任务卡必须包含以下结构，缺一不可：

### 1. 风险等级

```
- [ ] P0（高危）— 涉及金额/支付/结算/库存/跨模块写操作
- [ ] P1（中危）— 涉及状态流转/新增对外 API 调用/数据表变更对齐
- [ ] P2（低危）— 纯 UI/查询/布局/样式/单模块内重构
```

### 2. 前置依赖

引用具体任务卡编号 + 状态 + 契约版本：

```
- [x] C01 项目骨架已完成（契约版本: api-v1-core@sha256:a1b2c3）
- [ ] C09a 数据层契约冻结（本卡阻塞，必须等 C09a 冻结后才能启动）
```

### 3. 输入契约（强制引用 contracts/ 下文件）

```
- @file contracts/frontend-api-mapping.md#a1b2c3d4
- @file contracts/frontend-state-machine.md#e5f6g7h8
- @file contracts/frontend-security-rules.md#i9j0k1l2
```

### 4. 后端关联点（本卡新增，解决割裂问题）

说明本卡涉及哪些后端接口/表/事件：

```
- 关联后端接口：POST /api/v1/orders（创建订单）
- 关联后端表：orders, order_items
- 关联后端事件：OrderCreatedEvent
- 对齐方式：Mock Server（基于 api-contract.json 示例 Response）→ 后端就绪后替换 BaseURL 联调
```

### 5. 交付文件（≤5 个，超出必须拆 a/b/c）

```
1. src/views/xxx.vue
2. src/composables/xxx.js
3. src/api/xxx.js
4. src/stores/xxx.js
5. src/components/xxx.vue
```

### 6. 验收标准（逐条可勾选）

**必含项**：

- [ ] `npm run build` 编译通过
- [ ] ESLint 全部通过
- [ ] **四态验证**：本卡涉及的页面/组件具备 loading → empty → error → success 四种状态
- [ ] **契约一致性验证**：本卡调用的 API 请求参数结构、响应数据结构、错误码处理与 `api-contract.json` 完全一致

**按需项（根据风险等级）**：

- [ ] 核心异常分支已覆盖（P0/P1）
- [ ] 涉及金额计算 → decimal.js 精度校验通过（P0）
- [ ] 涉及状态流转 → `canTransition()` 覆盖所有转移路径（P1）
- [ ] 涉及并发/幂等 → 快速连续操作测试通过（P0）
- [ ] 涉及安全 → 加密/脱敏验证通过（P0/P1）

### 7. 禁止事项（必须引用 rules.md 中的前端映射编号）

```
- [ ] [FE-ARCH-001] 禁止 Store 间直接 import 调用
- [ ] [FE-ARCH-004] 禁止 .vue 组件内写金额计算/状态流转判断
- [ ] [FE-DB-001] 禁止前端生成 ID，金额必须使用 decimal.js
- [ ] [FE-SEC-001] 禁止明文存储 Token，禁止 console.log 敏感信息
```

### 8. 接口冒烟测试报告（双卡一联强制项）

本卡完成后，提供以下证明：

- [ ] 前端发出的请求体结构与契约请求体字段 100% 对齐（DevTools Network 截图）
- [ ] 前端处理的响应码分支覆盖：200 / 400 / 401 / 409 / 422 / 502
- [ ] Mock Server 替换为真实后端 BaseURL 后，至少 1 条核心链路通顺

### 9. 影响面声明（P0/P1 强制）

```
- 前端 Store：涉及哪些 Store 的 state/getters/actions 变更
- 前端 API 模块：新增/修改哪些 api/*.js 文件
- 前端路由：新增/变更哪些路由
- 下游组件：哪些视图组件依赖本卡交付的文件
- 后端联调阻塞点：本卡是否需要后端接口已就绪才能验收
```

---

## 三、前后端强制联调机制（5 层锁）

### 第一层锁：契约版本锁

- `contracts/` 目录下的文件一旦冻结，生成版本哈希（如 `frontend-api-mapping.md#a1b2c3d4`）
- 前端卡片"输入契约"栏必须写明引用的契约版本
- 后端修改契约 → 必须升级版本号 → 前端所有引用该契约的卡片必须重新验证

### 第二层锁：Mock 对齐锁

- 前端开发时禁止使用随意编造的 Mock 数据
- Mock 数据必须从契约示例 Response 复制
- 如果契约中没有某字段的示例，**禁止前端先假设该字段存在**——必须先找后端补契约
- 首批 Mock 数据可直接从现有 `pet-user/lib/mock-data.ts` 翻译，但必须与契约字段名严格对齐

### 第三层锁：每卡必验锁

- 每张前端卡片的验收标准第 4 条必须是"契约一致性验证"
- 验证方式（三选一）：
  - **选项 A**：提供 DevTools Network 截图，证明请求体字段与契约请求体一致
  - **选项 B**：提供 Mock Server 日志，证明前端按契约格式发起请求并正确解析响应
  - **选项 C**：直接与后端联调，提供 curl 命令及响应截图

### 第四层锁：双卡一联锁

- 每完成 2 张前端卡，必须产出 1 份《接口冒烟测试报告》
- 报告路径：`pet-user/docs/smoke-tests/smoke-NN.md`
- 报告内容：
  - 本周期内前端新增/修改的 API 调用清单
  - 每个接口的请求体与契约对比（字段名、类型、必填性）
  - 每个接口的响应处理分支（成功/失败/异常）
  - 与后端实际联调的通过状态（通过/阻塞/待后端修复）
- **未产出报告 → 第 3 张卡禁止启动**

### 第五层锁：状态机同源锁

- 所有涉及状态流转的前端代码，必须引用 `contracts/frontend-state-machine.md`
- `utils/constants.js` 中的 `ORDER_TRANSITIONS`、`canTransition()` 必须与后端 `state-machine.json` 完全一致
- 后端修改状态机 → 前端 `constants.js` 必须同步更新
- 验证方式：`diff utils/constants.js contracts/frontend-state-machine.md` 中状态码和转移路径为 0

---

## 四、单周期交付强制清单

按 0.5 天/1 天粒度，每个周期结束时，前端必须交付以下**可对接后端**的产物：

| 卡 | 联调关联产出要求 | 禁止事项 |
|----|---------------|---------|
| C01a 项目骨架 | `api/request.js` 必须能解析 `Result<T>` 结构；`api/*.js` 目录建立，每个模块有函数签名（与契约对齐） | 禁止只搭 Vite 空壳，没有 API 层 |
| C01b 安全基础层 | `utils/crypto.js` encrypt/decrypt 可调；`utils/mask.js` maskPhone 可调；拦截器判断 `response.data.code` | 禁止硬编码加密密钥 |
| C02 用户认证 | `api/auth.js` 请求体/响应体与契约一致；`stores/auth.js` 持久化策略 sessionStorage + AES；接口冒烟测试 | 禁止只画登录弹窗 UI，没有真实请求结构 |
| C03 商品列表 | `api/product.js` Query Params 与契约完全一致；分页逻辑与 `{records, total, page, size}` 对齐 | 禁止分页参数与后端对不上 |
| C04 活体展示 | `api/livepet.js` 响应字段（chipId/pedigree/vaccineRecords/videoUrl）与契约一致 | 禁止编造字段 |
| C08 购物车 | `api/cart.js` 完整 CRUD；重点：`GET /cart/checkout` 结算预计算接口联调 | 禁止前端自己算运费，与后端预计算对齐 |
| C09a 结算数据层 | 冻结 `api/order.js` + `api/payment.js` 签名；产出《C09a 契约冻结确认书》 | 禁止无契约冻结直接进入 C09b |
| C09b 结算业务层 | useCheckout*.js 通过 Mock Server 验证；产出《结算链路冒烟测试报告》 | 禁止只写逻辑，未验证请求格式 |
| C09c 结算接口层 | Checkout.vue + Pay.vue 与后端联调；支付轮询与 30min 超时规则对齐 | 禁止前端自己定超时规则 |
| C10 服务预约 | `api/booking.js` 与契约对齐；`GET /bookings/slots` 联调验证 available 字段 | 禁止前端硬编码时段 |
| C11 订单列表 | 状态展示与 `state-machine.json` 一致；操作按钮通过 `canTransition()` 校验 | 禁止组件内硬编码 `if (status === 10)` |
| C13 安全验证 | 全量走查：Token AES、手机号脱敏、禁止 console.log、文件上传 MIME 校验 | 禁止只改几个组件，没有全局审计 |

---

## 五、联调比例量化指标

| 指标 | 目标值 | 检查方式 |
|------|--------|---------|
| 契约引用覆盖率 | 100% | 每张卡必须有 `@file contracts/...` 引用 |
| Mock 数据真实率 | 100% | Mock 数据必须从契约示例复制 |
| 接口冒烟测试产出率 | 每 2 张卡 1 份报告 | 检查 `pet-user/docs/smoke-tests/` 目录 |
| 状态机同源率 | 100% | `utils/constants.js` 与 `state-machine.json` diff 为 0 |
| 后端接口实际联调率 | P0 卡 100%，P1 卡 ≥80%，P2 卡 ≥50% | 检查卡片"接口冒烟测试报告" |
| 契约变更感知率 | 100% | 后端改契约 → 前端卡片重新验证 |

---

## 六、任务卡模板（可直接复制使用）

```markdown
## 任务卡 #C[编号]: [标题]

### 风险等级
- [ ] P0（高危）
- [ ] P1（中危）
- [ ] P2（低危）

### 前置依赖
- [x] C[xx] [描述] 已完成（契约版本: [文件名]#[哈希]）
- [ ] C[xx] [描述]（本卡阻塞）

### 输入契约
- @file contracts/frontend-api-mapping.md#[哈希]
- @file contracts/frontend-state-machine.md#[哈希]
- @file contracts/frontend-security-rules.md#[哈希]

### 后端关联点
- 关联后端接口：[方法] [路径]（[说明]）
- 关联后端表：[表名]
- 关联后端事件：[事件名]
- 对齐方式：[Mock Server / 直接联调 / 契约冻结]

### 交付文件（≤5 个）
1. 
2. 
3. 
4. 
5. 

### 验收标准
- [ ] `npm run build` 编译通过
- [ ] ESLint 全部通过
- [ ] 四态验证：loading → empty → error → success
- [ ] 契约一致性验证：请求结构/响应结构/错误码与契约一致
- [ ] 接口冒烟测试报告已产出（附截图/curl）

### 禁止事项
- [ ] [FE-ARCH-001] 禁止 Store 间直接 import
- [ ] [FE-ARCH-004] 禁止 .vue 组件内写业务逻辑
- [ ] [FE-DB-001] 禁止前端生成 ID，金额用 decimal.js
- [ ] [FE-SEC-001] 禁止明文存 Token，禁止 console.log 敏感信息

### 影响面声明
- 前端 Store：
- 前端 API 模块：
- 前端路由：
- 下游组件：
- 后端联调阻塞点：
```

---

## 七、执行判断标准

**前端每张卡完成后，必须能回答三个问题**：

1. 我调用的 API 请求体和后端契约完全一致吗？
2. 我处理的后端响应结构是契约里定义的吗？
3. 如果我这张卡的代码现在接到后端真实接口上，能直接跑通吗？

**三个问题有一个"否" → 卡片打回重做。**
