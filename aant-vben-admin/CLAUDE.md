# CLAUDE.md

此文件为 Claude Code (claude.ai/code) 在此代码仓库中工作时提供指导。

## 项目概述

Vue Vben Admin v5.5.6 是一个基于 Vue 3、Vite、TypeScript 和 Pinia 构建的现代化后台管理系统模板，采用 monorepo 架构。这是从 v2 版本的完全重写，不向后兼容。

**核心技术栈：**
- Vue 3 (Composition API), Vue Router 4, Pinia 3
- Vite 6, TypeScript 5.8
- 三种 UI 变体：Ant Design Vue、Element Plus、Naive UI
- Turbo + pnpm workspaces 进行 monorepo 管理

**环境要求：**
- Node.js >= 20.10.0
- pnpm >= 9.12.0 (推荐 10.10.0+)

## 开发命令

### 首次安装依赖

从 Git 获取项目后，必须先安装依赖：

```bash
# 进入前端项目根目录
cd aant-vben-admin

# 安装所有依赖（pnpm 强制使用）
pnpm install
```

> **注意**：本项目强制使用 `pnpm` 作为包管理器，请勿使用 `npm` 或 `yarn`。

### 启动应用
```bash
# 启动所有应用（并行运行 web-antd、web-ele、web-naive）
pnpm dev

# 启动指定应用
pnpm dev:antd      # Ant Design Vue（主应用，端口 5666）
pnpm dev:ele       # Element Plus
pnpm dev:naive     # Naive UI
pnpm dev:play      # Playground
pnpm dev:docs      # 文档
```

### 构建
```bash
# 构建所有应用
pnpm build

# 构建指定应用
pnpm build:antd
pnpm build:ele
pnpm build:naive

# 构建并分析打包体积
pnpm build:analyze
```

### 代码质量检查
```bash
# 运行所有检查（循环依赖、依赖项、类型检查、拼写检查）
pnpm check

# 单独运行各项检查
pnpm lint              # ESLint
pnpm format            # Prettier
pnpm check:type        # TypeScript 类型检查
pnpm check:circular    # 循环依赖检查
pnpm check:cspell      # 拼写检查
```

### 测试
```bash
pnpm test:unit         # 运行 Vitest 单元测试
pnpm test:e2e          # 运行 Playwright E2E 测试
```

### 其他工具
```bash
pnpm clean             # 清理所有构建产物
pnpm reinstall         # 清理并重新安装依赖
pnpm preview           # 预览生产构建
pnpm update:deps       # 交互式更新依赖
```

## Monorepo 架构

这是一个使用 **Turbo** 进行构建编排和 **pnpm workspaces** 进行包管理的复杂 monorepo。

### 目录结构

```
aant-vben-admin/
├── apps/                    # 主应用
│   ├── backend-mock/        # 基于 Nitro 的 Mock API 服务器
│   ├── web-antd/            # Ant Design Vue 应用（主应用）
│   ├── web-ele/             # Element Plus 应用
│   └── web-naive/           # Naive UI 应用
├── packages/                # 共享包
│   ├── @core/               # 核心架构包
│   │   ├── base/            # 基础设计、图标、共享工具
│   │   ├── composables/     # Vue 组合式函数
│   │   ├── preferences/     # 应用偏好设置系统
│   │   └── ui-kit/          # UI 组件套件
│   ├── stores/              # Pinia 状态管理（user、access、tabbar）
│   ├── locales/             # Vue I18n 国际化
│   ├── styles/              # 全局样式和 Tailwind CSS
│   ├── types/               # TypeScript 类型定义
│   ├── utils/               # 工具函数
│   ├── constants/           # 应用常量
│   ├── effects/             # 副作用/工具类
│   ├── icons/               # 图标包（Iconify）
│   └── preferences/         # 应用偏好设置
├── internal/                # 内部工具
│   ├── lint-configs/        # ESLint、Stylelint、Prettier 配置
│   ├── vite-config/         # Vite 基础配置
│   ├── tailwind-config/     # Tailwind CSS 配置
│   └── tsconfig/            # TypeScript 基础配置
├── scripts/                 # 构建和开发脚本
├── docs/                    # VitePress 文档
└── playground/              # 开发测试场
```

### 应用启动流程

每个应用遵循以下初始化顺序（`apps/*/src/main.ts`）：

1. **初始化偏好设置** - 应用命名空间和偏好设置配置
2. **启动** - Vue 应用初始化（`bootstrap.ts`）：
   - 初始化组件适配器（UI 库特定）
   - 创建 Vue 应用实例
   - 注册指令（loading、访问控制）
   - 设置 i18n 国际化
   - 使用命名空间初始化 Pinia stores
   - 设置路由和守卫
   - 挂载应用

