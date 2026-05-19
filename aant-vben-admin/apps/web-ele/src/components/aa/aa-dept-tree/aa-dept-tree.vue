<!--
作者：xhq、lgx
时间：2025-01-20
更新时间：2025-10-20
说明：Vue3版本的组织结构树组件（左边树）

引入文件
import DeptTree from "#/components/aa/aa-dept-tree/aa-dept-tree";

注册组件
components: { DeptTree }

使用组件
<aa-dept-tree v-model="deptId" :top="120"></aa-dept-tree>
-->
<template>
  <div class="tree-box">
    <el-card class="tree-panel" :body-style="cardBodyStyle">
      <template #header>
        <div class="card-header">
          <span>{{ title }}</span>
        </div>
      </template>
      
      <!-- 搜索区域 -->
      <div class="search-area" v-if="showSearch">
        <div class="search-row">
          <el-input
            v-model="filterText"
            placeholder="输入关键字过滤部门"
            clearable
            :prefix-icon="Search"
            size="small"
            @input="handleFilter"
          />
          <el-button
            v-if="showRefresh"
            link
            size="small"
            :icon="Refresh" 
            @click="refreshDept"
          >刷新</el-button>
        </div>
      </div>

      <el-scrollbar :style="scrollbarStyle">
        <el-tree
          ref="treeRef"
          highlight-current
          :data="deptTreeData"
          :props="defaultProps"
          :default-expand-all="defaultExpandAll"
          :expand-on-click-node="expandOnClickNode"
          :filter-node-method="filterNode"
          node-key="deptId"
          :empty-text="loading ? '加载中...' : '暂无部门数据'"
          @node-click="handleNodeClick"
        >
          <template #default="{ node, data }">
            <span class="custom-tree-node">
              <el-tooltip
                :content="node.label"
                 placement="left"
				 effect="light"
                :disabled="!tooltipEnabledMap[data.deptId]"
              >
                <span 
                  class="node-label" 
                  :ref="el => setNodeLabelRef(el, data.deptId)"
                  @mouseenter="checkTextOverflow(data.deptId)"
                >{{ node.label }}</span>
              </el-tooltip>
              <span class="node-info">
                <el-tag v-if="data.status === '1'" size="small" type="danger">禁用</el-tag>
                <span class="dept-type">{{ getDeptTypeText(data.deptType) }}</span>
              </span>
            </span>
          </template>
        </el-tree>
      </el-scrollbar>
    </el-card>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue';
import { ElTree, ElMessage } from 'element-plus';
import { Refresh, Search } from '@element-plus/icons-vue';
import type { ComponentSize } from 'element-plus';

import { 
  listDept, 
  SystemDeptApiModel 
} from "#/api/system/dept";
import { getDictMap } from '#/utils/dictUtil';
import { convertToTree } from '#/utils/treeUtil';

// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';

// 定义 Props
interface Props {
  title?: string;
  top?: number;
  defaultExpandAll?: boolean;
  expandOnClickNode?: boolean;
  modelValue?: string;
  filterText?: string;
  showSearch?: boolean;
  showRefresh?: boolean;
  searchHeight?: number;
}

const props = withDefaults(defineProps<Props>(), {
  title: '公司架构',
  top: 150,
  defaultExpandAll: true,
  expandOnClickNode: false,
  modelValue: '',
  filterText: '',
  showSearch: true,
  showRefresh: true,
  searchHeight: 40
});

// 定义 Emits
const emit = defineEmits<{
  'update:modelValue': [value: string];
  'change': [value: string];
  'select': [data: SystemDeptApiModel.SysDept];
  'filter': [value: string];
}>();

// 响应式数据
const deptTreeData = ref<SystemDeptApiModel.SysDept[]>([]);
const loading = ref(false);
const treeRef = ref<InstanceType<typeof ElTree>>();
const deptTypeMap = ref<Record<string, string>>({});
const filterText = ref('');
const nodeLabelRefs = ref<Record<string, HTMLElement>>({});
const tooltipEnabledMap = ref<Record<string, boolean>>({});

// 使用动态高度
const tableHeight = dynamicTableHeight(props.top, 50);

// 树形结构配置
const defaultProps = {
  children: 'children',
  label: 'deptName',
};

// 计算卡片样式
const cardBodyStyle = computed(() => ({
  height: `${tableHeight}px`,
  padding: '15px 5px 20px 5px',
  overflow: 'hidden',
  display: 'flex',
  flexDirection: 'column'
}));

