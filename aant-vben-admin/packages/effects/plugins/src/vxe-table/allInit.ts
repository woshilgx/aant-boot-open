import type { App } from 'vue';
import VxeUIAll from 'vxe-pc-ui';
import 'vxe-pc-ui/es/style.css'
import VxeUITable from 'vxe-table';
 import 'vxe-table/es/style.css'
import { watch } from 'vue';
import { usePreferences } from '@vben/preferences'; // 确保这个路径正确
import zhCN from 'vxe-pc-ui/lib/language/zh-CN';
import enUS from 'vxe-pc-ui/lib/language/en-US';

// 导出全局 VxeUI 实例，供外部调用（如 previewImage）
export const globalVxeUI = VxeUIAll;

export const VxeTablePlugin = {
  install(app: App) {
    // 注册 VxeTable 组件
    app.use(VxeUIAll);
    app.use(VxeUITable);

    // 获取用户偏好设置
    const { isDark, locale } = usePreferences();

    // 语言映射表
    const localMap = {
      'zh-CN': zhCN,
      'en-US': enUS,
    };

    // 主题切换函数
    const updateVxeTheme = () => {
      const theme = isDark.value ? 'dark' : 'light';
      const lang = locale.value as keyof typeof localMap;

      VxeUIAll.setTheme(theme);
      VxeUIAll.setI18n(lang, localMap[lang]);
      VxeUIAll.setLanguage(lang);
    };

    // 初始化设置
    updateVxeTheme();

    // 监听主题和语言变化
    watch(
      [() => isDark.value, () => locale.value],
      () => {
        updateVxeTheme();
        // 强制刷新表格（按需使用）
        // nextTick(() => {
        //   const grids = VxeUIAll.getGrids()
        //   grids.forEach(grid => grid.refreshColumn())
        // })
      },
      { immediate: true }
    );
  }
};