### 关键应用配置

- **入口文件**：`apps/web-antd/src/main.ts`
- **启动文件**：`apps/web-antd/src/bootstrap.ts`
- **偏好设置覆盖**：`apps/web-antd/src/preferences.ts`
- **路由**：`apps/web-antd/src/router/`
- **环境变量**：`.env.development`、`.env.production`

**重要环境变量：**
- `VITE_PORT` - 开发服务器端口（antd 默认：5666）
- `VITE_GLOB_API_URL` - API 基础 URL
- `VITE_NITRO_MOCK` - 启用/禁用 Mock API 服务器
- `VITE_DEVTOOLS` - 启用 Vue DevTools
- `VITE_APP_NAMESPACE` - 应用命名空间，用于状态隔离

### 状态管理

Pinia stores 位于 `packages/stores/src/modules/`：
- **user** - 用户认证和个人信息
- **access** - 权限/访问控制
- **tabbar** - 标签页栏状态

Stores 使用命名空间初始化，以隔离不同应用/环境的数据。

### 路由

路由定义在 `apps/web-antd/src/router/routes/`：
- `core.ts` - 核心路由（登录、仪表盘等）
- `modules/` - 特定功能的路由模块
- `guard.ts` - 认证和权限路由守卫

### 样式

- **主要框架**：Tailwind CSS
- **组件样式**：Sass/SCSS
- **主题**：CSS 变量实现动态主题切换（深色/浅色）
- **PostCSS**：处理管道及插件

### 国际化

- **库**：Vue I18n
- **语言包位置**：`packages/locales/`
- **支持语言**：中文、英文、日文
- **使用方式**：组件中使用 `$t()` 函数，通过 `#/locales` 别名访问

## 开发工作流

### Git 钩子（Lefthook）

Pre-commit 钩子自动运行：
- Prettier 格式化
- ESLint 检查和修复
- Stylelint 检查和修复

提交信息钩子验证 Angular 风格的提交规范：
- `feat` - 新功能
- `fix` - Bug 修复
- `style` - 代码风格修改
- `perf` - 性能优化
- `refactor` - 重构
- `test` - 测试相关
- `docs` - 文档
- `chore` - 依赖/配置修改
- `ci` - CI/CD 修改
- `types` - TypeScript 类型定义修改

### 进行修改

1. 应用从 `packages/` 和 `@core/` 消费共享包
2. 应用特定的修改，编辑相应的 `apps/*/src/` 目录
3. 共享逻辑，编辑 `packages/` 中的包
4. 运行类型检查：`pnpm check:type`
5. Linting 和格式化在提交时自动进行

### Mock API 服务器

`backend-mock` 应用使用 Nitro 在开发期间提供 Mock API 端点：
- 由 `VITE_NITRO_MOCK` 环境变量控制
- 使用 `@faker-js/faker` 生成模拟数据
- JWT 令牌处理认证

### 常见模式

**应用中的导入别名：**
```typescript
import { something } from '#/module'  // 解析为 ./src/module
import { initStores } from '@vben/stores'
import { preferences } from '@vben/preferences'
```

**UI 库切换：**
架构通过独立应用但共享核心包支持三种 UI 库。添加功能时，如果打算共享，需确保在所有三个库中都能工作。

**偏好设置系统：**
应用偏好设置集中化，可通过每个应用的 `preferences.ts` 覆盖。这包括主题、布局和行为设置。

## 构建系统

- **Turbo**：管理构建任务依赖和缓存
- **Vite**：快速开发服务器和生产构建
- **Unbuild**：用于构建共享包

构建输出在每个应用/包的 `dist/` 中。Turbo 在 `.turbo/` 中缓存构建产物。

## 测试

- **单元测试**：Vitest + happy-dom
- **E2E 测试**：Playwright
- 测试与源文件放在一起（`.test.ts` 后缀）

## 故障排除

**依赖问题：**
```bash
pnpm clean --del-lock  # 清理并删除 lockfile
pnpm install           # 重新安装
```

**构建缓存问题：**
```bash
pnpm clean             # 删除构建产物
```

**类型错误：**
```bash
pnpm check:type        # 运行类型检查器
```

## 权限控制（Access Control）

前端框架提供了一套完整的权限控制系统，支持基于**权限码（code）**和**角色（role）**的细粒度访问控制。

### 核心文件位置

