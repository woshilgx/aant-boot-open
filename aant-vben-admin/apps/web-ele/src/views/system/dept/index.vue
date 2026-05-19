<template>
  <Page auto-content-height >
	<el-card  shadow="never">
		<vxe-toolbar ref="toolbarRef" :refresh="{ queryMethod }" custom>
			<template  #buttons> 
			   <el-button type="primary" plain @click="handleAdd">新增</el-button>
			</template>
			<template #tools>
				 <el-input
					  v-model="searchValue"
					  placeholder="请输入部门名称"
					  clearable
					  style="width: 200px; margin-right: 10px;"
					  @change="handleSearch"
				 />
				<el-button @click="expandAllEvent">展开所有</el-button>
				<el-button @click="clearExpandEvent">关闭所有</el-button>
			</template>
		</vxe-toolbar>

      <vxe-table
        border
        round
        :loading="loading"
        ref="tableRef"
		min-height="520"
		:row-config="rowConfig"
        :column-config="columnConfig"
        :tree-config="treeConfig"
        :data="filteredTableData"
        @toggle-tree-expand="toggleExpandChangeEvent"
      >
	  
		  <vxe-column field="deptName" title="部门名称" tree-node fixed="left"/>
		  <vxe-column field="deptType" title="部门类型" width="80">
			  <template #default="{ row }">
				  <aa-dict-view dictType="sys_dept_type" :value="row.deptType" />
			   </template>
		  </vxe-column>
		  <vxe-column field="deptCode" title="部门编码" width="150"></vxe-column>
		  <vxe-column field="status" title="状态" width="150">
			  <template #default="{ row }">
			  		<aa-dict-view dictType="sys_normal_disable" :value="row.status" />
			   </template>
		  </vxe-column>
		  <vxe-column field="orderNum" title="排序" width="60"></vxe-column>
		  <vxe-column title="操作" width="200" fixed="right">
			<template #default="{ row }">
			  <div>
			   <el-button size="small" plain type="success"  @click="handleUpdate(row)">修改</el-button>
			   <el-button size="small" plain type="primary"  @click="handleAdd(row)">新增</el-button>
			   <el-button size="small" plain type="danger"  @click="handleDelete(row)">删除</el-button>
			  </div>
			</template>
		  </vxe-column>
		</vxe-table>
	</el-card>
	
	  <vxe-drawer :title="title"  v-model="openDrawer" :width="drawerWidth" :loading="openLoading" resize show-footer esc-closable>
		<template #default>
		  <div style="padding-right: 40px;">
			   <el-form ref="formRef" :model="form" :rules="rules" label-width="140px">
			          <el-row justify="start">
						  <el-col :span="12">
							<el-form-item label="部门名称" prop="deptName">
							  <el-input v-model="form.deptName" placeholder="请输入部门名称"  clearable/>
							</el-form-item>
						  </el-col>
						  <el-col :span="12">
								<el-form-item label="上级部门" prop="parentId">
									<el-tree-select
									  v-model="form.parentId"
									  :data="deptOptions"
									  :props="treeProps"
									  node-key="deptId"
									  :render-after-expand="false"
									  check-strictly
									  filterable
									  placeholder="选择上级部门"
									  :default-expanded-keys="defaultExpandedKeys"
									  style="width: 100%"
									/>
								</el-form-item>
						  </el-col>
						  <el-col :span="12">
								<el-form-item label="部门编码" prop="deptCode">
								  <el-input v-model="form.deptCode" placeholder="请输入部门编码"  clearable/>
								</el-form-item>
						  </el-col>
						  <el-col :span="12">
						    <el-form-item label="部门类型" prop="deptType">
						      <aa-dict-select v-model="form.deptType" dictType="sys_dept_type" placeholder="请选择部门类型"></aa-dict-select>
						    </el-form-item>
						  </el-col>
						  <el-col :span="12">
						    <el-form-item label="显示排序" prop="orderNum">
						      <el-input-number v-model="form.orderNum" style="width: 100%;" controls-position="right" :min="0" />
						    </el-form-item>
						  </el-col>
						  <el-col :span="12">
						    <el-form-item label="负责人姓名" prop="leader">
							  <el-input v-model="form.leader" placeholder="请输入联系电话" maxlength="20"  clearable/>
						    </el-form-item>
						  </el-col>
						  <el-col :span="12">
						    <el-form-item label="联系电话" prop="phone">
						      <el-input v-model="form.phone" placeholder="请输入联系电话" maxlength="11"  clearable/>
						    </el-form-item>
						  </el-col>
						  <el-col :span="12">
						    <el-form-item label="邮箱" prop="email">
						      <el-input v-model="form.email" placeholder="请输入邮箱" maxlength="50"  clearable/>
						    </el-form-item>
						  </el-col>
						  <el-col :span="12">
						    <el-form-item label="部门状态">
                                 <aa-dict-radio v-model="form.status" dictType="sys_normal_disable" ></aa-dict-radio>
						    </el-form-item>
						  </el-col>
						  <el-col :span="24">
							  <el-form-item  label="备注">
							    <el-input type="textarea" v-model="form.remark" placeholder="请输入备注" show-word-limit maxlength="100"  clearable/>
							  </el-form-item>
						  </el-col>
	
			          </el-row>
			    </el-form>

		  </div>
		</template>
	    <template #footer>
		   <div class="footer-buttons-center">
			  <el-button type="primary" @click="submitForm" :loading="openLoading">保存</el-button>
			  <el-button @click="cancel">取消</el-button>
			</div>
	    </template>
	  </vxe-drawer>

  </Page>
