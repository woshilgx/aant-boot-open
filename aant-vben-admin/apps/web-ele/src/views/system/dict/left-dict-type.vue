<template>
  <div class="dict-type-container">
    <h3 class="dict-type-title">字典类型管理</h3>
    
    <aa-panel :maxHeight="'220px'" :minHeight="'100px'" button-size="small">
      <!-- 表单内容放入默认插槽 -->
      <template #default>
        <el-form :model="queryParams" ref="queryFormRef" :inline="true" label-width="120px">
          <el-form-item label="字典名称" prop="dictName">
            <el-input
              v-model="queryParams.dictName"
              placeholder="请输入字典名称"
              clearable
              style="width: 120px"
              @keyup.enter="handleQuery"
            />
          </el-form-item>
          <el-form-item label="字典类型" prop="dictType">
            <el-input
              v-model="queryParams.dictType"
              placeholder="请输入字典类型"
              clearable
              style="width: 120px"
              @keyup.enter="handleQuery"
            />
          </el-form-item>
          <el-form-item label="状态" prop="status">
			  <aa-dict-select v-model="queryParams.status" dictType="sys_normal_disable" placeholder="请选择类型" :selectStyle="{ width: '120px' }"></aa-dict-select>
          </el-form-item>
          <el-form-item label="是否系统字典" prop="isSys">
			 <aa-dict-select v-model="queryParams.isSys" dictType="sys_yes_no" placeholder="请选择类型" :selectStyle="{ width: '120px' }"></aa-dict-select>
          </el-form-item>
        </el-form>
      </template>
      
      <!-- 查询按钮放入 btn 插槽 -->
      <template #btn>
          <el-button type="primary" :icon="ElSearch" size="small" @click="handleQuery">
            查询
          </el-button>
          <el-button :icon="ElRefresh" size="small" @click="resetQuery">重置</el-button>
      </template>
    </aa-panel>
	
	<!-- 工具栏  -->
	<vxe-toolbar ref="toolbarRef" custom>
	  <template #buttons>
	    <el-row :gutter="10" class="mb8">
	      <el-col :span="1.5">
	        <el-button type="primary" :icon="Plus" size="small" plain
	          @click="handleAdd"  v-access:code="['system:dict:add']">
	          新增
	         </el-button>
	      </el-col>
	      <el-col :span="1.5">
	        <el-button type="success" :icon="Edit" size="small" plain
	          :disabled="single" @click="handleUpdate" v-access:code="['system:dict:edit']">
	          修改
	          </el-button>
	      </el-col>
	      <el-col :span="1.5">
	        <el-button type="danger" :icon="Delete" size="small" plain :disabled="multiple"
	          @click="handleDelete" v-access:code="['system:dict:remove']">
	          删除
	         </el-button>
	      </el-col>
        <!-- 	    
          <el-col :span="1.5">
	        <el-button type="warning" :icon="Download" size="small" plain
	          @click="handleExport" v-access:code="['system:dict:export']">
	          导出
	      </el-button>
	      </el-col>  
		-->
	    </el-row>
	  </template>
	</vxe-toolbar>
 
    <div class="table-wrapper">
		<vxe-table
		  ref="typeTable"  
		  border
		  round
		  show-overflow
		  size="medium"
		  auto-resize
		  min-height="320px"
		  max-height="320px"
		  :loading="loading"
		  :row-config="rowConfig"
		  :column-config="columnConfig"
		  :data="typeList"
		  :sort-config="{trigger: 'cell',orders: ['desc', 'asc', null],remote:true}"
		  @checkbox-all="selectAllEvent"
		  @checkbox-change="handleSelectionChange"
		  @cell-click="cellClickEvent"
		  @sort-change="sortChangeEvent">
			  <vxe-column type="checkbox" width="40" />
			  <vxe-column type="seq" title="序号" width="50" />
			  <vxe-column field="dictName" title="字典名称" width="100" />
			  <vxe-column field="dictType" title="字典类型"  width="120" />
			  <vxe-column field="isSys" title="系统字典" width="80">
					<template #default="{ row }">
						<aa-dict-view :value="row.isSys" dictType="sys_yes_no"></aa-dict-view>
					</template>
			   </vxe-column>
			  <vxe-column field="status" title="状态" width="60">
				<template #default="{ row }">
				  <aa-dict-view :value="row.status" dictType="sys_normal_disable" tag-type="success"></aa-dict-view>
				</template>
			  </vxe-column>
			  <vxe-column title="操作" align="center" width="90" fixed="right">
				<template #default="{ row }">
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
					@click="handleDelete(row)"
					v-access:code="['system:dict:remove']"
				  ></el-button>
				</template>
			  </vxe-column>
			</vxe-table>
		
		<vxe-pager
		  border
		  size="medium"
		  :loading="loading"
		  :current-page="queryParams.pageNum"
		  :page-size="queryParams.pageSize"
		  :total="total"
		  :layouts="['PrevPage', 'JumpNumber', 'NextPage', 'FullJump', 'Sizes', 'Total']"
		  @page-change="handlePageChange">
		</vxe-pager>
     </div>
	 
	 <vxe-modal :title="title" v-model="open" :loading="openLoading"
	 show-footer show-zoom resize esc-closable :width="600" :height="400">
	   <template #default>
			 <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
			   <el-form-item label="字典名称" prop="dictName">
				 <el-input v-model="form.dictName" placeholder="请输入字典名称" />
			   </el-form-item>
			   <el-form-item label="字典类型" prop="dictType">
				 <el-input v-model="form.dictType" placeholder="请输入字典类型" />
			   </el-form-item>
			   <el-form-item label="是否系统字典" prop="isSys">
				  <aa-dict-radio v-model="form.isSys" dictType="sys_yes_no" ></aa-dict-radio>
			   </el-form-item>
			   <el-form-item label="状态" prop="status">
				   <aa-dict-radio v-model="form.status" dictType="sys_normal_disable" ></aa-dict-radio>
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
import { ref, reactive, onMounted,} from 'vue';
import { ElForm, ElMessage, ElMessageBox, ElButton } from 'element-plus';
import { Search as ElSearch, Refresh as ElRefresh,Plus,Edit, Delete, Download,ArrowUp, ArrowDown } from '@element-plus/icons-vue';
import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents  } from 'vxe-table';

