# 用户端 Web — 前端安全规则

> 来源：`pet-server/contracts/rules.md` 前端映射
> 冻结日期：2026-05-26
> 适用范围：`pet-user` 全部代码

---

## 规则映射表（后端铁律 → 前端落地方案）

| 后端铁律 | 前端映射规则编号 | 说明 |
|----------|---------------|------|
| [ARCH-001] 禁止跨模块注入 Mapper | **[FE-ARCH-001]** | Store 之间禁止直接 `import { useXxxStore }`，跨 Store 通信必须通过 `utils/eventBus.js`（mitt） |
| [ARCH-002] 跨模块写必须 @TransactionalEventListener | **[FE-ARCH-002]** | 多步骤操作（结算/预约）必须有事务日志 + 补偿回滚机制（Saga 模式） |
| [ARCH-003] 禁止上帝 Service（>5 依赖） | **[FE-ARCH-003]** | 单个 Composable 注入依赖 >5 个必须拆分 |
| [ARCH-004] Controller 不做业务逻辑 | **[FE-ARCH-004]** | `views/*.vue` 只做参数校验 + 调 Composable，禁止金额计算、状态流转判断、try-catch 吞异常 |
| [DB-001] 主键雪花算法 | **[FE-DB-001]** | **前端禁止生成 ID**。所有 ID 由后端返回。前端新建记录用临时 UUID 占位，提交后以后端返回的 ID 替换。金额计算必须使用 `decimal.js`，禁止原生浮点运算 |
| [API-001] 统一响应 Result\<T\> | **[FE-API-001]** | `api/request.js` 响应拦截器必须判断 `response.data.code !== 200`（非 HTTP status），调用方接收的是 `data` 字段 |
| [SEC-001] 安全 | **[FE-SEC-001]** | 见下方安全规则详情 |

---

## 安全规则详情

### [FE-SEC-001] 存储安全

| 数据 | 存储位置 | 加密 | 原因 |
|------|---------|------|------|
| Token | `sessionStorage` | AES 加密（crypto-js） | 关标签页即清除；AES 防 XSS 读取 |
| 手机号（展示） | — | 脱敏为 `138****1234` | `utils/mask.js → maskPhone()` |
| 购物车草稿 | `localStorage` | 不加密 | 数据不敏感；加密会导致高频写入性能灾难 |
| 订单/预约/宠物/地址 | 不持久化 | — | 以服务端为准，mount 时从 API 拉取 |
| 结算事务日志 | `localStorage` | 不加密 | 结算完即清除；存快照用于回滚 |
| 加密密钥 | `import.meta.env.VITE_STORAGE_KEY` | 不硬编码 | `.env` 文件定义，不提交 Git |

### [FE-SEC-002] 日志安全

- [ ] **禁止** `console.log(token)`, `console.log(password)`, `console.log(phone)`
- [ ] **禁止** 任何 `console.log` 输出用户的敏感信息
- [ ] 开发环境允许 `console.log` 调试数据，但必须确认无敏感字段
- [ ] 生产构建（`vite build`）自动移除 `console.log`（Vite 默认配置）

### [FE-SEC-003] XSS 防护

- [ ] 用户输入全部通过 `v-text` / `{{ }}` 渲染（Vue 默认转义 HTML）
- [ ] **禁止** 使用 `v-html` 渲染用户生成的内容
- [ ] URL 参数/路由参数不直接拼接到 DOM，通过 Vue 响应式绑定
- [ ] 富文本内容（如评价文字）必须经过 DOMPurify 清洗后再渲染

### [FE-SEC-004] CSRF / 请求伪造

- [ ] Token 通过 Axios 拦截器自动注入 `Authorization: Bearer {token}` 请求头
- [ ] **禁止** 将 Token 放在 URL query string 中传递
- [ ] 支付、下单、退款等写操作接口，后端已加 `@RateLimit` 防刷，前端配合按钮 loading+disabled 做幂等保护

### [FE-SEC-005] 文件上传安全

- [ ] 前端使用预签名 URL 直传 MinIO（不经过后端转发）
- [ ] 上传前校验：文件类型白名单 `jpg/jpeg/png/gif/mp4/pdf`、大小 ≤10MB（图片）/ ≤50MB（视频）
- [ ] **禁止** 信赖 `input[accept]` 属性，必须通过 JavaScript 校验 `file.type` 和 `file.size`
- [ ] 提交表单时只传 `objectKey`，不传原始文件

