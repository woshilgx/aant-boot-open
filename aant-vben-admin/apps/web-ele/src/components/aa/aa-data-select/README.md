# aa-data-select 数据选择器组件

## 功能说明

通用的数据下拉选择器组件，支持从 API 接口获取数据或使用本地数据，带缓存机制避免重复请求。

## 基础用法

### 从 URL 获取数据

```vue
<template>
  <aa-data-select
    v-model="form.status"
    url="/api/status/list"
    labelName="statusName"
    valueName="statusId"
    placeholder="请选择状态"
  />
</template>

<script setup>
import { reactive } from 'vue'

const form = reactive({
  status: ''
})
</script>
```

### 使用本地数据

```vue
<template>
  <aa-data-select
    v-model="form.type"
    :useUrl="false"
    :options="typeOptions"
    labelName="name"
    valueName="id"
    placeholder="请选择类型"
  />
</template>

<script setup>
import { ref, reactive } from 'vue'

const form = reactive({
  type: ''
})

const typeOptions = ref([
  { id: 1, name: '类型1' },
  { id: 2, name: '类型2' },
  { id: 3, name: '类型3' }
])
</script>
```

## API 接口数据格式

组件期望 API 返回以下格式之一的数据：

```javascript
// 格式1：直接返回数组
{
  code: 200,
  data: [
    { id: 1, name: '选项1' },
    { id: 2, name: '选项2' }
  ]
}

// 格式2：分页数据（使用 rows 字段）
{
  code: 200,
  rows: [
    { id: 1, name: '选项1' },
    { id: 2, name: '选项2' }
  ],
  total: 2
}
```

## Props 属性

| 参数 | 说明 | 类型 | 默认值 | 必填 |
|------|------|------|--------|------|
| modelValue / v-model | 绑定值 | string/number/boolean/array | - | 否 |
| url | 数据请求接口地址 | string | '' | 否 |
| labelName | 选项显示字段名 | string | 'label' | 否 |
| valueName | 选项值字段名 | string | 'id' | 否 |
| placeholder | 占位文本 | string | '选择类型' | 否 |
| disabled | 是否禁用 | boolean | false | 否 |
| clearable | 是否可清除 | boolean | true | 否 |
| filterable | 是否可搜索 | boolean | false | 否 |
| multiple | 是否多选 | boolean | false | 否 |
| useUrl | 是否从 URL 获取数据 | boolean | true | 否 |
| options | 本地选项数据（useUrl=false 时使用） | array | [] | 否 |

## Events 事件

| 事件名 | 说明 | 回调参数 |
|--------|------|----------|
| update:modelValue | 绑定值变化时触发 | (value: string/number/boolean/array) |
| change | 选中值发生变化时触发 | (value: string/number/boolean/array) |

## 示例

### 单选模式

```vue
<template>
  <aa-data-select
    v-model="form.categoryId"
    url="/api/category/list"
    labelName="categoryName"
    valueName="id"
    placeholder="请选择分类"
    @change="handleCategoryChange"
  />
</template>

<script setup>
import { reactive } from 'vue'

const form = reactive({
  categoryId: ''
})

const handleCategoryChange = (value) => {
  console.log('选中的分类ID:', value)
}
</script>
```

### 多选模式

```vue
<template>
  <aa-data-select
    v-model="form.tagIds"
    url="/api/tag/list"
    labelName="tagName"
    valueName="id"
    :multiple="true"
    placeholder="请选择标签（可多选）"
  />
</template>

<script setup>
import { reactive } from 'vue'

const form = reactive({
  tagIds: []
})
</script>
```

### 可搜索模式

```vue
<template>
  <aa-data-select
    v-model="form.cityId"
    url="/api/city/list"
    labelName="cityName"
    valueName="id"
    :filterable="true"
    placeholder="请选择城市（可搜索）"
  />
</template>
```

### 自定义样式宽度

```vue
<template>
  <div style="width: 300px">
    <aa-data-select
      v-model="form.deptId"
      url="/api/dept/list"
      labelName="deptName"
      valueName="id"
      placeholder="请选择部门"
    />
  </div>
</template>
```

## 组件方法

通过 ref 可以调用组件的方法：

```vue
<template>
  <aa-data-select
    ref="dataSelectRef"
    v-model="form.status"
    url="/api/status/list"
    labelName="statusName"
  />
  
  <el-button @click="refreshData">刷新数据</el-button>
  <el-button @click="clearCache">清除缓存</el-button>
</template>

<script setup>
import { ref } from 'vue'

const dataSelectRef = ref()
const form = ref({ status: '' })

// 刷新数据
const refreshData = () => {
  dataSelectRef.value?.refresh()
}

// 清除缓存
const clearCache = () => {
  dataSelectRef.value?.clearCache()
}
</script>
```

### 暴露的方法

| 方法名 | 说明 | 参数 |
|--------|------|------|
| refresh | 刷新数据 | - |
| clearCache | 清除缓存 | (url?: string, params?: object) |
| getDataList | 获取当前数据列表 | - |

## 数据缓存机制

组件内置缓存机制，相同 URL 的请求只会发起一次，后续请求会直接使用缓存数据，减少服务器压力。

```vue
<script setup>
import { ref } from 'vue'

const dataSelectRef = ref()

// 清除特定 URL 的缓存
const clearSpecificCache = () => {
  dataSelectRef.value?.clearCache('/api/status/list')
}

// 清除当前组件的缓存
const clearCurrentCache = () => {
  dataSelectRef.value?.clearCache()
}
</script>
```

## 注意事项

1. **字段映射**：确保 `labelName` 和 `valueName` 与 API 返回数据的字段名匹配
2. **多选模式**：多选时 `modelValue` 应为数组类型
3. **数据缓存**：缓存基于 URL + 参数生成 key，相同请求不会重复发起
4. **响应格式**：组件兼容 `data` 和 `rows` 两种响应数据字段
5. **错误处理**：请求失败会显示错误提示，数据列表为空数组

## 与 Vue2 版本的区别

| 特性 | Vue2 版本 | Vue3 版本 |
|------|-----------|-----------|
| v-model | value + change event | modelValue + update:modelValue |
| 组件定义 | Options API | Composition API (script setup) |
| 类型支持 | 无 | TypeScript 支持 |
| 图标 | el-icon-loading | @element-plus/icons-vue |
| 请求库 | 自定义 request | requestClient |
| 暴露方法 | 无 | refresh, clearCache, getDataList |
