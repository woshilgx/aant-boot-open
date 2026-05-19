<template>
  <Page auto-content-height>
    <el-card shadow="never">
      <aa-panel :maxHeight="'220px'" :minHeight="'50px'" button-size="small">
        <template #default>
          <el-form :model="queryParams" ref="queryForm" label-width="96px">
            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="IP地址" prop="ipAddress">
                  <el-input v-model="queryParams.ipAddress" placeholder="请输入IP地址" clearable
                    @keyup.enter="handleQuery" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="预警类型" prop="warnType">
					<aa-dict-select v-model="queryParams.warnType" dictType="sys_ip_warn_warn_type" placeholder="请选择预警类型"
					                :selectStyle="{ width: '100%' }"></aa-dict-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="预警级别" prop="warnLevel">
				  <aa-dict-select v-model="queryParams.warnLevel" dictType="sys_ip_warn_warn_level" placeholder="请选择预警级别"
					                :selectStyle="{ width: '100%' }"></aa-dict-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="处理状态" prop="handleStatus">
				  <aa-dict-select v-model="queryParams.handleStatus" 
				      dictType="sys_ip_warn_handle_status" placeholder="请选择处理状态"
							:selectStyle="{ width: '100%' }"></aa-dict-select>
                </el-form-item>
              </el-col>
            </el-row>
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
              <el-button type="danger" :icon="Lock" plain :disabled="multiple"
                @click="handleBatchBlock" v-access:code="['sys:ipBlacklist:add']">
                批量拉黑
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="danger" :icon="Delete" plain :disabled="multiple"
                @click="handleDelete" v-access:code="['sys:ipWarn:remove']">
                删除
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="warning" :icon="Download" plain
                @click="handleExport" v-access:code="['sys:ipWarn:export']">
                导出
              </el-button>
            </el-col>
          </el-row>
        </template>
      </vxe-toolbar>

      <div class="table-wrapper">
        <vxe-table
          ref="ipWarnTable"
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
          :data="ipWarnList"
          :sort-config="{trigger: 'cell',orders: ['desc', 'asc', null],remote:true}"
          @checkbox-all="selectAllEvent"
          @checkbox-change="handleSelectionChange"
          @cell-click="cellClickEvent"
          @sort-change="sortChangeEvent">
            <vxe-column type="checkbox" width="40" />
            <vxe-column type="seq" title="序号" width="60" />
            <vxe-column field="ipAddress" title="IP地址" sortable min-width="140" />
            <vxe-column field="requestCount" title="请求次数" sortable width="100" />
            <vxe-column field="warnType" title="预警类型" sortable width="120">
              <template #default="{ row }">
                <aa-dict-view :value="row.warnType" dictType="sys_ip_warn_warn_type" />
              </template>
            </vxe-column>
            <vxe-column field="warnLevel" title="预警级别" sortable width="100">
              <template #default="{ row }">
                <aa-dict-view :value="row.warnLevel" dictType="sys_ip_warn_warn_level" />
              </template>
            </vxe-column>
            <vxe-column field="warnTime" title="预警时间" sortable width="160" />
            <vxe-column field="handleStatus" title="处理状态" sortable width="100">
              <template #default="{ row }">
                <aa-dict-view :value="row.handleStatus" dictType="sys_ip_warn_handle_status" />
              </template>
            </vxe-column>
            <vxe-column field="handleBy" title="处理人" sortable width="100" />
            <vxe-column field="handleTime" title="处理时间" sortable width="160" />
            <vxe-column title="操作" align="center" width="200" fixed="right">
              <template #default="{ row }">
                <el-button
                  v-if="row.handleStatus === '0'"
                  size="small"
                  type="danger"
                  plain
                  @click="handleBlock(row)"
                  v-access:code="['sys:ipBlacklist:add']"
                >拉黑</el-button>
                <el-button
                  v-if="row.handleStatus === '0'"
                  size="small"
                  type="warning"
                  plain
                  @click="handleIgnore(row)"
                  v-access:code="['sys:ipWarn:handle']"
                >忽略</el-button>
                <el-button
                  size="small"
                  type="info"
                  plain
                  @click="handleView(row)"
                  v-access:code="['sys:ipWarn:view']"
                >查看</el-button>
                <el-button
                  size="small"
                  type="danger"
                  plain
                  @click="handleDelete(row)"
                  v-access:code="['sys:ipWarn:remove']"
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

    <!-- 查看详情抽屉 -->
    <vxe-drawer :title="title" v-model="open" :width="drawerWidth" :loading="openLoading" @hide="cancel" resize show-footer esc-closable>
      <template #default>
        <el-form ref="formRef" :model="form" label-width="120px" :disabled="readonly">
          <el-row justify="start">
            <el-col :span="24">
              <el-form-item label="IP地址">
                <el-input v-model="form.ipAddress" disabled />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="请求次数">
                <el-input-number v-model="form.requestCount" disabled style="width: 100%;" controls-position="right" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="预警类型">
                <aa-dict-view :value="form.warnType" dictType="sys_ip_warn_warn_type" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="预警级别">
                <aa-dict-view :value="form.warnLevel" dictType="sys_ip_warn_warn_level" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="预警时间">
                <el-input v-model="form.warnTime" disabled />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="处理状态">
                <aa-dict-view :value="form.handleStatus" dictType="sys_ip_warn_handle_status" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="处理人">
                <el-input v-model="form.handleBy" disabled />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="处理时间">
                <el-input v-model="form.handleTime" disabled />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="处理备注">
                <el-input v-model="form.handleRemark" type="textarea" disabled :rows="3" />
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
// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight();
// 使用响应式 drawer 宽度
import { useResponsiveDrawer } from '#/utils/drawerResponsive'
const { drawerWidth } = useResponsiveDrawer('600px')

