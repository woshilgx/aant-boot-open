<template>
  <Page auto-content-height>
    <el-card shadow="never">
      <aa-panel :maxHeight="'220px'" :minHeight="'50px'" button-size="small">
        <template #default>
          <el-form :model="queryParams" ref="queryForm" :inline="true">
            <el-form-item label="登录地址" prop="ipaddr">
              <el-input
                v-model="queryParams.ipaddr"
                placeholder="请输入登录地址"
                clearable
                style="width: 240px;"
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="用户名称" prop="userName">
              <el-input
                v-model="queryParams.userName"
                placeholder="请输入用户名称"
                clearable
                style="width: 240px;"
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <aa-dict-select 
                v-model="queryParams.status" 
                dictType="sys_common_status" 
                placeholder="登录状态"
                :selectStyle="{ width: '240px' }"
              ></aa-dict-select>
            </el-form-item>
            <el-form-item label="登录时间">
              <aa-datetimerange v-model="queryParams.loginTimeBetween"></aa-datetimerange>
            </el-form-item>
          </el-form>
        </template>
        
        <!-- 查询按钮放入 btn 插槽 -->
        <template #btn>
          <el-button type="primary" :icon="Search" @click="handleQuery">
            搜索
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
                :icon="Lock"
                plain
                :disabled="multiple"
                @click="handleBatchBlock"
                v-access:code="['sys:ipBlacklist:add']"
              >拉黑</el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button
                type="danger"
                :icon="Delete"
                plain
                :disabled="multiple"
                @click="handleDelete"
                v-access:code="['monitor:logininfor:remove']"
              >删除</el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button
                type="danger"
                :icon="Delete"
                plain
                @click="handleClean"
                v-access:code="['monitor:logininfor:remove']"
              >清空</el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button
                type="warning"
                :icon="Download"
                plain
                @click="handleExport"
                v-access:code="['system:logininfor:export']"
              >导出</el-button>
            </el-col>
          </el-row>
        </template>
      </vxe-toolbar>
       
      <div class="table-wrapper">
        <vxe-table
          ref="logininforTable"  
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
          :data="list"
          :sort-config="{trigger: 'cell',orders: ['desc', 'asc', null],remote:true}"
          @checkbox-all="selectAllEvent"
          @checkbox-change="handleSelectionChange"
          @cell-click="cellClickEvent"
          @sort-change="sortChangeEvent">
            <vxe-column type="checkbox" width="40" />
            <vxe-column type="seq" title="序号" width="60" />
            <vxe-column field="infoId" title="访问编号" />
            <vxe-column field="userName" title="用户名称" sortable />
            <vxe-column field="ipaddr" title="登录地址" width="130" show-overflow />
            <vxe-column field="loginLocation" title="登录地点" />
            <vxe-column field="browser" title="浏览器" />
            <vxe-column field="os" title="操作系统" />
            <vxe-column field="status" title="登录状态" sortable>
              <template #default="{ row }">
                <aa-dict-view 
                  :value="row.status" 
                  dictType="sys_common_status" 
                  :tag-type="row.status === '0' ? 'success' : 'danger'"
                ></aa-dict-view>
              </template>
            </vxe-column>
            <vxe-column field="msg" title="操作信息" />
            <vxe-column field="loginTime" title="登录日期" width="180" sortable>
              <template #default="{ row }">
                {{ parseTime(row.loginTime) }}
              </template>
            </vxe-column>
            <vxe-column title="操作" align="center" width="100" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="danger"
                  plain
                  @click="handleBlock(row)"
                  v-access:code="['sys:ipBlacklist:add']"
                >拉黑</el-button>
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
import { ref, reactive, onMounted } from 'vue'
import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
import { Page } from '@vben/common-ui';
import { Search, Refresh as ElRefresh, Delete, Download, Lock } from '@element-plus/icons-vue';

import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table';

// 工具函数
import { DownloadUtil } from '#/utils/downloadUtil'
import { parseTime } from '#/utils/dateUtil'
// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight();

// 导入登录日志API
import {
  listLogininfor,
  delLogininfor,
  cleanLogininfor,
  exportLogininfor
} from '#/api/monitor/logininfor';

import { SystemLogininforApiModel } from '#/api/monitor/logininfor';

// 导入IP黑名单API
import { blockByIp, batchBlockByIp } from '#/api/system/ipBlacklist/index';

// 状态管理
const loading = ref(true)
const total = ref(0)
const list = ref<SystemLogininforApiModel.SysLogininfor[]>([])
const ids = ref<string[]>([])
const multiple = ref(true)

// 表单引用
const queryForm = ref<InstanceType<typeof ElForm>>()

// 查询参数初始化
const INIT_QUERY_PARAMS = SystemLogininforApiModel.createLogininforQuery();
const queryParams = reactive<SystemLogininforApiModel.SysLogininforQuery>({ ...INIT_QUERY_PARAMS });

// 重置按钮操作
const resetQuery = () => {
  Object.assign(queryParams, INIT_QUERY_PARAMS);
  if (queryForm.value) {
    queryForm.value.resetFields()
  }
  handleQuery()
}

