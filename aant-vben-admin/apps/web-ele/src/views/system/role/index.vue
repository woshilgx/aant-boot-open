<template>
  <Page auto-content-height >
	<el-card  shadow="never">
		<aa-panel :maxHeight="'220px'" :minHeight="'60px'" button-size="small">
		    <template #default>
			 <el-form :model="queryParams" ref="queryForm" :inline="true">
				  <el-form-item label="角色名称" prop="roleName">
					<el-input v-model="queryParams.roleName" placeholder="请输入角色名称" clearable  style="width: 240px"
					  @keyup.enter="handleQuery" />
				  </el-form-item>
				  <el-form-item label="权限字符" prop="roleKey">
					<el-input v-model="queryParams.roleKey" placeholder="请输入权限字符" clearable  style="width: 240px"
					  @keyup.enter="handleQuery" />
				  </el-form-item>
				  <el-form-item label="状态" prop="status">
					<aa-dict-select v-model="queryParams.status" dictType="sys_normal_disable" placeholder="请选择类型" :selectStyle="{ width: '240px' }"></aa-dict-select>
				  </el-form-item>
			  </el-form>
			</template>
			
			<!-- 查询按钮放入 btn 插槽 -->
			<template #btn>
			    <el-button type="primary" :icon="ElSearch"  @click="handleQuery">
			      查询
			    </el-button>
			    <el-button :icon="ElRefresh" @click="resetQuery">重置</el-button>
			</template>
		</aa-panel>
		
		<!-- 工具栏  -->
		<vxe-toolbar ref="toolbarRef" custom>
		  <template #buttons>
		    <el-row :gutter="10" class="mb8">
		      <el-col :span="1.5">
		        <el-button type="primary" :icon="Plus"  plain
		          @click="handleAdd"  v-access:code="['system:role:add']">
		          新增
		         </el-button>
		      </el-col>
		      <el-col :span="1.5">
		        <el-button type="success" :icon="Edit"  plain
		          :disabled="single" @click="handleUpdate" v-access:code="['system:role:edit']">
		          修改
		          </el-button>
		      </el-col>
		      <el-col :span="1.5">
		        <el-button type="danger" :icon="Delete"  plain :disabled="multiple"
		          @click="handleDelete" v-access:code="['system:role:remove']">
		          删除
		         </el-button>
		      </el-col>
		    </el-row>
		  </template>
		</vxe-toolbar>
		 
		<div class="table-wrapper">
			<vxe-table
			  ref="roleTable"  
			  border
			  round
			  show-overflow
			  size="medium"
			  auto-resize
			  :min-height="`${tableHeight}px`"
			  :max-height="`${tableHeight}px`"
			  :loading="loading"
			  :row-config="rowConfig"
			  :column-config="columnConfig"
			  :data="roleList"
			  :sort-config="{trigger: 'cell',orders: ['desc', 'asc', null],remote:true}"
			  @checkbox-all="selectAllEvent"
			  @checkbox-change="handleSelectionChange"
			  @cell-click="cellClickEvent"
			  @sort-change="sortChangeEvent">
				  <vxe-column type="checkbox" width="40" />
				  <vxe-column type="seq" title="序号" width="60" />
				  <vxe-column field="roleName" title="角色名称"  sortable/>
				  <vxe-column field="roleKey" title="权限字符"  sortable />
				  <vxe-column field="roleSort" title="显示顺序" sortable />
				  <vxe-column field="status" title="状态" sortable>
					<template #default="{ row }">
					  <aa-dict-view :value="row.status" dictType="sys_normal_disable" tag-type="success"></aa-dict-view>
					</template>
				  </vxe-column>
				  <vxe-column field="createTime" title="创建时间" sortable>
				  </vxe-column>
				  <vxe-column title="操作" align="center" width="160" fixed="right">
					<template #default="{ row }">
					  <el-button
						size="small"
						type="success"
						plain
						@click="handleUpdate(row)"
						v-access:code="['system:role:edit']"
					  >修改</el-button>
					  <el-button
						size="small"
						type="danger"
						plain
						@click="handleDelete(row)"
						v-access:code="['system:role:remove']"
					  >删除</el-button>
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
	</el-card>
	
	 <vxe-drawer :title="title"  v-model="open" :width="drawerWidth" :loading="openLoading" resize show-footer esc-closable>
	   <template #default>
		   <div class="tabs-container">
		     <el-tabs v-model="activeName" @tab-click="handleClick"  type="card" class="custom-card-tabs">
		       <el-tab-pane label="基础信息" name="zero">
		       </el-tab-pane>
		       <el-tab-pane label="菜单权限" name="first">
		       </el-tab-pane>
		     </el-tabs>
		   </div>
		   
			<div style="padding-top: 10px; display: flex; align-items: center; gap: 10px;">
			  <div style="flex: 1;">
				<el-input 
				  v-if="activeName=='first'"
				  class="filter-input" 
				  placeholder="输入关键字进行过滤" 
				  v-model="menuFilterText"
				  clearable
				  style="width: 100%;"
				></el-input>
			  </div>
			  
			  <div v-if="activeName === 'first'" style="flex-shrink: 0;padding-right: 10px;">
				<el-button-group>
				  <el-button size="small" @click="expandAll">
					<el-icon><ArrowDown /></el-icon> 全部展开
				  </el-button>
				  <el-button size="small" @click="collapseAll">
					<el-icon><ArrowUp /></el-icon> 全部收起
				  </el-button>
				  <el-button v-if="form.roleId"
					  size="small"
					  :type="showOnlyButtonType"
					  @click="toggleShowOnlyChecked"
					>
					  <el-icon><Check /></el-icon> 只显示选中
				  </el-button>
				</el-button-group>
			  </div>
			</div>
          <div style="padding-right: 40px;">
		   <div :style="{display:activeName==='zero'?'block':'none'}">
		     <el-form ref="formRef" :model="form" :rules="rules" label-width="140px">
		       <el-row justify="start">
		         <el-col :span="24">
		           <el-form-item label="角色名称" prop="roleName">
		             <el-input v-model="form.roleName" placeholder="请输入角色名称" />
		           </el-form-item>
		         </el-col>
		         <el-col :span="24">
		           <el-form-item label="权限字符" prop="roleKey">
		             <el-input v-model="form.roleKey" placeholder="请输入权限字符" />
		           </el-form-item>
		         </el-col>
		         <el-col :span="24">
		           <el-form-item label="排序" prop="roleSort">
		             <el-input-number v-model="form.roleSort" style="width: 100%;" controls-position="right" :min="0" />
		           </el-form-item>
		         </el-col>
		         <el-col :span="24">
		           <el-form-item label="状态">
                        <aa-dict-radio v-model="form.status" dictType="sys_normal_disable" ></aa-dict-radio>
		           </el-form-item>
		         </el-col>
		         <el-col :span="24">
		           <el-form-item label="备注">
		             <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" show-word-limit maxlength="100"></el-input>
		           </el-form-item>
		         </el-col>
		       </el-row>
		     </el-form>
		   </div>  
		   
			<!--  菜单权限   -->	 
			<el-tree 
			  ref="menuRef" 
			  :data="menuOptions" 
			  style="width: 100%;" 
			  :style="{display:activeName==='first'?'block':'none'}"
			  show-checkbox  
			  node-key="id" 
			  empty-text="无菜单数据" 
			  :filter-node-method="filterMenuNode"
			  :props="defaultProps" 
			  :default-expand-all="defaultExpandAll">
			  
			  <template #default="{ data }">
				<span style="width: 100%;display: flex;justify-content: space-between;">
				  <span>{{ data.label }}</span>
				  <span style="color: #ccc;margin-left: 10px;">{{ data.perms}}</span>
				</span>
			  </template>
			</el-tree>
		  </div>
	  </template>
	  <template #footer>
			<div class="footer-buttons-center">
				<el-button type="primary" @click="submitForm" :loading="openLoading">保 存</el-button>
				<el-button @click="cancel">取 消</el-button>
			</div>
	  </template>
	</vxe-drawer>
  </Page>
