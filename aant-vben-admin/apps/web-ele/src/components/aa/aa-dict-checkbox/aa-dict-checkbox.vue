<!--
作者：xhq、lgx
时间：2021-11-22
更新时间：2025-11-16
说明：字典多选组件


使用组件
<aa-dict-checkbox v-model="form.deptType" dictType="sys_dept_type" placeholder="请选择类型"></aa-dict-checkbox>

 默认返回数组 
<aa-dict-checkbox v-model="form.users" dictType="sys_dept_type" multiple />
 返回：["张三", "李四"] 

 返回逗号分隔字符串 
<aa-dict-checkbox v-model="form.users" dictType="sys_dept_type" multiple multipleValueType="," />
 返回："张三,李四" 

 返回其他分隔符字符串 
<aa-dict-checkbox v-model="form.users" dictType="sys_dept_type" multiple multipleValueType="|" />
 返回："张三|李四" 
-->
<template>
  <el-checkbox-group 
    v-model="internalValue" 
    :disabled="disabled"
    @change="handleChange"
  >
    <el-checkbox 
      v-for="(dict, index) in dictList" 
      :key="index" 
      :disabled="getItemDisabled(dict)" 
      :label="dict.dictValue"
    >
      {{ dict.dictLabel }}
    </el-checkbox>
  </el-checkbox-group>
</template>

<script>
import { defineComponent, ref, watch, onMounted, toRefs } from 'vue'

import { useDictStore } from '#/store'
import {
  getDictDataByType,listDictByCache
} from '#/api/system/dict/data';

export default defineComponent({
  name: "aa-dict-checkbox",
  props: {
    modelValue: {
      type: [String, Array],
      default: ""
    },
    dictType: {
      type: String,
      desc: "系统管理-字典管理-字典类型属性值"
    },
    openCache: {
      type: Boolean,
      default: true,
      desc: "是否开启缓存，默认开启"
    },
    filter: {
      type: [Function, String, Array],
      default: undefined,
      desc: "选项的过滤器"
    },
    itemDisabledFun: {
      type: Function,
      default: undefined,
      desc: "选项是否不可选"
    },
    disabled: {
      type: Boolean,
      default: false,
      desc: "是否不可用"
    },
    // 新增：多选返回值类型配置
    multipleValueType: {
      type: String,
      default: "", // 
      desc: "默认返回数组，设置为分隔符(如',')则返回分隔字符串"
    },
    // 新增：包含值配置
    includeLabel: {
      type: String,
      default: "",
      desc: "包含值,与excludeLabel不能共用：多值用'|'分隔"
    },
    // 新增：排除值配置
    excludeLabel: {
      type: String,
      default: "",
      desc: "排除值，与includeLabel不能共用：多值用'|'分隔"
    }
  },
  emits: ['update:modelValue', 'change'],
  
  setup(props, { emit }) {
    const store = useDictStore();
    
    const { 
      modelValue, 
      multipleValueType,
      itemDisabledFun,
      filter,
      includeLabel,
      excludeLabel
    } = toRefs(props)
    
    const dictList = ref([])
    const internalValue = ref([])
	
	const formatOutputValue = (value) => {
	   console.log(value)
	  if (multipleValueType.value) {
	    // 多选模式且设置了分隔符，返回分隔字符串
	    if (Array.isArray(value)) {
	      return value.join(multipleValueType.value)
	    } else if (typeof value === 'string') {
	      return value
	    } else {
	      return value ? [value].join(multipleValueType.value) : ''
	    }
	  }
	  // 默认返回数组（多选）或原始值（单选）
	  return value
	}

    // 格式化输入值
    const formatInputValue = (value) => {
      if (value && typeof value === 'string' && multipleValueType.value) {
        return value.split(multipleValueType.value).filter(item => item !== '')
      }
      if (Array.isArray(value)) {
        return value
      }
      return []
    }

    // 初始化内部值
    const initInternalValue = () => {
      internalValue.value = formatInputValue(modelValue.value)
    }

    // 获取字典数据
    const fetchDictData = async () => {
      try {
        if (props.openCache) {
          return await store.fetchDictData(props.dictType);
        } else {
          return await getDictDataByType(props.dictType)
        }
      } catch (error) {
        console.error('获取字典数据失败:', error)
        return []
      }
    }

    // 处理字典列表过滤
    const processDictList = (data) => {
      let result = data
      
      // 先处理includeLabel和excludeLabel（参考aa-dict-select）
      if (includeLabel.value !== "" && excludeLabel.value !== "") {
        console.warn("includeLabel和excludeLabel属性不能同时有值")
        return result
      }
      
      if (includeLabel.value) {
        const includeLabels = includeLabel.value.split('|')
        result = result.filter(item => includeLabels.includes(item.dictLabel))
      } else if (excludeLabel.value) {
        const excludeLabels = excludeLabel.value.split('|')
        result = result.filter(item => !excludeLabels.includes(item.dictLabel))
      }
      
      // 再处理原有的filter
      if (filter.value) {
        if (typeof filter.value === 'string' || filter.value instanceof Array) {
          result = result.filter(i => filter.value.indexOf(i.dictLabel) >= 0)
        } else if (filter.value instanceof Function) {
          result = result.filter(i => filter.value(i))
        }
      }
      
      return result
    }

    // 初始化字典列表
    const initDictList = async () => {
      const data = await fetchDictData()
      dictList.value = processDictList(data)
    }

    // 获取选项禁用状态
    const getItemDisabled = (item) => {
      if (itemDisabledFun.value) {
        return itemDisabledFun.value(item)
      }
      return false
    }

    // 处理选择变化
    const handleChange = (value) => {
      const formattedValue = formatOutputValue(value)
      emit('update:modelValue', formattedValue)
      emit('change', formattedValue)
    }

    // 初始化内部值
    initInternalValue()

    // 监听外部modelValue变化
    watch(modelValue, (newVal) => {
      internalValue.value = formatInputValue(newVal)
    })

    // 监听filter、includeLabel、excludeLabel变化
    watch([filter, includeLabel, excludeLabel], () => {
      initDictList()
    })

    // 初始化组件
    onMounted(() => {
      initDictList()
    })

    return {
      dictList,
      internalValue,
      handleChange,
      getItemDisabled
    }
  }
})
</script>