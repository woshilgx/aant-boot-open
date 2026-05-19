<!--
作者：lgx
时间：2025-10-20
说明：抽屉选择用户组件，支持单选/多选和自定义请求URL

引入文件
import UserSelectDrawer from "#/views/components/aa/aa-user-select-drawer/aa-user-select-drawer";

注册组件
components: { UserSelectDrawer }

使用组件
单选
<aa-user-select-drawer 
  v-model="form.userId" 
  placeholder="选择用户"
  :multiple="false"
  check-label="nickName"
  @row-change="handleRowChange"
/>

多选
<aa-user-select-drawer 
  v-model="form.userIds" 
  placeholder="选择用户"
  :multiple="true"
  :url="'/custom/user/list'"
  :max="5"
  check-label="phonenumber"
  @row-change="handleRowChange"
/>

不显示部门树
<aa-user-select-drawer 
  v-model="form.userId" 
  placeholder="选择用户"
  :show-dept="false"
/>

选中后获取选择行数据，可用于异步或者选择的数据填充其他属性，如选中用户张三，同时用选中的电话填充表单的联系人电话
const handleRowChange = (userData) => {
	console.log('选中的用户数据:', userData)
}
-->
<template>
  <div class="user-select-drawer">
    <!-- 输入框显示选中用户 -->
    <div v-if="!multiple" class="single-select">
      <el-input
        v-model="displayValue"
        :placeholder="placeholder"
		readonly
        @click="openDrawer"
      >
        <template #append>
          <el-button :disabled="disabled" @click="openDrawer">选择</el-button>
        </template>
        <template #suffix>
          <el-icon v-if="modelValue && !disabled" @click="clearSelection">
            <CircleClose />
          </el-icon>
        </template>
      </el-input>
    </div>

    <!-- 多选标签显示 -->
    <div v-else class="multiple-select">
      <div class="tags-container" :class="{ 'is-disabled': disabled }">
        <div class="tags-content">
          <el-tag
            v-for="(user, index) in selectedUsers"
            :key="getUserKey(user)"
            closable
            :disable-transitions="false"
            @close="removeUser(index)"
            class="user-tag"
          >
            {{ getDisplayLabel(user) }}
          </el-tag>
          <div v-if="selectedUsers.length === 0" class="placeholder-text">
            {{ placeholder }}
          </div>
        </div>
        <div class="buttons-container">
          <el-button 
            type="primary" 
            text 
            :disabled="disabled" 
            @click="openDrawer"
            class="add-button"
          >
            <el-icon><Plus /></el-icon>
            添加
          </el-button>
          <el-button 
            v-if="selectedUsers.length > 0" 
            type="danger" 
            text 
            :disabled="disabled" 
            @click="clearAll"
            class="clear-button"
          >
            清空
          </el-button>
        </div>
      </div>
    </div>

    <!-- 用户选择抽屉 -->
    <vxe-drawer 
      title="选择用户" 
      v-model="drawerVisible" 
      :width="drawerWidth" 
      resize 
      show-footer
      esc-closable
    >
      <template #default>
        <div class="user-select-content">
          <el-row :gutter="16">
            <!-- 左侧部门树 -->
            <el-col :span="showDept ? 6 : 0">
              <div v-if="showDept" class="dept-tree-panel">
                  <aa-dept-tree
                    v-model="selectedDeptId"
                    :title="''"
                    :top="0"
					:showRefresh="true"
                    :default-expand-all="true"
                    :expand-on-click-node="false"
                    @select="handleDeptSelected"
                    @change="handleDeptChange"
                    :key="deptTreeKey"
                  />
              </div>
            </el-col>

            <!-- 右侧用户列表 -->
            <el-col :span="showDept ? 18 : 24">
              <div class="user-list-panel">
                <!-- 搜索区域 -->
                <el-form :model="queryParams" :inline="true" class="search-form">
                  <el-form-item label="用户账号">
                    <el-input
                      v-model="queryParams.userName"
                      placeholder="请输入用户账号"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                  </el-form-item>
                  <el-form-item label="用户昵称">
                    <el-input
                      v-model="queryParams.nickName"
                      placeholder="请输入用户昵称"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                  </el-form-item>
                  <el-form-item label="手机号码">
                    <el-input
                      v-model="queryParams.phonenumber"
                      placeholder="请输入手机号码"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                  </el-form-item>
                  <el-form-item class="button-group">
                    <el-button type="primary" @click="handleQuery">
                      <el-icon><Search /></el-icon>
                      搜索
                    </el-button>
                    <el-button @click="resetQuery">
                      <el-icon><Refresh /></el-icon>
                      重置
                    </el-button>
                  </el-form-item>
                </el-form>

                <!-- 用户表格 -->
                <div class="table-container">
                  <vxe-table
                    ref="userTableRef"
                    border
                    round
                    show-overflow
                    size="medium"
                    auto-resize
                    :min-height="`${tableHeight}px`"
                    :max-height="`${tableHeight}px`"
                    :loading="loading"
                    :data="userList"
                    :row-config="{ keyField: 'userId' }"
                    :radio-config="!multiple ? { 
                      highlight: true, 
                      trigger: 'row',
                      checkRowKey: currentSelectedUser ? currentSelectedUser.userId : null
                    } : {}"
                    :checkbox-config="multiple ? { 
                      checkField: 'checked', 
                      trigger: 'row',
                      checkRowKeys: currentSelectedUserKeys
                    } : {}"
					:column-config="{resizable: true}"
                    @cell-click="handleCellClick"
                    @radio-change="handleRadioChange"
                    @checkbox-all="handleCheckboxAll"
                    @checkbox-change="handleCheckboxChange"
                  >
                    <!-- 单选列 -->
                    <vxe-column 
                      v-if="!multiple" 
                      type="radio" 
                      width="50"
                    >
                      <template #header>
                        <vxe-button 
                          mode="text" 
                          @click="clearRadioSelection" 
                          :disabled="!currentSelectedUser"
                          size="mini"
                        >
                          取消
                        </vxe-button>
                      </template>
                    </vxe-column>
                    
                    <!-- 多选列 -->
                    <vxe-column 
                      v-if="multiple" 
                      type="checkbox" 
                      width="50" 
                    />
                    
                    <vxe-column type="seq" title="序号" width="50" />
                    <vxe-column field="userName" title="用户账号" width="120" />
                    <vxe-column field="nickName" title="用户昵称" width="120" />
                    <vxe-column field="dept.deptName" title="所属部门" />
                    <vxe-column field="phonenumber" title="手机号码" width="120" />
