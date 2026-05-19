<template>
  <Page auto-content-height>
    <el-card shadow="never">
      <aa-panel :maxHeight="'220px'" :minHeight="'50px'" button-size="small">
        <template #default>
          <el-form :model="queryParams" ref="queryForm" :inline="true">
            <el-form-item label="系统模块" prop="title">
              <el-input v-model="queryParams.title" placeholder="请输入系统模块" clearable style="width: 240px"
                @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="操作人员" prop="operName">
              <el-input v-model="queryParams.operName" placeholder="请输入操作人员" clearable style="width: 240px"
                @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="类型" prop="businessType">
              <aa-dict-select v-model="queryParams.businessType" dictType="sys_oper_type" placeholder="操作类型" 
                :selectStyle="{ width: '240px' }"></aa-dict-select>
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <aa-dict-select v-model="queryParams.status" dictType="sys_common_status" placeholder="操作状态" 
                :selectStyle="{ width: '240px' }"></aa-dict-select>
            </el-form-item>
            <el-form-item label="操作时间">
              <aa-datetimerange v-model="queryParams.operTimeBetween"></aa-datetimerange>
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
		<!--
		    等保不允许删除 	
              <el-button type="danger" :icon="Delete" plain :disabled="multiple"
                @click="handleDelete" v-access:code="['monitor:operlog:remove']">
                删除
              </el-button>
            </el-col>
           <el-col :span="1.5">
              <el-button type="danger" :icon="Delete" plain
                @click="handleClean" v-access:code="['monitor:operlog:remove']">
                清空
            </el-button>
	    -->
            </el-col>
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
              <el-button type="warning" :icon="Download" plain
                @click="handleExport" v-access:code="['system:config:export']">
                导出
              </el-button>
            </el-col>
          </el-row>
        </template>
      </vxe-toolbar>
       
      <div class="table-wrapper">
        <vxe-table
          ref="operLogTable"  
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
            <vxe-column field="title" title="系统模块" />
            <vxe-column field="businessType" title="操作类型">
              <template #default="{ row }">
                <aa-dict-view :value="row.businessType" dictType="sys_oper_type"></aa-dict-view>
              </template>
            </vxe-column>
            <vxe-column field="requestMethod" title="请求方式" />
            <vxe-column field="operName" title="操作人员" />
            <vxe-column field="operIp" title="主机" width="130" show-overflow />
            <vxe-column field="operLocation" title="操作地点" />
            <vxe-column field="status" title="操作状态">
              <template #default="{ row }">			
                <aa-dict-view  v-if="row.status === 0" :value="row.status" dictType="sys_common_status" 
                  tag-type="success"></aa-dict-view> 
				<aa-dict-view v-if="row.status === 1" :value="row.status" dictType="sys_common_status"
				    tag-type="danger"></aa-dict-view> 
              </template>
            </vxe-column>
            <vxe-column field="operTime" title="操作日期" width="180" sortable>
              <template #default="{ row }">
                {{ parseTime(row.operTime) }}
              </template>
            </vxe-column>
            <vxe-column title="操作" align="center" width="160" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="info"
                  plain
                  @click="handleView(row)"
                  v-access:code="['monitor:operlog:query']"
                >详细</el-button>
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
    
    <!-- 操作日志详细抽屉 -->
    <vxe-drawer :title="title" v-model="open" :width="drawerWidth" :loading="openLoading" @hide="cancel" resize show-footer esc-closable>
      <template #default>
        <el-form ref="formRef" :model="form" label-width="100px" size="mini" :disabled="true">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="操作模块：">
                {{ form.title }} / <aa-dict-view :value="form.businessType" dictType="sys_oper_type"></aa-dict-view>
              </el-form-item>
              <el-form-item label="登录信息：">
                {{ form.operName }} / {{ form.operIp }} / {{ form.operLocation }}
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="请求地址：">{{ form.operUrl }}</el-form-item>
              <el-form-item label="请求方式：">{{ form.requestMethod }}</el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="操作方法：">{{ form.method }}</el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="请求参数：">
                <el-input type="textarea" :rows="3" v-model="form.operParam" readonly />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="返回参数：">
                <el-input type="textarea" :rows="3" v-model="form.jsonResult" readonly />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="操作状态：">
                <aa-dict-view :value="form.status" dictType="sys_common_status" 
                  :tag-type="form.status === 0 ? 'success' : 'danger'"></aa-dict-view>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="操作时间：">{{ parseTime(form.operTime) }}</el-form-item>
            </el-col>
            <el-col :span="24" v-if="form.status === 1">
              <el-form-item label="异常信息：">
                <el-input type="textarea" :rows="3" v-model="form.errorMsg" readonly />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
      <template #footer>
        <div class="footer-buttons-center">
          <el-button @click="cancel">关 闭</el-button>
        </div>
      </template>
    </vxe-drawer>
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
import { Page } from '@vben/common-ui';
import { Search, Refresh as ElRefresh, Delete, Download, Lock } from '@element-plus/icons-vue';

import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table';

// 工具函数
import { DownloadUtil } from '#/utils/downloadUtil'
import { useDateUtils, parseTime, getRelativeTime } from '#/utils/dateUtil';

// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight();
// 使用响应式 drawer 宽度
import { useResponsiveDrawer } from '#/utils/drawerResponsive' 
const { drawerWidth } = useResponsiveDrawer('700px')

