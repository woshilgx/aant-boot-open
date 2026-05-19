<template>
 <Page>
 		<aa-panel :maxHeight="'220px'" :minHeight="'50px'" button-size="small">
 		    <template #default>
 			 <el-form :model="queryParams" ref="queryForm" :inline="true">
 				  <el-form-item label="用户账号" prop="userName">
 					<el-input v-model="queryParams.userName" placeholder="请输入用户账号" clearable  style="width: 240px"
 					  @keyup.enter="handleQuery" />
 				  </el-form-item>
 				  <el-form-item label="手机号码" prop="phonenumber">
 					<el-input v-model="queryParams.phonenumber" placeholder="请输入手机号码" clearable  style="width: 240px"
 					  @keyup.enter="handleQuery" />
 				  </el-form-item>
 				  <el-form-item label="状态" prop="status">
 					<aa-dict-select v-model="queryParams.status" dictType="sys_normal_disable" placeholder="请选择状态" :selectStyle="{ width: '240px' }"></aa-dict-select>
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
 		          @click="handleAdd"  v-access:code="['system:user:add']">
 		          新增
 		         </el-button>
 		      </el-col>
 		      <el-col :span="1.5">
 		        <el-button type="success" :icon="Edit"  plain
 		          :disabled="single" @click="handleUpdate" v-access:code="['system:user:edit']">
 		          修改
 		          </el-button>
 		      </el-col>
 		      <el-col :span="1.5">
 		        <el-button type="danger" :icon="Delete"  plain :disabled="multiple"
 		          @click="handleDelete" v-access:code="['system:user:remove']">
 		          删除
 		         </el-button>
 		      </el-col>
 		      <el-col :span="1.5">
 		        <el-button type="warning" :icon="Download"  plain
 		          @click="handleExport" v-access:code="['system:user:export']">
 		          导出
 		        </el-button>
 		      </el-col>
 		    </el-row>
 		  </template>
 		</vxe-toolbar>
 		 
 		<div class="table-wrapper">
 			<vxe-table
 			  ref="userTable"  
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
 			  :data="userList"
 			  :sort-config="{trigger: 'cell',orders: ['desc', 'asc', null],remote:true}"
 			  @checkbox-all="selectAllEvent"
 			  @checkbox-change="handleSelectionChange"
 			  @cell-click="cellClickEvent"
 			  @sort-change="sortChangeEvent">
 				  <vxe-column type="checkbox" width="40" />
 				  <vxe-column type="seq" title="序号" width="50" />
 				  <vxe-column field="userName" title="用户账号" sortable width="100"/>
 				  <vxe-column field="nickName" title="用户昵称" sortable width="100"/>
 				  <vxe-column field="dept.deptName" title="所属部门" width="120"/>
 				  <vxe-column field="phonenumber" title="手机号码" sortable width="120"/>
 				  <vxe-column field="status" title="状态" sortable width="80" >
 					<template #default="{ row }">
 					  <aa-dict-view :value="row.status" dictType="sys_normal_disable" tag-type="success"></aa-dict-view>
 					</template>
 				  </vxe-column>
 				  <vxe-column field="createTime" title="创建时间" sortable  width="160" />
 				  <vxe-column title="操作" align="center" width="220" fixed="right">
 					<template #default="{ row }">
 					  <el-button
 						size="small"
 						type="success"
 						plain
 						@click="handleUpdate(row)"
 						v-access:code="['system:user:edit']"
 					  >修改</el-button>
 					  <el-button
 						size="small"
 						type="danger"
 						plain
 						@click="handleDelete(row)"
 						v-access:code="['system:user:remove']"
 					  >删除</el-button>
 					  <el-button
 						size="small"
 						type="warning"
 						plain
 						@click="handleResetPwd(row)"
 						v-access:code="['system:user:resetPwd']"
 					  >重置密码</el-button>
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
 
 	
	<vxe-drawer :title="title"  v-model="open" :width="drawerWidth" :loading="openLoading" resize show-footer esc-closable>
	      <template #default>
	        <div style="padding-right: 40px;">
	          <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
	            <el-row>
	              <el-col :span="12">
	                <el-form-item label="用户账号" prop="userName">
	                  <el-input v-model="form.userName" placeholder="请输入用户账号" />
	                </el-form-item>
	              </el-col>
	              <el-col :span="12">
	                <el-form-item label="用户昵称" prop="nickName">
	                  <el-input v-model="form.nickName" placeholder="请输入用户昵称" />
	                </el-form-item>
	              </el-col>
	              <el-col :span="12">
	                <el-form-item label="归属部门" prop="deptId">
	                  <aa-dept-select v-model="form.deptId" placeholder="请选择归属部门" 
					    style="width: 100%"  :default-expand-level="2" filterable/>
	                </el-form-item>
	              </el-col>
	              <el-col :span="12">
	                <el-form-item label="手机号码" prop="phonenumber">
	                  <el-input v-model="form.phonenumber" placeholder="请输入手机号码" maxlength="11" />
	                </el-form-item>
	              </el-col>
	              <el-col :span="12">
	                <el-form-item label="邮箱" prop="email">
	                  <el-input v-model="form.email" placeholder="请输入邮箱" />
	                </el-form-item>
	              </el-col>
				  <el-col :span="12">
				    <el-form-item label="用户性别">
				      <aa-dict-radio v-model="form.sex" dictType="sys_user_sex"></aa-dict-radio>
				    </el-form-item>
				  </el-col>
	              <el-col :span="12" v-if="!form.userId">
	                <el-form-item prop="password">
						<template #label>
							<div style="display: inline-flex; align-items: center">
							  <span>用户密码</span>
							  <!-- 提示工具 -->
							  <el-tooltip 
								effect="dark" 
								content="密码至少8位，包含数字、大写字母、小写字母、特殊字符中的3种及以上" 
								placement="right"
							  >
								  <IconifyIcon
									icon="mdi-light:help-circle"
									style="cursor: pointer;"
								  />
							  </el-tooltip>
							</div>
						</template>
	                  <el-input v-model="form.password" placeholder="请输入用户密码" type="password" show-password/>
	                </el-form-item>
	              </el-col>
	              <el-col :span="12" v-if="!form.userId">
	                <el-form-item label="确认密码" prop="confirmPassword">
	                  <el-input v-model="form.confirmPassword" placeholder="请输入确认密码" type="password" show-password/>
	                </el-form-item>
	              </el-col>
	
	              <el-col :span="12">
	                <el-form-item label="状态">
	                  <aa-dict-radio v-model="form.status" dictType="sys_normal_disable"></aa-dict-radio>
	                </el-form-item>
	              </el-col>
	              <el-col :span="12">
					  <el-form-item prop="passwordTimeout">
					    <!-- 自定义label插槽 -->
					    <template #label>
							<div style="display: inline-flex; align-items: center">
							  <span>密码过期时间</span>
							  <!-- 提示工具 -->
							  <el-tooltip
								effect="dark"
								content="默认密码过期时间90天"
								placement="right"
							  >
								  <IconifyIcon
									icon="mdi-light:help-circle"
									style="cursor: pointer;"
								  />
							  </el-tooltip>
							</div>
					    </template>

						  <el-date-picker
							v-model="form.passwordTimeout"
							type="date"
							placeholder="请选择密码过期时间"
							style="width: 100%"
							value-format="YYYY-MM-DD" />
					  </el-form-item>
	              </el-col>
	              <el-col :span="24">
	                <el-form-item label="所属岗位">
	                  <el-select v-model="form.postIds" multiple placeholder="请选择" style="width: 100%">
	                    <el-option 
	                      v-for="item in postOptions" 
	                      :key="item.postId" 
	                      :label="item.postName" 
	                      :value="item.postId" />
	                  </el-select>
	                </el-form-item>
	              </el-col>
	              <el-col :span="24">
	                <el-form-item label="所属角色">
	                  <el-select v-model="form.roleIds" multiple placeholder="请选择" style="width: 100%">
	                    <el-option 
	                      v-for="item in roleOptions" 
	                      :key="item.roleId" 
	                      :label="item.roleName" 
	                      :value="item.roleId" />
	                  </el-select>
	                </el-form-item>
	              </el-col>
	              <el-col :span="24">
	                <el-form-item label="备注">
	                  <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" show-word-limit maxlength="100"></el-input>
	                </el-form-item>
	              </el-col>
