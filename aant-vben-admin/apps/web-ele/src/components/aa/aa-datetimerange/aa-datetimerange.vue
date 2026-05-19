<!--
作者：xhq
时间：2021-11-06
说明：选择日期时间返回 格式化为字符串 yyyy-MM-dd HH:mm:ss,yyyy-MM-dd HH:mm:ss，逗号隔开
后台接受字段：
@Between(propName = "teacher_date")
private List<String> teacherDates;

引入文件
无需引入

注册组件
无需注册（已全局注册）

使用组件
<aa-datetimerange v-model="queryParams.daterank"></aa-datetimerange>

size：组件的大小
-->
<template>
  <div>
    <el-date-picker
      :size="size"
      v-model="range"
      type="datetimerange"
      align="right"
      unlink-panels
      range-separator="至"
      start-placeholder="开始日期"
      end-placeholder="结束日期"
      :shortcuts="shortcuts"
      @change="handleChange"
    >
    </el-date-picker>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'

interface Props {
  modelValue: string
  size?: string
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: '',
  size: 'default'
})

const emit = defineEmits<{
  'update:modelValue': [value: string]
  'change': [value: string]
}>()

const range = ref<[Date, Date] | null>(null)

const shortcuts = [
  {
    text: "最近一天",
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24)
      return [start, end]
    },
  },
  {
    text: "最近三天",
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 3)
      return [start, end]
    },
  },
  {
    text: "最近一周",
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 7)
      return [start, end]
    },
  },
  {
    text: "最近一月",
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 30)
      return [start, end]
    },
  },
  {
    text: "最近三月",
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 90)
      return [start, end]
    },
  },
]

// 监听 modelValue 变化，更新内部 range 值
watch(() => props.modelValue, (newVal) => {
  if (newVal) {
    const strs = newVal.split(",")
    if (strs.length === 2) {
      range.value = [new Date(strs[0]), new Date(strs[1])]
    }
  } else {
    range.value = null
  }
}, { immediate: true })

// 处理日期变化
const handleChange = (dates: [Date, Date] | null) => {
  if (dates && dates.length === 2) {
    const str = parseTime(dates[0]) + "," + parseTime(dates[1])
    emit('update:modelValue', str)
    emit('change', str)
    console.log(str)
  } else {
    emit('update:modelValue', '')
    emit('change', '')
  }
}

// 格式化时间
const parseTime = (date: Date) => {
  if (!date) return ''
  
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hour = String(date.getHours()).padStart(2, '0')
  const minute = String(date.getMinutes()).padStart(2, '0')
  const second = String(date.getSeconds()).padStart(2, '0')
  
  return `${year}-${month}-${day} ${hour}:${minute}:${second}`
}
</script>