<!--                    <vxe-column field="status" title="状态" width="80">
                      <template #default="{ row }">
                        <aa-dict-view 
                          :value="row.status" 
                          dictType="sys_normal_disable" 
                          tag-type="success"
                        />
                      </template>
                    </vxe-column> -->
                  </vxe-table>

                  <!-- 分页 -->
                  <vxe-pager
                    border
                    size="medium"
                    :loading="loading"
                    :current-page="queryParams.pageNum"
                    :page-size="queryParams.pageSize"
                    :total="total"
                    :layouts="['PrevPage', 'JumpNumber', 'NextPage', 'FullJump', 'Sizes', 'Total']"
                    @page-change="handlePageChange"
                  />
                </div>
              </div>
            </el-col>
          </el-row>
        
        </div>
      </template>

	  <template #footer>
		  <!-- 已选用户记录面板 -->
		  <div v-if="(multiple && currentSelectedUsers.length > 0) || (!multiple && currentSelectedUser)" class="selected-users-panel">
			<div class="panel-header">
			  <!-- <span class="panel-title">已选用户 ({{ multiple ? currentSelectedUsers.length : 1 }})</span> -->
			</div>
			<div class="selected-tags-container">
			  <!-- 多选模式显示多个标签 -->
			  <el-tag
				v-if="multiple"
				v-for="(user, index) in currentSelectedUsers"
				:key="getUserKey(user)"
				closable
				:disable-transitions="false"
				@close="removeSelectedUser(user)"
				class="selected-user-tag"
			  >
				{{ getDisplayLabel(user) }}
			  </el-tag>
			  
			  <!-- 单选模式显示单个标签 -->
			  <el-tag
				v-if="!multiple && currentSelectedUser"
				:key="getUserKey(currentSelectedUser)"
				closable
				:disable-transitions="false"
				@close="clearRadioSelection"
				class="selected-user-tag"
			  >
				{{ getDisplayLabel(currentSelectedUser) }}
			  </el-tag>
			</div>
		  </div>
		  
		  <div class="drawer-footer">
			<el-button type="primary" @click="confirmSelection" :loading="confirmLoading">
			  确定 ({{ multiple ? currentSelectedUsers.length : (currentSelectedUser ? 1 : 0) }})
			  <span v-if="multiple && max > 0">/{{ max }}</span>
			</el-button>
			<el-button @click="drawerVisible = false">取消</el-button>
			<el-button 
			  v-if="(multiple && currentSelectedUsers.length > 0) || (!multiple && currentSelectedUser)" 
			  type="danger" 
			  @click="multiple ? clearAllSelected() : clearRadioSelection()"
			>
			  清空已选择
			</el-button>
		  </div>
		</template>
    </vxe-drawer>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, watch, nextTick, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { CircleClose, Plus, Search, Refresh, Delete } from '@element-plus/icons-vue';