import type { 
  SystemApiModel,
} from '#/api/system/dict/type';
import { 
  getDictTypePage, 
  getDictType, 
  createDictType, 
  updateDictType, 
  deleteDictType, 
  exportDictType 
} from '#/api/system/dict/type';


const emit = defineEmits<{
  (e: 'dict-type-selected', dictType: string, dictName: string): void;
}>();

// 表单引用
const queryFormRef = ref<InstanceType<typeof ElForm>>();
const formRef = ref<InstanceType<typeof ElForm>>();
const typeTable = ref<VxeTableInstance>(); // 初始化表格引用
const toolbarRef = ref<VxeToolbarInstance>()

// 数据状态
const loading = ref(true);
const ids = ref<string[]>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const open = ref(false);
const title = ref('');
const openLoading = ref(false);

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  dictName: '',
  dictType: '',
  status: '',
  isSys: '',
  orderByColumn: '', // 排序字段
  isAsc: ''         // 排序方向 (asc/desc)
});

// 表单数据
const form = reactive({
  dictId: '',
  dictName: '',
  dictType: '',
  isSys: 'N', // 默认非系统字典
  status: '0', // 默认正常状态
  remark: ''
});

// 表格数据
const typeList = ref<any[]>([]);

// 表单验证规则
const rules = reactive({
  dictName: [{ required: true, message: '字典名称不能为空', trigger: 'blur' }],
  dictType: [{ required: true, message: '字典类型不能为空', trigger: 'blur' }],
  isSys: [{ required: true, message: '请选择是否系统字典', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
});

// 完善 rowConfig 的类型声明
const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'dictId', // 推荐添加唯一键字段
  isCurrent: true,   // 可选：启用当前行高亮
  isChecked: true    // 可选：启用复选框
})

const columnConfig = reactive<VxeTablePropTypes.ColumnConfig>({
  resizable: true
})

/** 查询字典类型列表 */
async function getList() {
  loading.value = true;
  try {
    const response = await getDictTypePage(queryParams);
    typeList.value = response.rows;
    total.value = response.total;
  } catch (error) {
    console.error('获取字典类型列表失败', error);
    ElMessage.error('获取字典类型列表失败');
  } finally {
    loading.value = false;
  }
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.pageNum = 1;
  getList();
};