</template>


<script lang="ts" setup>
import { ref, reactive, onMounted, computed, onBeforeUnmount, nextTick  } from 'vue'

import { Page, useVbenDrawer } from '@vben/common-ui';
import { $t } from '@vben/locales';

import { ElMessage, ElMessageBox, type FormInstance, ElForm, ElTree} from 'element-plus'
import { Search as ElSearch, Refresh as ElRefresh,Plus,Edit, Delete, Download,ArrowUp, ArrowDown,Check } from '@element-plus/icons-vue';

import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents  } from 'vxe-table';


import { 
  listDept, 
  getDept, 
  delDept, 
  addDept, 
  updateDept,
  SystemDeptApiModel 
} from "#/api/system/dept";

import { useResponsiveDrawer } from '#/utils/drawerResponsive' // 导入工具函数
// 使用响应式 drawer 宽度
const { drawerWidth } = useResponsiveDrawer('800px')

const loading = ref(false)
const openLoading = ref(false)
const openDrawer = ref(false)
const toolbarRef = ref<VxeToolbarInstance>()

const tableRef = ref<VxeTableInstance<SystemDeptApiModel.SysDept>>()
const tableData = ref<SystemDeptApiModel.SysDept[]>([])
const formRef = ref<InstanceType<typeof ElForm>>()
// 表单初始化
const INIT_FORM_DATA = SystemDeptApiModel.createDept();
const form = reactive<SystemDeptApiModel.SysDept>(INIT_FORM_DATA);
//查询参数初始化
const INIT_QUERY_PARAMS = SystemDeptApiModel.createDeptQuery();
const queryParams = reactive<SystemDeptApiModel.SysRoleQuery>(INIT_QUERY_PARAMS);


// 完善 rowConfig 的类型声明
const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'deptId', // 推荐添加唯一键字段
  isCurrent: true,   // 可选：启用当前行高亮
  isChecked: true    // 可选：启用复选框
})

const columnConfig = reactive<VxeTablePropTypes.ColumnConfig>({
  resizable: true
})

const treeConfig = reactive<VxeTablePropTypes.TreeConfig>({
  transform: true,
  // expandAll: true,
  rowField: 'deptId',
  parentField: 'parentId',
})


// 表单校验规则
const rules = reactive({
  deptType: [{
    required: true,
    message: "类型不能为空",
    trigger: "blur"
  }],
  parentId: [{
    required: true,
    message: "上级部门不能为空",
    trigger: "blur"
  }],
  deptName: [{
    required: true,
    message: "部门名称不能为空",
    trigger: "blur"
  }],
  orderNum: [{
    required: true,
    message: "菜单顺序不能为空",
    trigger: "blur"
  }],
  email: [{
    type: "email",
    message: "请输入正确的邮箱地址",
    trigger: ["blur", "change"],
  }],
  phone: [{
    pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/,
    message: "请输入正确的手机号码",
    trigger: "blur",
  }],
})