import type { VxeTableInstance, VxeTableEvents } from 'vxe-table';

// 导入 aa-dept-tree 组件
import AaDeptTree from '#/components/aa/aa-dept-tree/aa-dept-tree.vue';

// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight();
// 使用响应式 drawer 宽度
import { useResponsiveDrawer } from '#/utils/drawerResponsive';
const { drawerWidth } = useResponsiveDrawer('900px');

// 定义组件接口
interface User {
  userId: string;
  userName: string;
  nickName: string;
  dept?: {
    deptName: string;
  };
  phonenumber?: string;
  status?: string;
  checked?: boolean;
  [key: string]: any; // 允许其他字段
}

interface QueryParams {
  pageNum: number;
  pageSize: number;
  userName?: string;
  nickName?: string;
  phonenumber?: string;
  deptId?: string;
}

// Props - 新增 showDept 属性控制是否显示部门树
const props = withDefaults(defineProps<{
  modelValue: string | string[];
  placeholder?: string;
  multiple?: boolean;
  disabled?: boolean;
  url?: string;
  size?: string;
  checkLabel?: string;
  max?: number; // 新增：多选时最大选择数量，0表示不限制
  showDept?: boolean; // 新增：是否显示部门树
}>(), {
  placeholder: '请选择用户',
  multiple: false,
  disabled: false,
  url: '/system/user/selectUsers',
  size: 'default',
  checkLabel: 'nickName', // 默认使用nickName作为显示
  max: 0, // 默认不限制
  showDept: true // 新增：默认显示部门树
});

// Emits
const emit = defineEmits<{
  'update:modelValue': [value: string | string[]];
  'change': [value: string | string[]];
  'row-change': [data: User | User[] | null]; // 新增：整行数据变化事件
  'max-exceed': [currentCount: number, maxCount: number]; // 新增：超过最大数量限制事件
}>();

// 响应式数据
const drawerVisible = ref(false);
const loading = ref(false);
const confirmLoading = ref(false);
const deptTreeKey = ref(0);
const userTableRef = ref<VxeTableInstance>();
const userList = ref<User[]>([]);
const total = ref(0);
const selectedUsers = ref<User[]>([]);
const currentSelectedUsers = ref<User[]>([]);
const currentSelectedUser = ref<User | null>(null);
const selectedDeptId = ref('');
const initialized = ref(false); // 新增：标记是否已初始化
const internalUpdate = ref(false); // 新增：标记是否是内部更新，避免循环触发
const hasShownMaxWarning = ref(false); // 新增：标记是否已显示最大数量警告

// 查询参数
const queryParams = ref<QueryParams>({
  pageNum: 1,
  pageSize: 10,
  userName: '',
  nickName: '',
  phonenumber: '',
  deptId: ''
});

