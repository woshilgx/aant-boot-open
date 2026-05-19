// local-icons.ts
// 本地离线图标数据

// 定义本地图标数据接口
interface LocalIconSet {
  [prefix: string]: string[];
}

// 导入 Lucide 图标数据
import lucideIconData from './lucide-icons.json';

// 本地图标数据存储
const LOCAL_ICONS: LocalIconSet = {
  // Ant Design 图标集（常用图标）
  'ant-design': [
    'account-book', 'alert', 'api', 'appstore', 'audio', 'bank', 'bell', 'book',
    'box-plot', 'bug', 'build', 'bulb', 'calculator', 'calendar', 'camera', 'car',
    'caret-down', 'caret-left', 'caret-right', 'caret-up', 'check', 'check-circle',
    'close', 'close-circle', 'cloud', 'code', 'compass', 'copy', 'credit-card',
    'crown', 'customer-service', 'dashboard', 'database', 'delete', 'desktop',
    'dollar', 'download', 'edit', 'environment', 'exclamation', 'exclamation-circle',
    'eye', 'file', 'filter', 'fire', 'flag', 'folder', 'gift', 'global', 'heart',
    'home', 'hourglass', 'info', 'info-circle', 'key', 'laptop', 'layout', 'like',
    'link', 'lock', 'mail', 'menu', 'message', 'mobile', 'money-collect', 'monitor',
    'more', 'notification', 'pause', 'phone', 'picture', 'play-circle', 'plus',
    'plus-circle', 'printer', 'profile', 'project', 'property-safety', 'question',
    'question-circle', 'reload', 'right', 'rocket', 'save', 'scan', 'search',
    'security-scan', 'setting', 'share-alt', 'shop', 'shopping', 'star', 'tablet',
    'tag', 'team', 'tool', 'trophy', 'unlock', 'upload', 'user', 'video-camera',
    'wallet', 'warning'
  ],
  // Lucide 图标集（从 JSON 文件加载）
  'lucide': lucideIconData.icons || []
};

/**
 * 获取本地图标数据
 * @param prefix 图标前缀
 * @returns 图标名称数组（格式为 "prefix:icon-name"）
 */
export async function getLocalIcons(prefix: string): Promise<string[]> {
  const icons = LOCAL_ICONS[prefix] || [];
  return icons.map(icon => `${prefix}:${icon}`);
}

/**
 * 注册新的本地图标集
 * @param prefix 图标前缀
 * @param icons 图标名称数组
 */
export function registerLocalIcons(prefix: string, icons: string[]): void {
  LOCAL_ICONS[prefix] = icons;
}

/**
 * 获取所有支持的本地图标前缀
 * @returns 图标前缀数组
 */
export function getLocalIconPrefixes(): string[] {
  return Object.keys(LOCAL_ICONS);
}

