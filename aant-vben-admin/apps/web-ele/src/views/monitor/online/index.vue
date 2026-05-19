<template>
  <Page auto-content-height>
    <el-card shadow="never">
      <aa-panel :maxHeight="'220px'" :minHeight="'60px'" button-size="small">
        <template #default>
          <el-form :model="queryParams" ref="queryForm" :inline="true">
            <el-form-item label="登录地址" prop="ipaddr">
              <el-input 
                v-model="queryParams.ipaddr" 
                placeholder="请输入登录地址" 
                clearable 
                style="width: 240px"
                @keyup.enter="handleQuery" 
              />
            </el-form-item>
            <el-form-item label="登录账号" prop="userName">
              <el-input 
                v-model="queryParams.userName" 
                placeholder="请输入登录账号" 
                clearable 
                style="width: 240px"
                @keyup.enter="handleQuery" 
              />
            </el-form-item>
          </el-form>
        </template>
        
        <!-- 查询按钮放入 btn 插槽 -->
        <template #btn>
          <el-button type="primary" :icon="Search" @click="handleQuery">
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
              <el-button 
                type="danger" 
                :icon="Delete" 
                plain 
                :disabled="multiple"
                @click="handleForceLogout" 
                v-access:code="['monitor:online:forceLogout']"
              >
                批量强退
              </el-button>
            </el-col>
          </el-row>
        </template>
      </vxe-toolbar>
       
      <div class="table-wrapper">
        <vxe-table
          ref="onlineTable"  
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
          :data="onlineList"
          :sort-config="{trigger: 'cell',orders: ['desc', 'asc', null],remote:true}"
          @checkbox-all="selectAllEvent"
          @checkbox-change="handleSelectionChange"
          @cell-click="cellClickEvent"
          @sort-change="sortChangeEvent">
            <vxe-column type="checkbox" width="40" />
            <vxe-column type="seq" title="序号" width="60" />
            <vxe-column field="tokenId" title="会话编号" :show-overflow-tooltip="true" />
            <vxe-column field="userName" title="登录账号" :show-overflow-tooltip="true" />
            <vxe-column field="deptName" title="部门名称" />
            <vxe-column field="ipaddr" title="主机" :show-overflow-tooltip="true" />
            <vxe-column field="loginLocation" title="登录地点" />
            <vxe-column field="browser" title="浏览器" />
            <vxe-column field="os" title="操作系统" />
            <vxe-column field="loginTime" title="登录时间" sortable>
              <template #default="{ row }">
                <span>{{ parseTime(row.loginTime) }}</span>
              </template>
            </vxe-column>
            <vxe-column title="操作" align="center" width="120" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="danger"
                  plain
                  @click="handleForceLogout(row)"
                  v-access:code="['monitor:online:forceLogout']"
                >强退</el-button>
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
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
import { Page } from '@vben/common-ui';
import { Search, Refresh as ElRefresh, Delete } from '@element-plus/icons-vue';

import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table';

// 工具函数
import { parseTime } from '#/utils/dateUtil'

// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight();

// 导入在线用户API
import {
  pageOnline,
  forceLogout
} from '#/api/monitor/online';

import { SystemOnlineApiModel } from '#/api/monitor/online';

// 状态管理
const loading = ref(true)
const total = ref(0)
const onlineList = ref<SystemOnlineApiModel.SysUserOnline[]>([])
const tokenIds = ref<string[]>([])
const multiple = ref(true)

// 表单引用
const queryForm = ref<InstanceType<typeof ElForm>>()

// 查询参数初始化
const INIT_QUERY_PARAMS = SystemOnlineApiModel.createOnlineQuery();
const queryParams = reactive<SystemOnlineApiModel.SysUserOnlineQuery>({ ...INIT_QUERY_PARAMS });

////////////////////////////////////////table///开始///////////////////////////////////////

const onlineTable = ref<VxeTableInstance>(); // 初始化表格引用
const toolbarRef = ref<VxeToolbarInstance>()

// 完善 rowConfig 的类型声明
const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'tokenId', // 推荐添加唯一键字段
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
  if (!onlineTable.value) return [];
  
  const selectRecords = onlineTable.value.getCheckboxRecords();
  tokenIds.value = selectRecords.map(item => item.tokenId); 
  multiple.value = !selectRecords.length;
  return selectRecords;
};

// 分页控件触发事件
const handlePageChange = ({ currentPage, pageSize }: { currentPage: number; pageSize: number }) => {
  queryParams.pageNum = currentPage;
  queryParams.pageSize = pageSize;
  getList();
};

const cellClickEvent: VxeTableEvents.CellClick<SystemOnlineApiModel.SysUserOnline> = ({ row, column }) => {
  // 可以添加单元格点击处理逻辑
}

// 排序事件
const sortChangeEvent = ({ property, order }: { property: string; order: 'asc' | 'desc' | null }) => {
  queryParams.orderByColumn = property;
  queryParams.isAscDesc = order === 'asc' ? 'asc' : 'desc';
  getList();
};

////////////////////////////////////////table////结束//////////////////////////////////////

// 查询在线用户列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    const response = await pageOnline(params)
    onlineList.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    console.error('获取在线用户列表失败:', error)
    ElMessage.error('获取在线用户列表失败')
  } finally {
    loading.value = false
  }
}

// 重置按钮操作
const resetQuery = () => {
  Object.assign(queryParams, INIT_QUERY_PARAMS);
  if (queryForm.value) {
    queryForm.value.resetFields()
  }
  handleQuery()
}

// 搜索按钮操作
const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

// 强退按钮操作
const handleForceLogout = async (row?: SystemOnlineApiModel.SysUserOnline) => {
  const targetTokenIds = row?.tokenId ? [row.tokenId] : tokenIds.value
  
  if (!targetTokenIds.length) {
    ElMessage.warning('请选择要强退的用户')
    return
  }
  
  const userName = row?.userName || '选中的用户'
  
  try {
    await ElMessageBox.confirm(`是否确认强退名称为"${userName}"的数据项?`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 批量强退
    const promises = targetTokenIds.map(tokenId => forceLogout(tokenId))
    await Promise.all(promises)
    
    ElMessage.success('强退成功')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

// 初始化
onMounted(() => {
  getList()
  
  const $table = onlineTable.value
  const $toolbar = toolbarRef.value
  if ($table && $toolbar) {
    $table.connect($toolbar)
  }
})
</script>

<style scoped>
.el-button-group {
  margin-left: 10px;
}
</style>