/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value?.resetFields();
  handleQuery();
};

// 全选事件
const selectAllEvent = () => {
  getSelectEvent();
};

// 多选框选中数据
const handleSelectionChange = () => {
  getSelectEvent();
};

// 获取选择的行
const getSelectEvent = () => {
  if (!typeTable.value) return [];
  
  const selectRecords = typeTable.value.getCheckboxRecords();
  ids.value = selectRecords.map(item => item.dictId); // 修复：使用 dictId 而非 postId
  single.value = selectRecords.length !== 1;
  multiple.value = !selectRecords.length;
  return selectRecords;
};

// 分页控件触发事件
const handlePageChange = ({ currentPage, pageSize }: { currentPage: number; pageSize: number }) => {
  queryParams.pageNum = currentPage;
  queryParams.pageSize = pageSize;
  getList();
};

const cellClickEvent: VxeTableEvents.CellClick<SystemApiModel.SysDictType> = ({ row, column }) => {
  //console.log(`单击行：${row.dictType} 单击列：${column.title}`)
   emit('dict-type-selected', row.dictType,row.dictName);
}

// 排序事件
const sortChangeEvent = ({ property, order }: { property: string; order: 'asc' | 'desc' | null }) => {
  queryParams.orderByColumn = property;
  queryParams.isAsc = order === 'asc' ? 'asc' : 'desc'; // 修复字段名
  getList();
};

/** 新增按钮操作 */
const handleAdd = () => {
  resetForm();
  open.value = true;
  title.value = '添加字典类型';
};

/** 修改按钮操作 */
const handleUpdate = async (row?: any) => {
  resetForm();
  openLoading.value = true
  const dictId = row?.dictId || ids.value[0];
  
  if (!dictId) {
    ElMessage.warning('请选择要修改的数据');
    return;
  }
  
  try {
    const response = await getDictType(dictId);
    Object.assign(form, response?.data);
    open.value = true;
    title.value = '修改字典类型';
  } catch (error) {
    console.error('获取字典类型详情失败', error);
    ElMessage.error('获取字典类型详情失败');
  }finally{
	  openLoading.value = false;
  }
};

/** 重置表单 */
const resetForm = () => {
  Object.assign(form, {
    dictId: '',
    dictName: '',
    dictType: '',
    isSys: 'N',
    status: '0',
    remark: ''
  });
};

/** 提交表单 */
async function submitForm() {
  try {
    await formRef.value?.validate();
    openLoading.value = true
    if (form.dictId) {
      await updateDictType(form);
      ElMessage.success('修改成功');
    } else {
      await createDictType(form);
      ElMessage.success('新增成功');
    }
  } catch (error) {
    console.error('表单提交失败', error);
    // 验证失败时不显示错误消息
	return false;
  }
	  openLoading.value = false
	  open.value = false;
	  getList();
  
}

/** 删除按钮操作 */
async function handleDelete(row?: any) {
  const dictIds = row?.dictId ? [row.dictId] : ids.value;
  if (!dictIds.length) {
    ElMessage.warning('请选择要删除的数据');
    return;
  }
  
  try {
    await ElMessageBox.confirm('确定要删除选中的字典类型吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await deleteDictType(dictIds);
    ElMessage.success('删除成功');
    getList();
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败', error);
      ElMessage.error('删除失败');
    }
  }
}

/** 导出按钮操作 */
async function handleExport() {
  try {
    await exportDictType(queryParams);
    ElMessage.success('导出成功');
  } catch (error) {
    console.error('导出失败', error);
    ElMessage.error('导出失败');
  }
}

/** 取消按钮 */
function cancel() {
  open.value = false;
  resetForm();
}

/** 格式化是否系统字典 */
function isSysFormat(row: any) {

}

/** 格式化状态 */
function statusFormat(row: any) {

}

// 初始化
onMounted(() => {
  getList();  
  const $table = typeTable.value
  const $toolbar = toolbarRef.value
  if ($table && $toolbar) {
    $table.connect($toolbar)
  }
});
</script>

<style scoped>
	
.dict-type-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden; /* 防止容器外出现滚动条 */
}

.dict-type-title {
  margin-top: 0;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
  flex-shrink: 0; /* 防止标题被压缩 */
}


</style>