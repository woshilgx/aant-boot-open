# aa-data-view 数据值显示组件

## 功能说明

数据值显示组件，用于将值（如 ID）转换为对应的标签文本显示。常用于列表页、详情页等场景的字典值回显。

**核心特性：**
- ✅ 支持单值和多值显示
- ✅ 支持从 API 获取数据（带缓存）
- ✅ 支持本地数据
- ✅ 自定义分隔符
- ✅ 加载状态显示
- ✅ TypeScript 类型安全

## 基础用法

### 从 URL 获取数据

```vue
<template>
  <aa-data-view
    v-model="form.status"
    url="/api/status/list"
    labelName="statusName"
    valueName="id"
  />
</template>

<script setup>
import { reactive } from 'vue'

const form = reactive({
  status: '1'  // 显示对应的 statusName
})
</script>
```

### 使用本地数据

```vue
<template>
  <aa-data-view
    v-model="form.type"
    :useUrl="false"
    :options="typeOptions"
    labelName="name"
    valueName="id"
  />
</template>

<script setup>
import { ref, reactive } from 'vue'

const form = reactive({
  type: '1'
})

const typeOptions = ref([
  { id: '1', name: '类型1' },
  { id: '2', name: '类型2' },
  { id: '3', name: '类型3' }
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
| modelValue / v-model | 绑定值（支持逗号分隔的多值） | string/number/boolean | - | 否 |
| url | 数据请求接口地址 | string | '' | 否 |
| labelName | 选项显示字段名 | string | 'label' | 否 |
| valueName | 选项值字段名 | string | 'id' | 否 |
| useUrl | 是否从 URL 获取数据 | boolean | true | 否 |
| options | 本地选项数据（useUrl=false 时使用） | array | [] | 否 |
| separator | 多值分隔符 | string | ',' | 否 |
| loadingText | 加载时显示的文本 | string | '' | 否 |

## 示例

### 单值显示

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
  categoryId: '1'  // 显示：分类1
})
</script>
```

### 多值显示（逗号分隔）

```vue
<template>
  <aa-data-view
    v-model="form.tagIds"
    url="/api/tag/list"
    labelName="tagName"
    valueName="id"
  />
</template>

<script setup>
import { reactive } from 'vue'

const form = reactive({
  tagIds: '1,2,3'  // 显示：标签1,标签2,标签3
})
</script>
```

### 自定义分隔符

```vue
<template>
  <!-- 使用竖线分隔 -->
  <aa-data-view
    v-model="form.tagIds"
    url="/api/tag/list"
    labelName="tagName"
    separator=" | "
  />
  
  <!-- 使用顿号分隔 -->
  <aa-data-view
    v-model="form.tagIds"
    url="/api/tag/list"
    labelName="tagName"
    separator="、"
  />
  
  <!-- 使用空格分隔 -->
  <aa-data-view
    v-model="form.tagIds"
    url="/api/tag/list"
    labelName="tagName"
    separator=" "
  />
</template>

<script setup>
import { reactive } from 'vue'

const form = reactive({
  tagIds: '1,2,3'
})
</script>
```

### 加载状态

```vue
<template>
  <!-- 显示自定义加载文本 -->
  <aa-data-view
    v-model="form.status"
    url="/api/status/list"
    labelName="statusName"
    loadingText="加载中..."
  />
  
  <!-- 显示加载图标（默认） -->
  <aa-data-view
    v-model="form.status"
    url="/api/status/list"
    labelName="statusName"
  />
</template>

<script setup>
import { reactive } from 'vue'

const form = reactive({
  status: '1'
})
</script>
```

### 表格中使用

```vue
<template>
  <el-table :data="tableData">
    <el-table-column prop="status" label="状态">
      <template #default="{ row }">
        <aa-data-view
          v-model="row.status"
          url="/api/status/list"
          labelName="statusName"
        />
      </template>
    </el-table-column>
    
    <el-table-column prop="tags" label="标签">
      <template #default="{ row }">
        <aa-data-view
          v-model="row.tags"
          url="/api/tag/list"
          labelName="tagName"
          separator="、"
        />
      </template>
    </el-table-column>
  </el-table>
</template>

<script setup>
import { ref } from 'vue'

const tableData = ref([
  { status: '1', tags: '1,2,3' },
  { status: '2', tags: '2,4' }
])
</script>
```