<!-- 				  <el-col :span="24">
				    <el-form-item label="用户" prop="userId">
				      <aa-user-select-drawer
							v-model="form.userId" 
							placeholder="选择用户"
							:multiple="true"
							check-label="userName"
							:max="3"
							@row-change="handleRowChange"
				      />
				    </el-form-item>
				  </el-col>
				 <el-col :span="12">
					 {{form.userId}}
				  </el-col> -->
	            </el-row>
	          </el-form>
	        </div>  
	      </template>
	      <template #footer>
	        <div class="footer-buttons-center">
	          <el-button type="primary" @click="submitForm" :loading="openLoading">保 存</el-button>
	          <el-button @click="cancel">取 消</el-button>
	        </div>
	      </template>
	</vxe-drawer>
	
	<!-- 重置密码对话框 -->
	<vxe-drawer title="重置密码" v-model="resetPwdOpen" :width="600" :loading="resetPwdLoading" resize show-footer esc-closable>
	   <template #default>
          <div style="padding-right: 40px;">
		     <el-form ref="resetPwdFormRef" :model="resetPwdForm" :rules="resetPwdRules" label-width="100px">
               <el-row>
                 <el-col :span="24">
                   <el-form-item label="用户账号">
                     <el-input v-model="resetPwdForm.userName" disabled />
                   </el-form-item>
                 </el-col>
                 <el-col :span="24">
                   <el-form-item  prop="password">
					   <template #label>
					   	<div style="display: inline-flex; align-items: center">
					   	  <span>新密码</span>
					   	  <!-- 提示工具 -->
					   	  <el-tooltip 
					   		effect="dark" 
					   		content="密码至少8位，包含数字、大写字母、小写字母、特殊字符中的3种及以上" 
					   		placement="right"
					   	  >
					   		  <IconifyIcon
					   			icon="mdi-light:help-circle"
					   			style="cursor: pointer;"
					   		  />
					   	  </el-tooltip>
					   	</div>
					   </template>
                     <el-input 
						   v-model="resetPwdForm.password" 
						   placeholder="请输入新密码" 
						   type="password" 
						   show-password />
                   </el-form-item>
                 </el-col>
                 <el-col :span="24">
                   <el-form-item label="确认密码" prop="confirmPassword">
                     <el-input v-model="resetPwdForm.confirmPassword" placeholder="请确认密码" type="password" show-password/>
                   </el-form-item>
                 </el-col>
               </el-row>
		     </el-form>
		   </div>  
	  </template>
	  <template #footer>
			<div class="footer-buttons-center">
				<el-button type="primary" @click="submitResetPwd" :loading="resetPwdLoading">确 定</el-button>
				<el-button @click="resetPwdOpen = false">取 消</el-button>
			</div>
	  </template>
	</vxe-drawer>
	
   </Page>