```
packages/effects/access/src/
├── directive.ts       # v-access 指令实现
├── use-access.ts      # 权限判断 Hook
├── access-control.vue # 权限控制组件
└── accessible.ts      # 路由权限生成
```

### 权限判断逻辑

**超级管理员权限码**：`*:*:*`（拥有所有权限）

**权限码判断（OR 逻辑）**：
- 用户权限码与所需权限码取**交集**
- 只要有一个权限码匹配就允许访问
- 权限码格式通常为：`模块:功能:操作`（如 `ossV2:object:add`）

**角色判断（OR 逻辑）**：
- 用户角色与所需角色取**交集**
- 只要有一个角色匹配就允许访问
- 管理员角色：`admin`（拥有所有角色权限）

### 三种权限控制方式

#### 方式1：指令方式（推荐用于简单显示/隐藏）

```vue
<template>
  <!-- 单个权限码 -->
  <el-button v-access:code="'ossV2:object:add'">添加</el-button>

  <!-- 单个权限码（数组形式） -->
  <el-button v-access:code="['ossV2:object:edit']">编辑</el-button>

  <!-- 多个权限码（OR 逻辑，有一个即可） -->
  <el-button v-access:code="['ossV2:object:add', 'ossV2:object:edit']">
    操作
  </el-button>

  <!-- 角色判断 -->
  <el-button v-access:role="['admin']">管理员可见</el-button>
  <el-button v-access:role="['admin', 'editor']">
    管理员或编辑可见
  </el-button>
</template>
```

**工作原理**：
- 在元素 `mounted` 时检查权限
- 如果无权限，直接从 DOM 中移除元素（`el.remove()`）
- 适合简单的按钮/菜单显示/隐藏

#### 方式2：组件方式（推荐用于包裹多个元素）

```vue
<script setup>
import { AccessControl } from '@vben/access';
</script>

<template>
  <!-- 基于权限码控制 -->
  <AccessControl :codes="['ossV2:object:add']" type="code">
    <el-button>添加</el-button>
    <el-button>批量添加</el-button>
  </AccessControl>

  <!-- 基于角色控制 -->
  <AccessControl :codes="['admin']" type="role">
    <div>管理员专属区域</div>
  </AccessControl>

  <!-- 不传 codes 时，默认显示 -->
  <AccessControl>
    <div>所有人可见</div>
  </AccessControl>
</template>
```

**Props**：
- `codes?: string[]` - 权限码或角色数组
- `type?: 'code' | 'role'` - 控制类型，默认 `'role'`

#### 方式3：函数方式（编程式权限判断）✨

```vue
<script setup>
import { useAccess } from '@vben/access';
import { ElMessage } from 'element-plus';

const { hasAccessByCodes, hasAccessByRoles, accessMode } = useAccess();

// 在逻辑中使用
function handleDelete() {
  if (hasAccessByCodes(['ossV2:object:remove'])) {
    // 有权限，执行删除
    deleteObject();
  } else {
    ElMessage.error('您没有删除权限');
  }
}

// 动态判断权限码
function canEdit() {
  return hasAccessByCodes(['ossV2:object:edit']);
}

// 判断是否为超级管理员
function isSuperAdmin() {
  return hasAccessByCodes(['*:*:*']);
}
</script>

<template>
  <!-- 在模板中使用 -->
  <el-button v-if="hasAccessByCodes(['ossV2:object:add'])">
    添加
  </el-button>

  <!-- 多个权限码（OR 逻辑） -->
  <el-button v-if="hasAccessByCodes(['ossV2:object:add', 'ossV2:object:edit'])">
    添加或编辑
  </el-button>

  <!-- 动态类名 -->
  <div :class="{ disabled: !hasAccessByCodes(['ossV2:object:edit']) }">
    内容
  </div>

  <!-- 角色判断 -->
  <el-button v-if="hasAccessByRoles(['admin'])">
    管理员操作
  </el-button>

  <!-- 显示当前权限模式 -->
  <div>当前模式：{{ accessMode === 'frontend' ? '前端' : '后端' }}</div>
</template>
```

**Hook 返回值**：
```typescript
{
  accessMode: Ref<'frontend' | 'backend'>;  // 权限模式
  hasAccessByCodes: (codes: string[]) => boolean;
  hasAccessByRoles: (roles: string[]) => boolean;
  toggleAccessMode: () => void;  // 切换权限模式
}
```

### 使用场景对照表

