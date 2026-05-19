<!--
作者：xhq
时间：2021-11-24
重构时间：2023-06-15
优化时间：2023-08-15

说明：在列表中展示字典值（Vue 3 优化版）

1. 基本使用
vue
<aa-dict-view 
  dictType="字典类型" 
  :value="值" 
/>
2. 使用自定义标签类型
vue
<aa-dict-view 
  dictType="字典类型" 
  :value="值" 
  tag-type="warning"
/>
3. 多值显示（自定义分隔符）
vue
<aa-dict-view 
  dictType="字典类型" 
  :value="值" 
  separator="|"
  type="text"
/>
4. 使用不同颜色方案
vue
<固定类型 
<aa-dict-view 
  dictType="字典类型" 
  :value="值"
  color-scheme="fixed"
/>

随机类型 
<aa-dict-view 
  dictType="字典类型" 
  :value="值"
  color-scheme="random"
/>

 顺序类型（默认） 
<aa-dict-view 
  dictType="字典类型" 
  :value="值"
  color-scheme="sequential"
/>
 自定义标签效果
<aa-dict-view 
  dictType="字典类型" 
  :value="值"
  effect="dark"
  tag-type="danger"
/>

参数：
dictType：字典的类型
value：字典值
type：显示方式（tag 或 text）
tagType：el-tag 类型（可选：success/info/warning/danger）
-->
<template>
  <div class="dict-view-container">
    <template v-if="labels.length">
      <span v-if="type === 'tag'" class="tag-group">
        <el-tag 
          v-for="(label, index) in labels" 
          :key="index"
          class="dict-tag"
          :type="getTagType(index)"
          :effect="effect"
        >
          {{ label }}
        </el-tag>
      </span>
      <span v-else class="text-group">
        <span 
          v-for="(label, index) in labels" 
          :key="index"
          class="dict-text"
        >
          {{ label }}<span v-if="index < labels.length - 1">{{ textSeparator }}</span>
        </span>
      </span>
    </template>
    <span v-else class="no-data-placeholder">-</span>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, computed, onMounted } from 'vue'
import { useDictStore } from '#/store'

// 定义组件 Props
interface Props {
  dictType: string
  value?: string | number | (string | number)[]
  type?: 'tag' | 'text'
  tagType?: 'success' | 'info' | 'warning' | 'danger'
  effect?: 'dark' | 'light' | 'plain'
  colorScheme?: 'fixed' | 'random' | 'sequential'
  separator?: string
  textSeparator?: string
}

const props = withDefaults(defineProps<Props>(), {
  value: '',
  type: 'tag',
  tagType: '',
  effect: 'light',
  colorScheme: 'sequential',
  separator: ',',
  textSeparator: ', '
})

const store = useDictStore();
// 字典标签数组
const labels = ref<string[]>([])

// 标签类型数组（用于轮换显示）
const TAG_TYPES = ['success', 'warning', 'danger', 'info']

// 获取标签类型
const getTagType = (index: number) => {
  if (props.tagType) return props.tagType
  
  // 根据颜色方案选择类型
  switch (props.colorScheme) {
    case 'fixed':
      return TAG_TYPES[0]
    case 'random':
      return TAG_TYPES[Math.floor(Math.random() * TAG_TYPES.length)]
    case 'sequential':
    default:
      return TAG_TYPES[index % TAG_TYPES.length]
  }
}

// 处理值的函数，支持数组和字符串
const processValue = (value: string | number | (string | number)[]): (string | number)[] => {
  if (Array.isArray(value)) {
    return value
  } else if (typeof value === 'string' && value.includes(props.separator)) {
    // 如果是字符串且包含分隔符，则分割
    return value.split(props.separator).map(v => v.trim()).filter(v => v !== '')
  } else if (value !== undefined && value !== null && value !== '') {
    // 单个值
    return [value]
  }
  return []
}

// 加载字典数据
const loadDictData = async () => {
  if (!props.dictType) {
    console.warn('dictType 属性未提供')
    labels.value = []
    return
  }
  
  try {
    // 使用缓存接口获取字典数据
    const dictData = await store.fetchDictData(props.dictType);
    
    // 处理值
    const values = processValue(props.value)
    
    // 如果没有值，则显示空
    if (!values.length) {
      labels.value = []
      return
    }
    
    const resultLabels: string[] = []
    // 匹配字典值对应的标签
    for (const val of values) {
      const matched = dictData.find(item => 
        item.dictValue === String(val) || item.dictValue === val
      )
      if (matched) {
        resultLabels.push(matched.dictLabel)
      } else if (val !== undefined && val !== null) {
        // 如果没有匹配到字典项，直接显示原始值
        resultLabels.push(String(val))
      }
    }
    
    labels.value = resultLabels
  } catch (error) {
    console.error(`加载字典 ${props.dictType} 数据失败:`, error)
    // 出错时显示原始值
    const values = processValue(props.value)
    labels.value = values.map(String)
  }
}

// 监听相关属性变化
watch(() => [
  props.value, 
  props.dictType,
  props.separator
], loadDictData, { immediate: true })

// 初始化加载
onMounted(loadDictData)
</script>

<style scoped>
.dict-view-container {
  display: inline-block;
  vertical-align: middle;
}

.tag-group {
  display: inline-flex;
  flex-wrap: wrap;
  gap: 6px;
}

.dict-tag {
  transition: all 0.2s ease;
  cursor: default;
}

.dict-tag:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.text-group {
  display: inline-flex;
  flex-wrap: wrap;
  gap: 4px;
}

.dict-text {
  white-space: nowrap;
}

.no-data-placeholder {
  color: var(--el-text-color-placeholder);
  font-style: italic;
}
</style>