</template>


<script setup lang="ts">
import { ref, reactive, onMounted, computed , watch, nextTick } from 'vue'
import { ElForm, ElMessage, ElMessageBox,ElTree } from 'element-plus'
import { Page, useVbenDrawer } from '@vben/common-ui';
import { Search as ElSearch, Refresh as ElRefresh,Plus,Edit, Delete, Download,ArrowUp, ArrowDown,Check } from '@element-plus/icons-vue';

import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents  } from 'vxe-table';

// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight();
// 使用响应式 drawer 宽度
import { useResponsiveDrawer } from '#/utils/drawerResponsive' 
const { drawerWidth } = useResponsiveDrawer('600px')

import{
  listRole,
  getRole,
  delRole,
  addRole,
  updateRole,
  changeRoleStatus
}  from '#/api/system/role';

import  { 
  SystemRoleApiModel,
} from '#/api/system/role';

import { menuTreeselect, roleMenuTreeselect } from '#/api/core/menu'


// 状态管理
const loading = ref(true)
const btnLoading = ref(false)
const open = ref(false)
const openLoading = ref(false)
const roleId = ref('')
const roleName = ref('')
const menuFilterText = ref('')
const activeName = ref('zero')
const total = ref(0)
const dateRange = ref([])
const roleList = ref<SystemRoleApiModel.SysRole[]>([])
const menuOptions = ref<any[]>([])
const ids = ref<string[]>([])
const multiple = ref(true)
const single = ref(true)

