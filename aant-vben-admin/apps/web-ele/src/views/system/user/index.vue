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
			   <left-dept @dept-selected="handleSelect"/>
			</div>
		</div>
	  </template>
	  
	  <div
	   class="border-border bg-card mr-2 rounded-[var(--radius)] border p-2"
	   style="margin-left: 8px;">
		  <div>
			   <right-user  :selected-dept="selectedDept"/> 
		  </div>
	  </div>
	</ColPage>
</template>


<script lang="ts" setup>
import { ref, reactive, onMounted, computed,onBeforeUnmount  } from 'vue'

import { IconifyIcon, Plus } from '@vben/icons';
import { $t } from '@vben/locales';
import { IconPicker } from '@vben/common-ui';
import { ColPage } from '@vben/common-ui';

import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'

// 导入两个组件
import LeftDept from './left-dept.vue';
import RightUser from './right-user.vue';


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

// 选中的字典类型状态
const selectedDept = ref<{ deptId: string; deptName: string } | null>(null);

// 处理字典类型选择
const handleSelect = (deptId: string,deptName: string) => {
  selectedDept.value = {
    deptId: deptId,
    deptName: deptName
  };
};

</script>

<style scoped>


</style>