<template>
  <Page auto-content-height>
    <el-card shadow="never">
      <aa-panel :maxHeight="'220px'" :minHeight="'60px'" button-size="small">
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
            <el-form-item label="任务状态" prop="status">
              <aa-dict-select 
                v-model="queryParams.status" 
                dictType="sys_job_status" 
                placeholder="请选择任务状态"
                :selectStyle="{ width: '240px' }"
              ></aa-dict-select>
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
              <el-button type="primary" :icon="Plus" plain
                @click="handleAdd" v-access:code="['monitor:job:add']">
                新增
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="success" :icon="Edit" plain
                :disabled="single" @click="handleUpdate" v-access:code="['monitor:job:edit']">
                修改
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="danger" :icon="Delete" plain :disabled="multiple"
                @click="handleDelete" v-access:code="['monitor:job:remove']">
                删除
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="warning" :icon="Download" plain
                @click="handleExport" v-access:code="['monitor:job:export']">
                导出
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="info" :icon="Operation" plain
                @click="handleJobLog" v-access:code="['monitor:job:query']">
                日志
              </el-button>
            </el-col>
          </el-row>
        </template>
      </vxe-toolbar>
       
      <div class="table-wrapper">
        <vxe-table
          ref="jobTable"  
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
          :data="jobList"
          :sort-config="{trigger: 'cell',orders: ['desc', 'asc', null],remote:true}"
          @checkbox-all="selectAllEvent"
          @checkbox-change="handleSelectionChange"
          @cell-click="cellClickEvent"
          @sort-change="sortChangeEvent">
            <vxe-column type="checkbox" width="40" />
            <vxe-column type="seq" title="序号" width="60" />
            <vxe-column field="jobName" title="任务名称" sortable :show-overflow-tooltip="true" />
            <vxe-column field="jobGroup" title="任务组名" sortable>
              <template #default="{ row }">
                <aa-dict-view :value="row.jobGroup" dictType="sys_job_group"></aa-dict-view>
              </template>
            </vxe-column>
            <vxe-column field="invokeTarget" title="调用目标字符串" :show-overflow-tooltip="true" />
            <vxe-column field="cronExpression" title="cron执行表达式" :show-overflow-tooltip="true" />
            <vxe-column field="status" title="状态" sortable>
              <template #default="{ row }">
                <el-switch
                  v-model="row.status"
                  active-value="0"
                  inactive-value="1"
                  @change="handleStatusChange(row)"
                ></el-switch>
              </template>
            </vxe-column>
            <vxe-column title="操作" align="center" width="280" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="primary"
                  plain
                  @click="handleRun(row)"
                  v-access:code="['monitor:job:edit']"
                >执行一次</el-button>
                <el-button
                  size="small"
                  type="info"
                  plain
                  @click="handleView(row)"
                  v-access:code="['monitor:job:query']"
                >详细</el-button>
                <el-button
                  size="small"
                  type="success"
                  plain
                  @click="handleUpdate(row)"
                  v-access:code="['monitor:job:edit']"
                >修改</el-button>
                <el-button
                  size="small"
                  type="danger"
                  plain
                  @click="handleDelete(row)"
                  v-access:code="['monitor:job:remove']"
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
    
    <!-- 新增/修改定时任务对话框 -->
    <vxe-drawer :title="title" v-model="open" :width="drawerWidth" :loading="openLoading" @hide="cancel" resize show-footer esc-closable>
      <template #default>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="140px" :disabled="readonly">
          <el-row justify="start">
            <el-col :span="24">
              <el-form-item label="任务名称" prop="jobName">
                <el-input v-model="form.jobName" placeholder="请输入任务名称" />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="任务分组" prop="jobGroup">
                <aa-dict-select v-model="form.jobGroup" dictType="sys_job_group" placeholder="请选择任务分组" />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item prop="invokeTarget" label="调用方法">
                <el-input v-model="form.invokeTarget" placeholder="请输入调用目标字符串" />
                <div class="el-form-item__help">
                  Bean调用示例：ryTask.ryParams('ry')<br>
                  Class类调用示例：com.ruoyi.quartz.task.RyTask.ryParams('ry')<br>
                  参数说明：支持字符串，布尔类型，长整型，浮点型，整型
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="cron表达式" prop="cronExpression">
                <el-input v-model="form.cronExpression" placeholder="请输入cron执行表达式" />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="是否并发" prop="concurrent">
                <aa-dict-radio v-model="form.concurrent" dictType="sys_job_concurrent"></aa-dict-radio>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="错误策略" prop="misfirePolicy">
                <aa-dict-radio v-model="form.misfirePolicy" dictType="sys_job_misfire_policy"></aa-dict-radio>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="状态">
                <aa-dict-radio v-model="form.status" dictType="sys_job_status"></aa-dict-radio>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="备注">
                <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" show-word-limit maxlength="500"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
      <template #footer>
        <div class="footer-buttons-center">
          <el-button v-if="!readonly" type="primary" @click="submitForm" :loading="openLoading">保 存</el-button>
          <el-button @click="cancel">{{readonly?'关 闭':'取 消'}}</el-button>
        </div>
      </template>
    </vxe-drawer>

    <!-- 任务详细对话框 -->
    <vxe-drawer title="任务详细" v-model="openView" :width="drawerWidth" @hide="closeView" resize show-footer esc-closable>
      <template #default>
        <el-form ref="viewFormRef" :model="form" label-width="140px" size="small" :disabled="true">
          <el-row justify="start">
            <el-col :span="24">
              <el-form-item label="任务编号：">{{ form.jobId }}</el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="任务名称：">{{ form.jobName }}</el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="任务分组：">
                <aa-dict-view :value="form.jobGroup" dictType="sys_job_group"></aa-dict-view>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="创建时间：">{{ parseTime(form.createTime) }}</el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="cron表达式：">{{ form.cronExpression }}</el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="下次执行时间：">{{ parseTime(form.nextValidTime) }}</el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="调用目标方法：">{{ form.invokeTarget }}</el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="任务状态：">
                <aa-dict-view :value="form.status" dictType="sys_job_status"></aa-dict-view>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="是否并发：">
                <aa-dict-view :value="form.concurrent" dictType="sys_job_concurrent"></aa-dict-view>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="执行策略：">
                <aa-dict-view :value="form.misfirePolicy" dictType="sys_job_misfire_policy"></aa-dict-view>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
      <template #footer>
        <div class="footer-buttons-center">
          <el-button @click="closeView">关 闭</el-button>
        </div>
      </template>
    </vxe-drawer>

    <!-- 任务日志抽屉 -->
    <vxe-drawer title="任务执行日志" v-model="logDrawerVisible" :width="logDrawerWidth" resize show-footer esc-closable>
      <template #default>
        <JobLogComponent ref="jobLogComponentRef" />
      </template>
      <template #footer>
        <div class="footer-buttons-center">
          <el-button @click="logDrawerVisible = false">关 闭</el-button>
        </div>
      </template>
    </vxe-drawer>
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
import { Page } from '@vben/common-ui';
import { Search, Refresh as ElRefresh, Plus, Edit, Delete, Download, Operation } from '@element-plus/icons-vue';

