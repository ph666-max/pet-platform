# 用户端 Web — 状态机映射

> 来源：`pet-server/contracts/state-machine.json` + 后端枚举类
> 冻结日期：2026-05-26
> 适用范围：`pet-user/src/utils/constants.js` + `composables/useOrder.js`

---

## 一、订单类型枚举

| code | 常量名 | 说明 |
|------|--------|------|
| 1 | `RETAIL` | 零售订单（买商品） |
| 2 | `SERVICE` | 服务订单（美容/洗澡/疫苗/寄养） |
| 3 | `FOSTER` | 寄养订单 |

---

## 二、订单状态码（统一）

| code | 常量名 | 展示文案 |
|------|--------|---------|
| 10 | `PENDING_PAYMENT` | 待支付 |
| 20 | `PENDING_SHIP_OR_ARRIVAL` | 待发货（零售）/ 待到店（服务） |
| 30 | `IN_TRANSIT_OR_SERVICE` | 运输中（零售）/ 服务中（服务） |
| 40 | `PENDING_REVIEW` | 待评价 |
| 50 | `COMPLETED` | 已完成 |
| 99 | `CANCELLED` | 已取消 |

---

## 三、状态转移规则

```
零售订单（type=1）：
  10 → [20, 99]    待支付 → 待发货 | 已取消
  20 → [30, 99]    待发货 → 运输中 | 已取消
  30 → [40]        运输中 → 待评价
  40 → [50]        待评价 → 已完成

服务订单（type=2）：
  10 → [20, 99]    待支付 → 待到店 | 已取消
  20 → [30, 99]    待到店 → 服务中 | 已取消
  30 → [40]        服务中 → 待评价
  40 → [50]        待评价 → 已完成

寄养订单（type=3）：
  10 → [20, 99]    待支付 → 待到店 | 已取消
  20 → [30, 99]    待到店 → 寄养中 | 已取消
  30 → [40]        寄养中 → 待评价
  40 → [50]        待评价 → 已完成
```

---

## 四、前端校验函数

> 在 `utils/constants.js` 中定义，所有状态变更必须经过此函数校验，禁止组件中硬编码 if/else。

```js
// 状态转移映射表
export const ORDER_TRANSITIONS = {
  1: { // RETAIL
    10: [20, 99],
    20: [30, 99],
    30: [40],
    40: [50],
  },
  2: { // SERVICE
    10: [20, 99],
    20: [30, 99],
    30: [40],
    40: [50],
  },
  3: { // FOSTER
    10: [20, 99],
    20: [30, 99],
    30: [40],
    40: [50],
  },
}

/** 校验状态转移是否合法 */
export function canTransition(orderType, fromStatus, toStatus) {
  const allowed = ORDER_TRANSITIONS[orderType]?.[fromStatus]
  if (!allowed) return false
  return allowed.includes(toStatus)
}

/** 获取当前状态可到达的下一个状态列表 */
export function getNextStatuses(orderType, currentStatus) {
  return ORDER_TRANSITIONS[orderType]?.[currentStatus] || []
}
```

---

## 五、预约状态码（独立于订单）

| code | 常量名 | 展示文案 |
|------|--------|---------|
| 0 | `BOOKING_PENDING` | 待确认 |
| 1 | `BOOKING_CONFIRMED` | 已确认（待到店） |
| 2 | `BOOKING_IN_PROGRESS` | 服务中 |
| 3 | `BOOKING_COMPLETED` | 已完成 |
| 4 | `BOOKING_CANCELLED` | 已取消 |

### 预约状态转移

```
0 → [1, 4]      待确认 → 已确认 | 已取消
1 → [2, 4]      已确认 → 服务中 | 已取消
2 → [3]          服务中 → 已完成
```

---

## 六、寄养状态码

| code | 常量名 | 展示文案 |
|------|--------|---------|
| 0 | `FOSTER_PENDING` | 待入住 |
| 1 | `FOSTER_CHECKED_IN` | 寄养中 |
| 2 | `FOSTER_SETTLED` | 已结算 |
| 3 | `FOSTER_CANCELLED` | 已取消 |

### 寄养状态转移

```
0 → [1, 3]      待入住 → 寄养中 | 已取消
1 → [2]          寄养中 → 已结算
```

---

## 七、支付超时规则

| 规则 | 值 | 说明 |
|------|-----|------|
| 待支付订单超时取消 | 30 分钟 | 前端倒计时用，超时后停止轮询 |
| 支付状态轮询间隔 | 2 秒 | 前端轮询 `GET /pay/status/{orderId}` |
| 最大轮询次数 | 30 次 | 30 × 2s = 60s 后停止，避免无限轮询 |

---

## 八、前端展示规则

### 根据订单 type + status 确定操作按钮

| type | status | 可用操作 |
|------|--------|---------|
| 1 (零售) | 10 (待支付) | **去支付** / 取消订单 |
| 1 | 20 (待发货) | 取消订单 |
| 1 | 30 (运输中) | (无操作，查看物流) |
| 1 | 40 (待评价) | **去评价** |
| 1 | 50 (已完成) | 再次购买 |
| 2 (服务) | 10 (待支付) | **去支付** / 取消订单 |
| 2 | 20 (待到店) | 取消预约 |
| 2 | 30 (服务中) | (无操作，等待完工) |
| 2 | 40 (待评价) | **去评价** |
| 2 | 50 (已完成) | 再次预约 |
| 3 (寄养) | 10 (待支付) | **去支付** / 取消 |
| 3 | 20 (待到店) | 取消寄养 |
| 3 | 30 (寄养中) | 查看日志 |
| 3 | 40 (待评价) | **去评价** |
| 3 | 50 (已完成) | 再次预约 |

### 订单时间轴节点

**零售订单**：下单 → 支付 → 发货 → 运输 → 签收 → 评价

**服务订单**：下单 → 支付 → 到店 → 核销 → 服务中 → 完工 → 评价

**寄养订单**：下单 → 支付 → 入住 → 每日日志… → 退房结算 → 评价

---

## 九、禁止事项

- [ ] [ARCH-004] 禁止在组件中硬编码状态码（`if (order.status === 10)`），必须通过 `utils/constants.js` 的 `ORDER_STATUS_MAP` 映射
- [ ] [ARCH-004] 禁止在组件中做状态转移判断，必须调 `canTransition(orderType, from, to)`
- [ ] 状态文案必须从 `ORDER_STATUS_MAP` / `BOOKING_STATUS_MAP` 取值，禁止写死字符串
