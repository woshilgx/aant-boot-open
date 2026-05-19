import { defineConfig } from '@vben/vite-config';
import { loadEnv } from 'vite';

import ElementPlus from 'unplugin-element-plus/vite';

export default defineConfig(({ mode }) => {
  // 加载环境变量，根据mode加载对应的.env文件
  const env = loadEnv(mode, process.cwd());	
  
  const apiPrefix = '/dev-api';

  return {
    application: {},
    vite: {
      plugins: [
        ElementPlus({
          format: 'esm',
        }),
      ],
      server: {
		host: '0.0.0.0',
        proxy: {
           [apiPrefix]: {
			target: 'http://localhost:8080',
            changeOrigin: true,
			rewrite: (path) => path.replace(new RegExp(`^${apiPrefix}`), ''),
			ws: true,
            //rewrite: (path) => path.replace(/^\/api/, ''),
            // mock代理目标地址
            //target: 'http://localhost:5320/api',
          },
        },
      },
    },
  };
});
