import dayjs from 'dayjs'

/**
 * 格式化日期时间
 * @param {string|Date} date - 日期
 * @param {string} format - 格式模板，默认 'YYYY-MM-DD HH:mm:ss'
 * @returns {string} 格式化后的日期字符串
 */
export function formatDateTime(date, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!date) return ''
  return dayjs(date).format(format)
}

export function formatDate(date) {
  return formatDateTime(date, 'YYYY-MM-DD')
}

export function formatTime(date) {
  return formatDateTime(date, 'HH:mm:ss')
}
