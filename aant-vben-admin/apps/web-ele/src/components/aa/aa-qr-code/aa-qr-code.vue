<!--
作者：xhq
时间：2021-11-22
Vue3 重构：2026-04-12
说明：二维码生成组件

基于 qrcode.vue v3.x 封装，用于生成二维码。

使用示例：
<!-- 基础用法 -->
<aa-qr-code text="https://example.com" />

<!-- 自定义大小 -->
<aa-qr-code text="https://example.com" :size="200" />

<!-- 自定义颜色 -->
<aa-qr-code
  text="https://example.com"
  :size="150"
  background="#ffffff"
  foreground="#000000"
/>

<!-- 带 Logo -->
<aa-qr-code
  text="https://example.com"
  :size="200"
  level="H"
  :logo-src="'/logo.png'"
  :logo-size="40"
/>

<!-- SVG 渲染 -->
<aa-qr-code text="https://example.com" render-as="svg" />
-->
<template>
  <div class="aa-qr-code" :style="containerStyle">
    <QrcodeVue
      :value="text"
      :size="size"
      :level="level"
      :render-as="renderAs"
      :background="background"
      :foreground="foreground"
      :margin="margin"
      :gradient="gradient"
      :gradient-type="gradientType"
      :gradient-start-color="gradientStartColor"
      :gradient-end-color="gradientEndColor"
      :image-settings="imageSettings"
    />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import QrcodeVue from 'qrcode.vue'
import type { Level, RenderAs, GradientType, ImageSettings } from 'qrcode.vue'

// ============ Props 定义 ============
interface Props {
  /** 二维码内容 */
  text?: string
  /** 二维码尺寸（像素） */
  size?: number
  /** 容错级别：L(低) M(中) Q(较高) H(高) */
  level?: Level
  /** 渲染方式：canvas 或 svg */
  renderAs?: RenderAs
  /** 背景色 */
  background?: string
  /** 前景色（二维码颜色） */
  foreground?: string
  /** 外边距 */
  margin?: number
  /** 是否启用渐变色 */
  gradient?: boolean
  /** 渐变类型：linear(线性) 或 radial(径向) */
  gradientType?: GradientType
  /** 渐变起始颜色 */
  gradientStartColor?: string
  /** 渐变结束颜色 */
  gradientEndColor?: string
  /** Logo 图片地址 */
  logoSrc?: string
  /** Logo 尺寸（像素） */
  logoSize?: number
  /** Logo 圆角 */
  logoRadius?: number
}

const props = withDefaults(defineProps<Props>(), {
  text: '',
  size: 120,
  level: 'M',
  renderAs: 'canvas',
  background: '#ffffff',
  foreground: '#000000',
  margin: 0,
  gradient: false,
  gradientType: 'linear',
  gradientStartColor: '#000000',
  gradientEndColor: '#38bdf8',
  logoSrc: '',
  logoSize: 0,
  logoRadius: 0
})

// ============ 计算属性 ============

/** 容器样式 */
const containerStyle = computed(() => ({
  width: `${props.size}px`,
  height: `${props.size}px`,
  display: 'inline-block'
}))

/** Logo 配置（仅在 logoSrc 有值时生效） */
const imageSettings = computed<ImageSettings | undefined>(() => {
  if (!props.logoSrc) {
    return undefined
  }
  return {
    src: props.logoSrc,
    width: props.logoSize || Math.floor(props.size * 0.2),
    height: props.logoSize || Math.floor(props.size * 0.2),
    excavate: true,
    borderRadius: props.logoRadius || 0
  }
})
</script>

<style scoped>
.aa-qr-code {
  display: inline-block;
  line-height: 0;
}

.aa-qr-code :deep(canvas),
.aa-qr-code :deep(svg) {
  display: block;
}
</style>
