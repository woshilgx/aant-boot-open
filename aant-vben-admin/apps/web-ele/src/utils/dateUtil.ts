/**
 * 
 * 
 * 
// 在 Vue 组件中使用
import { useDateUtils, parseTime, getRelativeTime } from '#/utils/dateUtil';

// 组合式函数方式
const { currentTime, formatCurrentTime } = useDateUtils();

// 直接函数调用
const formattedDate = parseTime(new Date(), '{y}年{m}月{d}日');
const relativeTime = getRelativeTime('2023-01-01');

 * 
 * 
 */
import { ref } from 'vue';

// 日期格式化配置接口
export interface DateFormatConfig {
  time?: Date | number | string;
  pattern?: string;
}

// 日期格式化选项接口
export interface DateFormatOptions {
  showTime?: boolean;
  showWeek?: boolean;
}

/**
 * 日期时间格式化函数
 * @param time 时间值，可以是 Date 对象、时间戳或日期字符串
 * @param pattern 格式化模式，默认 '{y}-{m}-{d} {h}:{i}:{s}'
 * @returns 格式化后的日期字符串
 */
export function parseTime(
  time?: Date | number | string, 
  pattern?: string
): string | null {
  if (!time) {
    return null;
  }

  const format = pattern || '{y}-{m}-{d} {h}:{i}:{s}';
  let date: Date;

  if (time instanceof Date) {
    date = time;
  } else {
    if (typeof time === 'string' && /^[0-9]+$/.test(time)) {
      time = parseInt(time, 10);
    } else if (typeof time === 'string') {
      time = time.replace(/-/gm, '/');
    }
    
    if (typeof time === 'number' && time.toString().length === 10) {
      time = time * 1000;
    }
    
    date = new Date(time);
  }

  // 检查日期是否有效
  if (isNaN(date.getTime())) {
    console.error('Invalid date:', time);
    return null;
  }

  const formatObj: Record<string, number> = {
    y: date.getFullYear(),
    m: date.getMonth() + 1,
    d: date.getDate(),
    h: date.getHours(),
    i: date.getMinutes(),
    s: date.getSeconds(),
    a: date.getDay()
  };

  const timeStr = format.replace(/{([ymdhisa])+}/g, (result, key) => {
    let value = formatObj[key];
    
    if (key === 'a') {
      return ['日', '一', '二', '三', '四', '五', '六'][value];
    }
    
    if (result.length > 0 && value < 10) {
      value = `0${value}`;
    }
    
    return value?.toString() || '0';
  });

  return timeStr;
}

/**
 * 获取相对时间描述（如：刚刚、3分钟前、2小时前等）
 * @param time 时间值
 * @returns 相对时间描述
 */
export function getRelativeTime(time: Date | number | string): string {
  const date = new Date(time);
  const now = new Date();
  const diffInMs = now.getTime() - date.getTime();
  const diffInSeconds = Math.floor(diffInMs / 1000);
  const diffInMinutes = Math.floor(diffInSeconds / 60);
  const diffInHours = Math.floor(diffInMinutes / 60);
  const diffInDays = Math.floor(diffInHours / 24);

  if (diffInSeconds < 60) {
    return '刚刚';
  } else if (diffInMinutes < 60) {
    return `${diffInMinutes}分钟前`;
  } else if (diffInHours < 24) {
    return `${diffInHours}小时前`;
  } else if (diffInDays < 7) {
    return `${diffInDays}天前`;
  } else {
    return parseTime(date, '{y}-{m}-{d}') || '';
  }
}

/**
 * 格式化日期范围
 * @param startTime 开始时间
 * @param endTime 结束时间
 * @param pattern 格式化模式
 * @returns 格式化后的日期范围字符串
 */
export function formatTimeRange(
  startTime?: Date | number | string,
  endTime?: Date | number | string,
  pattern?: string
): string {
  if (!startTime || !endTime) {
    return '';
  }

  const startStr = parseTime(startTime, pattern);
  const endStr = parseTime(endTime, pattern);

  if (!startStr || !endStr) {
    return '';
  }

  return `${startStr} ~ ${endStr}`;
}

/**
 * 检查日期是否在今天
 * @param time 时间值
 * @returns 是否在今天
 */
export function isToday(time: Date | number | string): boolean {
  const date = new Date(time);
  const today = new Date();
  
  return (
    date.getDate() === today.getDate() &&
    date.getMonth() === today.getMonth() &&
    date.getFullYear() === today.getFullYear()
  );
}

/**
 * 获取日期所在周的开始和结束日期
 * @param time 时间值
 * @returns 周开始和结束日期
 */
export function getWeekRange(time: Date | number | string): { start: Date; end: Date } {
  const date = new Date(time);
  const day = date.getDay();
  const start = new Date(date);
  start.setDate(date.getDate() - day + (day === 0 ? -6 : 1)); // 周一开始
  const end = new Date(start);
  end.setDate(start.getDate() + 6); // 周日结束

  // 重置时间为 00:00:00
  start.setHours(0, 0, 0, 0);
  end.setHours(23, 59, 59, 999);

  return { start, end };
}

/**
 * 日期工具组合式函数（用于 Vue 组件）
 */
export function useDateUtils() {
  const currentTime = ref(new Date());

  // 更新当前时间（可用于实时时钟）
  const updateCurrentTime = () => {
    currentTime.value = new Date();
  };

  // 格式化当前时间
  const formatCurrentTime = (pattern?: string) => {
    return parseTime(currentTime.value, pattern);
  };

  return {
    currentTime,
    updateCurrentTime,
    formatCurrentTime,
    parseTime,
    getRelativeTime,
    formatTimeRange,
    isToday,
    getWeekRange
  };
}

// 常用格式化模式
export const DATE_FORMATS = {
  DATE: '{y}-{m}-{d}',
  TIME: '{h}:{i}:{s}',
  DATETIME: '{y}-{m}-{d} {h}:{i}:{s}',
  DATE_CN: '{y}年{m}月{d}日',
  DATETIME_CN: '{y}年{m}月{d}日 {h}时{i}分{s}秒',
  MONTH_DAY: '{m}-{d}',
  WEEK: '周{a}'
} as const;

export default {
  parseTime,
  getRelativeTime,
  formatTimeRange,
  isToday,
  getWeekRange,
  useDateUtils,
  DATE_FORMATS
};