---

## Composables 依赖上限规则

> 对应 [FE-ARCH-003]

| Composable | 最大依赖数 | 当前规划 | 状态 |
|------------|-----------|---------|------|
| `useAuth.js` | 3 (authStore, api/auth, router) | 3 | ✅ |
| `useProduct.js` | 3 (api/product, route, debounce) | 3 | ✅ |
| `useCheckout.js` (Facade) | 4 (useCheckoutCart, useCheckoutAddress, useCheckoutCoupon, useCheckoutPayment) | 4 | ✅ |
| `useCheckoutCart.js` | 2 (cartStore, api/cart) | 2 | ✅ |
| `useCheckoutAddress.js` | 2 (addressStore, api/delivery) | 2 | ✅ |
| `useCheckoutCoupon.js` | 2 (couponStore) | 1 | ✅ |
| `useCheckoutPayment.js` | 4 (api/order, api/payment, api/coupon, orderStore, cartStore) | 5 — **需拆分** | ⚠️ |

### useCheckoutPayment.js 拆分方案

```
useCheckoutPayment.js（当前 5 个依赖）拆为：

useCheckoutOrder.js     → api/order, orderStore（2个）    # 创建订单 + 回滚
useCheckoutPayment.js   → api/payment（1个）              # 调支付 + 轮询 + 回滚
useCheckoutCartCleanup.js → cartStore（1个）              # 清空购物车 + 恢复快照

useCheckout.js (Facade) → 依赖数调整为 5 个（拆后合规）
```

---

## Store 间通信规则

> 对应 [FE-ARCH-001]

```
✅ 允许：
  - Composable 读取多个 Store 的 getter（只读，不写）
  - CartStore.totalItems 被 Header.vue 读取显示角标
  - 通过 mitt 发布事件，其他 Store/组件监听

❌ 禁止：
  - CartStore 的 action 直接调用 OrderStore.createOrder()
  - Composable A 直接 import Composable B（应通过 Facade 编排）
  - Store A 的 action 直接调 api/B.js（跨模块 API 必须通过 Composable）

✅ 跨模块通信流程：
  商品详情"加入购物车" → mitt.emit('cart:add', product)
  → cartStore 监听 'cart:add' → addItem(product)
  → Header.vue 的 cartStore.totalItems 自动更新角标
```

---

## 接口调用规则

> 对应 [FE-API-001]

```js
// ❌ 禁止
import axios from 'axios'
axios.post('/api/v1/orders', data)

// ✅ 正确
// api/order.js
import request from '@/api/request'
export function createOrder(data) {
  return request({ url: '/v1/orders', method: 'post', data })
}

// views/checkout/Index.vue
import { createOrder } from '@/api/order'
const result = await createOrder(orderData)
// result 已经是 body.data，因为 request.js 拦截器已解包
```

---

## 构建安全

- [ ] `.env` 文件加入 `.gitignore`（含 `VITE_STORAGE_KEY`）
- [ ] `.env.example` 提供模板（不含真实密钥）
- [ ] `vite build` 生产构建开启 sourcemap: false（或 hidden-source-map）
- [ ] Nginx 配置 CSP 头，限制 script-src

---

## 前端代码审查 Checklist

> 每张任务卡完成后逐项对照

- [ ] **[FE-ARCH-001]** `.vue` 文件/Store 中有没有直接 `import { useXxxStore }` 并调用其 action？（跨 Store 必须通过 eventBus）
- [ ] **[FE-ARCH-002]** 多步骤操作有没有事务日志 + 失败回滚？
- [ ] **[FE-ARCH-003]** 这个 Composable 注入了几个依赖？超过 5 个了吗？
- [ ] **[FE-ARCH-004]** `.vue` 文件中有没有写金额计算、状态码 if/else、运费规则？（必须在 Composable 中）
- [ ] **[FE-DB-001]** 有没有前端生成 ID（`Date.now()`, `Math.random()`）的代码？金额有没有用 `decimal.js`？
- [ ] **[FE-API-001]** API 调用有没有经过 `api/` 模块？拦截器判断的是 `response.data.code` 还是 `response.status`？
- [ ] **[FE-SEC-001]** Token 存在 sessionStorage 且是密文吗？手机号展示脱敏了吗？密码/Token 有没有 console.log？
- [ ] **[FE-SEC-005]** 文件上传前有没有 JS 端校验 MIME 类型和大小？