import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table';

// 工具函数
import { DownloadUtil } from '#/utils/downloadUtil'
import { parseTime } from '#/utils/dateUtil'

// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight();

// 使用响应式 drawer 宽度
import { useResponsiveDrawer } from '#/utils/drawerResponsive' 
const { drawerWidth } = useResponsiveDrawer('700px')
const { drawerWidth: logDrawerWidth } = useResponsiveDrawer('90%')

// 导入定时任务API
import {
  pageJob,
  getJob,
  delJob,
  addJob,
  updateJob,
  exportJob,
  changeJobStatus,
  runJob
} from '#/api/monitor/job';

import { SystemJobApiModel } from '#/api/monitor/job';

// 导入任务日志组件
import JobLogComponent from '../jobLog/index.vue'

// 状态管理
const loading = ref(true)
const open = ref(false)
const openView = ref(false)
const logDrawerVisible = ref(false)
const openLoading = ref(false)
const readonly = ref(false)
const total = ref(0)
const jobList = ref<SystemJobApiModel.SysJob[]>([])
const ids = ref<string[]>([])
const multiple = ref(true)
const single = ref(true)

// 组件引用
const jobLogComponentRef = ref<InstanceType<typeof JobLogComponent>>()

// 表单引用
const formRef = ref<InstanceType<typeof ElForm>>()
const viewFormRef = ref<InstanceType<typeof ElForm>>()
const queryForm = ref<InstanceType<typeof ElForm>>()

// 表单初始化
const INIT_FORM_DATA = SystemJobApiModel.createJob();
const form = reactive<SystemJobApiModel.SysJob>({ ...INIT_FORM_DATA });

// 查询参数初始化
const INIT_QUERY_PARAMS = SystemJobApiModel.createJobQuery();
const queryParams = reactive<SystemJobApiModel.SysJobQuery>({ ...INIT_QUERY_PARAMS });

// 表单验证规则
const rules = reactive({
  jobName: [
    { required: true, message: '任务名称不能为空', trigger: 'blur' }
  ],
  invokeTarget: [
    { required: true, message: '调用目标字符串不能为空', trigger: 'blur' }
  ],
  cronExpression: [
    { required: true, message: 'cron执行表达式不能为空', trigger: 'blur' }
  ]
})

// 标题
const title = ref('')