</template>

<script lang="ts" setup>
import { ref, watch, defineProps, reactive, onMounted, onBeforeUnmount } from 'vue';
import { ElForm, ElMessage, ElMessageBox,ElTree } from 'element-plus'
import { Page, useVbenDrawer } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';
import { Search as ElSearch, Refresh as ElRefresh,Plus,Edit, Delete, Download,ArrowUp, ArrowDown,Check } from '@element-plus/icons-vue';
import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents  } from 'vxe-table';

//验证工具类
import { ValidateUtil } from '#/utils/validateUtil';
// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight(400,385);
// 使用响应式 drawer 宽度
import { useResponsiveDrawer } from '#/utils/drawerResponsive' 
const { drawerWidth } = useResponsiveDrawer('650px')

import{
  listUser,
  getUser,
  addUser,
  updateUser,
  delUser,
  resetUserPwd,
  changeUserStatus,
  exportUser
}  from '#/api/system/user';

import  { 
  SystemUserApiModel,
} from '#/api/system/user';

// 定义 props
const props = defineProps({
  selectedDept: {
    type: Object as () => { deptId: string; deptName: string } | null,
    default: null
  }
});

// 状态管理
const loading = ref(true)
const open = ref(false)
const openLoading = ref(false)
const resetPwdOpen = ref(false)
const resetPwdLoading = ref(false)
const total = ref(0)
const userList = ref<SystemUserApiModel.SysUser[]>([])
const ids = ref<string[]>([])
const multiple = ref(true)
const single = ref(true)

// 部门、岗位、角色选项
const deptOptions = ref<any[]>([]);
const postOptions = ref<any[]>([]);
const roleOptions = ref<any[]>([]);


// 表单初始化
const formRef = ref<InstanceType<typeof ElForm>>()
const queryForm = ref<InstanceType<typeof ElForm>>()
const resetPwdFormRef = ref<InstanceType<typeof ElForm>>()

const INIT_FORM_DATA = SystemUserApiModel.createUser();
const form = reactive<SystemUserApiModel.SysUser>(INIT_FORM_DATA);

