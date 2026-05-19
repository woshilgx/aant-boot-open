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
                <el-form-item label="来源" prop="source">
				  <aa-dict-select v-model="queryParams.source" dictType="sys_ip_blacklist_source" placeholder="请选择来源"
						:selectStyle="{ width: '100%' }"></aa-dict-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="状态" prop="status">
					<aa-dict-select v-model="queryParams.status" dictType="sys_ip_blacklist_status" placeholder="请选择状态"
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
              <el-button type="primary" :icon="Plus" plain
                @click="handleAdd" v-access:code="['sys:ipBlacklist:add']">
                新增
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="success" :icon="Edit" plain
                :disabled="single" @click="handleUpdate" v-access:code="['sys:ipBlacklist:edit']">
                修改
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="danger" :icon="Delete" plain :disabled="multiple"
                @click="handleDelete" v-access:code="['sys:ipBlacklist:remove']">
                删除
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="warning" :icon="Download" plain
                @click="handleExport" v-access:code="['sys:ipBlacklist:export']">
                导出
              </el-button>
            </el-col>
          </el-row>
        </template>
      </vxe-toolbar>

      <div class="table-wrapper">
        <vxe-table
          ref="ipBlacklistTable"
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
          :data="ipBlacklistList"
          :sort-config="{trigger: 'cell',orders: ['desc', 'asc', null],remote:true}"
          @checkbox-all="selectAllEvent"
          @checkbox-change="handleSelectionChange"
          @cell-click="cellClickEvent"
          @sort-change="sortChangeEvent">
            <vxe-column type="checkbox" width="40" />
            <vxe-column type="seq" title="序号" width="60" />
            <vxe-column field="ipAddress" title="IP地址" sortable min-width="140" />
            <vxe-column field="source" title="来源" sortable width="120">
              <template #default="{ row }">
                <aa-dict-view :value="row.source" dictType="sys_ip_blacklist_source" />
              </template>
            </vxe-column>
            <vxe-column field="reason" title="拉黑原因" sortable min-width="200" show-overflow />
            <vxe-column field="status" title="状态" sortable width="100">
              <template #default="{ row }">
                <aa-dict-view :value="row.status" dictType="sys_ip_blacklist_status" />
              </template>
            </vxe-column>
            <vxe-column field="expireTime" title="过期时间" sortable width="160">
              <template #default="{ row }">
                <span>{{ row.expireTime || '永久' }}</span>
              </template>
            </vxe-column>
            <vxe-column field="createTime" title="创建时间" sortable width="160" />
            <vxe-column title="操作" align="center" width="200" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="success"
                  plain
                  @click="handleUpdate(row)"
                  v-access:code="['sys:ipBlacklist:edit']"
                >修改</el-button>
                <el-button
                  size="small"
                  type="danger"
                  plain
                  @click="handleDelete(row)"
                  v-access:code="['sys:ipBlacklist:remove']"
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

    <!-- 新增/修改IP黑名单对话框 -->
    <vxe-drawer :title="title" v-model="open" :width="drawerWidth" :loading="openLoading" @hide="cancel" resize show-footer esc-closable>
      <template #default>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" :disabled="readonly">
          <el-row justify="start">
            <el-col :span="24">
              <el-form-item label="IP地址" prop="ipAddress">
                <el-input clearable v-model="form.ipAddress" placeholder="请输入IP地址" maxlength="50" show-word-limit />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="来源" prop="source">
                <aa-dict-select v-model="form.source" dictType="sys_ip_blacklist_source" placeholder="请选择来源"
                  :selectStyle="{ width: '100%' }"></aa-dict-select>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="拉黑原因" prop="reason">
                <el-input clearable v-model="form.reason" type="textarea" placeholder="请输入拉黑原因" :rows="3" maxlength="500" show-word-limit />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="状态">
                <aa-dict-radio v-model="form.status" dictType="sys_ip_blacklist_status"></aa-dict-radio>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="过期时间">
                <el-date-picker
                  v-model="form.expireTime"
                  type="datetime"
                  placeholder="选择过期时间（留空则永久）"
                  style="width: 100%;"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  clearable
                />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="备注">
                <el-input clearable v-model="form.remark" type="textarea" placeholder="请输入内容" show-word-limit maxlength="500"></el-input>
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
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
import { Page } from '@vben/common-ui';
import { Search, Refresh as ElRefresh, Plus, Edit, Delete, Download } from '@element-plus/icons-vue';