// 计算滚动区域样式
const scrollbarStyle = computed(() => {
  const height = props.showSearch 
    ? `calc(100% - ${props.searchHeight}px)`
    : '100%';
  return {
    height,
    flex: 1
  };
});

// 过滤节点方法
const filterNode = (value: string, data: SystemDeptApiModel.SysDept) => {
  if (!value) return true;
  return data.deptName?.includes(value) || false;
};

// 获取部门类型文本
const getDeptTypeText = (type: string) => {
  return deptTypeMap.value[type] || type;
};

// 处理节点点击事件
const handleNodeClick = (data: SystemDeptApiModel.SysDept) => {
  emit('select', data);
  emit('update:modelValue', data.deptId);
  emit('change', data.deptId);
};

// 处理搜索过滤
const handleFilter = () => {
  treeRef.value?.filter(filterText.value);
  emit('filter', filterText.value);
};

// 设置节点标签引用
const setNodeLabelRef = (el: HTMLElement | null, deptId: string) => {
  if (el) {
    nodeLabelRefs.value[deptId] = el;
  }
};

// 检查文本是否溢出
const checkTextOverflow = (deptId: string) => {
  const element = nodeLabelRefs.value[deptId];
  if (element) {
    // 检查元素是否出现文本溢出（显示...）
    const isOverflowing = element.scrollWidth > element.clientWidth;
    tooltipEnabledMap.value[deptId] = isOverflowing;
  }
};

// 获取部门数据
const fetchDeptData = async () => {
  loading.value = true;
  try {
    const response = await listDept();
    deptTreeData.value = convertToTree<SystemDeptApiModel.SysDept>(response.data);
    
    // 数据加载完成后，等待DOM更新后检查所有节点的溢出状态
    nextTick(() => {
      Object.keys(nodeLabelRefs.value).forEach(deptId => {
        checkTextOverflow(deptId);
      });
    });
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

// 设置当前选中的节点
const setCurrentNode = (deptId: string) => {
  if (deptId && treeRef.value) {
    nextTick(() => {
      treeRef.value?.setCurrentKey(deptId);
    });
  }
};

// 监听筛选文本变化
watch(() => props.filterText, (val) => {
  if (val !== undefined) {
    filterText.value = val;
    treeRef.value?.filter(val);
  }
});

// 监听 modelValue 变化，更新选中节点
watch(() => props.modelValue, (newVal) => {
  if (newVal) {
    setCurrentNode(newVal);
  }
});

// 暴露方法给父组件
defineExpose({
  refreshDept,
  setCurrentNode,
  getTreeData: () => deptTreeData.value
});

// 初始化
onMounted(async () => {
  await loadDeptTypeDict();
  await fetchDeptData();
  
  // 如果有默认值，设置选中节点
  if (props.modelValue) {
    setCurrentNode(props.modelValue);
  }
  
  // 监听窗口大小变化，重新检查溢出状态
  window.addEventListener('resize', () => {
    Object.keys(nodeLabelRefs.value).forEach(deptId => {
      checkTextOverflow(deptId);
    });
  });
});
</script>

<style scoped>
.tree-box {
  padding: 0px 2px 0px 2px;
  height: 100%;
}

.tree-panel {
  height: 100%;
}

:deep(.el-card__body) {
  padding: 0 !important;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 8px;
}

.search-area {
  padding: 8px 12px;
  border-bottom: 1px solid var(--el-border-color-light);
}

.search-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.search-row .el-input {
  flex: 1;
}

.custom-tree-node {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 14px;
  padding-right: 8px;
  width: 100%;
  min-width: 0; /* 重要：防止flex项目溢出 */
}

.node-label {
  font-weight: 500;
  color: var(--el-text-color-primary);
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  /* 移除固定宽度，让布局自适应 */
}

.node-info {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0; /* 防止标签被压缩 */
}

.dept-type {
  color: var(--el-text-color-secondary);
  font-size: 12px;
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

/* 滚动条样式 */
:deep(.el-scrollbar__wrap) {
  padding: 8px 0;
}

/* 确保树节点内容不会溢出 */
:deep(.el-tree-node__content) {
  padding-right: 8px;
}

/* 工具提示样式优化 */
:deep(.el-tooltip__trigger) {
  display: inline-block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>