| 场景 | 推荐方式 | 示例 |
|------|---------|------|
| 按钮显示/隐藏 | `v-access:code` | `<el-button v-access:code="'user:add'">` |
| 多个元素权限控制 | `<AccessControl>` | `<AccessControl :codes="['user:add']">...</AccessControl>` |
| 点击时权限校验 | `hasAccessByCodes()` | `if (hasAccessByCodes(['user:delete'])) { ... }` |
| 无权限弹窗提示 | `hasAccessByCodes()` | `if (!hasAccessByCodes(...)) { ElMessage.error(...) }` |
| 动态样式/类名 | `hasAccessByCodes()` | `:class="{ disabled: !hasAccessByCodes(...) }"` |
| 条件渲染复杂逻辑 | `hasAccessByCodes()` | `v-if="hasAccessByCodes(...)"` |

### 权限码规范

**格式**：`模块:功能:操作`

**常用示例**：
- `system:user:add` - 系统用户添加
- `system:user:edit` - 系统用户编辑
- `system:user:remove` - 系统用户删除
- `system:user:query` - 系统用户查询
- `ossV2:object:add` - OSS对象添加
- `ossV2:object:download` - OSS对象下载

**超级权限码**：`*:*:*` - 拥有所有权限

### 后端权限注解

后端使用 Spring Security 的 `@PreAuthorize` 注解：

```java
// 权限码控制
@PreAuthorize("@ss.hasPermi('system:user:add')")
public AjaxResult add(@RequestBody User user) { ... }

// 角色控制
@PreAuthorize("@ss.hasRole('admin')")
public AjaxResult deleteUser(@PathVariable String id) { ... }
```

**前后端权限码必须保持一致！**

### 完整示例

```vue
<script setup lang="ts">
import { ref } from 'vue';
import { useAccess } from '@vben/access';
import { AccessControl } from '@vben/access';
import { ElMessage, ElMessageBox } from 'element-plus';

const { hasAccessByCodes, hasAccessByRoles } = useAccess();
const loading = ref(false);

// 添加操作（编程式权限校验）
async function handleAdd() {
  if (!hasAccessByCodes(['ossV2:object:add'])) {
    ElMessage.error('您没有添加权限');
    return;
  }
  // 执行添加逻辑
  ElMessage.success('添加成功');
}

// 删除操作（带二次确认和权限校验）
async function handleDelete() {
  if (!hasAccessByCodes(['ossV2:object:remove'])) {
    ElMessage.error('您没有删除权限');
    return;
  }

  try {
    await ElMessageBox.confirm('确定要删除吗？', '提示', {
      type: 'warning',
    });
    // 执行删除逻辑
    ElMessage.success('删除成功');
  } catch {
    // 用户取消
  }
}

// 导出操作（仅管理员）
function handleExport() {
  if (!hasAccessByRoles(['admin'])) {
    ElMessage.error('仅管理员可导出');
    return;
  }
  // 执行导出逻辑
}
</script>

<template>
  <div class="page-container">
    <!-- 方式1：指令方式 -->
    <el-button v-access:code="'ossV2:object:add'" type="primary">
      添加
    </el-button>

    <el-button
      v-access:code="['ossV2:object:edit', 'ossV2:object:remove']"
      type="danger"
    >
      批量操作
    </el-button>

    <!-- 方式2：组件方式 -->
    <AccessControl :codes="['ossV2:object:export']" type="code">
      <el-button @click="handleExport">导出</el-button>
    </AccessControl>

    <!-- 方式3：编程式（带权限校验） -->
    <el-button @click="handleAdd">
      添加（编程式）
    </el-button>

    <el-button @click="handleDelete" type="danger">
      删除（编程式）
    </el-button>

    <!-- 动态类名 -->
    <div :class="{ 'admin-panel': hasAccessByRoles(['admin']) }">
      管理员面板
    </div>
  </div>
</template>

<style scoped>
.admin-panel {
  background: #f0f9ff;
  border: 2px solid #409eff;
  padding: 16px;
}
</style>
```

### 注意事项

1. **权限模式**：
   - `frontend` - 前端权限模式（基于角色和权限码）
   - `backend` - 后端权限模式（由后端动态返回菜单）

2. **性能优化**：
   - 指令方式在元素挂载时执行一次
   - 函数方式可以响应权限变化（使用 `computed`）

3. **安全性**：
   - 前端权限控制仅用于 UI 显示/隐藏
   - 真正的权限验证必须由后端完成
   - 不要仅依赖前端权限控制

4. **调试**：
   - 可在浏览器控制台查看权限码列表
   - 通过 `useAccessStore().accessCodes` 查看用户权限码