// 计算属性 - 显示值
const displayValue = computed(() => {
  if (!props.multiple) {
    const user = selectedUsers.value[0];
    return user ? getDisplayLabel(user) : '';
  }
  return '';
});

// 计算属性 - 当前选中用户的key数组（用于vxe-table的checkRowKeys）
const currentSelectedUserKeys = computed(() => {
  return currentSelectedUsers.value.map(user => user.userId);
});

// 获取显示标签 - 使用 checkLabel 属性
const getDisplayLabel = (user: User): string => {
  if (!user) return '';
  return user[props.checkLabel] || user.nickName || '';
};

// 获取用户唯一键 - 固定使用 userId
const getUserKey = (user: User): string => {
  return user.userId || '';
};

// 获取用户值 - 固定使用 userId
const getUserValue = (user: User): string => {
  return user.userId || '';
};

// 检查是否达到最大选择数量
const checkMaxSelection = (): boolean => {
  if (props.max > 0 && currentSelectedUsers.value.length >= props.max) {
    if (!hasShownMaxWarning.value) {
      ElMessage.warning(`最多只能选择 ${props.max} 个用户`);
      emit('max-exceed', currentSelectedUsers.value.length, props.max);
      hasShownMaxWarning.value = true;
      
      // 3秒后重置警告状态
      setTimeout(() => {
        hasShownMaxWarning.value = false;
      }, 3000);
    }
    return false;
  }
  return true;
};

// 组件挂载时初始化
onMounted(async () => {
  await updateSelectedUsers(props.modelValue);
  initialized.value = true;
});

// 监听 modelValue 变化，支持数据异步加载
watch(() => props.modelValue, async (newValue) => {
  console.log('📍 [WATCH] props.modelValue 变化:', newValue);
  console.log('📍 [WATCH] 组件是否已初始化:', initialized.value);
  console.log('📍 [WATCH] 是否为内部更新:', internalUpdate.value);

  // 只在组件初始化完成后才响应外部数据变化
  if (!initialized.value) {
    console.log('📍 [WATCH] 组件未初始化，跳过');
    return;
  }

  // 避免循环更新（内部更新不触发监听）
  if (!internalUpdate.value) {
    console.log('📍 [WATCH] 外部数据变化，开始更新选中用户');
    await updateSelectedUsers(newValue);
  } else {
    console.log('📍 [WATCH] 内部更新，跳过');
  }
}, { deep: true });

// 监听 modelValue 变化，更新选中用户
watch(userList, (newUserList) => {
  if (!userTableRef.value) return;
  
  nextTick(() => {
    if (props.multiple) {
      // 多选模式：重新设置选中状态
      const usersToSelect = newUserList.filter(user => 
        currentSelectedUsers.value.some(selected => selected.userId === user.userId)
      );
      if (usersToSelect.length > 0) {
        userTableRef.value.setCheckboxRow(usersToSelect, true);
      }
    } else {
      // 单选模式翻页时重新设置选中状态
      if (currentSelectedUser.value && userTableRef.value) {
        // 检查当前选中的用户是否在新页面中
        const userInCurrentPage = newUserList.find(user => 
          user.userId === currentSelectedUser.value?.userId
        );
        if (userInCurrentPage) {
          userTableRef.value.setRadioRow(userInCurrentPage);
        }
      }
    }
  });
}, { deep: true });

// 根据 modelValue 更新选中用户 - 只在外部值变化时调用（如修改表单时）
const updateSelectedUsers = async (value: string | string[]) => {
	
  if (!value || (Array.isArray(value) && value.length === 0)) {
    selectedUsers.value = [];
    return;
  }
  try {
    const userIds = props.multiple 
      ? (Array.isArray(value) ? value : value.split(','))
      : [value as string];

    
    if (userIds.length === 0) {
      selectedUsers.value = [];
      return;
    }

    // 只有在修改表单时，才需要调用API获取用户信息来显示
    const response = await listUserByIds(userIds);
    
    const users = response.rows || response.data || [];
    selectedUsers.value = users;
    
    if (!props.multiple && users.length > 0) {
      currentSelectedUser.value = users[0];
    }
  } catch (error) {
    console.error('更新选中用户失败:', error);
    selectedUsers.value = [];
    
    if (!props.multiple) {
      currentSelectedUser.value = null;
    }
  }
};

