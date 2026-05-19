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
			   <left-dict-type @dict-type-selected="handleDictTypeSelect"/>
			</div>
		</div>
	  </template>
	  
	  <div
	   class="border-border bg-card mr-2 rounded-[var(--radius)] border p-2"
	   style="margin-left: 8px;">
		  <div>
			   <right-dict-data  :selected-dict-type="selectedDictType"/> 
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

// 导入两个新组件
import LeftDictType from './left-dict-type.vue';
import RightDictData from './right-dict-data.vue';


const props = reactive({
  leftCollapsedWidth: 5,
  leftCollapsible: true,
  leftMaxWidth: 50,
  leftMinWidth: 20,
  leftWidth: 50,
  resizable: true,
  rightWidth: 50,
  splitHandle: true,
  splitLine: true,
});
const leftMinWidth = ref(props.leftMinWidth || 1);
const leftMaxWidth = ref(props.leftMaxWidth || 100);

// 选中的字典类型状态
const selectedDictType = ref<{ code: string; name: string } | null>(null);

// 处理字典类型选择
const handleDictTypeSelect = (dictType: string,dictName: string) => {
  selectedDictType.value = {
    code: dictType,
    name: dictName
  };
};

</script>

<style scoped>


</style>