### 详情页使用

```vue
<template>
  <el-descriptions title="详细信息" :column="2" border>
    <el-descriptions-item label="状态">
      <aa-data-view
        v-model="detail.status"
        url="/api/status/list"
        labelName="statusName"
      />
    </el-descriptions-item>
    
    <el-descriptions-item label="类型">
      <aa-data-view
        v-model="detail.type"
        :useUrl="false"
        :options="typeOptions"
        labelName="typeName"
        valueName="typeId"
      />
    </el-descriptions-item>
    
    <el-descriptions-item label="标签" :span="2">
      <aa-data-view
        v-model="detail.tags"
        url="/api/tag/list"
        labelName="tagName"
        separator=" | "
      />
    </el-descriptions-item>
  </el-descriptions>
</template>

<script setup>
import { ref, reactive } from 'vue'

const detail = reactive({
  status: '1',
  type: '1',
  tags: '1,2,3,4'
})

const typeOptions = ref([
  { typeId: '1', typeName: '类型A' },
  { typeId: '2', typeName: '类型B' }
])
</script>
```

## 组件方法

通过 ref 可以调用组件的方法：

```vue
<template>
  <aa-data-view
    ref="dataViewRef"
    v-model="form.status"
    url="/api/status/list"
    labelName="statusName"
  />
  
  <el-button @click="refreshData">刷新数据</el-button>
</template>

<script setup>
import { ref } from 'vue'

const dataViewRef = ref()
const form = ref({ status: '1' })

// 刷新数据
const refreshData = () => {
  dataViewRef.value?.refresh()
}
</script>
```

### 暴露的方法

| 方法名 | 说明 | 参数 |
|--------|------|------|
| refresh | 刷新数据 | - |
| getDataList | 获取当前数据列表 | - |

## 数据缓存机制

组件内置缓存机制，相同 URL 的请求只会发起一次，后续请求会直接使用缓存数据，减少服务器压力。

与 `aa-data-select` 组件共享缓存，避免重复请求。

## 值匹配规则

1. **类型转换**：使用 `String()` 转换后进行严格匹配
   - `"1"` 和 `1` 可以匹配
   - `"true"` 和 `true` 可以匹配

2. **多值解析**：自动识别逗号分隔的多个值
   - `"1,2,3"` → 查找 3 个对应的 label
   - `"1"` → 查找 1 个对应的 label

3. **未匹配处理**：如果值在数据列表中找不到，不显示

## 注意事项

1. **字段映射**：确保 `labelName` 和 `valueName` 与 API 返回数据的字段名匹配
2. **多值格式**：多个值使用逗号分隔，如 `"1,2,3"`
3. **数据缓存**：缓存基于 URL + 参数生成 key，相同请求不会重复发起
4. **错误处理**：请求失败会显示错误提示，数据列表为空数组
5. **空值处理**：值为空时显示空字符串

## 与 Vue2 版本的区别

| 特性 | Vue2 版本 | Vue3 版本 |
|------|-----------|-----------|
| v-model | value | modelValue |
| 组件定义 | Options API | Composition API (script setup) |
| 类型支持 | 无 | TypeScript 支持 |
| 图标 | 无 | @element-plus/icons-vue |
| 请求库 | 自定义 request | requestClient |
| Bug 修复 | ❌ 使用错误变量 | ✅ 已修复 |
| 加载状态 | ❌ 不支持 | ✅ 支持 |
| 自定义分隔符 | ❌ 固定逗号 | ✅ 可配置 |
| 暴露方法 | 无 | refresh, getDataList |

## Vue2 版本 Bug 修复说明

**原 Bug：**
```javascript
// 错误：使用了 this.options 而不是传入的 myOptions 参数
for(let i=0;i<this.options.length;i++){
```

**修复后：**
```typescript
// 正确：使用 dataList（从 URL 或 options 加载的数据）
const matchedItem = dataList.value.find(
  item => String(item[props.valueName]) === String(val)
)
```
