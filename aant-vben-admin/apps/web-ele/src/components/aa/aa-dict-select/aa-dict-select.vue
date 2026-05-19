<!--
作者：xhq，lgx
时间：2021-11-13
更新时间：2025-11-16
说明：下拉选择数据字典

引入文件
# import AaDictSelect from "#/components/aa-dict-select/aa-dict-select.vue";

使用组件
<aa-dict-select v-model="form.deptType" dictType="sys_dept_type" placeholder="请选择类型"></aa-dict-select>

 默认返回数组 
<aa-dict-select v-model="form.users" dictType="sys_dept_type" multiple />
 返回：["张三", "李四"] 

 返回逗号分隔字符串 
<aa-dict-select v-model="form.users" dictType="sys_dept_type" multiple multipleValueType="," />
 返回："张三,李四" 

 返回其他分隔符字符串 
<aa-dict-select v-model="form.users" dictType="sys_dept_type" multiple multipleValueType="|" />
 返回："张三|李四" 

-->
<template>
  <div style="display: inline-block; width: 100%">
    <el-select
      ref="selectRef"
      :disabled="readonly || disabled"
      clearable
      v-model="modelValue"
		  :placeholder="placeholder"
      :size="size"
      :multiple="multiple"
		  @change="handleChange"
		  @visible-change="handleVisibleChange"
		  :style="selectStyle"
		>
			  <el-option v-for="(item, index) in dictList" :key="index" :label="item[label]" :value="item.dictValue"
				:disabled="item.disabled">
				<div style="display: flex;row-gap: 4px;justify-content: space-between;">
				  <span>{{ item[label] }} </span>
				  <span v-if="showValue" style="color: #ccc;text-overflow: ellipsis;overflow: hidden;margin-left: 4px;" 
						:style="{'max-width':valueMaxWidth}"> 
					{{ item.dictValue }}
				  </span>
				</div>
			  </el-option>
    </el-select>
  </div>
</template>

<script>
import { defineComponent, ref, watch, onMounted, toRefs } from 'vue'
import { useDictStore } from '#/store'

import {
  getDictDataByType,listDictByCache
} from '#/api/system/dict/data';


