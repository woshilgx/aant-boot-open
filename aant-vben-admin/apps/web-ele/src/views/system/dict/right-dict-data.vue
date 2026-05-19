<template>
  <div class="dict-data-container">
    <div class="dict-data-header">
      <h3 v-if="selectedDictType?.code" class="dict-data-title">
         字典数据: {{ selectedDictType.name }} ({{ selectedDictType.code }})
      </h3>
      <h3 v-else class="dict-data-title">请选择字典类型</h3>
      
      <div v-if="selectedDictType?.code" class="dict-data-actions">
        <el-button type="primary" size="small" @click="handleAddData">
          <el-icon><Plus /></el-icon> 新增数据
        </el-button>
      </div>
    </div>
	
    <vxe-table
      v-if="selectedDictType?.code"
      border
	  round
	  :loading="loading"
      min-height="320px"
	  max-height="420px"
      class="dict-data-table"
      :data="dictData"
      resizable
      highlight-current-row
    >
      <vxe-column field="dictLabel" title="标签" width="220"></vxe-column>
      <vxe-column field="dictValue" title="值" width="60"></vxe-column>
      <vxe-column field="dictSort" title="排序" width="50"></vxe-column>
      
      <vxe-column field="status" title="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === '0' ? 'success' : 'danger'">
            {{ row.status === '0' ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </vxe-column>
	  
	  <vxe-column title="操作" align="center" width="120" fixed="right">
			<template #default="{ row }">
				<el-button
					size="small"
					type="primary"
					:icon="Plus"
					plain
					circle
					@click="handleAddData(row)"
					v-access:code="['system:dict:edit']"
				></el-button>
			  <el-button
				size="small"
				type="success"
				:icon="Edit"
				plain
				circle
				@click="handleUpdate(row)"
				v-access:code="['system:dict:edit']"
			  ></el-button>
			  <el-button
				size="small"
				:icon="Delete"
				type="danger"
				plain
				circle 
				@click="handleDeleteData(row)"
				v-access:code="['system:dict:remove']"
			  ></el-button>
			</template>
	  </vxe-column>
    </vxe-table>
    
    <div v-else class="dict-data-empty">
      <el-empty description="请从左侧选择字典类型" />
    </div>
	
	<vxe-modal :title="title" v-model="open" :loading="openLoading"
	  show-footer show-zoom resize esc-closable :width="600" :height="460">
	  <template #default>
		 <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" style="padding-right: 20px;">
		        <el-form-item label="字典类型">
				  <el-input v-model="form.dictType" :disabled="true" />
				</el-form-item>
				<el-form-item label="数据标签" prop="dictLabel">
				  <el-input v-model="form.dictLabel" placeholder="请输入数据标签" />
				</el-form-item>
				<el-form-item label="数据键值" prop="dictValue">
				  <el-input v-model="form.dictValue" placeholder="请输入数据键值" />
				</el-form-item>
				<el-form-item label="显示排序" prop="dictSort">
				   <el-input-number v-model="form.dictSort"  style="width: 100%" :min="0" />
				</el-form-item>
				<el-form-item label="状态" prop="status">
					 <el-radio-group v-model="form.status">
					   <el-radio
						 v-for="dict in statusOptions"
						 :key="dict.dictValue"
						 :value = "dict.dictValue"
					   >{{ dict.dictLabel }}</el-radio>
					 </el-radio-group>
				</el-form-item>
				<el-form-item label="备注" prop="remark">
				  <el-input v-model="form.remark" type="textarea" placeholder="请输入内容"></el-input>
				</el-form-item>
		 </el-form>
	  </template>
	  <template #footer>
			<div style="text-align: center;">
				<el-button type="primary" @click="submitForm" :loading="openLoading">确 定</el-button>
				<el-button @click="cancel">取 消</el-button>
			</div>
	
	  </template>
	</vxe-modal>
  </div>
</template>

<script lang="ts" setup>
import { ref, watch, defineProps, reactive, onMounted } from 'vue';
import { Plus, Edit, Delete } from '@element-plus/icons-vue';

import { ElForm, ElMessage, ElMessageBox } from 'element-plus';
import type { VxeTableInstance } from 'vxe-table';

import type { 
  SystemApiModel,
} from '#/api/system/dict/data';
import { 
  getDictDataByType, getDictData, createDictData, updateDictData, deleteDictData
} from '#/api/system/dict/data';

// 定义props接收字典类型
interface DictType {
  code: string;
  name: string;
}

const props = defineProps({
  selectedDictType: {
    type: Object as () => DictType | null,  // 明确允许 null 值
  }
});

const loading = ref(false);
const open = ref(false);
const title = ref('');
const openLoading = ref(false);
const statusOptions = ref<any[]>([]);

const formRef = ref<InstanceType<typeof ElForm>>();

// 表单数据
const form = reactive({
  dictCode: undefined,
  dictType: undefined,
  dictLabel: undefined,
  dictValue: undefined,
  dictSort: 0,
  status: "0",
  remark: undefined
});

const resetForm = () => {
  Object.assign(form, {
    dictCode: undefined,
    dictLabel: undefined,
    dictValue: undefined,
    dictSort: 0,
    status: "0",
    remark: undefined
  });
};

// 表单验证规则
const rules = reactive({
  dictLabel: [{ required: true, message: '字典标签不能为空', trigger: 'blur' }],
  dictValue: [{ required: true, message: '字典值不能为空', trigger: 'blur' }],
});

/** 查询字典数据 */
async function getDictOptions() {
  statusOptions.value = [
    { dictValue: '0', dictLabel: '启用' },
    { dictValue: '1', dictLabel: '禁用' }
  ];
}

function handleAddData(row?: any) {
  resetForm();
  open.value = true;
  title.value = '添加字典数据';
  
  // 设置字典类型
  if (props.selectedDictType) {
    form.dictType = props.selectedDictType.code;
  }
  
  // 设置排序值
  if (row && row.dictSort != null) {
    form.dictSort = row.dictSort + 5;
  }
}

const handleUpdate = async (row: any) => {
  resetForm();
  openLoading.value = true;
  
  try {
    const response = await getDictData(row?.dictCode);
    Object.assign(form, response?.data);
    open.value = true;
    title.value = '修改字典数据';
  } catch (error) {
    console.error('获取字典数据详情失败', error);
    ElMessage.error('获取字典数据详情失败');
  } finally {
    openLoading.value = false;
  }
}

/** 提交表单 */
async function submitForm() {
  try {
    await formRef.value?.validate();
    openLoading.value = true;
    
    if (form.dictCode) {
      await updateDictData(form);
      ElMessage.success('修改成功');
    } else {
      await createDictData(form);
      ElMessage.success('新增成功');
    }
    
    open.value = false;
    
    // 重新加载当前字典数据
    if (props.selectedDictType) {
      await loadDictData(props.selectedDictType.code);
    }
  } catch (error) {
    console.error('表单提交失败', error);
  } finally {
    openLoading.value = false;
  }
}

async function handleDeleteData(row: any) {
  try {
    await ElMessageBox.confirm('确定要删除选中的字典数据吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await deleteDictData([row.dictCode]);
    ElMessage.success('删除成功');
    
    // 重新加载当前字典数据
    if (props.selectedDictType) {
      await loadDictData(props.selectedDictType.code);
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败', error);
      ElMessage.error('删除失败');
    }
  }
}

/** 取消按钮 */
function cancel() {
  open.value = false;
  resetForm();
}

// 字典数据
const dictData = ref<SystemApiModel.SysDictData[]>([]);

// 监听字典类型变化
watch(() => props.selectedDictType, async (newType) => {
  if (newType?.code) {
    await loadDictData(newType.code);
  } else {
    dictData.value = [];
  }
}, { immediate: true });

// 加载字典数据
async function loadDictData(type: string) {
  try {
    loading.value = true;
    const response = await getDictDataByType(type);
    form.dictType = type;
    dictData.value = response?.data || [];
  } catch (error) {
    console.error('加载字典数据失败', error);
    dictData.value = [];
    ElMessage.error('加载字典数据失败');
  } finally {
    loading.value = false;
  }
}

onMounted(() => {
  getDictOptions();
});
</script>

<style scoped>
.dict-data-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.dict-data-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.dict-data-title {
  margin: 0;
}

.dict-data-table {
  flex: 1;
}

.dict-data-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>