const defaultExpandAll = ref(true);//控制展开状态的变量
const showOnlyChecked = ref(false); // 菜单树是否只显示选中的节点
const originalMenuOptions = ref<any[]>([]); // 保存原始菜单数据

// 树组件引用
const menuRef = ref<InstanceType<typeof ElTree>>()
const formRef = ref<InstanceType<typeof ElForm>>()
const queryForm = ref<InstanceType<typeof ElForm>>()

// 表单初始化
const INIT_FORM_DATA = SystemRoleApiModel.createRole();
const form = reactive<SystemRoleApiModel.SysRole>({ ...INIT_FORM_DATA });
//查询参数初始化
const INIT_QUERY_PARAMS = SystemRoleApiModel.createRoleQuery();
const queryParams = reactive<SystemRoleApiModel.SysRoleQuery>(INIT_QUERY_PARAMS);



// 表单重置
const reset = () => {
  btnLoading.value = false
  showOnlyChecked.value = false
  // 获取新的初始数据
  const newFormData = SystemRoleApiModel.createRole();
  // 清空现有表单数据
  Object.keys(form).forEach(key => {
    delete (form as any)[key];
  });
  // 设置新的表单数据
  Object.assign(form, newFormData);
  
  // 重置菜单树
  resetMenuTree();
	
  // 重置表单验证
  if (formRef.value) {
    nextTick(() => {
      formRef.value?.clearValidate();
    });
  }
  // 重置标签页到基础信息
  activeName.value = 'zero';
}

// 重置菜单树
const resetMenuTree = () => {
  if (menuRef.value) {
    menuRef.value.setCheckedKeys([]);
  }
  
  // 恢复原始菜单数据
  if (originalMenuOptions.value.length > 0) {
    menuOptions.value = JSON.parse(JSON.stringify(originalMenuOptions.value));
  } else {
    // 如果没有原始数据，重新获取菜单树
    getMenuTreeselect();
  }
};

// 重置按钮操作
const resetQuery = () => {
   dateRange.value = []
   Object.assign(queryParams, INIT_QUERY_PARAMS);
   if (queryForm.value) {
     queryForm.value.resetFields()
   }
  handleQuery()
}


// 树组件配置
const defaultProps = reactive({
  children: 'children',
  label: 'label'
})

// 表单验证规则
const rules = reactive({
  roleName: [{ required: true, message: '角色名称不能为空', trigger: 'blur' }],
  roleKey: [{ required: true, message: '权限字符不能为空', trigger: 'blur' }],
  roleSort: [{ required: true, message: '角色顺序不能为空', trigger: 'blur' }]
})


////////////////////////////////////////table///开始///////////////////////////////////////

const roleTable = ref<VxeTableInstance>(); // 初始化表格引用
const toolbarRef = ref<VxeToolbarInstance>()

// 完善 rowConfig 的类型声明
const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'roleId', // 推荐添加唯一键字段
  isCurrent: true,   // 可选：启用当前行高亮
  isChecked: true    // 可选：启用复选框
})

const columnConfig = reactive<VxeTablePropTypes.ColumnConfig>({
  resizable: true
})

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
  if (!roleTable.value) return [];
  
  const selectRecords = roleTable.value.getCheckboxRecords();
  ids.value = selectRecords.map((item: any) => item.roleId); 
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