// 导入IP预警API
import {
  listIpWarn,
  getIpWarn,
  ignoreIpWarn,
  delIpWarn,
  exportIpWarn
} from '#/api/system/ipWarn/index';

import { SystemIpWarnApiModel } from '#/api/system/ipWarn';

// 导入IP黑名单API（拉黑操作归属黑名单模块）
import { blockFromWarn, batchBlockFromWarn } from '#/api/system/ipBlacklist/index';

// 状态管理
const loading = ref(true)
const open = ref(false)
const openLoading = ref(false)
const readonly = ref(false)
const total = ref(0)
const ipWarnList = ref<SystemIpWarnApiModel.SysIpWarn[]>([])
const ids = ref<string[]>([])
const multiple = ref(true)
const single = ref(true)

// 表单引用
const formRef = ref<InstanceType<typeof ElForm>>()
const queryForm = ref<InstanceType<typeof ElForm>>()

// 表单初始化
const INIT_FORM_DATA = SystemIpWarnApiModel.createIpWarn();
const form = reactive<SystemIpWarnApiModel.SysIpWarn>({ ...INIT_FORM_DATA });

// 查询参数初始化
const INIT_QUERY_PARAMS = SystemIpWarnApiModel.createIpWarnQuery();
const queryParams = reactive<SystemIpWarnApiModel.SysIpWarnQuery>({ ...INIT_QUERY_PARAMS });

// 标题
const title = ref('')

// 表单重置
const reset = () => {
  const newFormData = SystemIpWarnApiModel.createIpWarn();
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

const ipWarnTable = ref<VxeTableInstance>();
const toolbarRef = ref<VxeToolbarInstance>()

const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'id',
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
  if (!ipWarnTable.value) return [];

  const selectRecords = ipWarnTable.value.getCheckboxRecords();
  ids.value = selectRecords.map(item => item.id);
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

const cellClickEvent: VxeTableEvents.CellClick<SystemIpWarnApiModel.SysIpWarn> = ({ row, column }) => {
}

// 排序事件
const sortChangeEvent = ({ property, order }: { property: string; order: 'asc' | 'desc' | null }) => {
  queryParams.orderByColumn = property;
  queryParams.isAscDesc = order === 'asc' ? 'asc' : 'desc';
  getList();
};

////////////////////////////////////////table////结束//////////////////////////////////////

// 查询IP预警记录列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    const response = await listIpWarn(params)
    ipWarnList.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    console.error('获取IP预警记录列表失败:', error)
    ElMessage.error('获取IP预警记录列表失败')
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

// 查看详情
const handleView = async (row: SystemIpWarnApiModel.SysIpWarn) => {
  reset()
  readonly.value = true
  open.value = true
  openLoading.value = true
  title.value = '查看IP预警记录'

  try {
    const response = await getIpWarn(row.id)
    Object.assign(form, response.data)
  } catch (error) {
    console.error('获取IP预警记录详情失败:', error)
    ElMessage.error('获取IP预警记录详情失败')
  } finally {
    openLoading.value = false
  }
}

// 拉黑操作
const handleBlock = async (row: SystemIpWarnApiModel.SysIpWarn) => {
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入拉黑原因', '拉黑IP', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入拉黑原因',
      inputValidator: (value) => {
        if (!value || !value.trim()) {
          return '拉黑原因不能为空'
        }
        return true
      }
    })

    await blockFromWarn(row.id, reason)
    ElMessage.success('拉黑成功')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

// 批量拉黑
const handleBatchBlock = async () => {
  if (ids.value.length === 0) {
    ElMessage.warning('请选择要拉黑的记录')
    return
  }

  try {
    const { value: reason } = await ElMessageBox.prompt(
      `是否确认将选中的 ${ids.value.length} 条预警IP加入黑名单？`,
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

    await batchBlockFromWarn(ids.value, reason)
    ElMessage.success('批量拉黑成功')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

// 忽略操作
const handleIgnore = async (row: SystemIpWarnApiModel.SysIpWarn) => {
  try {
    const { value: remark } = await ElMessageBox.prompt('请输入忽略备注', '忽略预警', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入忽略备注（可选）'
    })

    await ignoreIpWarn(row.id, remark || '')
    ElMessage.success('已忽略该预警')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

// 删除按钮操作
const handleDelete = async (row?: SystemIpWarnApiModel.SysIpWarn) => {
  const deleteIds = row?.id ? [row.id] : ids.value

  try {
    await ElMessageBox.confirm('是否确认删除选中的IP预警记录？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await delIpWarn(deleteIds)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    // 用户取消操作
  }
}

// 导出按钮操作
const handleExport = async () => {
  try {
    loading.value = true;
    const response = await exportIpWarn(queryParams);

    const filename = `IP预警记录_${new Date().getTime()}`;
    await DownloadUtil.downloadExcelResponse(response, filename);

    ElMessage.success('导出成功');
  } catch (error) {
    console.error('导出失败:', error);
    ElMessage.error(error.message || '导出失败');
  } finally {
    loading.value = false;
  }
}

// 初始化
onMounted(() => {
  getList()

  const $table = ipWarnTable.value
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
  display: flex;
  justify-content: center;
  gap: 10px;
}
</style>
