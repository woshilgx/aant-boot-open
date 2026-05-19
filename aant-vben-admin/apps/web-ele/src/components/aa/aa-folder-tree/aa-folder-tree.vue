<template>
  <div class="aa-folder-tree" @click="handleClickOutside">
    <!-- 标题 -->
    <div v-if="title" class="tree-header">
      <h4 class="tree-title">
        {{ title }}
        <el-tooltip
          content="树节点右键可维护文件夹，【默认文件夹】不可操作，最多支持5层层级"
          placement="top"
        >
          <IconifyIcon
            icon="mdi:information-outline"
            class="title-icon"
          />
        </el-tooltip>
      </h4>
    </div>

    <!-- 搜索框和刷新按钮 -->
    <div v-if="showSearch || showRefresh" class="tree-search">
      <el-input
        v-if="showSearch"
        v-model="filterText"
        placeholder="搜索文件夹"
        clearable
        :prefix-icon="Search"
        size="small"
        class="search-input"
      />
      <el-button
        v-if="showRefresh"
        :icon="Refresh"
        size="small"
        @click="handleRefresh"
        class="refresh-btn"
      >
        刷新
      </el-button>
    </div>

    <!-- 树形结构 -->
    <div class="tree-wrapper" :style="{ marginTop: top + 'px' }">
      <el-tree
        ref="treeRef"
        v-loading="loading"
        :data="treeData"
        :props="defaultProps"
        :filter-node-method="filterNode"
        :expand-on-click-node="expandOnClickNode"
        :default-expand-all="defaultExpandAll"
        node-key="id"
        :highlight-current="true"
        :indent="16"
        :empty-text="loading ? '加载中...' : '暂无数据'"
        @node-click="handleNodeClick"
        @node-contextmenu="handleNodeContextMenu"
      >
        <template #default="{ node, data }">
          <span class="custom-tree-node">
            <!-- 图标 -->
            <IconifyIcon
              :icon="getNodeIcon(data.type)"
              :color="getNodeIconColor(data.type)"
              class="node-icon"
            />
            <!-- 名称 -->
            <span class="node-label">{{ node.label }}</span>
          </span>
        </template>
      </el-tree>
    </div>

    <!-- ✅ 右键菜单 -->
    <div
      v-if="contextMenuVisible"
      class="context-menu"
      :style="{ left: contextMenuPosition.x + 'px', top: contextMenuPosition.y + 'px' }"
    >
      <div
        class="menu-item"
        :class="{ disabled: isDefaultFolder(currentRightClickNode) }"
        @click="handleAdd"
      >
        新增子文件夹
      </div>
      <div
        v-if="currentRightClickNode?.type === 'FOLDER'"
        class="menu-item"
        :class="{ disabled: isDefaultFolder(currentRightClickNode) }"
        @click="handleEdit"
      >
        修改
      </div>
      <div
        v-if="currentRightClickNode?.type === 'FOLDER'"
        class="menu-item"
        :class="{ disabled: isDefaultFolder(currentRightClickNode) }"
        @click="handleDelete"
      >
        删除
      </div>
    </div>

    <!-- ✅ Drawer 表单（完善版） -->
    <vxe-drawer
      v-model="drawerVisible"
      :title="drawerTitle"
      :width="drawerWidth"
      :loading="submitLoading"
      resize
      show-footer
      esc-closable
    >
      <template #default>
        <div style="padding-right: 40px;">
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-width="100px"
          >
            <el-form-item label="文件夹名称" prop="folderName">
              <el-input
                v-model="form.folderName"
                placeholder="请输入文件夹名称"
                clearable
                maxlength="50"
                show-word-limit
              />
            </el-form-item>

            <el-form-item label="排序" prop="sortOrder">
              <el-input-number
                v-model="form.sortOrder"
                :min="0"
                :max="999"
                controls-position="right"
                style="width: 100%"
                placeholder="请输入排序序号"
              />
              <div class="form-tip">数字越小排序越靠前，默认为0</div>
            </el-form-item>

            <el-form-item label="备注" prop="remark">
              <el-input
                v-model="form.remark"
                type="textarea"
                placeholder="请输入备注信息"
                :rows="3"
                clearable
                maxlength="200"
                show-word-limit
              />
            </el-form-item>
          </el-form>
        </div>
      </template>

      <template #footer>
        <div class="footer-buttons">
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
            保存
          </el-button>
          <el-button @click="handleCancel">取消</el-button>
        </div>
      </template>
    </vxe-drawer>
  </div>
</template>