// 导入操作日志API
import {
  listOperLog,
  delOperLog,
  cleanOperLog,
  exportOperLog
} from '#/api/monitor/operlog';

import { SystemOperLogApiModel } from '#/api/monitor/operlog';

// 导入IP黑名单API
import { blockByIp, batchBlockByIp } from '#/api/system/ipBlacklist/index';

// 状态管理
const loading = ref(true)
const open = ref(false)
const openLoading = ref(false)
const total = ref(0)
const list = ref<SystemOperLogApiModel.SysOperLog[]>([])
const ids = ref<string[]>([])
const multiple = ref(true)

// 表单引用
const formRef = ref<InstanceType<typeof ElForm>>()
const queryForm = ref<InstanceType<typeof ElForm>>()

// 表单初始化
const INIT_FORM_DATA = SystemOperLogApiModel.createOperLog();
const form = reactive<SystemOperLogApiModel.SysOperLog>({ ...INIT_FORM_DATA });

// 查询参数初始化
const INIT_QUERY_PARAMS = SystemOperLogApiModel.createOperLogQuery();
const queryParams = reactive<SystemOperLogApiModel.SysOperLogQuery>({ ...INIT_QUERY_PARAMS });

// 标题
const title = ref('操作日志详细')

// 表单重置
const reset = () => {
  // 获取新的初始数据
  const newFormData = SystemOperLogApiModel.createOperLog();
  // 清空现有表单数据
  Object.keys(form).forEach(key => {
    delete form[key];
  });
  // 设置新的表单数据
  Object.assign(form, newFormData);
}

// 重置按钮操作
const resetQuery = () => {
  Object.assign(queryParams, INIT_QUERY_PARAMS);
  if (queryForm.value) {
    queryForm.value.resetFields()
  }
  handleQuery()
}

////////////////////////////////////////table///开始///////////////////////////////////////

const operLogTable = ref<VxeTableInstance>(); // 初始化表格引用
const toolbarRef = ref<VxeToolbarInstance>()

// 完善 rowConfig 的类型声明
const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'operId', // 推荐添加唯一键字段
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
  if (!operLogTable.value) return [];
  
  const selectRecords = operLogTable.value.getCheckboxRecords();
  ids.value = selectRecords.map(item => item.operId); 
  multiple.value = !selectRecords.length;
  return selectRecords;
};

// 分页控件触发事件
const handlePageChange = ({ currentPage, pageSize }: { currentPage: number; pageSize: number }) => {
  queryParams.pageNum = currentPage;
  queryParams.pageSize = pageSize;
  getList();
};

const cellClickEvent: VxeTableEvents.CellClick<SystemOperLogApiModel.SysOperLog> = ({ row, column }) => {
  // 可以添加单元格点击处理逻辑
}

// 排序事件
const sortChangeEvent = ({ property, order }: { property: string; order: 'asc' | 'desc' | null }) => {
  queryParams.orderByColumn = property;
  queryParams.isAscDesc = order === 'asc' ? 'asc' : 'desc';
  getList();
};

////////////////////////////////////////table////结束//////////////////////////////////////

// 查询操作日志列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
	console.log(params)
    const response = await listOperLog(params)
    list.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    console.error('获取操作日志列表失败:', error)
    ElMessage.error('获取操作日志列表失败')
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

// 详细按钮操作
const handleView = (row: SystemOperLogApiModel.SysOperLog) => {
  reset()
  open.value = true
  Object.assign(form, row)
}

// 删除按钮操作
const handleDelete = async (row?: SystemOperLogApiModel.SysOperLog) => {
  const operIds = row?.operId || ids.value
  
  try {
    await ElMessageBox.confirm('是否确认删除选中的操作日志?', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await delOperLog(operIds)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

// 清空按钮操作
const handleClean = async () => {
  try {
    await ElMessageBox.confirm('是否确认清空所有操作日志数据项?', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await cleanOperLog()
    ElMessage.success('清空成功')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

// 导出按钮操作
const handleExport = async () => {
  try {
    openLoading.value = true;
    const response = await exportOperLog(queryParams);

    // 使用 DownloadUtil 处理导出
    const filename = `操作日志_${new Date().getTime()}`;
    await DownloadUtil.downloadExcelResponse(response, filename);

    ElMessage.success('导出成功');
  } catch (error) {
    console.error('导出失败:', error);
    ElMessage.error('导出失败');
  } finally {
    openLoading.value = false;
  }
}

// 拉黑操作（单条）
const handleBlock = async (row: SystemOperLogApiModel.SysOperLog) => {
  if (!row.operIp) {
    ElMessage.warning('该记录无IP地址')
    return
  }
  try {
    const { value: reason } = await ElMessageBox.prompt(
      `确认将IP ${row.operIp} 加入黑名单？`,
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
    await blockByIp(row.operIp, reason)
    ElMessage.success('拉黑成功')
  } catch (error) {
    // 用户取消操作
  }
}

// 批量拉黑操作
const handleBatchBlock = async () => {
  const selectRecords = operLogTable.value?.getCheckboxRecords() || []
  if (!selectRecords.length) {
    ElMessage.warning('请选择要拉黑的记录')
    return
  }
  const ipSet = new Set<string>()
  selectRecords.forEach(item => {
    if (item.operIp) {
      ipSet.add(item.operIp)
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

// 初始化
onMounted(() => {
  getList()
  
  const $table = operLogTable.value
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

.footer-buttons-center {
  text-align: center;
}
</style>