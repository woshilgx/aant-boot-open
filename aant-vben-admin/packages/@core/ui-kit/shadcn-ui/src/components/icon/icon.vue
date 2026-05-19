<script setup lang="ts">
import type { Component } from 'vue';
import { computed } from 'vue';
import { IconDefault, IconifyIcon } from '@vben-core/icons';
import {
  isFunction,
  isHttpUrl,
  isObject,
  isString,
} from '@vben-core/shared/utils';

// 导入图标管理器
import { iconManager } from './icon-manager';

const props = defineProps<{
  fallback?: boolean;
  icon?: Component | Function | string;
}>();

const isRemoteIcon = computed(() => {
  return isString(props.icon) && isHttpUrl(props.icon);
});

const isComponent = computed(() => {
  const { icon } = props;
  return !isString(icon) && (isObject(icon) || isFunction(icon));
});

// 检查是否是自定义图标（Lucide、FontAwesome等）
const isCustomIcon = computed(() => {
  return isString(props.icon) && iconManager.isCustomIcon(props.icon);
});

// 获取自定义图标组件
const customIconComponent = computed(() => {
  if (!isString(props.icon)) return null;
  
  const { component, handlerName } = iconManager.getComponent(props.icon);
  if (!component) {
    console.warn(`Icon handler "${handlerName}" found but component is null for: ${props.icon}`);
  }
  return component;
});
</script>

<template>
  <component :is="icon as Component" v-if="isComponent" v-bind="$attrs" />
  <img v-else-if="isRemoteIcon" :src="icon as string" v-bind="$attrs" />
  <!-- 自定义图标集（Lucide、FontAwesome等） -->
  <component
    :is="customIconComponent"
    v-else-if="isCustomIcon && customIconComponent"
    v-bind="$attrs"
  />
  <!-- SVG 图标和其他 Iconify 图标都使用 IconifyIcon -->
  <IconifyIcon v-else-if="icon" v-bind="$attrs" :icon="icon as string" />
  <IconDefault v-else-if="fallback" v-bind="$attrs" />
</template>