// 根据用户ID列表获取用户信息 - 只在修改表单时调用
const listUserByIds = async (userIds: string[]) => {
  if (props.url === '/system/user/selectUsers') {
    const { selectUsers } = await import('#/api/system/user');
    const response = await selectUsers({
      userIds: userIds.join(','),
      pageNum: 1,
      pageSize: userIds.length
    });
    return response;
  } else {
    const { requestClient } = await import('#/api/request');
    const response = await requestClient.get(props.url, {
      params: {
        userIds: userIds.join(','),
        pageNum: 1,
        pageSize: userIds.length
      }
    });
    return response;
  }
};

// 打开抽屉
const openDrawer = async () => {
  if (props.disabled) return;
  
  drawerVisible.value = true;
  hasShownMaxWarning.value = false; // 重置警告状态
  
  if (props.multiple) {
    currentSelectedUsers.value = [...selectedUsers.value];
  } else {
    // 修复：确保单选模式正确初始化当前选中用户
    currentSelectedUser.value = selectedUsers.value[0] || null;
  }
  
  deptTreeKey.value += 1;
  await getList();
  
  // 确保打开抽屉时选中状态正确设置
  nextTick(() => {
    if (props.multiple && userTableRef.value) {
      const usersToSelect = userList.value.filter(user => 
        currentSelectedUsers.value.some(selected => selected.userId === user.userId)
      );
      if (usersToSelect.length > 0) {
        userTableRef.value.setCheckboxRow(usersToSelect, true);
      }
    } else if (!props.multiple && userTableRef.value && currentSelectedUser.value) {
      // 单选模式设置选中状态
      userTableRef.value.setRadioRow(currentSelectedUser.value);
    }
  });
};

// 单元格点击事件
const handleCellClick: VxeTableEvents.CellClick<User> = () => {
  console.log('单元格点击事件');
};

// 单选变化事件
const handleRadioChange: VxeTableEvents.RadioChange<User> = ({ row }) => {
  currentSelectedUser.value = row;
  console.log('单选事件', row);
  
  emit('row-change', row);
};

// 多选全选事件
const handleCheckboxAll: VxeTableEvents.CheckboxAll<User> = ({ checked }) => {
  if (checked) {
    const allRecords = userTableRef.value?.getCheckboxRecords() || [];
    
    // 检查是否超过最大限制
    if (props.max > 0) {
      const currentCount = currentSelectedUsers.value.length;
      const newSelectionsCount = allRecords.filter(record => 
        !currentSelectedUsers.value.some(existing => existing.userId === record.userId)
      ).length;
      
      if (currentCount + newSelectionsCount > props.max) {
        ElMessage.warning(`最多只能选择 ${props.max} 个用户`);
        userTableRef.value?.clearCheckboxRow();
        return;
      }
    }
    
    // 添加当前页所有记录到选中列表（去重）
    const newSelections = allRecords.filter(record => 
      !currentSelectedUsers.value.some(existing => existing.userId === record.userId)
    );
    
    currentSelectedUsers.value = [...currentSelectedUsers.value, ...newSelections];
    emit('row-change', currentSelectedUsers.value);
  } else {
    // 取消全选时，只移除当前页的记录
    const currentPageUserIds = userList.value.map(user => user.userId);
    currentSelectedUsers.value = currentSelectedUsers.value.filter(user => 
      !currentPageUserIds.includes(user.userId)
    );
    emit('row-change', currentSelectedUsers.value);
  }
};

