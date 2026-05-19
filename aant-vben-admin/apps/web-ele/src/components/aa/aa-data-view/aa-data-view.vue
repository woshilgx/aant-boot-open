<!--
作者：xhq
时间：2021-11-18
Vue3 重构：2025-04-11
说明：数据值显示组件（字典值回显）

用于列表页、详情页等场景，将值转换为对应的标签文本显示。

使用示例：
<!-- 基础用法 - 从URL获取数据 -->
<aa-data-view 
  v-model="form.status" 
  url="/api/status/list"
  labelName="statusName"
/>

<!-- 使用本地数据 -->
<aa-data-view 
  v-model="form.type"
  :useUrl="false"
  :options="localOptions"
  labelName="name"
  valueName="id"
/>

<!-- 自定义分隔符 -->
<aa-data-view 
  v-model="form.tagIds"
  url="/api/tag/list"
  labelName="tagName"
  separator=" | "
/>
-->
<template>
  <div style="display: inline-block">
    <template v-if="loading">
      <span v-if="loadingText" :style="{ color: '#909399' }">{{ loadingText }}</span>
      <el-icon v-else class="is-loading" :style="{ color: '#909399' }">
        <Loading />
      </el-icon>
    </template>
    <span v-else>{{ displayLabel }}</span>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { Loading } from '@element-plus/icons-vue'
import { requestClient } from '#/api/request'
import { ElMessage } from 'element-plus'

// ============ Props 定义 ============
interface Props {
  /** 绑定值 */
  modelValue?: string | number | boolean
  /** 数据请求接口地址 */
  url?: string
  /** 显示字段名 */
  labelName?: string
  /** 值字段名 */
  valueName?: string
  /** 是否从URL获取数据 */
  useUrl?: boolean
  /** 本地选项数据 */
  options?: Array<Record<string, any>>
  /** 多值分隔符 */
  separator?: string
  /** 加载时显示的文本 */
  loadingText?: string
}

const props = withDefaults(defineProps<Props>(), {
  url: '',
  labelName: 'label',
  valueName: 'id',
  useUrl: true,
  options: () => [],
  separator: ',',
  loadingText: ''
})

// ============ 响应式数据 ============
const loading = ref(false)
const dataList = ref<Array<Record<string, any>>>([])

// ============ 数据缓存 ============
// 缓存数据存储（与 aa-data-select 共享缓存机制）
const cacheData: Record<string, Promise<any>> = {}

/**
 * 获取缓存数据或从服务器获取
 * @param url 请求地址
 * @param params 请求参数
 * @param method 请求方法
 */
async function getCache(
  url: string,
  params?: Record<string, any>,
  method: 'get' | 'post' = 'get'
): Promise<any> {
  const key = url + JSON.stringify(params || {})

  // 如果正在请求中，返回已有的 Promise
  if (typeof cacheData[key] === 'object' && 'then' in cacheData[key]) {
    return cacheData[key]
  }

  // 如果已有缓存数据，直接返回
  if (cacheData[key]) {
    return Promise.resolve(cacheData[key])
  }

  // 发起请求
  const promise = (async () => {
    try {
      let response: any
      if (method === 'get') {
        response = await requestClient.get(url, { params })
      } else {
        response = await requestClient.post(url, params)
      }

      // 兼容不同的响应数据结构
      const data = response.data || response.rows || response
      cacheData[key] = data
      return data
    } catch (error: any) {
      console.error('获取数据失败:', error)
      ElMessage.error(error?.message || '获取数据失败')
      throw error
    }
  })()

  // 存储 Promise 防止重复请求
  cacheData[key] = promise
  return promise
}

// ============ 计算属性 ============
/**
 * 计算显示的标签文本
 */
const displayLabel = computed(() => {
  const value = props.modelValue
  
  // 空值处理
  if (value === null || value === undefined || value === '') {
    return ''
  }

  // 解析值（支持逗号分隔的多值）
  const valueArray = parseValue(value)
  
  // 查找对应的 label
  const labels: string[] = []
  for (const val of valueArray) {
    const matchedItem = dataList.value.find(
      item => String(item[props.valueName]) === String(val)
    )
    if (matchedItem) {
      labels.push(matchedItem[props.labelName])
    }
  }

  // 用分隔符连接
  return labels.join(props.separator)
})

// ============ 工具函数 ============
/**
 * 解析值，支持逗号分隔的多值
 */
function parseValue(value: string | number | boolean): string[] {
  if (typeof value === 'string' && value.includes(',')) {
    return value.split(',').map(v => v.trim()).filter(v => v !== '')
  }
  return [String(value)]
}

// ============ 数据加载 ============
/**
 * 加载数据并更新标签
 */
async function loadData() {
  // 如果没有值，不需要加载数据
  if (props.modelValue === null || props.modelValue === undefined || props.modelValue === '') {
    dataList.value = []
    return
  }

  loading.value = true
  
  try {
    if (props.useUrl && props.url) {
      // 从URL获取数据
      const data = await getCache(props.url)
      dataList.value = Array.isArray(data) ? data : []
    } else {
      // 使用本地数据
      dataList.value = props.options || []
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    dataList.value = []
  } finally {
    loading.value = false
  }
}

/**
 * 更新本地数据
 */
function updateLocalData() {
  if (!props.useUrl) {
    dataList.value = props.options || []
  }
}

// ============ 监听器 ============
/**
 * 监听 modelValue 变化，重新计算显示
 */
watch(
  () => props.modelValue,
  () => {
    if (!props.useUrl) {
      updateLocalData()
    } else {
      loadData()
    }
  }
)

/**
 * 监听 options 变化，更新本地数据
 */
watch(
  () => props.options,
  () => {
    updateLocalData()
  },
  { deep: true }
)

// ============ 生命周期 ============
onMounted(() => {
  loadData()
})

// ============ 暴露方法 ============
defineExpose({
  /** 刷新数据 */
  refresh: () => loadData(),
  /** 获取数据列表 */
  getDataList: () => dataList.value
})
</script>

<style scoped>
/* 加载图标旋转动画 */
.is-loading {
  animation: rotating 1s linear infinite;
  font-size: 14px;
}

@keyframes rotating {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
