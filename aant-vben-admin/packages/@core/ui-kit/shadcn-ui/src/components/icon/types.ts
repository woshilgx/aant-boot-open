import type { Component } from 'vue';

export interface IconSetHandler {
  // 检查图标是否属于该图标集
  match: (icon: string) => boolean;
  // 获取对应的组件
  getComponent: (icon: string) => Component | null;
  // 图标集名称（用于调试）
  name: string;
}