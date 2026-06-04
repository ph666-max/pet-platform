// ===== 来源：contracts/state-machine.json + contracts/frontend-state-machine.md =====

// 订单类型
export const ORDER_TYPE_MAP = {
  1: '零售订单',
  2: '服务订单',
  3: '寄养订单',
}

// 订单状态码
export const ORDER_STATUS_MAP = {
  10: '待支付',
  20: '待发货/待到店',
  30: '运输中/服务中',
  40: '待评价',
  50: '已完成',
  98: '退款中',  // MOCK_PLACEHOLDER: 联调时映射至后端实际退款状态码
  99: '已取消',
}

// 订单状态转移矩阵
export const ORDER_TRANSITIONS = {
  1: { // RETAIL
    10: [20, 99],
    20: [30, 98, 99],
    30: [40, 98],
    40: [50],
    98: [99],
  },
  2: { // SERVICE
    10: [20, 99],
    20: [30, 98, 99],
    30: [40, 98],
    40: [50],
    98: [99],
  },
  3: { // FOSTER
    10: [20, 99],
    20: [30, 98, 99],
    30: [40, 98],
    40: [50],
    98: [99],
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

// 预约状态
export const BOOKING_STATUS_MAP = {
  10: '待支付',
  20: '待到店',
  30: '服务中',
  40: '待评价',
  50: '已完成',
  99: '已取消',
}

// 寄养状态
export const FOSTER_STATUS_MAP = {
  10: '待入住',
  20: '寄养中',
  30: '已退房',
  99: '已取消',
}

// 服务类型
export const SERVICE_TYPE_MAP = {
  grooming: '宠物美容',
  bath: '宠物洗澡',
  boarding: '宠物寄养',
  vaccine: '疫苗接种',
}

// 商品分类
export const PRODUCT_CATEGORY_MAP = {
  food: '主粮',
  toy: '玩具',
  medical: '医疗用品',
  accessory: '配饰',
}

// 支付超时
export const PAY_TIMEOUT_MINUTES = 30
export const PAY_POLL_INTERVAL_MS = 2000
export const PAY_POLL_MAX_RETRIES = 30