const cellClickEvent: VxeTableEvents.CellClick<SystemRoleApiModel.SysRole> = () => {

}

// 排序事件
const sortChangeEvent = ({ property, order }: { property: string; order: 'asc' | 'desc' | null }) => {
  queryParams.orderByColumn = property;
  queryParams.isAscDesc = order === 'asc' ? 'asc' : 'desc';
  getList();
};

////////////////////////////////////////table////结束//////////////////////////////////////

// 标题
const title = ref('')

// 菜单过滤
const filterMenuNode = (value: string, data: any) => {
  if (!value) return true
  return data.label.indexOf(value) !== -1
}

// 查询角色列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    const response = await listRole(params)
    roleList.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    console.error('获取角色列表失败:', error)
    ElMessage.error('获取角色列表失败')
  } finally {
    loading.value = false
  }
}

// 查询菜单树结构
const getMenuTreeselect = async () => {
   try {
     const response = await menuTreeselect()
     menuOptions.value = response.data || []
	 
	 // 保存原始数据
	 originalMenuOptions.value = JSON.parse(JSON.stringify(response.data || []));
   } catch (error) {
     console.error('获取菜单树失败:', error)
     ElMessage.error('获取菜单树失败')
   }
}

// 获取菜单选中节点
const getMenuAllCheckedKeys = () => {
  if (!menuRef.value) return []
  const halfCheckedKeys = menuRef.value.getHalfCheckedKeys()
  const checkedKeys = menuRef.value.getCheckedKeys()
  return [...halfCheckedKeys, ...checkedKeys]
}

// 根据角色ID查询菜单树结构
const getRoleMenuTreeselect = async (roleId: string) => {
  try {
    const response = await roleMenuTreeselect(roleId)
    menuOptions.value = response.menus || []
	
	// 保存原始数据
	originalMenuOptions.value = JSON.parse(JSON.stringify(response.menus || []));
    nextTick(() => {
      if (menuRef.value) {
        menuRef.value.setCheckedKeys(response.checkedKeys || [])
      }
    })
  } catch (error) {
    console.error('获取角色菜单树失败:', error)
    ElMessage.error('获取角色菜单树失败')
  }
}

// 获取"只显示选中"按钮的类型
const showOnlyButtonType = computed(() => {
  if (activeName.value === 'first' && showOnlyChecked.value) {
    return 'primary';
  }
  return undefined;
});

// 切换只显示选中状态
const toggleShowOnlyChecked = () => {
  if (activeName.value === 'first') {
    // 菜单树
    showOnlyChecked.value = !showOnlyChecked.value;
    applyShowOnlyChecked(
      menuOptions, 
      originalMenuOptions.value, 
      menuRef,
      showOnlyChecked.value,
      'id'
    );
  }
};

// 应用只显示选中状态（通用函数）
const applyShowOnlyChecked = (
  currentTree: any,
  originalTree: any[],
  treeRef: any,
  showOnly: boolean,
  idKey: string
) => {
  if (!treeRef.value) {
    ElMessage.warning('树组件未初始化');
    return;
  }
  
  const checkedKeys = treeRef.value.getCheckedKeys(true) || [];
  
  if (showOnly) {
    if (checkedKeys.length === 0) {
      ElMessage.warning('没有选中的节点');
      return;
    }
    
    const filteredData = filterTreeByCheckedKeys(originalTree, checkedKeys, idKey);
    currentTree.value = filteredData;
    
    nextTick(() => {
      if (treeRef.value) {
        treeRef.value.setCheckedKeys(checkedKeys, false);
      }
    });
  } else {
    currentTree.value = JSON.parse(JSON.stringify(originalTree));
    
    nextTick(() => {
      if (treeRef.value) {
        treeRef.value.setCheckedKeys(checkedKeys, false);
      }
    });
  }
};

// 递归过滤树结构，只保留选中的节点及其父节点
const filterTreeByCheckedKeys = (
  treeData: any[], 
  checkedKeys: any[], 
  idKey: string
): any[] => {
  return treeData
    .map(node => ({ ...node }))
    .filter(node => {
      if (checkedKeys.includes(node[idKey])) {
        return true;
      }
      
      if (node.children && node.children.length > 0) {
        const childrenFiltered = filterTreeByCheckedKeys(node.children, checkedKeys, idKey);
        return childrenFiltered.length > 0;
      }
      
      return false;
    })
    .map(node => {
      if (node.children) {
        node.children = filterTreeByCheckedKeys(node.children, checkedKeys, idKey);
      }
      return node;
    });
};


