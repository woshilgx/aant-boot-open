import { defineOverridesPreferences } from '@vben/preferences';
import logoUrl from './assets/image/logo.png'; 
import sloganUrl from './assets/image/slogan-image.png'; 
/**
 * @description 项目配置文件
 * 只需要覆盖项目中的一部分配置，不需要的配置不用覆盖，会自动使用默认配置
 * !!! 更改配置后请清空缓存，否则可能不生效
 */
export const overridesPreferences = defineOverridesPreferences({
  // overrides
  app: {
	/**   采用后端获取路由：\packages\effects\access\src\accessible.ts  */
	accessMode: 'backend',
	defaultHomePath: '/dashboard/analytics',
    name: import.meta.env.VITE_APP_TITLE,
    // ========== 使用 Modal 模式处理 Token 过期/密码过期，避免直接跳转登录页 ==========
    // modal: 显示弹窗提示（密码过期时显示修改密码弹窗）
    // redirect: 直接跳转登录页
    loginExpiredMode: 'modal',
  },
  logo: {
    enable: true,
    source: logoUrl,
  },
  slogan:{
	  source: sloganUrl,
  },
  theme: {
      mode: "light"
  }
});