// 查询参数初始化
const INIT_QUERY_PARAMS = SystemUserApiModel.createUserQuery();
const queryParams = reactive<SystemUserApiModel.SysUserQuery>(INIT_QUERY_PARAMS);

// 重置密码表单
const resetPwdForm = reactive({
  userName: '',
  password: '',
  confirmPassword: ''
})

// 监听 selectedDept 的变化
watch(() => props.selectedDept, (newDept) => {
  if (newDept && newDept.deptId) {
    // 更新查询参数中的部门ID
    queryParams.deptId = newDept.deptId;
    // 自动触发查询
    handleQuery();
  } else {
    // 如果没有选择部门，清空部门ID查询条件
    queryParams.deptId = undefined;
  }
}, { immediate: true });


//验证密码复杂度
const validatePassword = ValidateUtil.validatePassword;

// 表单验证规则
const rules = reactive({
  userId: [
	  { required: true, message: '归属部门不能为空', trigger: 'change' }
	],
  userName: [
    { required: true, message: '用户账号不能为空', trigger: 'blur' },
    { min: 2, max: 20, message: '用户账号长度必须介于 2 和 20 之间', trigger: 'blur' }
  ],
  nickName: [
    { required: true, message: '用户昵称不能为空', trigger: 'blur' }
  ],
  deptId: [
    { required: true, message: '归属部门不能为空', trigger: 'change' }
  ],
  password: [
    { required: true, message: '用户密码不能为空', trigger: 'blur' },
    { validator: validatePassword, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '确认密码不能为空', trigger: 'blur' },
    { 
      validator: ValidateUtil.validateConfirmPassword(
        () => form.password, 
        '两次输入密码不一致'
      ), 
      trigger: 'blur' 
    }
  ],
  email: [
    { validator: ValidateUtil.validateEmail, trigger: ['blur', 'change'] }
  ],
  phonenumber: [
    { validator: ValidateUtil.validatePhone, trigger: 'blur' }
  ],
  passwordTimeout: [
    { required: true, message: '密码过期时间不能为空', trigger: 'change' }
  ]
});

// 重置密码表单验证规则
const resetPwdRules = reactive({
  password: [
    { required: true, message: '密码不能为空', trigger: 'blur' },
    { validator: validatePassword, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '确认密码不能为空', trigger: 'blur' },
    {
      validator: ValidateUtil.validateConfirmPassword(
        () => resetPwdForm.password, 
        '两次输入密码不一致'
      ), 
      trigger: 'blur' 
    }
  ]
});