import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table';

// 工具函数
import { DownloadUtil } from '#/utils/downloadUtil'
// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight();
// 使用响应式 drawer 宽度
import { useResponsiveDrawer } from '#/utils/drawerResponsive'
const { drawerWidth } = useResponsiveDrawer('600px')

// 导入IP黑名单API
import {
  listIpBlacklist,
  getIpBlacklist,
  addIpBlacklist,
  updateIpBlacklist,
  delIpBlacklist,
  exportIpBlacklist
} from '#/api/system/ipBlacklist/index';

import { SystemIpBlacklistApiModel } from '#/api/system/ipBlacklist';

// 状态管理
const loading = ref(true)
const open = ref(false)
const openLoading = ref(false)
const readonly = ref(false)
const total = ref(0)
const ipBlacklistList = ref<SystemIpBlacklistApiModel.SysIpBlacklist[]>([])
const ids = ref<string[]>([])
const multiple = ref(true)
const single = ref(true)

// 表单引用
const formRef = ref<InstanceType<typeof ElForm>>()
const queryForm = ref<InstanceType<typeof ElForm>>()

// 表单初始化
const INIT_FORM_DATA = SystemIpBlacklistApiModel.createIpBlacklist();
const form = reactive<SystemIpBlacklistApiModel.SysIpBlacklist>({ ...INIT_FORM_DATA });

// 查询参数初始化
const INIT_QUERY_PARAMS = SystemIpBlacklistApiModel.createIpBlacklistQuery();
const queryParams = reactive<SystemIpBlacklistApiModel.SysIpBlacklistQuery>({ ...INIT_QUERY_PARAMS });

// 表单验证规则
const rules = reactive({
  ipAddress: [{ required: true, message: 'IP地址不能为空', trigger: 'blur' }]
})

// 标题
const title = ref('')

// 表单重置
const reset = () => {
  const newFormData = SystemIpBlacklistApiModel.createIpBlacklist();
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

const ipBlacklistTable = ref<VxeTableInstance>();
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
  if (!ipBlacklistTable.value) return [];

  const selectRecords = ipBlacklistTable.value.getCheckboxRecords();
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

const cellClickEvent: VxeTableEvents.CellClick<SystemIpBlacklistApiModel.SysIpBlacklist> = ({ row, column }) => {
}

// 排序事件
const sortChangeEvent = ({ property, order }: { property: string; order: 'asc' | 'desc' | null }) => {
  queryParams.orderByColumn = property;
  queryParams.isAscDesc = order === 'asc' ? 'asc' : 'desc';
  getList();
};

////////////////////////////////////////table////结束//////////////////////////////////////

// 查询IP黑名单列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    const response = await listIpBlacklist(params)
    ipBlacklistList.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    console.error('获取IP黑名单列表失败:', error)
    ElMessage.error('获取IP黑名单列表失败')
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
  readonly.value = false
  open.value = true
  title.value = '添加IP黑名单'
}

// 修改按钮操作
const handleUpdate = async (row: SystemIpBlacklistApiModel.SysIpBlacklist) => {
  reset()
  readonly.value = false
  open.value = true
  title.value = '修改IP黑名单'
  openLoading.value = true

  const id = row.id || ids.value[0]
  try {
    const response = await getIpBlacklist(id)
    Object.assign(form, response.data)
  } catch (error) {
    console.error('获取IP黑名单详情失败:', error)
    ElMessage.error('获取IP黑名单详情失败')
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
    if (form.id) {
      await updateIpBlacklist(form)
      ElMessage.success('修改成功')
    } else {
      await addIpBlacklist(form)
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
const handleDelete = async (row?: SystemIpBlacklistApiModel.SysIpBlacklist) => {
  const deleteIds = row?.id ? [row.id] : ids.value

  try {
    await ElMessageBox.confirm('是否确认删除选中的IP黑名单记录？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await delIpBlacklist(deleteIds)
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
    const response = await exportIpBlacklist(queryParams);

    const filename = `IP黑名单数据_${new Date().getTime()}`;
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

  const $table = ipBlacklistTable.value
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
