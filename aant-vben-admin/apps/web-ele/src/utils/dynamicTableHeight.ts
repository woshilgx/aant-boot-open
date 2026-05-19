import { ref, onMounted, onBeforeUnmount } from 'vue';

/**
 * vxe-table 动态高度设置 Hook
 * @param minHeight 最小高度，默认值为 400
 * @param offset 预留高度（顶部和底部的高度），默认值为 373
 * @returns 响应式高度
 */
export function dynamicTableHeight(minHeight = 400, offset = 373) {
  const dynamicHeight = ref(minHeight);

  const updateHeight = () => {
    const windowHeight = window.innerHeight;
    dynamicHeight.value = Math.max(minHeight, windowHeight - offset);
  };

  onMounted(() => {
    updateHeight();
    window.addEventListener('resize', updateHeight);
  });

  onBeforeUnmount(() => {
    window.removeEventListener('resize', updateHeight);
  });

  return dynamicHeight;
}