////////////////////////////////////////table///开始///////////////////////////////////////

const logininforTable = ref<VxeTableInstance>(); // 初始化表格引用
const toolbarRef = ref<VxeToolbarInstance>()

// 完善 rowConfig 的类型声明
const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'infoId', // 推荐添加唯一键字段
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
  if (!logininforTable.value) return [];
  
  const selectRecords = logininforTable.value.getCheckboxRecords();
  ids.value = selectRecords.map(item => item.infoId); 
  multiple.value = !selectRecords.length;
  return selectRecords;
};

// 分页控件触发事件
const handlePageChange = ({ currentPage, pageSize }: { currentPage: number; pageSize: number }) => {
  queryParams.pageNum = currentPage;
  queryParams.pageSize = pageSize;
  getList();
};

const cellClickEvent: VxeTableEvents.CellClick<SystemLogininforApiModel.SysLogininfor> = ({ row, column }) => {
  // 可以添加单元格点击处理逻辑
}

// 排序事件
const sortChangeEvent = ({ property, order }: { property: string; order: 'asc' | 'desc' | null }) => {
  queryParams.orderByColumn = property;
  queryParams.isAscDesc = order === 'asc' ? 'asc' : 'desc';
  getList();
};

////////////////////////////////////////table////结束//////////////////////////////////////

// 查询登录日志列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    // 处理时间范围参数
   //  if (params.loginTimeBetween && params.loginTimeBetween.length === 2) {
	  // alert(params.loginTimeBetween);
   //    params.beginTime = params.loginTimeBetween[0];
   //    params.endTime = params.loginTimeBetween[1];
   //  }
    
    const response = await listLogininfor(params)
    list.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    console.error('获取登录日志列表失败:', error)
    ElMessage.error('获取登录日志列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索按钮操作
const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

// 删除按钮操作
const handleDelete = async (row?: SystemLogininforApiModel.SysLogininfor) => {
  const infoIds = row?.infoId || ids.value
  
  try {
    await ElMessageBox.confirm('是否确认删除选中的登录日志?', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await delLogininfor(infoIds)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

// 清空按钮操作
const handleClean = async () => {
  try {
    await ElMessageBox.confirm('是否确认清空所有登录日志数据项?', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await cleanLogininfor()
    ElMessage.success('清空成功')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

// 拉黑操作（单条）
const handleBlock = async (row: SystemLogininforApiModel.SysLogininfor) => {
  if (!row.ipaddr) {
    ElMessage.warning('该记录无IP地址')
    return
  }
  try {
    const { value: reason } = await ElMessageBox.prompt(
      `确认将IP ${row.ipaddr} 加入黑名单？`,
      '拉黑IP',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPlaceholder: '请输入拉黑原因',
        inputValidator: (value) => {
          if (!value || !value.trim()) {
            return '拉黑原因不能为空'
          }
          return true
        }
      }
    )
    await blockByIp(row.ipaddr, reason)
    ElMessage.success('拉黑成功')
  } catch (error) {
    // 用户取消操作
  }
}

// 批量拉黑操作
const handleBatchBlock = async () => {
  const selectRecords = logininforTable.value?.getCheckboxRecords() || []
  if (!selectRecords.length) {
    ElMessage.warning('请选择要拉黑的记录')
    return
  }
  // 提取去重的IP地址
  const ipSet = new Set<string>()
  selectRecords.forEach(item => {
    if (item.ipaddr) {
      ipSet.add(item.ipaddr)
    }
  })
  if (!ipSet.size) {
    ElMessage.warning('选中记录无有效IP地址')
    return
  }
  try {
    const { value: reason } = await ElMessageBox.prompt(
      `确认将选中的 ${ipSet.size} 个IP加入黑名单？`,
      '批量拉黑',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPlaceholder: '请输入拉黑原因',
        inputValidator: (value) => {
          if (!value || !value.trim()) {
            return '拉黑原因不能为空'
          }
          return true
        }
      }
    )
    await batchBlockByIp(Array.from(ipSet), reason)
    ElMessage.success('批量拉黑成功')
  } catch (error) {
    // 用户取消操作
  }
}

// 导出按钮操作
const handleExport = async () => {
  try {
    loading.value = true;
    const params = { ...queryParams }
    // 处理时间范围参数
    if (params.loginTimeBetween && params.loginTimeBetween.length === 2) {
      params.beginTime = params.loginTimeBetween[0];
      params.endTime = params.loginTimeBetween[1];
    }
    
    const response = await exportLogininfor(params);
    
    // 使用 DownloadUtil 处理导出
    const filename = `登录日志_${new Date().getTime()}`;
    await DownloadUtil.downloadExcelResponse(response, filename);
    
    ElMessage.success('导出成功');
  } catch (error) {
    console.error('导出失败:', error);
    ElMessage.error('导出失败');
  } finally {
    loading.value = false;
  }
}

// 初始化
onMounted(() => {
  getList()
  
  const $table = logininforTable.value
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