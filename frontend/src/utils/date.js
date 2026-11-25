/**
 * 全局时间格式化工具函数
 * 统一处理系统中所有时间的格式化显示
 */

/**
 * 格式化日期时间 -> yyyy-MM-dd HH:mm:ss
 * @param {string|Date|number} value 时间值
 * @returns {string} 格式化后的日期时间字符串
 */
export function formatTime(value) {
  if (!value) return ''
  const date = new Date(value)
  if (isNaN(date.getTime())) return ''
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

/**
 * 格式化日期 -> yyyy-MM-dd
 * @param {string|Date|number} value 时间值
 * @returns {string} 格式化后的日期字符串
 */
export function formatDate(value) {
  if (!value) return ''
  const date = new Date(value)
  if (isNaN(date.getTime())) return ''
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

/**
 * 格式化为年月 -> yyyy-MM
 * @param {string|Date|number} value 时间值
 * @returns {string} 格式化后的年月字符串
 */
export function formatMonth(value) {
  if (!value) return ''
  const date = new Date(value)
  if (isNaN(date.getTime())) return ''
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  return `${year}-${month}`
}

/**
 * 获取相对时间描述(如"3分钟前")
 * @param {string|Date|number} value 时间值
 * @returns {string} 相对时间描述
 */
export function timeAgo(value) {
  if (!value) return ''
  const date = new Date(value)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 30) return `${days}天前`
  return formatDate(value)
}
