<template>
  <span>{{ areaText }}</span>
</template>

<!--
作者：xhq
时间：2021-11-24
更新时间：2025-01-16

说明：在列表中展示行政区划（Vue3 版本）

使用组件
<aa-area-view :value="scope.row.areaCode" />
<aa-area-view :value="scope.row.areaCode" split=" | " />

参数：
value：行政区划编码，逗号隔开
split：分隔符，默认为 "/"
-->

<script setup lang="ts">
import { ref, watch } from 'vue';
import { listArea } from '#/api/system/area';
import { useAreaStore } from '#/store';
import type { SysAreaApiModel } from '#/api/system/area';

// 定义 props 类型
interface Props {
  /** 行政区划编码，逗号分隔 */
  value?: string;
  /** 分隔符，默认为 "/" */
  split?: string;
  /** 是否开启缓存，默认开启 */
  openCache?: boolean;
}

// 定义 props
const props = withDefaults(defineProps<Props>(), {
  value: '',
  split: '/',
  openCache: true,
});

// 响应式数据
const areaText = ref('-');

/**
 * 加载并解析区域名称
 */
const loadAreaNames = async () => {
  if (!props.value) {
    areaText.value = '-';
    return;
  }

  try {
    // 根据 openCache 属性决定使用缓存还是直接调用 API
    let data: SysAreaApiModel.SysArea[];
    if (props.openCache) {
      data = await useAreaStore().fetchAreaData('');
    } else {
      const response = await listArea({});
      data = (response as any).data || [];
    }

    // 分割编码
    const areaCodes = props.value.split(',');

    // 查找对应的区域名称
    const names: string[] = [];
    areaCodes.forEach((code) => {
      const matched = data.filter((i) => i.code === code);
      if (matched && matched.length !== 0) {
        names.push(matched[0].name);
      }
    });

    // 拼接名称
    areaText.value = names.length > 0 ? names.join(props.split) : '-';
  } catch (error) {
    console.error('加载区域数据失败:', error);
    areaText.value = '-';
  }
};

// 监听 value 变化
watch(
  () => props.value,
  () => {
    loadAreaNames();
  },
  { immediate: true },
);
</script>

<style scoped>
span {
  color: #333;
}
</style>