// 表单重置
const reset = () => {
  openLoading.value = false
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

// 重置按钮操作
// const resetQuery = () => {
//    //dateRange.value = []
//    Object.assign(queryParams, INIT_QUERY_PARAMS);
//    if (queryForm.value) {
//      queryForm.value.resetFields()
//    }
//   handleQuery()
// }

///////////////////////表单树列表加载功能///开始///////////////////////////
// 加载数据
const loadData = async () => {
  loading.value = true;
  try {
	const result  = await listDept();
	console.log(result)
	tableData.value = result?.data;
	nextTick(() => {
	  expandAllEvent();
	});
  } catch (error) {
	console.error("获取部门数据失败:", error);
  } finally {
	loading.value = false;
  }
};
		

const toggleExpandChangeEvent: VxeTableEvents.ToggleTreeExpand = (params) => {
  const $table = tableRef.value
  if ($table) {
    const { row, expanded } = params
    console.log('节点展开事件', expanded, '获取父节点：', $table.getParentRow(row))
  }
}


const expandAllEvent = () => {
  const $table = tableRef.value
  if ($table) {
    $table.setAllTreeExpand(true)
  }
}

const clearExpandEvent = () => {
  const $table = tableRef.value
  if ($table) {
    $table.clearTreeExpand()
  }
}

// 树刷新
const queryMethod = () => {
  loadData()
}

// 添加搜索值引用
const searchValue = ref('')
// 部门树结构数据
const filteredTableData = computed(() => {
  if (!searchValue.value) return tableData.value
  
  const searchLower = searchValue.value.toLowerCase()
  const filterNode = (node: SystemDeptApiModel.SysDept) => {
    // 检查当前节点是否匹配
    const isMatch = node.deptName?.toLowerCase().includes(searchLower)
    
    // 递归处理子节点
    if (node.children) {
      const children = node.children
        .map(child => ({ ...child })) // 浅拷贝
        .filter(child => filterNode(child))
      
      // 如果当前节点匹配或子节点有匹配，则保留该节点
      return isMatch || children.length > 0
    }
    return isMatch
  }
  
  // 处理原始数据（深拷贝以避免修改原始数据）
  return tableData.value
    .map(item => ({ ...item, children: item.children ? [...item.children] : [] }))
    .filter(filterNode)
})

// 添加搜索处理函数
const handleSearch = () => {
  // 计算属性会自动更新，这里只需确保展开匹配的节点
  expandAllEvent()
}
///////////////////////表单树列表加载功能///结束///////////////////////////

///------------------操作表单///开始//----------------- //
const title = ref('')
// 新增部门
const handleAdd = async (row: any) => {
	reset()
	Object.assign(form, INIT_FORM_DATA);
	openDrawer.value = true
	getTreeselect();
	title.value = '新增部门';
	
	if(row != null){
	   form.deptId = undefined;
	   form.parentId = row.deptId;
	}
} 

/** 修改按钮操作 */
const handleUpdate = async (row: any) => {
    reset()
    openDrawer.value = true
    getTreeselect();
	title.value = '修改部门';
	
    const res = await getDept(row.deptId);
	 if (res.data) {
	  Object.assign(form, res.data)
	}
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return
  
  const valid = await formRef.value.validate()
  if (!valid) return
  
  openLoading.value = true
  try {
    if (form.deptId) {
      await updateDept(form)
      ElMessage.success('修改成功')
    } else {
      await addDept(form)
      ElMessage.success('新增成功')
    }
    
    openDrawer.value = false
    loadData()
  } catch (error) {
    console.error('提交表单失败:', error)
  } finally {
    openLoading.value = false
  }
}


/** 删除操作 */
const handleDelete = async (row: any) => {
  try {
    // 显示确认对话框
    await ElMessageBox.confirm(
      `确定要删除菜单 "${row.deptName}" 吗？`,
      '删除确认',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'warning',
        center: true,  // 居中显示
      }
    )
    
    // 用户点击确认后执行删除
    const res = await delDept(row.deptId)
    console.log(res);
    // 根据响应结果提示用户
    if (res.code === 200) {
      ElMessage.success('删除成功！')
      loadData(); // 重新加载数据
    } else {
      ElMessage.error(`删除失败: ${res.msg}`)
    }
  } catch (error) {
    // 用户点击取消时会进入 catch 块
    //ElMessage.info('已取消删除操作')
  }
}

// 取消按钮
const cancel = () => {
  openDrawer.value = false
  reset()
}


const deptOptions = ref<any[]>([])
const defaultExpandedKeys = ref<string[]>([]);//默认展开级数
// 树形选择器配置
const treeProps = reactive({
  value: 'deptId',
  label: 'deptName',
  children: 'children'
})
// 获取菜单树结构
const getTreeselect = async () => {
  const res = await listDept();
  deptOptions.value = []
  const deptTree = { deptId: '0', deptName: '主类目', children: [] as any[] }
  deptTree.children = handleTree(res.data)
  deptOptions.value.push(deptTree)
  
  // 设置默认展开的节点 - 展开根节点和第一级节点
    defaultExpandedKeys.value = ['0']; // 根节点
    if (deptTree.children && deptTree.children.length > 0) {
      // 添加第一级节点的ID
      deptTree.children.forEach(child => {
        defaultExpandedKeys.value.push(child.deptId);
        
        // 添加第二级节点的ID
        if (child.children && child.children.length > 0) {
          child.children.forEach(grandChild => {
            defaultExpandedKeys.value.push(grandChild.deptId);
          });
        }
      });
    }
	console.log(defaultExpandedKeys.value)
}

const handleTree = (data) => {
    // 1. 过滤按钮类型(F)的节点
    const filteredData = data;
    
    // 2. 构建树形结构
    const map = {};
    const tree = [];
    
    // 创建映射
    filteredData.forEach(item => {
        map[item.deptId] = { ...item, children: [] };
    });
    
    // 构建树
    filteredData.forEach(item => {
        const parent = map[item.parentId];
        if (parent) {
            parent.children.push(map[item.deptId]);
        } else {
            tree.push(map[item.deptId]);
        }
    });
    
    // 3. 按orderNum排序
    const sortTree = (nodes) => {
        return nodes.sort((a, b) => {
            const aOrder = parseInt(a.orderNum) || 0;
            const bOrder = parseInt(b.orderNum) || 0;
            return aOrder - bOrder;
        }).map(node => {
            if (node.children && node.children.length > 0) {
                node.children = sortTree(node.children);
            }
            return node;
        });
    };
    
    return sortTree(tree);
};

///-----------------操作表单///结束------------------------------/////



onMounted(() => {  
  loadData();
  const $table = tableRef.value
  const $toolbar = toolbarRef.value
  if ($table && $toolbar) {
    $table.connect($toolbar)
  }
})
</script>

<style scoped>


</style>