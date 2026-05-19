# aa-data-view 快速开始

## 安装使用

组件已经创建在项目目录中，无需额外安装，直接导入使用即可。

**组件路径：**
```
src/components/aa/aa-data-view/aa-data-view.vue
```

## 快速使用

### 1. 在组件中导入

```vue
<template>
  <aa-data-view
    v-model="form.status"
    url="/api/status/list"
    labelName="statusName"
  />
</template>

<script setup>
import AaDataView from '#/components/aa/aa-data-view/aa-data-view.vue'
import { reactive } from 'vue'

const form = reactive({
  status: '1'
})
</script>
```

### 2. 全局注册（可选）

如果项目中频繁使用，可以在 main.ts 中全局注册：

```typescript
// src/main.ts
import { createApp } from 'vue'
import App from './App.vue'
import AaDataView from '#/components/aa/aa-data-view/aa-data-view.vue'

const app = createApp(App)

// 全局注册
app.component('AaDataView', AaDataView)

app.mount('#app')
```

注册后可以直接在模板中使用，无需导入：

```vue
<template>
  <aa-data-view
    v-model="value"
    url="/api/list"
    labelName="name"
  />
</template>

<script setup>
import { ref } from 'vue'

const value = ref('1')
</script>
```

## 最常见的三种用法

### 用法1：从 API 获取数据（最常用）

```vue
<template>
  <aa-data-view
    v-model="form.categoryId"
    url="/api/category/list"
    labelName="categoryName"
    valueName="id"
  />
</template>

<script setup>
import { reactive } from 'vue'

const form = reactive({
  categoryId: '1'  // 显示：对应的 categoryName
})
</script>
```

### 用法2：使用本地数据

```vue
<template>
  <aa-data-view
    v-model="form.type"
    :useUrl="false"
    :options="options"
    labelName="label"
    valueName="value"
  />
</template>

<script setup>
import { ref, reactive } from 'vue'

const form = reactive({
  type: '1'
})

const options = [
  { value: '1', label: '类型1' },
  { value: '2', label: '类型2' },
  { value: '3', label: '类型3' }
]
</script>
```

### 用法3：多值显示

```vue
<template>
  <aa-data-view
    v-model="form.tagIds"
    url="/api/tag/list"
    labelName="tagName"
    valueName="id"
    separator="、"
  />
</template>

<script setup>
import { reactive } from 'vue'

const form = reactive({
  tagIds: '1,2,3'  // 显示：标签1、标签2、标签3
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
| v-model | string/number/boolean | - | 绑定值（支持逗号分隔的多值） |
| url | string | - | API 地址 |
| labelName | string | 'label' | 显示字段 |
| valueName | string | 'id' | 值字段 |
| separator | string | ',' | 多值分隔符 |
| loadingText | string | '' | 加载时显示的文本 |
| useUrl | boolean | true | 是否使用 URL |
| options | array | [] | 本地数据 |

## 使用场景

### 场景1：表格列显示字典值

```vue
<el-table :data="tableData">
  <el-table-column prop="status" label="状态">
    <template #default="{ row }">
      <aa-data-view
        v-model="row.status"
        :options="statusOptions"
        labelName="name"
        valueName="id"
      />
    </template>
  </el-table-column>
</el-table>
```

### 场景2：详情页显示字典值

```vue
<el-descriptions :column="2" border>
  <el-descriptions-item label="状态">
    <aa-data-view
      v-model="detail.status"
      url="/api/status/list"
      labelName="statusName"
    />
  </el-descriptions-item>
  
  <el-descriptions-item label="标签">
    <aa-data-view
      v-model="detail.tags"
      url="/api/tag/list"
      labelName="tagName"
      separator="、"
    />
  </el-descriptions-item>
</el-descriptions>
```

### 场景3：表单只读显示

```vue
<el-form-item label="状态">
  <aa-data-view
    v-model="formData.status"
    :options="statusOptions"
    labelName="name"
    valueName="id"
  />
</el-form-item>
```

## 注意事项

1. **字段名匹配**：确保 `labelName` 和 `valueName` 与 API 返回的字段名一致
2. **多值格式**：多个值使用逗号分隔，如 `"1,2,3"`
3. **类型转换**：组件会自动转换类型进行匹配，`"1"` 和 `1` 可以匹配
4. **数据缓存**：相同 URL 只请求一次，后续使用缓存
5. **错误处理**：请求失败会显示错误提示
6. **空值处理**：值为空时显示空字符串

## Bug 修复说明

**Vue2 版本的 Bug：**
```javascript
// 错误：使用了 this.options 而不是传入的参数
for(let i=0;i<this.options.length;i++){
```

**Vue3 已修复：**
```typescript
// 正确：使用加载的数据列表
const matchedItem = dataList.value.find(
  item => String(item[props.valueName]) === String(val)
)
```

## 下一步

查看完整的文档和演示：
- [完整文档](./README.md)
- [演示页面](../../views/demo/components/aa-data-view-demo.vue)
