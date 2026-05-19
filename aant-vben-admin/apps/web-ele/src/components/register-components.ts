import type { App } from 'vue';

// 自动注册 components 目录下的所有组件
export const registerComponents = (app: App) => {

  const components = import.meta.glob('./**/*.vue', { eager: true });
  
  Object.entries(components).forEach(([path, componentModule]) => {
    // 提取组件名（使用文件名）
    const componentName = path
      .split('/')
      .pop()!
      .replace('.vue', '');
    
    // 注册组件
    app.component(componentName, (componentModule as any).default);
  });
};