// 多选变化事件
const handleCheckboxChange: VxeTableEvents.CheckboxChange<User> = ({ row, checked }) => {
  if (props.multiple && props.max > 0 && checked) {
    // 只有在勾选操作且有限制时才检查
    if (!checkMaxSelection()) {
      // 如果超过限制，取消这次勾选操作
      nextTick(() => {
        if (userTableRef.value) {
          userTableRef.value.setCheckboxRow([row], false);
        }
      });
      return;
    }
  }
  
  // 修复：手动更新选中状态，而不是依赖 updateCurrentSelection
  if (checked) {
    // 添加选中
    if (!currentSelectedUsers.value.some(user => user.userId === row.userId)) {
      currentSelectedUsers.value = [...currentSelectedUsers.value, row];
    }
  } else {
    // 移除取消选中
    currentSelectedUsers.value = currentSelectedUsers.value.filter(user => user.userId !== row.userId);
  }
  
  emit('row-change', currentSelectedUsers.value);
};

// 更新当前选择
const updateCurrentSelection = () => {
  if (!userTableRef.value) return;
  
  if (props.multiple) {
    // 修复：获取当前页的选中记录，并与之前选中的记录合并
    const currentPageSelectedRecords = userTableRef.value.getCheckboxRecords();
    
    // 找出当前页新选中的记录（不在 currentSelectedUsers 中的）
    const newlySelected = currentPageSelectedRecords.filter(record => 
      !currentSelectedUsers.value.some(existing => existing.userId === record.userId)
    );
    
    // 找出当前页取消选中的记录（在当前页未选中但在 currentSelectedUsers 中的）
    const deselected = currentSelectedUsers.value.filter(existing => 
      !currentPageSelectedRecords.some(record => record.userId === existing.userId) &&
      userList.value.some(record => record.userId === existing.userId) // 确保是当前页的记录
    );
    
    // 更新选中记录：添加新选中的，移除在当前页取消选中的
    const updatedSelection = [
      ...currentSelectedUsers.value.filter(user => 
        !deselected.some(d => d.userId === user.userId)
      ),
      ...newlySelected
    ];
    
    currentSelectedUsers.value = updatedSelection;
    emit('row-change', currentSelectedUsers.value);
  } else {
    const selectedRecord = userTableRef.value.getRadioRecord();
    currentSelectedUser.value = selectedRecord;
    emit('row-change', selectedRecord);
  }
};

// 部门选择处理
const handleDeptSelected = (deptData: any) => {
  queryParams.value.deptId = deptData.deptId;
  handleQuery();
};

// 部门变化处理
const handleDeptChange = (deptId: string) => {
  queryParams.value.deptId = deptId;
  handleQuery();
};

// 获取用户列表
const getList = async () => {
  loading.value = true;
  try {
    let response;
    
    if (props.url === '/system/user/selectUsers') {
      const { selectUsers } = await import('#/api/system/user');
      response = await selectUsers(queryParams.value);
    } else {
      const { requestClient } = await import('#/api/request');
      response = await requestClient.get(props.url, {
        params: queryParams.value
      });
    }
    
    userList.value = response.rows || [];
    total.value = response.total || 0;
    
    // 数据加载后重新设置选中状态
    nextTick(() => {
      if (!userTableRef.value) return;
      
      if (props.multiple) {
        const usersToSelect = userList.value.filter(user => 
          currentSelectedUsers.value.some(selected => selected.userId === user.userId)
        );
        if (usersToSelect.length > 0) {
          userTableRef.value.setCheckboxRow(usersToSelect, true);
        }
      } else {
        // 修复：单选模式设置选中状态
        if (currentSelectedUser.value) {
          const userInCurrentPage = userList.value.find(user => 
            user.userId === currentSelectedUser.value?.userId
          );
          if (userInCurrentPage) {
            userTableRef.value.setRadioRow(userInCurrentPage);
          }
        }
      }
    });
  } catch (error) {
    console.error('获取用户列表失败:', error);
    ElMessage.error('获取用户列表失败');
    userList.value = [];
    total.value = 0;
  } finally {
    loading.value = false;
  }
};

// 搜索
const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
};

// 重置搜索
const resetQuery = () => {
  queryParams.value = {
    pageNum: 1,
    pageSize: 10,
    userName: '',
    nickName: '',
    phonenumber: '',
    deptId: queryParams.value.deptId
  };
  handleQuery();
};

// 分页变化
const handlePageChange = ({ currentPage, pageSize }: { currentPage: number; pageSize: number }) => {
  queryParams.value.pageNum = currentPage;
  queryParams.value.pageSize = pageSize;
  getList();
};

