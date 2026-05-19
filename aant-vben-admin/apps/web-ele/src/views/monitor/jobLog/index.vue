<template>
  <div class="job-log-component">
    <aa-panel :maxHeight="'220px'" :minHeight="'50px'" button-size="small">
      <template #default>
        <el-form :model="queryParams" ref="queryForm" :inline="true">
          <el-form-item label="任务名称" prop="jobName">
            <el-input
              v-model="queryParams.jobName"
              placeholder="请输入任务名称"
              clearable
              style="width: 240px"
              @keyup.enter="handleQuery"
            />
          </el-form-item>
          <el-form-item label="任务组名" prop="jobGroup">
            <aa-dict-select
              v-model="queryParams.jobGroup"
              dictType="sys_job_group"
              placeholder="请选择任务组名"
              :selectStyle="{ width: '240px' }"
            ></aa-dict-select>
          </el-form-item>
          <el-form-item label="执行状态" prop="status">
            <aa-dict-select
              v-model="queryParams.status"
              dictType="sys_job_status"
              placeholder="请选择执行状态"
              :selectStyle="{ width: '240px' }"
            ></aa-dict-select>
          </el-form-item>
          <el-form-item label="执行时间">
            <el-date-picker
              v-model="dateRange"
              style="width: 240px"
              value-format="YYYY-MM-DD"
              type="daterange"
              range-separator="-"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
            />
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
              :icon="Delete"
              plain
              :disabled="multiple"
              @click="handleDelete"
              v-access:code="['monitor:job:remove']"
            >
              删除
            </el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="danger"
              :icon="Delete"
              plain
              @click="handleClean"
              v-access:code="['monitor:job:remove']"
            >
              清空
            </el-button>
          </el-col>
<!--          <el-col :span="1.5">
            <el-button
              type="warning"
              :icon="Download"
              plain
              @click="handleExport"
              v-access:code="['monitor:jobLog:export']"
            >
              导出
            </el-button>
          </el-col> -->
        </el-row>
      </template>
    </vxe-toolbar>

    <div class="table-wrapper">
      <vxe-table
        ref="jobLogTable"
        border
        round
        show-overflow
        size="medium"
        auto-resize
        :min-height="`${componentTableHeight}px`"
        :max-height="`${componentTableHeight}px`"
        :loading="loading"
        :row-config="rowConfig"
        :column-config="columnConfig"
        :data="jobLogList"
        :sort-config="{
          trigger: 'cell',
          orders: ['desc', 'asc', null],
          remote: true
        }"
        @checkbox-all="selectAllEvent"
        @checkbox-change="handleSelectionChange"
        @cell-click="cellClickEvent"
        @sort-change="sortChangeEvent"
      >
        <vxe-column type="checkbox" width="40" />
        <vxe-column type="seq" title="序号" width="60" />
        <vxe-column field="jobLogId" title="日志编号" width="100" />
        <vxe-column field="jobName" title="任务名称" sortable />
        <vxe-column field="jobGroup" title="任务组名" sortable>
          <template #default="{ row }">
            <aa-dict-view
              :value="row.jobGroup"
              dictType="sys_job_group"
            ></aa-dict-view>
          </template>
        </vxe-column>
        <vxe-column field="invokeTarget" title="调用目标字符串" width="200" />
        <vxe-column field="jobMessage" title="日志信息" width="200" />
        <vxe-column field="status" title="执行状态" sortable>
          <template #default="{ row }">
            <aa-dict-view
              :value="row.status"
              dictType="sys_job_status"
              :tag-type="row.status === '0' ? 'success' : 'danger'"
            ></aa-dict-view>
          </template>
        </vxe-column>
        <vxe-column field="createTime" title="执行时间" sortable width="180" />
        <vxe-column title="操作" align="center" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              size="small"
              type="info"
              plain
              @click="handleView(row)"
              v-access:code="['monitor:job:query']"
            >
              详细
            </el-button>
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
        :layouts="[
          'PrevPage',
          'JumpNumber',
          'NextPage',
          'FullJump',
          'Sizes',
          'Total'
        ]"
        @page-change="handlePageChange"
      >
      </vxe-pager>
    </div>

    <!-- 日志详情对话框 -->
    <vxe-drawer
      title="调度日志详细"
      v-model="open"
      :width="drawerWidth"
      :loading="openLoading"
      @hide="cancel"
      resize
      show-footer
      esc-closable
    >
      <template #default>
        <el-form
          ref="formRef"
          :model="form"
          label-width="100px"
          size="small"
          :disabled="true"
        >
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="日志序号：">{{ form.jobLogId }}</el-form-item>
              <el-form-item label="任务名称：">{{ form.jobName }}</el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="任务分组：">
                <aa-dict-view
                  :value="form.jobGroup"
                  dictType="sys_job_group"
                ></aa-dict-view>
              </el-form-item>
              <el-form-item label="执行时间：">
			  {{form.createTime}}</el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="调用方法：">{{
                form.invokeTarget
              }}</el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="日志信息：">{{
                form.jobMessage
              }}</el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="执行状态：">
                <aa-dict-view
                  :value="form.status"
                  dictType="sys_job_status"
                  :tag-type="form.status === '0' ? 'success' : 'danger'"
                ></aa-dict-view>
              </el-form-item>
            </el-col>
            <el-col :span="24" v-if="form.status === '1'">
              <el-form-item label="异常信息：">
                <el-input
                  v-model="form.exceptionInfo"
                  type="textarea"
                  :rows="6"
                  readonly
                  placeholder="无异常信息"
                />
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh as ElRefresh, Delete, Download } from '@element-plus/icons-vue'
import type {
  VxeTableInstance,
  VxeTablePropTypes,
  VxeToolbarInstance,
  VxeTableEvents
} from 'vxe-table'
// 工具函数
import { DownloadUtil } from '#/utils/downloadUtil'
// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight'
const componentTableHeight = dynamicTableHeight()
// 使用响应式 drawer 宽度
import { useResponsiveDrawer } from '#/utils/drawerResponsive'
const { drawerWidth } = useResponsiveDrawer('700px')
// 导入任务日志API
import { pageJobLog, getJobLog, delJobLog, cleanJobLog, exportJobLog } from '#/api/monitor/jobLog'
import { SystemJobLogApiModel } from '#/api/monitor/jobLog'

