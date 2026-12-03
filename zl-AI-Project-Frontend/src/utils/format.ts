import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

/** 格式化为完整的日期时间，如 2026-12-03 14:00:00 */
export const formatDateTime = (time?: string) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '未知'
}

/** 格式化为相对时间，如 3 分钟前 */
export const formatRelativeTime = (time?: string) => {
  return time ? dayjs(time).fromNow() : '未知'
}