// 清除单选选择
const clearRadioSelection = () => {
  if (!userTableRef.value || props.multiple) return;
  
  currentSelectedUser.value = null;
  userTableRef.value.clearRadioRow();
  emit('row-change', null);
};

// 确认选择 - 关键修复：直接使用行数据，不请求后台
const confirmSelection = () => {
  internalUpdate.value = true; // 标记为内部更新，避免触发watch
  
  if (props.multiple) {
    const values = currentSelectedUsers.value.map(user => getUserValue(user));
    emit('update:modelValue', values);
    emit('change', values);
    
    // 直接使用当前选中的行数据更新selectedUsers，不请求后台
    selectedUsers.value = [...currentSelectedUsers.value];
    
    emit('row-change', currentSelectedUsers.value);
  } else {
    if (currentSelectedUser.value) {
      const user = currentSelectedUser.value;
      const value = getUserValue(user);
      emit('update:modelValue', value);
      emit('change', value);
      
      // 直接使用当前选中的行数据更新selectedUsers，不请求后台
      selectedUsers.value = [user];
      
      emit('row-change', user);
    } else {
      emit('update:modelValue', '');
      emit('change', '');
      selectedUsers.value = [];
      emit('row-change', null);
    }
  }
  
  // 重置内部更新标记
  nextTick(() => {
    internalUpdate.value = false;
  });
  
  drawerVisible.value = false;
  ElMessage.success('选择成功');
};

// 移除用户（多选）
const removeUser = (index: number) => {
  if (props.disabled) return;
  
  internalUpdate.value = true; // 标记为内部更新
  
  const removedUser = selectedUsers.value[index];
  selectedUsers.value.splice(index, 1);
  const values = selectedUsers.value.map(user => getUserValue(user));
  emit('update:modelValue', values);
  emit('change', values);
  emit('row-change', selectedUsers.value);
  
  nextTick(() => {
    internalUpdate.value = false;
  });
};

// 清空选择
const clearSelection = () => {
  if (props.disabled) return;
  
  internalUpdate.value = true; // 标记为内部更新
  
  selectedUsers.value = [];
  emit('update:modelValue', '');
  emit('change', '');
  emit('row-change', null);
  
  nextTick(() => {
    internalUpdate.value = false;
  });
};

// 清空所有（多选）
const clearAll = () => {
  if (props.disabled) return;
  
  internalUpdate.value = true; // 标记为内部更新
  
  selectedUsers.value = [];
  emit('update:modelValue', []);
  emit('change', []);
  emit('row-change', []);
  
  nextTick(() => {
    internalUpdate.value = false;
  });
};

// 从已选用户记录中移除单个用户
const removeSelectedUser = (user: User) => {
  const index = currentSelectedUsers.value.findIndex(u => u.userId === user.userId);
  if (index !== -1) {
    currentSelectedUsers.value.splice(index, 1);
    
    // 同时更新表格的选中状态
    if (userTableRef.value) {
      userTableRef.value.setCheckboxRow([user], false);
    }
    
    emit('row-change', currentSelectedUsers.value);
  }
};

// 清空所有已选用户
const clearAllSelected = () => {
  currentSelectedUsers.value = [];
  
  // 同时更新表格的选中状态
  if (userTableRef.value) {
    userTableRef.value.clearCheckboxRow();
  }
  
  emit('row-change', []);
};
</script>

<style scoped>
.user-select-drawer {
  width: 100%;
  display: block; /* 🔑 确保组件独占一行 */
  box-sizing: border-box; /* 🔑 确保 padding 不会撑破宽度 */
}

.single-select {
  width: 100%;
  box-sizing: border-box;
}

.multiple-select {
  width: 100%;
  display: block; /* 🔑 确保多选容器独占一行 */
  box-sizing: border-box;
}

