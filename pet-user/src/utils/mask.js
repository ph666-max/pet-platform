/**
 * 手机号脱敏：138****1234
 * @param {string} phone
 * @returns {string}
 */
export function maskPhone(phone) {
  if (!phone || typeof phone !== 'string') return '--'
  if (phone.length < 7) return phone
  return phone.slice(0, 3) + '****' + phone.slice(-4)
}

/**
 * 姓名脱敏：张*
 * @param {string} name
 * @returns {string}
 */
export function maskName(name) {
  if (!name || typeof name !== 'string') return '--'
  if (name.length <= 1) return name
  return name[0] + '*'
}
