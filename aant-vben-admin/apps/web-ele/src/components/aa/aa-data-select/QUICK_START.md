# aa-data-select 快速开始

## 安装使用

组件已经创建在项目目录中，无需额外安装，直接导入使用即可。

**组件路径：**
```
src/components/aa/aa-data-select/aa-data-select.vue
```

## 快速使用

### 1. 在组件中导入

```vue
<template>
  <aa-data-select
    v-model="form.status"
    url="/api/status/list"
    labelName="statusName"
    placeholder="请选择状态"
  />
</template>

<script setup>
import AaDataSelect from '#/components/aa/aa-data-select/aa-data-select.vue'
import { reactive } from 'vue'

const form = reactive({
  status: ''
})
</script>
```

### 2. 全局注册（可选）

如果项目中频繁使用，可以在 main.ts 中全局注册：

```typescript
// src/main.ts
import { createApp } from 'vue'
import App from './App.vue'
import AaDataSelect from '#/components/aa/aa-data-select/aa-data-select.vue'

const app = createApp(App)

// 全局注册
app.component('AaDataSelect', AaDataSelect)

app.mount('#app')
```

注册后可以直接在模板中使用，无需导入：

```vue
<template>
  <aa-data-select
    v-model="value"
    url="/api/list"
    labelName="name"
  />
</template>

<script setup>
import { ref } from 'vue'

const value = ref('')
</script>
```

## 最常见的三种用法

### 用法1：从 API 获取数据（最常用）

```vue
<template>
  <aa-data-select
    v-model="form.categoryId"
    url="/api/category/list"
    labelName="categoryName"
    valueName="id"
    placeholder="请选择分类"
  />
</template>

<script setup>
import { reactive } from 'vue'

const form = reactive({
  categoryId: ''
})
</script>
```

### 用法2：使用本地数据

```vue
<template>
  <aa-data-select
    v-model="form.type"
    :useUrl="false"
    :options="options"
    labelName="label"
    valueName="value"
    placeholder="请选择类型"
  />
</template>

<script setup>
import { ref, reactive } from 'vue'

const form = reactive({
  type: ''
})

const options = [
  { value: 1, label: '类型1' },
  { value: 2, label: '类型2' },
  { value: 3, label: '类型3' }
]
</script>
```

### 用法3：多选模式

```vue
<template>
  <aa-data-select
    v-model="form.tagIds"
    url="/api/tag/list"
    labelName="tagName"
    valueName="id"
    :multiple="true"
    placeholder="请选择标签"
  />
</template>

<script setup>
import { reactive } from 'vue'

const form = reactive({
  tagIds: []  // 多选时必须是数组
})
</script>
```

## API 响应数据格式

你的 API 应该返回以下格式之一：

```javascript
// 格式1：直接返回数组
{
  "code": 200,
  "data": [
    { "id": 1, "name": "选项1" },
    { "id": 2, "name": "选项2" }
  ]
}

// 格式2：分页数据
{
  "code": 200,
  "rows": [
    { "id": 1, "name": "选项1" },
    { "id": 2, "name": "选项2" }
  ],
  "total": 2
}
```

## 常用属性速查

| 属性 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| v-model | any | - | 绑定值 |
| url | string | - | API 地址 |
| labelName | string | 'label' | 显示字段 |
| valueName | string | 'id' | 值字段 |
| multiple | boolean | false | 是否多选 |
| filterable | boolean | false | 是否可搜索 |
| disabled | boolean | false | 是否禁用 |
| useUrl | boolean | true | 是否使用 URL |
| options | array | [] | 本地数据 |

## 注意事项

1. **字段名匹配**：确保 `labelName` 和 `valueName` 与 API 返回的字段名一致
2. **多选类型**：多选时 v-model 绑定的值必须是数组 `[]`
3. **数据缓存**：相同 URL 只请求一次，后续使用缓存
4. **错误处理**：请求失败会显示错误提示

## 下一步

查看完整的文档和演示：
- [完整文档](./README.md)
- [演示页面](../../views/demo/components/aa-data-select-demo.vue)
