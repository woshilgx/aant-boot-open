<template>
	<ColPage
	  description=""
	  v-bind="props"
	  title="">
	  <template #left="{ isCollapsed, expand }">
		<div v-if="isCollapsed" @click="expand">
			<el-button shape="circle" type="primary">
			  <template #icon>
				 <IconifyIcon class="text-2xl" icon="bi:arrow-right" />
			  </template>
			</el-button>
		</div>
		<div
		  v-else
		  :style="{ minWidth: '200px' }"
		  class="border-border bg-card mr-2 rounded-[var(--radius)] border p-2">
			<div style="height: 100%;">
			   <left-folder-tree
			     :selected-folder="selectedFolder"
			     @folder-selected="handleSelect"
			     @refresh="handleTreeRefresh"
			   />
			</div>
		</div>
	  </template>

	  <div
	   class="border-border bg-card mr-2 rounded-[var(--radius)] border p-2"
	   style="margin-left: 8px;">
		  <div>
			   <right-object-list
			     :selected-folder="selectedFolder"
			     @selection-change="handleSelectionChange"
			     @reset="handleReset"
			   />
		  </div>
	  </div>
	</ColPage>
</template>


<script lang="ts" setup>
import { ref, reactive } from 'vue'

import { IconifyIcon, Plus } from '@vben/icons';
import { $t } from '@vben/locales';
import { IconPicker } from '@vben/common-ui';
import { ColPage } from '@vben/common-ui';

import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'

// 导入两个组件
import LeftFolderTree from './left-folder-tree.vue';
import RightObjectList from './right-object-list.vue';
import type { TreeNode } from '#/api/ossV2/folder';

const props = reactive({
  leftCollapsedWidth: 5,
  leftCollapsible: true,
  leftMaxWidth: 50,
  leftMinWidth: 20,
  leftWidth: 24,
  resizable: true,
  rightWidth: 76,
  splitHandle: true,
  splitLine: true,
});
const leftMinWidth = ref(props.leftMinWidth || 1);
const leftMaxWidth = ref(props.leftMaxWidth || 100);

// 选中的节点状态（后台返回的数据已经根据权限过滤）
const selectedFolder = ref<TreeNode | null>(null);

// 处理节点选择
const handleSelect = (node: TreeNode) => {
  selectedFolder.value = node;
};

// 处理树刷新
const handleTreeRefresh = () => {
  // 刷新左侧文件夹树（由left-folder-tree组件自动处理）
};

// 处理文件列表选择变化
const handleSelectionChange = (selectedIds: string[]) => {
  // 可以在这里添加批量操作相关的逻辑
};

// 处理重置事件（清空左侧树选中状态）
const handleReset = () => {
  selectedFolder.value = null; // ✅ 清空选中状态
};

</script>

<style scoped>


</style>