<script lang="ts" setup>
import { ref, reactive, watch, onMounted, onBeforeUnmount } from 'vue';
import { ElTree, ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus';
import { Refresh, Search } from '@element-plus/icons-vue';
import { IconifyIcon } from '@vben/icons';

import {
  getMyTree,
  createOssV2Folder,
  updateOssV2Folder,
  deleteOssV2Folder,
  checkOssV2FolderDeletable,
  getOssV2FolderInfo,
  OssV2FolderApiModel
} from "#/api/ossV2/folder";
import type { TreeNode } from '#/api/ossV2/folder';

// ========== Props 定义 ==========
interface Props {
  modelValue?: string;  // v-model 绑定的选中节点ID
  title?: string;  // 标题
  top?: number;  // 距离顶部距离（px）
  showRefresh?: boolean;  // 是否显示刷新按钮
  showSearch?: boolean;  // 是否显示搜索框
  defaultExpandAll?: boolean;  // 是否默认展开所有节点
  expandOnClickNode?: boolean;  // 是否点击节点时展开
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: '',
  title: '文件目录',
  top: 0,
  showRefresh: true,
  showSearch: true,
  defaultExpandAll: true,
  expandOnClickNode: false
});

// ========== Emits 定义 ==========
interface Emits {
  (e: 'update:modelValue', value: string): void;
  (e: 'select', data: any): void;  // 节点被选中时触发
  (e: 'change', data: any): void;  // 节点变化时触发
  (e: 'refresh'): void;  // 刷新事件
}

const emit = defineEmits<Emits>();

// ========== 响应式数据 ==========
const treeRef = ref<InstanceType<typeof ElTree>>();
const loading = ref(false);
const treeData = ref<TreeNode[]>([]);
const filterText = ref('');
const isLoading = ref(false); // 防止重复加载的标志

// ✅ 右键菜单相关
const contextMenuVisible = ref(false);
const contextMenuPosition = ref({ x: 0, y: 0 });
const currentRightClickNode = ref<TreeNode | null>(null);

// ✅ Drawer 表单相关
const drawerVisible = ref(false);
const drawerTitle = ref('');
const drawerMode = ref<'add' | 'edit'>('add');
const submitLoading = ref(false);
const formRef = ref<InstanceType<typeof ElForm>>();

// ✅ 表单数据
const form = reactive({
  folderId: '',
  folderName: '',
  parentId: '0',
  remark: '',
  sortOrder: 0
});

// ✅ 表单验证规则
const rules: FormRules = {
  folderName: [
    { required: true, message: '请输入文件夹名称', trigger: 'blur' },
    { min: 1, max: 50, message: '长度在 1 到 50 个字符', trigger: 'blur' }
  ],
  sortOrder: [
    { required: true, message: '请输入排序序号', trigger: 'blur' },
    { type: 'number', min: 0, max: 999, message: '排序范围 0-999', trigger: 'blur' }
  ]
};

// 响应式 drawer 宽度
const drawerWidth = ref('600px');

// 树形结构配置
const defaultProps = {
  children: 'children',
  label: 'label'
};

// ========== 方法 ==========

/**
 * 过滤节点
 */
const filterNode = (value: string, data: TreeNode) => {
  if (!value) return true;
  return data.label.includes(value);
};

/**
 * 节点点击事件
 */
const handleNodeClick = (data: TreeNode) => {
  emit('update:modelValue', data.id);
  emit('select', data);
  emit('change', data);
};

/**
 * 刷新树
 */
const handleRefresh = async () => {
  await fetchTreeData();
  emit('refresh');
  ElMessage.success('刷新成功');
};

/**
 * 加载文件夹树（仅当前登录用户的文件夹）
 */
const fetchTreeData = async () => {
  // 防止重复加载
  if (isLoading.value) {
    console.warn('正在加载中，跳过重复请求');
    return;
  }
  isLoading.value = true;
  loading.value = true;

  try {
    // 获取当前登录用户的文件夹树
    const response = await getMyTree();
    treeData.value = response.data || [];
    console.log('个人文件夹树加载成功，节点数量:', treeData.value.length);
  } catch (error) {
    ElMessage.error('获取文件夹树失败');
    console.error('获取文件夹树失败:', error);
    treeData.value = [];
  } finally {
    loading.value = false;
    isLoading.value = false;
  }
};

/**
 * 设置当前选中的节点
 */
const setCurrentKey = (key: string) => {
  treeRef.value?.setCurrentKey(key);
};

/**
 * 获取当前选中的节点
 */
const getCurrentNode = () => {
  return treeRef.value?.getCurrentNode();
};

// ========== 节点图标相关 ==========

/**
 * 获取节点图标
 */
const getNodeIcon = (type: string) => {
  const iconMap = {
    'USER': 'mdi:account',
    'FOLDER': 'mdi:folder'
  };
  return iconMap[type] || 'mdi:file';
};