export default defineComponent({
  name: "aa-dict-select",
  props: {
    placeholder: {
      type: String,
      default: "选择类型",
    },
    modelValue: [String, Array], // Vue3 使用 modelValue 作为 v-model 的 prop
    dictType: {
      type: String,
      desc: "系统管理-字典管理-字典类型属性值"
    },
    openCache: {
      type: Boolean,
      default: true,
      desc: "是否开启缓存，默认开启"
    },
    readonly: {
      type: Boolean,
      default: false,
    },
    disabled: {
      type: Boolean,
      default: false,
    },
    multiple: {
      type: Boolean,
      default: false
    },
    // 新增：多选返回值类型配置
    multipleValueType: {
      type: String,
      default: "", // 默认空字符串返回数组，设置为分隔符如","则返回分隔字符串
      desc: "多选时返回值类型，默认返回数组，设置为分隔符(如',')则返回分隔字符串"
    },
    showValue: {
      type: Boolean,
      default: false,
      desc:"是否显示value"
    },
    label: {
      type: String,
      default: "dictLabel"
    },
    valueMaxWidth: {
      type: String,
      default: "300px",
      desc:"健值的最大宽度"
    },
    disableFun: {
      type: Function,
      default: undefined,
      desc: "disable 函数,使用方式  :disableFun='selectDisableFun' "
    },
    includeLabel: {
      type: String,
      default: "",
      desc: "包含值,与excludeLabel不能共用：多值用'|'分隔"
    },
    excludeLabel: {
      type: String,
      default: "",
      desc: "排除值，与includeLabel不能共用：多值用'|'分隔"
    },
    size: {
      type: String,
    },
    // 添加 selectStyle 属性
    selectStyle: {
      type: [Object, String],
      default: () => ({ width: '100%' }),
      desc: "自定义选择框样式"
    }
  },
 emits: ['update:modelValue', 'change','visible-change'],
  
  setup(props, { emit }) {
    const store = useDictStore();
      
    const { 
      modelValue, 
      multiple, 
      disableFun, 
      includeLabel, 
      excludeLabel,
      multipleValueType
    } = toRefs(props)
    
    const selectRef = ref(null)
    const dictList = ref([])
    const internalValue = ref(null)

    // 格式化返回值
    const formatOutputValue = (value) => {
      if (multiple.value && multipleValueType.value) {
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

    // 格式化输入值（用于初始化）
    const formatInputValue = (value) => {
      if (multiple.value && multipleValueType.value && typeof value === 'string') {
        // 多选模式且设置了分隔符，将字符串分割为数组
        return value.split(multipleValueType.value).filter(item => item !== '')
      }
      return value
    }

    // 初始化内部值
    const initInternalValue = () => {
      const formattedValue = formatInputValue(modelValue.value)
      
      if (multiple.value) {
        // 多选模式：确保返回数组
        if (!formattedValue) {
          internalValue.value = []
        } else if (Array.isArray(formattedValue)) {
          internalValue.value = formattedValue
        } else {
          internalValue.value = [formattedValue]
        }
      } else {
        // 单选模式：返回字符串或 undefined
        internalValue.value = formattedValue || undefined
      }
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

    // 初始化字典列表
    const init = async () => {
      if (includeLabel.value !== "" && excludeLabel.value !== "") {
        console.warn("includeLabel和excludeLabel属性不能同时有值")
        return
      }
      
      const data = await fetchDictData()
      initDictList(data)
    }

    // 处理字典列表
    const initDictList = (data) => {
      let result = []
      
      if (disableFun.value) {
        result = data.map(item => ({
          ...item,
          disabled: disableFun.value(item)
        }))
      } else {
        result = [...data]
      }

      if (includeLabel.value) {
        const includeLabels = includeLabel.value.split('|')
        result = result.filter(item => includeLabels.includes(item.dictLabel))
      } else if (excludeLabel.value) {
        const excludeLabels = excludeLabel.value.split('|')
        result = result.filter(item => !excludeLabels.includes(item.dictLabel))
      }

      dictList.value = result
    }

    // 更新禁用状态
    const updateDisabled = () => {
      if (disableFun.value) {
        dictList.value = dictList.value.map(item => ({
          ...item,
          disabled: disableFun.value(item)
        }))
      }
    }

    // 清理选择
    const clean = (anytime = false) => {
      if (anytime || (internalValue.value && 
          dictList.value.some(item => 
            item.dictValue === internalValue.value && item.disabled))) {
        internalValue.value = multiple.value ? [] : undefined
        handleChange(internalValue.value)
      }
    }

    // 处理选择变化
    const handleChange = (value) => {
      let emitValue = value
      
      if (multiple.value) {
        if (Array.isArray(value)) {
          emitValue = value
        } else if (typeof value === 'string') {
          emitValue = value.split(",")
        } else {
          emitValue = value ? [value] : []
        }
      }
      
      // 格式化输出值
      const formattedValue = formatOutputValue(emitValue)
      
      emit('update:modelValue', formattedValue)
      emit('change', formattedValue)
    }
	
	const handleVisibleChange = (visible) => {
	  emit('visible-change', visible)
	}

    // 初始化内部值
    initInternalValue()

    // 监听外部 modelValue 变化
    watch(modelValue, (newVal) => {
      const formattedValue = formatInputValue(newVal)
      
      if (multiple.value) {
        if (!formattedValue) {
          internalValue.value = []
        } else if (Array.isArray(formattedValue)) {
          internalValue.value = formattedValue
        } else {
          internalValue.value = [formattedValue]
        }
      } else {
        internalValue.value = formattedValue || undefined
      }
    })

    // 初始化组件
    onMounted(() => {
      init()
      updateDisabled()
    })

    return {
      selectRef,
      dictList,
      modelValue: internalValue,
      handleChange,
	    handleVisibleChange,
      clean
    }
  }
});
</script>