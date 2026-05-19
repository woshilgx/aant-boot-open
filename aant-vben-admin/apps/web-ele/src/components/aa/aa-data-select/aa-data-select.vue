<!--
作者：xhq
时间：2021-11-18
Vue3 重构：2025-04-11
说明：数据选择器组件

使用示例：
<!-- 基础用法 - 从URL获取数据 -->
<aa-data-select 
  v-model="form.subStatus" 
  url="/crm/substatus/list?pageNum=1&pageSize=999" 
  labelName="subStatusName" 
  placeholder="请选择"
/>

<!-- 使用本地数据 -->
<aa-data-select 
  v-model="form.type" 
  :useUrl="false" 
  :options="localOptions" 
  labelName="name" 
  valueName="id"
/>

<!-- 多选模式 -->
<aa-data-select 
  v-model="form.ids" 
  url="/api/list" 
  labelName="name" 
  :multiple="true"
/>
-->
<template>
  <div style="display: inline-block; width: 100%">
    <el-select
      v-model="internalValue"
      :placeholder="placeholder"
      :disabled="disabled"
      :clearable="clearable"
      :filterable="filterable"
      :multiple="multiple"
      :loading="loading"
      style="width: 100%"
      @change="handleChange"
    >
      <template #prefix>
        <el-icon v-if="loading" class="is-loading">
          <Loading />
        </el-icon>
      </template>
      <el-option
        v-for="(item, index) in dataList"
        :key="index"
        :label="item[labelName]"
        :value="item[valueName]"
      />
    </el-select>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { Loading } from '@element-plus/icons-vue'
import { requestClient } from '#/api/request'
import { ElMessage } from 'element-plus'

// ============ Props 定义 ============
interface Props {
  /** 占位文本 */
  placeholder?: string
  /** 绑定值 */
  modelValue?: string | number | boolean | Array<any>
  /** 数据请求接口地址 */
  url?: string
  /** 显示字段名 */
  labelName?: string
  /** 值字段名 */
  valueName?: string
  /** 是否禁用 */
  disabled?: boolean
  /** 是否可清除 */
  clearable?: boolean
  /** 是否可搜索 */
  filterable?: boolean
  /** 是否多选 */
  multiple?: boolean
  /** 是否从URL获取数据 */
  useUrl?: boolean
  /** 本地选项数据 */
  options?: Array<Record<string, any>>
}

const props = withDefaults(defineProps<Props>(), {
  placeholder: '选择类型',
  url: '',
  labelName: 'label',
  valueName: 'id',
  disabled: false,
  clearable: true,
  filterable: false,
  multiple: false,
  useUrl: true,
  options: () => []
})

// ============ Emits 定义 ============
const emit = defineEmits<{
  'update:modelValue': [value: string | number | boolean | Array<any>]
  'change': [value: string | number | boolean | Array<any>]
}>()

// ============ 响应式数据 ============
const loading = ref(false)
const dataList = ref<Array<Record<string, any>>>([])
const internalValue = ref<string | number | boolean | Array<any> | undefined>(
  props.multiple ? [] : undefined
)

// ============ 数据缓存 ============
// 缓存数据存储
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

/**
 * 清除指定缓存
 * @param url 请求地址
 * @param params 请求参数
 */
function clearCache(url: string, params?: Record<string, any>) {
  const key = url + JSON.stringify(params || {})
  delete cacheData[key]
}

// ============ 数据加载 ============
/**
 * 加载数据
 */
async function loadData() {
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

// ============ 事件处理 ============
/**
 * 处理选择变化
 */
function handleChange(value: string | number | boolean | Array<any>) {
  emit('update:modelValue', value)
  emit('change', value)
}

// ============ 监听器 ============
/**
 * 监听外部 modelValue 变化
 */
watch(
  () => props.modelValue,
  (newVal) => {
    if (props.multiple) {
      internalValue.value = Array.isArray(newVal) ? newVal : newVal ? [newVal] : []
    } else {
      internalValue.value = newVal || undefined
    }
  },
  { immediate: false }
)

/**
 * 监听 url 变化，重新加载数据
 */
watch(
  () => props.url,
  () => {
    if (props.useUrl) {
      loadData()
    }
  }
)

/**
 * 监听 options 变化，更新本地数据
 */
watch(
  () => props.options,
  (newOptions) => {
    if (!props.useUrl) {
      dataList.value = newOptions || []
    }
  },
  { deep: true }
)

// ============ 生命周期 ============
onMounted(() => {
  // 初始化内部值
  if (props.multiple) {
    internalValue.value = Array.isArray(props.modelValue) 
      ? props.modelValue 
      : props.modelValue 
        ? [props.modelValue] 
        : []
  } else {
    internalValue.value = props.modelValue || undefined
  }

  // 加载数据
  loadData()
})

// ============ 暴露方法 ============
defineExpose({
  /** 刷新数据 */
  refresh: () => loadData(),
  /** 清除缓存 */
  clearCache: (url?: string, params?: Record<string, any>) => {
    if (url) {
      clearCache(url, params)
    } else if (props.url) {
      clearCache(props.url)
    }
  },
  /** 获取数据列表 */
  getDataList: () => dataList.value
})
</script>

<style scoped>
/* 加载图标旋转动画 */
.is-loading {
  animation: rotating 2s linear infinite;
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