// 表单重置
const reset = () => {
  const newFormData = SystemJobApiModel.createJob();
  Object.keys(form).forEach(key => {
    delete form[key];
  });
  Object.assign(form, newFormData);
  if (formRef.value) {
    nextTick(() => {
      formRef.value?.clearValidate();
    });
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

////////////////////////////////////////table///开始///////////////////////////////////////

const jobTable = ref<VxeTableInstance>();
const toolbarRef = ref<VxeToolbarInstance>()

// 完善 rowConfig 的类型声明
const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'jobId',
  isCurrent: true,
  isChecked: true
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
  if (!jobTable.value) return [];
  
  const selectRecords = jobTable.value.getCheckboxRecords();
  ids.value = selectRecords.map(item => item.jobId); 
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

const cellClickEvent: VxeTableEvents.CellClick<SystemJobApiModel.SysJob> = ({ row, column }) => {
  // 可以添加单元格点击处理逻辑
}

// 排序事件
const sortChangeEvent = ({ property, order }: { property: string; order: 'asc' | 'desc' | null }) => {
  queryParams.orderByColumn = property;
  queryParams.isAscDesc = order === 'asc' ? 'asc' : 'desc';
  getList();
};

////////////////////////////////////////table////结束//////////////////////////////////////

// 查询定时任务列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    const response = await pageJob(params)
    jobList.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    console.error('获取定时任务列表失败:', error)
    ElMessage.error('获取定时任务列表失败')
  } finally {
    loading.value = false
  }
}

// 取消按钮
const cancel = () => {
  open.value = false
  reset()
}

// 关闭查看对话框
const closeView = () => {
  openView.value = false
}

// 搜索按钮操作
const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

// 新增按钮操作
const handleAdd = () => {
  reset()
  readonly.value = false
  open.value = true
  title.value = '添加任务'
}

// 查看按钮操作
const handleView = async (row: SystemJobApiModel.SysJob) => {
  reset()
  readonly.value = true
  openView.value = true
  openLoading.value = true
  
  const jobId = row.jobId 
  try {
    const response = await getJob(jobId)
    Object.assign(form, response.data)
  } catch (error) {
    console.error('获取任务详情失败:', error)
    ElMessage.error('获取任务详情失败')
  } finally {
    openLoading.value = false
  }
}

// 修改按钮操作
const handleUpdate = async (row: SystemJobApiModel.SysJob) => {
  reset()
  readonly.value = false
  open.value = true
  title.value = '修改任务'
  openLoading.value = true
  
  const jobId = row.jobId || ids.value[0]
  try {
    const response = await getJob(jobId)
    Object.assign(form, response.data)
  } catch (error) {
    console.error('获取任务详情失败:', error)
    ElMessage.error('获取任务详情失败')
  } finally {
    openLoading.value = false
  }
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return
  
  const valid = await formRef.value.validate()
  if (!valid) return
  
  openLoading.value = true
  try {
    if (form.jobId) {
      await updateJob(form)
      ElMessage.success('修改成功')
    } else {
      await addJob(form)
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

// 删除按钮操作
const handleDelete = async (row?: SystemJobApiModel.SysJob) => {
  const jobIds = ids.value || [row?.jobId]

  try {
    await ElMessageBox.confirm('是否确认删除选中的任务?', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 批量删除
    const promises = jobIds.map(id => delJob(id))
    await Promise.all(promises)
    
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

// 导出按钮操作
const handleExport = async () => {
  try {
    openLoading.value = true;
    const response = await exportJob(queryParams);
    
    const filename = `定时任务数据_${new Date().getTime()}`;
    await DownloadUtil.downloadExcelResponse(response, filename);
    
    ElMessage.success('导出成功');
  } catch (error) {
    console.error('导出失败:', error);
    ElMessage.error(error.message || '导出失败');
  } finally {
    openLoading.value = false;
  }
}

// 任务状态修改
const handleStatusChange = async (row: SystemJobApiModel.SysJob) => {
  const text = row.status === "0" ? "启用" : "停用";
  
  try {
    await ElMessageBox.confirm(`确认要"${text}""${row.jobName}"任务吗?`, "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    })
    
    await changeJobStatus({
      jobId: row.jobId,
      status: row.status
    })
    
    ElMessage.success(`${text}成功`)
  } catch (error) {
    // 用户取消操作，恢复原状态
    row.status = row.status === "0" ? "1" : "0";
  }
}

// 立即执行一次
const handleRun = async (row: SystemJobApiModel.SysJob) => {
  try {
    await ElMessageBox.confirm(`确认要立即执行一次"${row.jobName}"任务吗?`, "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    })
    
    await runJob({
      jobId: row.jobId,
      jobGroup: row.jobGroup
    })
    
    ElMessage.success("执行成功")
  } catch (error) {
    // 用户取消操作
  }
}

// 任务日志列表查询
const handleJobLog = () => {
  logDrawerVisible.value = true
  // 如果需要在打开时刷新日志数据，可以调用组件的方法
  nextTick(() => {
    if (jobLogComponentRef.value) {
      jobLogComponentRef.value.getList()
    }
  })
}

// 初始化
onMounted(() => {
  getList()
  
  const $table = jobTable.value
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

.el-form-item__help {
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
  margin-top: 4px;
}
</style>