/**
 * 获取节点图标颜色
 */
const getNodeIconColor = (type: string) => {
  const colorMap = {
    'USER': '#409eff',
    'FOLDER': '#e6a23c'
  };
  return colorMap[type] || '#909399';
};

// ========== ✅ 右键菜单功能 ==========

/**
 * 判断是否为默认文件夹
 */
const isDefaultFolder = (node: TreeNode | null) => {
  return node?.folderType === 'DEFAULT';
};

/**
 * 计算文件夹层级深度
 */
const calculateFolderDepth = (node: TreeNode | null): number => {
  if (!node || !node.path) {
    return 0;
  }
  // 路径格式：/文件夹名/文件夹名/...
  // 层级 = path.split("/").length - 1（第一个是空字符串）
  const parts = node.path.split('/').filter(p => p); // 过滤空字符串
  return parts.length;
};

/**
 * 右键菜单处理
 */
const handleNodeContextMenu = (event: MouseEvent, data: TreeNode) => {
  event.preventDefault();
  event.stopPropagation();

  currentRightClickNode.value = data;
  contextMenuPosition.value = { x: event.clientX, y: event.clientY };
  contextMenuVisible.value = true;
};

/**
 * 新增文件夹
 */
const handleAdd = () => {
  const node = currentRightClickNode.value;
  if (!node) return;

  // ✅ 检查1：默认文件夹不允许新增子文件夹
  if (isDefaultFolder(node)) {
    ElMessage.warning('默认文件夹不允许新增子文件夹');
    contextMenuVisible.value = false;
    return;
  }

  // ✅ 检查2：层级深度限制（最多5层）
  const currentDepth = calculateFolderDepth(node);
  if (currentDepth >= 5) {
    ElMessage.warning(`文件夹层级不能超过5层，当前层级：${currentDepth}`);
    contextMenuVisible.value = false;
    return;
  }

  // 重置表单
  resetForm();

  drawerMode.value = 'add';
  drawerTitle.value = '新增文件夹';

  // 设置父级ID
  if (node.type === 'USER') {
    // 在用户节点下新增，parentId 为 "0"（根目录）
    form.parentId = '0';
  } else if (node.type === 'FOLDER') {
    // 在文件夹下新增
    form.parentId = node.folderId || '';
  }

  drawerVisible.value = true;
  contextMenuVisible.value = false;
};

/**
 * 修改文件夹
 */
const handleEdit = async () => {
  const node = currentRightClickNode.value;
  if (!node || !node.folderId) return;

  if (isDefaultFolder(node)) {
    ElMessage.warning('默认文件夹不允许修改');
    contextMenuVisible.value = false;
    return;
  }

  try {
    // 获取文件夹详情
    const response = await getOssV2FolderInfo(node.folderId);
    const folder = response.data;

    // 填充表单
    form.folderId = folder.id;
    form.folderName = folder.folderName || '';
    form.remark = folder.remark || '';
    form.sortOrder = folder.sortOrder || 0;

    drawerMode.value = 'edit';
    drawerTitle.value = '修改文件夹';
    drawerVisible.value = true;
    contextMenuVisible.value = false;

  } catch (error) {
    ElMessage.error('获取文件夹信息失败');
    contextMenuVisible.value = false;
  }
};

/**
 * 删除文件夹
 */
const handleDelete = async () => {
  const node = currentRightClickNode.value;
  if (!node || !node.folderId) return;

  if (isDefaultFolder(node)) {
    ElMessage.warning('默认文件夹不允许删除');
    contextMenuVisible.value = false;
    return;
  }

  try {
    // 检查是否可删除
    const checkResponse = await checkOssV2FolderDeletable(node.folderId);
    const deletable = checkResponse.data;

    if (!deletable) {
      ElMessage.warning('文件夹下有子文件夹或文件，无法删除');
      contextMenuVisible.value = false;
      return;
    }

    // 二次确认
    await ElMessageBox.confirm(
      `确定要删除文件夹"${node.label}"吗？删除后将无法恢复！`,
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );

    // 执行删除
    await deleteOssV2Folder(node.folderId);
    ElMessage.success('删除成功');
    await fetchTreeData();
    emit('refresh');

  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败');
    }
  } finally {
    contextMenuVisible.value = false;
  }
};

/**
 * 提交表单
 */