// 表单重置
const reset = () => {
  Object.assign(form, INIT_FORM_DATA);
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

// 重置按钮操作
const resetQuery = () => {
  Object.assign(queryParams, INIT_QUERY_PARAMS);
  // 保留部门ID查询条件（如果已选择部门）
  if (props.selectedDept && props.selectedDept.deptId) {
    queryParams.deptId = props.selectedDept.deptId;
  }
  if (queryForm.value) {
    queryForm.value.resetFields()
  }
  handleQuery()
}

////////////////////////////////////////table///开始///////////////////////////////////////

const userTable = ref<VxeTableInstance>(); // 初始化表格引用
const toolbarRef = ref<VxeToolbarInstance>()

// 完善 rowConfig 的类型声明
const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'userId', // 推荐添加唯一键字段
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
  if (!userTable.value) return [];
  
  const selectRecords = userTable.value.getCheckboxRecords();
  ids.value = selectRecords.map(item => item.userId); 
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

const cellClickEvent: VxeTableEvents.CellClick<SystemUserApiModel.SysUser> = ({ row, column }) => {
  // 单元格点击事件处理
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

// 查询用户列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    const response = await listUser(params)
    userList.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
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
  form.userId = "";
  form.userName = "";
  form.status = "0";
  // 如果有选中的部门，设置为默认部门
  if (props.selectedDept && props.selectedDept.deptId) {
    form.deptId = props.selectedDept.deptId;
  } else {
    form.deptId = "";
  }
  form.nickName = "";
  form.sex = '0';
  form.email ='';
  form.phonenumber = '';
  // 默认密码过期时间90天后
  const today = new Date();
  const futureDate = new Date(today);
  futureDate.setDate(today.getDate() + 90);
  // 格式化为 YYYY-MM-DD
  const year = futureDate.getFullYear();
  const month = String(futureDate.getMonth() + 1).padStart(2, '0');
  const day = String(futureDate.getDate()).padStart(2, '0');
  form.passwordTimeout = `${year}-${month}-${day}`;
  form.roleIds=[];
  form.postIds=[];
  form.remark="";
  form.password = "";
  open.value = true;
  title.value = '添加用户'
}

// 修改按钮操作
const handleUpdate = async (row: SystemUserApiModel.SysUser) => {
  reset()
  const userId = row.userId || ids.value[0]
  // console.log("======row=====")
  // console.log(row)
  // console.log(userId)
  try {
    // 先加载选项数据（确保有数据）
    //await getFormOptions(userId);

    // 再获取用户详情
    const response = await getUser(userId)
	console.log(response)
    Object.assign(form, response.data)
    form.roleIds = response.roleIds || []
	form.postIds = response.postIds || []
	
	if (response.roles) {
	  roleOptions.value = response.roles
	}
	if (response.posts) {
	  postOptions.value = response.posts
	}
	
    open.value = true
    title.value = '修改用户'
  } catch (error) {
    console.error('获取用户详情失败:', error)
    ElMessage.error('获取用户详情失败')
  }
}

// 重置密码按钮操作
const handleResetPwd = (row: SystemUserApiModel.SysUser) => {
  resetPwdForm.userName = row.userName
  resetPwdForm.userId = row.userId
  resetPwdForm.password = ''
  resetPwdForm.confirmPassword = ''
  resetPwdOpen.value = true
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return
  
  const valid = await formRef.value.validate()
  if (!valid) return
  
  openLoading.value = true
  try {
    if (form.userId) {
      await updateUser(form)
      ElMessage.success('修改成功')
    } else {
      await addUser(form)
      ElMessage.success('新增成功')
    }
    
    open.value = false
    getList()
  } catch (error) {
    console.error('提交表单失败:', error)
  } finally {
    openLoading.value = false
  }
}

// 提交重置密码表单
const submitResetPwd = async () => {
  if (!resetPwdFormRef.value) return
  
  const valid = await resetPwdFormRef.value.validate()
  if (!valid) return
  
  resetPwdLoading.value = true
  try {
    await resetUserPwd({
      userId: resetPwdForm.userId,
      password: resetPwdForm.password
    })
    ElMessage.success('重置密码成功')
    resetPwdOpen.value = false
  } catch (error) {
    console.error('重置密码失败:', error)
  } finally {
    resetPwdLoading.value = false
  }
}

// 删除按钮操作
const handleDelete = async (row?: SystemUserApiModel.SysUser) => {
  const userIds = row?.userId ? [row.userId] : ids.value
  
  if (userIds.length === 0) {
    ElMessage.warning('请选择要删除的数据')
    return
  }
  
  try {
    await ElMessageBox.confirm('是否确认删除选中的数据项?', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await delUser(userIds.join(','))
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

const handleExport = async () => {
  try {
    const response = await exportUser(queryParams);
    
    // 检查响应类型
    const contentType = response.headers?.['content-type'] || response.headers?.['Content-Type'];
    if (contentType && contentType.includes('application/json')) {
      // 如果是 JSON，说明后端返回了错误信息
      const text = await response.data.text();
      try {
        const errorData = JSON.parse(text);
        throw new Error(errorData.msg || '导出失败');
      } catch (e) {
        throw new Error('导出失败，服务器返回未知错误格式');
      }
    }
    
    // 创建下载链接
    const blob = response.data;
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `用户数据_${new Date().getTime()}.xlsx`;
    link.style.display = 'none';
    
    // 添加到 DOM 并触发点击
    document.body.appendChild(link);
    link.click();
    
    // 清理
    setTimeout(() => {
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);
    }, 100);
    
    ElMessage.success('导出成功');
  } catch (error) {
    console.error('导出失败:', error);
    ElMessage.error(error.message || '导出失败');
  }
};

const handleRowChange = (userData) => {
	console.log('选中的用户数据:', userData)
}

// 初始化
onMounted(() => {
  getList()
  
  const $table = userTable.value
  const $toolbar = toolbarRef.value
  if ($table && $toolbar) {
    $table.connect($toolbar)
  }
})

</script>

<style scoped>
.footer-buttons-center {
  display: flex;
  justify-content: center;
  gap: 10px;
  padding-bottom: 20px;
}

.table-wrapper {
/*  margin-top: 16px; */
}

.mb8 {
/*  margin-bottom: 2px; */
}

.password-tips {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>