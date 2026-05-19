<template>
  <div class="dept-container">
    <h3 class="dept-title">公司架构</h3>
    
    <!-- 搜索和操作区域 -->
    <div class="dept-toolbar">
      <el-input
        v-model="filterText"
        placeholder="搜索部门"
        clearable
        :prefix-icon="Search"
        size="small"
        class="dept-search"
      />
      <div class="toolbar-buttons">
        <el-button :icon="Refresh" size="small" @click="refreshDept">刷新</el-button>
      </div>
    </div>
    
    <!-- 部门树 -->
    <div class="dept-tree-container">
      <el-tree
        ref="treeRef"
        :data="deptTreeData"
        :props="defaultProps"
        :filter-node-method="filterNode"
        :expand-on-click-node="false"
        node-key="deptId"
        default-expand-all
        :indent="16"
        :empty-text="loading ? '加载中...' : '暂无部门数据'"
		@node-click="handleNodeClick"
      >
        <template #default="{ node, data }">
          <span class="custom-tree-node">
            <span class="node-label">{{ node.label }}</span>
            <span class="node-info">
              <el-tag v-if="data.status === '1'" size="small" type="danger">禁用</el-tag>
              <span class="dept-type">{{ getDeptTypeText(data.deptType) }}</span>
            </span>
          </span>
        </template>
      </el-tree>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, onMounted, watch } from 'vue';
import { ElMessage, ElTree } from 'element-plus';
import { Search, Refresh } from '@element-plus/icons-vue';

import { 
  listDept, 
  SystemDeptApiModel 
} from "#/api/system/dept";
import { getDictMap } from '#/utils/dictUtil';
import { convertToTree } from '#/utils/treeUtil'; // 引入公共工具函数

const emit = defineEmits<{
  (e: 'dept-selected', deptId: string, deptName: string): void;
}>();


// 部门树相关数据
const deptTreeData = ref<SystemDeptApiModel[]>([]);
const filterText = ref('');
const treeRef = ref<InstanceType<typeof ElTree>>();
const loading = ref(false);

// 树形结构配置
const defaultProps = {
  children: 'children',
  label: 'deptName',
};

// 部门类型映射
const deptTypeMap = ref<Record<string, string>>({});


// 处理节点点击事件
const handleNodeClick = (data: SystemDeptApiModel) => {
  // 触发dept-selected事件，传递部门ID和部门名称
  emit('dept-selected', data.deptId, data.deptName);
};

// 过滤节点方法
const filterNode = (value: string, data: SystemDeptApiModel) => {
  if (!value) return true;
  return data.deptName.includes(value);
};

// 获取部门类型文本
const getDeptTypeText = (type: string) => {
  return deptTypeMap.value[type] || type;
};

// 获取部门数据
const fetchDeptData = async () => {
  loading.value = true;
  try {
    const response = await listDept();
	deptTreeData.value = convertToTree<SystemDeptApiModel>(response.data);
  } catch (error) {
    ElMessage.error('获取部门数据时发生错误');
    console.error(error);
  } finally {
    loading.value = false;
  }
};

// 加载部门类型字典
const loadDeptTypeDict = async () => {
  try {
    deptTypeMap.value = await getDictMap('sys_dept_type');
  } catch (error) {
    console.error('获取部门类型字典失败:', error);
    ElMessage.error('获取部门类型字典失败');
  }
};

// 刷新部门数据
const refreshDept = () => {
  fetchDeptData();
};

// 监听搜索文本变化
watch(filterText, (val) => {
  treeRef.value?.filter(val);
});

// 初始化
onMounted(async () => {
  await loadDeptTypeDict(); // 先加载字典
  fetchDeptData(); // 再加载部门数据
});
</script>

<style scoped>
/* 使用CSS变量替代固定颜色值，以支持Element Plus暗色主题 */
.dept-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  padding: 0 5px;
  box-sizing: border-box;
}

.dept-title {
  margin-top: 0;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--el-border-color);
  flex-shrink: 0;
  color: var(--el-text-color-primary);
  font-size: 16px;
  font-weight: 600;
}

.dept-toolbar {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  flex-shrink: 0;
}

.dept-search {
  flex: 1;
  margin-right: 10px;
}

.toolbar-buttons {
  white-space: nowrap;
}

.dept-tree-container {
  flex: 1;
  overflow-y: auto;
  border: 1px solid var(--el-border-color);
  border-radius: 4px;
  padding: 8px 0;
  background: var(--el-bg-color);
}

.custom-tree-node {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 14px;
  padding-right: 8px;
}

.node-label {
  font-weight: 500;
  color: var(--el-text-color-primary);
}

.node-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.dept-type {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

/* 自定义滚动条 - 使用CSS变量使其适应主题 */
.dept-tree-container::-webkit-scrollbar {
  width: 6px;
}

.dept-tree-container::-webkit-scrollbar-track {
  background: var(--el-fill-color-light);
  border-radius: 3px;
}

.dept-tree-container::-webkit-scrollbar-thumb {
  background: var(--el-text-color-disabled);
  border-radius: 3px;
}

.dept-tree-container::-webkit-scrollbar-thumb:hover {
  background: var(--el-text-color-secondary);
}

/* 树节点样式调整 - 使用CSS变量 */
:deep(.el-tree-node__content) {
  height: 36px;
}

:deep(.el-tree-node:focus > .el-tree-node__content) {
  background-color: var(--el-fill-color-light);
}

:deep(.el-tree-node__content:hover) {
  background-color: var(--el-fill-color-light);
}

/* 暗色主题下树节点的额外样式调整 */
:deep(.el-tree) {
  background: var(--el-bg-color);
  color: var(--el-text-color-primary);
}

:deep(.el-tree-node__content) {
  color: var(--el-text-color-primary);
}
</style>