const handleSubmit = async () => {
  if (!formRef.value) return;

  try {
    // 表单验证
    await formRef.value.validate();

    submitLoading.value = true;

    if (drawerMode.value === 'add') {
      // 新增
      await createOssV2Folder({
        folderName: form.folderName,
        parentId: form.parentId,
        remark: form.remark,
        sortOrder: form.sortOrder
      });
      ElMessage.success('创建成功');
    } else {
      // 修改
      await updateOssV2Folder({
        folderId: form.folderId,
        folderName: form.folderName,
        remark: form.remark,
        sortOrder: form.sortOrder
      });
      ElMessage.success('修改成功');
    }

    drawerVisible.value = false;
    await fetchTreeData();
    emit('refresh');

  } catch (error: any) {
    if (error !== false) { // 排除表单验证失败
      ElMessage.error(error.message || '操作失败');
    }
  } finally {
    submitLoading.value = false;
  }
};

/**
 * 取消操作
 */
const handleCancel = () => {
  drawerVisible.value = false;
  resetForm();
};

/**
 * 重置表单
 */
const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields();
  }
  form.folderId = '';
  form.folderName = '';
  form.parentId = '0';
  form.remark = '';
  form.sortOrder = 0;
};

/**
 * 点击其他地方关闭右键菜单
 */
const handleClickOutside = () => {
  contextMenuVisible.value = false;
};

// ========== 监听搜索关键词 ==========
watch(filterText, (val) => {
  treeRef.value?.filter(val);
});

// ========== 组件挂载时加载数据 ==========
onMounted(() => {
  fetchTreeData();
});

// ========== 暴露方法给父组件 ==========
defineExpose({
  loadTree: fetchTreeData,
  handleRefresh,
  setCurrentKey,
  getCurrentNode
});
</script>

<style scoped lang="scss">
.aa-folder-tree {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  padding: 0 5px;
  box-sizing: border-box;

  .tree-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 6px;
    border-bottom: 1px solid var(--el-border-color);
    flex-shrink: 0;

    .tree-title {
      margin: 0;
      font-size: 14px;
      font-weight: 600;
      color: var(--el-text-color-primary);
      display: flex;
      align-items: center;
      gap: 6px;
    }

    .title-icon {
      font-size: 16px;
      color: var(--el-color-primary);
      cursor: help;
      transition: all 0.2s;
    }

    .title-icon:hover {
      color: var(--el-color-primary-light-3);
      transform: scale(1.1);
    }
  }

  .tree-search {
    padding: 12px 6px;
    border-bottom: 1px solid var(--el-border-color);
    flex-shrink: 0;
    display: flex;
    align-items: center;
    gap: 8px;

    .search-input {
      flex: 1;
    }

    .refresh-btn {
      flex-shrink: 0;
    }
  }

  .tree-wrapper {
    flex: 1;
    overflow-y: auto;
    // border: 1px solid var(--el-border-color);
    border-radius: 4px;
    padding: 8px 0;
    background: var(--el-bg-color);
  }

  .custom-tree-node {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 14px;
    flex: 1;

    .node-icon {
      font-size: 18px;
      flex-shrink: 0;
    }

    .node-label {
      flex: 1;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  /* ✅ 右键菜单样式 */
  .context-menu {
    position: fixed;
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color);
    border-radius: 4px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    z-index: 9999;
    padding: 4px 0;
    min-width: 120px;
  }

  .menu-item {
    padding: 8px 16px;
    cursor: pointer;
    font-size: 14px;
    color: var(--el-text-color-primary);
    transition: all 0.2s;
  }

  .menu-item:hover:not(.disabled) {
    background-color: var(--el-fill-color-light);
    color: var(--el-color-primary);
  }

  .menu-item.disabled {
    color: var(--el-text-color-disabled);
    cursor: not-allowed;
  }

  /* 表单提示文字 */
  .form-tip {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    margin-top: 4px;
  }

  /* Drawer 底部按钮 */
  .footer-buttons {
    display: flex;
    justify-content: center;
    gap: 12px;
  }

  /* 自定义滚动条 */
  .tree-wrapper::-webkit-scrollbar {
    width: 6px;
  }

  .tree-wrapper::-webkit-scrollbar-track {
    background: var(--el-fill-color-light);
    border-radius: 3px;
  }

  .tree-wrapper::-webkit-scrollbar-thumb {
    background: var(--el-text-color-disabled);
    border-radius: 3px;
  }

  .tree-wrapper::-webkit-scrollbar-thumb:hover {
    background: var(--el-text-color-secondary);
  }

  /* 树节点样式调整 */
  :deep(.el-tree-node__content) {
    height: 36px;
  }

  :deep(.el-tree-node:focus > .el-tree-node__content) {
    background-color: var(--el-fill-color-light);
  }

  :deep(.el-tree-node__content:hover) {
    background-color: var(--el-fill-color-light);
  }

  :deep(.el-tree) {
    background: var(--el-bg-color);
    color: var(--el-text-color-primary);
  }

  :deep(.el-tree-node__content) {
    color: var(--el-text-color-primary);
  }
}
</style>