// 全部展开方法
const expandAll = () => {
  defaultExpandAll.value = true;
  
  nextTick(() => {
    if (activeName.value === 'first' && menuRef.value) {
      const nodes = menuRef.value.store.nodesMap;
      Object.keys(nodes).forEach(key => {
        nodes[key].expanded = true;
      });
    }
  });
};

// 全部收起方法
const collapseAll = () => {
  defaultExpandAll.value = false;
  
  nextTick(() => {
    if (activeName.value === 'first' && menuRef.value) {
      const nodes = menuRef.value.store.nodesMap;
      Object.keys(nodes).forEach(key => {
        nodes[key].expanded = false;
      });
    }
  });
};

// 角色状态修改
const handleStatusChange = async (row: SystemRoleApiModel.SysRole) => {
  const text = row.status === '0' ? '启用' : '停用'
  
  try {
    await ElMessageBox.confirm(`确认要"${text}"角色 "${row.roleName}" 吗?`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await changeRoleStatus(row.roleId, row.status)
    ElMessage.success(`${text}成功`)
    getList()
  } catch (error) {
    // 用户取消操作
    row.status = row.status === '0' ? '1' : '0'
  }
}

// 取消按钮
const cancel = () => {
  open.value = false
  reset()
}

// 搜索按钮操作
const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}



// 新增按钮操作
const handleAdd = () => {
  reset()
  getMenuTreeselect()
  open.value = true
  title.value = '添加角色'
}

// 修改按钮操作
const handleUpdate = async (row: SystemRoleApiModel.SysRole) => {
  reset()
  const roleId = row.roleId || ids.value[0]
  
  try {
    const response = await getRole(roleId)
    Object.assign(form, response.data)
    
    nextTick(() => {
      getRoleMenuTreeselect(roleId)
    })
    
    open.value = true
    title.value = '修改角色'
  } catch (error) {
    console.error('获取角色详情失败:', error)
    ElMessage.error('获取角色详情失败')
  }
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return
  
  const valid = await formRef.value.validate()
  if (!valid) return
  
  btnLoading.value = true
  try {
    form.menuIds = getMenuAllCheckedKeys()
    
    if (form.roleId) {
      await updateRole(form)
      ElMessage.success('修改成功')
    } else {
      await addRole(form)
      ElMessage.success('新增成功')
    }
    
    open.value = false
    getList()
  } catch (error) {
    console.error('提交表单失败:', error)
  } finally {
    btnLoading.value = false
  }
}


// 删除按钮操作
const handleDelete = async (row?: SystemRoleApiModel.SysRole) => {
  const roleIds = row?.roleId || ids.value
  
  try {
    await ElMessageBox.confirm('是否确认删除数据项?', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await delRole(roleIds)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

// 标签页切换
const handleClick = (tab: any) => {
    // 切换标签时重置展开状态
    defaultExpandAll.value = true;
    // 重置"只显示选中"状态
    if (tab.props.name === 'first') {
      showOnlyChecked.value = false;
    }
}

// 监听过滤文本变化
watch(menuFilterText, (val) => {
  if (menuRef.value) {
    menuRef.value.filter(val)
  }
})

// 初始化
onMounted(() => {
  getList()
  
  const $table = roleTable.value
  const $toolbar = toolbarRef.value
  if ($table && $toolbar) {
    $table.connect($toolbar)
  }
})

</script>


<style scoped>
/* 重新调整tabs样式问题 */
.tabs-container :deep(.custom-card-tabs) {
  .el-tabs__item {
    transition: all 0.3s ease;
    
    &.is-active {
      border-bottom-color: var(--el-bg-color);
      background-color: var(--el-bg-color);
      color: var(--el-color-primary);
      font-weight: bold;
    }
  }
  
  .el-tabs__header {
    margin: 0;
    border-bottom: 1px solid var(--el-border-color-light);
  }
}

.el-button-group {
  margin-left: 10px;
}
</style>
