import type { Component } from 'vue';
import type { IconSetHandler } from './types';
import { LucideIconHandler } from './lucide';
//本地化font-awesome图标
//import { FontAwesomeIconHandler } from './font-awesome';

class IconManager {
  private handlers: IconSetHandler[] = [];
  
  constructor() {
    // 注册默认的图标集处理器
    this.registerHandler(LucideIconHandler);
    //this.registerHandler(FontAwesomeIconHandler);
  }
  
  // 注册新的图标集处理器
  registerHandler(handler: IconSetHandler): void {
    this.handlers.push(handler);
  }
  
  // 根据图标字符串获取对应的组件
  getComponent(icon: string): { component: Component | null; handlerName: string } {
    for (const handler of this.handlers) {
      if (handler.match(icon)) {
        const component = handler.getComponent(icon);
        return { component, handlerName: handler.name };
      }
    }
    return { component: null, handlerName: 'Unknown' };
  }
  
  // 检查图标是否被任何处理器匹配
  isCustomIcon(icon: string): boolean {
    return this.handlers.some(handler => handler.match(icon));
  }
}

// 创建单例实例
export const iconManager = new IconManager();