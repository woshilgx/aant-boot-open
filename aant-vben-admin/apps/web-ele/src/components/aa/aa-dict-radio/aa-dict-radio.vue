<!--
作者：xhq
时间：2021-11-22
重构时间：2023-06-15

说明：字典单选组件（Vue 3 版本）

使用示例：
<aa-dict-radio v-model="form.deptType" dictType="sys_dept_type" placeholder="请选择部门类型"></aa-dict-radio>
-->
<template>
  <el-radio-group 
    :model-value="modelValue" 
    @update:model-value="handleChange"
    :disabled="disabled"
    class="dict-radio-group"
  >
    <el-radio 
      v-for="dict in filteredDictList" 
      :key="dict.dictValue" 
      :value="dict.dictValue"
      :class="{'is-disabled': disabled}"
    >
      {{ dict.dictLabel }}
    </el-radio>
  </el-radio-group>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { getCurrentInstance } from 'vue'

import { useDictStore } from '#/store'

import type { 
  SystemApiModel,
} from '#/api/system/dict/data';
import { 
  getDictDataByType,listDictByCache
} from '#/api/system/dict/data';


// 定义组件 Props
interface Props {
  placeholder?: string
  modelValue: string
  dictType: string
  openCache?: boolean
  includeLabel?: string
  excludeLabel?: string
  disabled?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  placeholder: '选择类型',
  openCache: true,
  includeLabel: '',
  excludeLabel: '',
  disabled: false
})

const store = useDictStore();

// 定义组件 Emits
const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
}>()


// 原始字典列表
const rawDictList = ref<SystemApiModel.SysDictData[]>([])
// 过滤后的字典列表
const filteredDictList = computed(() => {
  if (!rawDictList.value.length) return []
  
  // 包含逻辑
  if (props.includeLabel) {
    const includes = props.includeLabel.split('|')
    return rawDictList.value.filter(dict => 
      includes.includes(dict.dictLabel)
    )
  }
  
  // 排除逻辑
  if (props.excludeLabel) {
    const excludes = props.excludeLabel.split('|')
    return rawDictList.value.filter(dict => 
      !excludes.includes(dict.dictLabel)
    )
  }
  
  return rawDictList.value
})

// 加载字典数据
const loadDictData = async () => {
  if (props.includeLabel && props.excludeLabel) {
    console.warn("includeLabel 和 excludeLabel 属性不能同时有值")
    return
  }
  
  try {
    if (props.openCache) {
      // 使用缓存接口
	   const dictData = await store.fetchDictData(props.dictType);
	   rawDictList.value = dictData
    } else {
      // 使用非缓存接口
      const response = await getDictDataByType(props.dictType)
      rawDictList.value = response.data
    }
  } catch (error) {
    console.error('加载字典数据失败:', error)
    rawDictList.value = []
  }
}

// 值变化处理
const handleChange = (value: string) => {
  emit('update:modelValue', value)
}

// 监听 dictType 变化
watch(() => props.dictType, loadDictData)

// 初始化加载
onMounted(loadDictData)
</script>

<style scoped>
.dict-radio-group {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.el-radio {
  margin-right: 0;
}

.el-radio:last-child {
  margin-right: 0;
}
</style>