// 状态管理
const loading = ref(true)
const open = ref(false)
const openLoading = ref(false)
const total = ref(0)
const jobLogList = ref<SystemJobLogApiModel.SysJobLog[]>([])
const ids = ref<string[]>([])
const multiple = ref(true)
const dateRange = ref<string[]>([])

// 表单引用
const formRef = ref<InstanceType<typeof ElForm>>()
const queryForm = ref<InstanceType<typeof ElForm>>()

// 表单初始化
const INIT_FORM_DATA = SystemJobLogApiModel.createJobLog()
const form = reactive<SystemJobLogApiModel.SysJobLog>({ ...INIT_FORM_DATA })

// 查询参数初始化
const INIT_QUERY_PARAMS = SystemJobLogApiModel.createJobLogQuery()
const queryParams = reactive<SystemJobLogApiModel.SysJobLogQuery>({
  ...INIT_QUERY_PARAMS
})

// 标题
const title = ref('')

// 格式化时间
const formatTime = (time: Date | string | undefined) => {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}

// 表单重置
const reset = () => {
  // 获取新的初始数据
  const newFormData = SystemJobLogApiModel.createJobLog()
  // 清空现有表单数据
  Object.keys(form).forEach(key => {
    delete form[key]
  })
  // 设置新的表单数据
  Object.assign(form, newFormData)
}

// 重置按钮操作
const resetQuery = () => {
  dateRange.value = []
  Object.assign(queryParams, INIT_QUERY_PARAMS)
  if (queryForm.value) {
    queryForm.value.resetFields()
  }
  handleQuery()
}

////////////////////////////////////////table///开始///////////////////////////////////////
const jobLogTable = ref<VxeTableInstance>() // 初始化表格引用
const toolbarRef = ref<VxeToolbarInstance>()

// 完善 rowConfig 的类型声明
const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'jobLogId', // 推荐添加唯一键字段
  isCurrent: true, // 可选：启用当前行高亮
  isChecked: true // 可选：启用复选框
})

