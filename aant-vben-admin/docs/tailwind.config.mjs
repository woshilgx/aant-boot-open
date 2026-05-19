import tailwindcssConfig from '@vben/tailwind-config';
import animate from 'tailwindcss-animate';
import { setupInspiraUI } from '@inspira-ui/plugins';

export default {
  ...tailwindcssConfig,
  content: [
    ...tailwindcssConfig.content,
    '.vitepress/**/*.{js,mts,ts,vue}',
    'src/demos/**/*.{js,mts,ts,vue}',
    'src/**/*.md',
  ],
  plugins: [
    ...tailwindcssConfig.plugins,
    animate,
    setupInspiraUI,
  ],
};