.tags-container {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 8px;
  padding: 1px 11px;
  border: 1.5px solid var(--el-border-color);
  border-radius: var(--el-border-radius-base);
  min-height: 40px;
  background-color: var(--el-fill-color-blank);
  transition: border-color 0.2s cubic-bezier(0.645, 0.045, 0.355, 1);
  width: 100%; /* 🔑 确保标签容器占满宽度 */
  box-sizing: border-box; /* 🔑 确保 padding 不会撑破宽度 */
}

.tags-container:hover {
  border-color: var(--el-border-color-hover);
}

.tags-container.is-disabled {
  background-color: var(--el-disabled-bg-color);
  border-color: var(--el-disabled-border-color);
  cursor: not-allowed;
}

.tags-container.is-disabled .placeholder-text {
  color: var(--el-text-color-placeholder);
}

.tags-content {
  flex: 1;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px;
  min-height: 32px;
  padding: 3px 0;
}

.placeholder-text {
  color: var(--el-text-color-placeholder);
  font-size: 14px;
  line-height: 1;
}

.buttons-container {
  display: flex;
  align-items: center;
  gap: 5px; /* 按钮间距5px */
  flex-shrink: 0;
  padding: 4px 0;
}

.user-tag {
  margin: 0;
}

.add-button,
.clear-button {
  margin: 0;
}

.user-select-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow-x: hidden; /* 防止水平滚动条 */
}

.dept-tree-panel {
  height: 100%;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  display: flex;
  flex-direction: column;
}

.panel-title {
  margin: 0;
  padding: 12px;
  background: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
  font-size: 14px;
  font-weight: 600;
}

.tree-container {
  flex: 1;
  overflow: auto;
  padding: 8px;
}

.user-list-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow-x: hidden; /* 防止水平滚动条 */
}

.search-form {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e4e7ed;
  gap: 12px;
}

.search-form .button-group {
  margin-left: auto;
  display: flex;
  gap: 8px;
}

.table-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow-x: hidden; /* 防止水平滚动条 */
}

.drawer-footer {
  display: flex;
  justify-content: center;
  gap: 12px;
  padding-bottom: 15px;
  padding-top: 5px;
}

/* 已选用户记录面板样式 */
.selected-users-panel {
  /* margin-top: 16px; */
  margin-left: 8px;
  margin-right: 8px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
 /* background-color: #fff; */
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 5px;
}

.panel-title {
  font-size: 14px;
  font-weight: 600;
  color: #606266;
  margin: 0;
  padding: 0;
  background: none;
  border: none;
}

.selected-tags-container {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  max-height: 120px;
  padding-left: 5px;
  padding-bottom: 5px;
  overflow-y: auto;
}

.selected-user-tag {
  margin: 0;
}

:deep(.el-input__suffix) {
  cursor: pointer;
}

:deep(.vxe-table) {
  flex: 1;
}

/* 调整 aa-dept-tree 组件在抽屉中的样式 */
:deep(.tree-box) {
  padding: 0;
  height: 100%;
}

:deep(.tree-panel) {
  height: 100%;
  border: none;
  box-shadow: none;
}

:deep(.el-card__header) {
  display: none; /* 隐藏 aa-dept-tree 的标题，因为我们已经有面板标题 */
}

:deep(.el-card__body) {
  height: 100%;
  padding: 0 !important;
}

/* 调整 vxe-button 在表头中的样式 */
:deep(.vxe-button--text) {
  padding: 0 8px;
}

/* 防止表格产生水平滚动条 */
:deep(.vxe-table--render-wrapper) {
  overflow-x: hidden !important;
}

:deep(.vxe-table--body-wrapper) {
  overflow-x: hidden !important;
}

/* 确保表格列不会溢出 */
:deep(.vxe-table--body) {
  min-width: auto !important;
}


/* 确保抽屉内容不会产生水平滚动 */
:deep(.vxe-drawer--wrapper) {
  overflow-x: hidden;
}

:deep(.vxe-drawer--body) {
  overflow-x: hidden;
}


/* 调整搜索表单的响应式布局 */
@media (max-width: 1200px) {
  .search-form {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-form .button-group {
    margin-left: 0;
    justify-content: flex-end;
    margin-top: 8px;
  }
  
  .search-form .el-form-item {
    margin-bottom: 8px;
  }
}
</style>