const columnConfig = reactive<VxeTablePropTypes.ColumnConfig>({
  resizable: true
})

// 全选事件
const selectAllEvent = () => {
  getSelectEvent()
}

// 多选框选中数据
const handleSelectionChange = () => {
  getSelectEvent()
}

// 获取选择的行
const getSelectEvent = () => {
  if (!jobLogTable.value) return []
  const selectRecords = jobLogTable.value.getCheckboxRecords()
  ids.value = selectRecords.map(item => item.jobLogId)
  multiple.value = !selectRecords.length
  return selectRecords
}

// 分页控件触发事件
const handlePageChange = ({
  currentPage,
  pageSize
}: {
  currentPage: number
  pageSize: number
}) => {
  queryParams.pageNum = currentPage
  queryParams.pageSize = pageSize
  getList()
}

const cellClickEvent: VxeTableEvents.CellClick<SystemJobLogApiModel.SysJobLog> = ({
  row,
  column
}) => {
  // 可以添加单元格点击处理逻辑
}

// 排序事件
const sortChangeEvent = ({
  property,
  order
}: {
  property: string
  order: 'asc' | 'desc' | null
}) => {
  queryParams.orderByColumn = property
  queryParams.isAscDesc = order === 'asc' ? 'asc' : 'desc'
  getList()
}

////////////////////////////////////////table////结束//////////////////////////////////////

// 查询任务日志列表 - 暴露给父组件调用
const getList = async () => {
  loading.value = true
  try {
    // 处理日期范围查询
    const params = {
      ...queryParams,
      createBetween: dateRange.value.length > 0 ? dateRange.value : undefined
    }
    const response = await pageJobLog(params)
    jobLogList.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    console.error('获取任务日志列表失败:', error)
    ElMessage.error('获取任务日志列表失败')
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

// 查看详情操作
const handleView = async (row: SystemJobLogApiModel.SysJobLog) => {
  reset()
  open.value = true
  openLoading.value = true
  title.value = '查看任务日志'
  const jobLogId = row.jobLogId
  try {
    const response = await getJobLog(jobLogId)
    Object.assign(form, response.data)
  } catch (error) {
    console.error('获取任务日志详情失败:', error)
    ElMessage.error('获取任务日志详情失败')
  } finally {
    openLoading.value = false
  }
}

// 删除按钮操作
const handleDelete = async (row?: SystemJobLogApiModel.SysJobLog) => {
  const jobLogIds = row?.jobLogId || ids.value
  if (!jobLogIds || (Array.isArray(jobLogIds) && jobLogIds.length === 0)) {
    ElMessage.warning('请选择要删除的数据')
    return
  }
  try {
    await ElMessageBox.confirm('是否确认删除选中的任务日志?', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await delJobLog(jobLogIds)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

// 清空按钮操作
const handleClean = async () => {
  try {
    await ElMessageBox.confirm(
      '是否确认清空所有任务日志数据?',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    await cleanJobLog()
    ElMessage.success('清空成功')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

// 导出按钮操作
const handleExport = async () => {
  try {
    openLoading.value = true
    // 处理日期范围查询
    const params = {
      ...queryParams,
      createBetween: dateRange.value.length > 0 ? dateRange.value : undefined
    }
    const response = await exportJobLog(params)
    // 使用 DownloadUtil 处理导出
    const filename = `任务日志数据_${new Date().getTime()}`
    await DownloadUtil.downloadExcelResponse(response, filename)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error(error.message || '导出失败')
  } finally {
    openLoading.value = false
  }
}

// 初始化
onMounted(() => {
  getList()
  const $table = jobLogTable.value
  const $toolbar = toolbarRef.value
  if ($table && $toolbar) {
    $table.connect($toolbar)
  }
})

// 暴露方法给父组件
defineExpose({
  getList
})
</script>

<style scoped>
.job-log-component {
  height: 100%;
}

.el-button-group {
  margin-left: 10px;
}

:deep(.el-textarea .el-textarea__inner) {
  font-family: monospace;
  font-size: 12px;
}

.table-wrapper {
/*  height: calc(100% - 140px); */
}
</style>