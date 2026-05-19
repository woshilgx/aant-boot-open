import type { Component } from 'vue';
import * as LucideIcons from 'lucide-vue-next';
import type { IconSetHandler } from './types';

// 将短横线命名转换为帕斯卡命名
function toPascalCase(iconName: string): string {
  return iconName
    .split('-')
    .map(part => {
      if (/^\d+$/.test(part)) {
        return part;
      }
      return part.charAt(0).toUpperCase() + part.slice(1);
    })
    .join('');
}

// 将图标名称转换为 Lucide 组件名称（带 Icon 后缀）
function toLucideComponentName(iconName: string): string {
  return toPascalCase(iconName) + 'Icon';
}

export const LucideIconHandler: IconSetHandler = {
  name: 'Lucide',
  
  match: (icon: string): boolean => {
    return icon.startsWith('lucide:');
  },
  
  getComponent: (icon: string): Component | null => {
    const iconName = icon.replace('lucide:', '');
    
    // 尝试所有可能的组件名称
    const componentNames = [
      toLucideComponentName(iconName),
      'Lucide' + toPascalCase(iconName),
      toPascalCase(iconName),
    ];
    
    for (const componentName of componentNames) {
      if (LucideIcons[componentName]) {
        return LucideIcons[componentName];
      }
    }
    
    console.warn(`Lucide icon not found: ${iconName}. Tried:`, componentNames);
    return null;
  }
};