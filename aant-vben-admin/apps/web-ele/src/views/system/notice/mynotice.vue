<template>
  <Page auto-content-height>
    <el-card shadow="never">
      <aa-panel :maxHeight="'220px'" :minHeight="'100px'" button-size="small">
        <template #default>
          <el-form :model="queryParams" ref="queryForm" :inline="true">
            <el-form-item label="公告标题" prop="noticeTitle">
              <el-input v-model="queryParams.noticeTitle" placeholder="请输入公告标题" clearable style="width: 240px"
                @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="公告类型" prop="noticeType">
              <aa-dict-select v-model="queryParams.noticeType" dictType="sys_notice_type" placeholder="请选择公告类型"
                :selectStyle="{ width: '240px' }"></aa-dict-select>
            </el-form-item>
            <el-form-item label="阅读状态" prop="readStatus">
              <el-radio-group v-model="queryParams.readStatus" @change="handleQuery">
                <el-radio-button label="">全部</el-radio-button>
                <el-radio-button label="0">未读</el-radio-button>
                <el-radio-button label="1">已读</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="优先级" prop="priority">
              <aa-dict-select v-model="queryParams.priority" dictType="sys_notice_priority" placeholder="请选择优先级"
                :selectStyle="{ width: '240px' }"></aa-dict-select>
            </el-form-item>
            <el-form-item label="发送人" prop="senderName">
              <el-input v-model="queryParams.senderName" placeholder="请输入发送人" clearable style="width: 240px"
                @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="发送时间" prop="sendTimeRange">
              <aa-datetimerange
                v-model="queryParams.sendTimeRange"
                size="default"
                placeholder="请选择发送时间范围"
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
              <el-button type="success" :icon="CircleCheck" plain
                @click="handleMarkAllRead">
                全部标记已读
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="danger" :icon="Delete" plain
                :disabled="multiple"
                @click="handleBatchDelete">
                批量删除
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="warning" :icon="Delete" plain
                @click="handleClearAll">
                清空消息
              </el-button>
            </el-col>
          </el-row>
        </template>
      </vxe-toolbar>

      <div class="table-wrapper">
        <vxe-table
          ref="noticeTable"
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
          :data="noticeList"
          :sort-config="{trigger: 'cell',orders: ['desc', 'asc', null],remote:true}"
          @checkbox-all="selectAllEvent"
          @checkbox-change="handleSelectionChange"
          @sort-change="sortChangeEvent">
            <vxe-column type="checkbox" width="40" />
            <vxe-column type="seq" title="序号" width="60" />
            <vxe-column field="readStatus" title="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag
                  :type="row.readStatus === '0' ? 'warning' : 'success'"
                  size="small">
                  {{ row.readStatus === '0' ? '未读' : '已读' }}
                </el-tag>
              </template>
            </vxe-column>
            <vxe-column field="noticeTitle" title="公告标题" sortable min-width="200">
              <template #default="{ row }">
                <span :style="{ fontWeight: row.readStatus === '0' ? '600' : '400' }">
                  {{ row.noticeTitle }}
                </span>
              </template>
            </vxe-column>
            <vxe-column field="noticeType" title="公告类型" sortable width="120">
              <template #default="{ row }">
                <aa-dict-view :value="row.noticeType" dictType="sys_notice_type" tag-type="success"></aa-dict-view>
              </template>
            </vxe-column>
            <vxe-column field="senderName" title="发送者" sortable width="120" />
            <vxe-column field="priority" title="优先级" sortable width="100">
              <template #default="{ row }">
                <el-tag :type="getPriorityTagType(row.priority)" size="small">
                  {{ getPriorityText(row.priority) }}
                </el-tag>
              </template>
            </vxe-column>
            <vxe-column field="sendTime" title="发送时间" sortable width="160" />
            <vxe-column field="expireTime" title="过期时间" sortable width="160" />
            <vxe-column title="操作" align="center" width="180" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="info"
                  plain
                  @click="handleView(row)"
                  v-access:code="['system:notice:query']">
                  查看
                </el-button>
                <el-button
                  size="small"
                  type="danger"
                  plain
                  @click="handleDelete(row)"
                  v-access:code="['system:notice:remove']">
                  删除
                </el-button>
              </template>
            </vxe-column>
        </vxe-table>
      </div>

      <div class="pagination-wrapper">
        <vxe-pager
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          @page-change="getList"
          :layouts="['PrevJump', 'PrevPage', 'Number', 'NextPage', 'NextJump', 'Sizes', 'FullJump', 'Total']">
        </vxe-pager>
      </div>
    </el-card>

    <!-- ========== 消息详情 Drawer ========== -->
    <vxe-drawer
      :title="title"
      v-model="open"
      :width="drawerWidth"
      :loading="openLoading"
      @hide="cancel"
      resize
      show-footer
      esc-closable>
      <template #default>
        <el-form ref="formRef" :model="form" label-width="100px">

          <el-row justify="start">
            <el-col :span="24">
              <div class="notice-header-detail">
                <h1 class="notice-title-detail">{{ form.noticeTitle }}</h1>
                <div class="notice-tags-detail">
                  <el-tag
                    v-if="form.priority"
                    :type="getPriorityTagType(form.priority)"
                    size="large">
                    {{ getPriorityText(form.priority) }}
                  </el-tag>
                  <el-tag
                    v-if="form.readStatus === '0'"
                    type="danger"
                    size="large">
                    未读
                  </el-tag>
                  <el-tag v-else type="success" size="large">
                    已读
                  </el-tag>
                </div>
              </div>
            </el-col>
          </el-row>

          <!-- ========== 元信息栏 ========== -->
          <el-divider style="margin: 20px 0;" />

          <div class="meta-info-bar-detail">
            <div class="meta-item-detail">
              <el-icon class="meta-icon-detail"><User /></el-icon>
              <span class="meta-text-detail">
                <span class="meta-label-detail">发送者：</span>
                <span class="meta-value-detail">{{ form.senderName || '系统' }}</span>
              </span>
            </div>

            <el-divider direction="vertical" />

            <div class="meta-item-detail">
              <el-icon class="meta-icon-detail"><Calendar /></el-icon>
              <span class="meta-text-detail">
                <span class="meta-label-detail">发送时间：</span>
                <span class="meta-value-detail">{{ form.sendTime || '-' }}</span>
              </span>
            </div>

            <el-divider direction="vertical" v-if="form.expireTime" />

            <div class="meta-item-detail" v-if="form.expireTime">
              <el-icon class="meta-icon-detail"><Clock /></el-icon>
              <span class="meta-text-detail">
                <span class="meta-label-detail">过期时间：</span>
                <span class="meta-value-detail">{{ form.expireTime }}</span>
              </span>
            </div>
          </div>

          <el-row justify="start">
            <el-col :span="24">
              <el-form-item label="公告内容">
                <div
                  class="notice-content-detail"
                  v-html="form.noticeContent"
                  style="width: 100%; padding: 16px; border: 1px solid #dcdfe6; border-radius: 4px; min-height: 200px; line-height: 1.8; background-color: #fafafa;">
                </div>
              </el-form-item>
            </el-col>
          </el-row>

          <!-- ========== 附件区域 ========== -->
          <el-row justify="start" v-if="form.attachmentIdList && form.attachmentIdList.length > 0">
            <el-col :span="24">
              <el-form-item label="附件">
                <el-divider style="margin: 12px 0;" />
                <div class="attachment-header-detail">
                  <el-icon class="mr-2"><Paperclip /></el-icon>
                  <span class="attachment-title-detail">附件（{{ form.attachmentIdList.length }}）</span>
                </div>
                <!-- ✅ 后端 getter 自动转换 attachmentIds -> attachmentIdList -->
                <!-- 组件会自动查询附件详情并显示 -->
                <aa-oss-object-select-drawer
                  v-model="form.attachmentIdList"
                  :readonly="true"
                  :multiple="true"
                  readonly-display-type="auto"
                />
              </el-form-item>
            </el-col>
          </el-row>

        </el-form>
      </template>
      <template #footer>
        <div class="footer-buttons-center">
          <el-button
            type="success"
            :icon="CircleCheck"
            @click="handleMarkAllReadInDrawer">
            全部标记已读
          </el-button>
          <el-button
            type="danger"
            :icon="Delete"
            @click="handleDeleteCurrent">
            删除此条
          </el-button>
          <el-button @click="cancel">关 闭</el-button>
        </div>
      </template>
    </vxe-drawer>
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick, watch, computed } from 'vue'
import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
import { Page } from '@vben/common-ui';
import { Search, Refresh as ElRefresh, Delete, CircleCheck, Document, User, Calendar, Clock, Paperclip } from '@element-plus/icons-vue';
import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table';

// 工具函数
import { DownloadUtil } from '#/utils/downloadUtil'
// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight();
// 使用响应式 drawer 宽度
import { useResponsiveDrawer } from '#/utils/drawerResponsive'
const { drawerWidth } = useResponsiveDrawer('900px')

// 导入消息通知相关API
import {
  getMyMessages,
  getMyMessageByNoticeId,
  getNotice,
  markAsRead,
  batchMarkAsRead,
  deleteMyMessage,
  deleteMyMessages
} from '#/api/system/notice/index';

import { SystemNoticeApiModel } from '#/api/system/notice';

// 状态管理
const loading = ref(true)
const open = ref(false)
const openLoading = ref(false)
const total = ref(0)
const noticeList = ref<SystemNoticeApiModel.SysNoticeReceiver[]>([])
const ids = ref<string[]>([])
const multiple = ref(true)
const selectedRows = ref<SystemNoticeApiModel.SysNoticeReceiver[]>([])  // 选中的行数据

// 表单引用
const formRef = ref<InstanceType<typeof ElForm>>()
const queryForm = ref<InstanceType<typeof ElForm>>()

// 表单初始化（使用 SysNoticeReceiver 类型）
const INIT_FORM_DATA: SystemNoticeApiModel.SysNoticeReceiver = {
  receiverId: '',
  noticeId: '',
  noticeTitle: '',
  noticeContent: '',
  senderName: '',
  senderAvatar: '',
  sendTime: undefined,
  expireTime: undefined,
  priority: '1',
  readStatus: '0',
  attachmentIds: ''
};
const form = reactive<SystemNoticeApiModel.SysNoticeReceiver>({ ...INIT_FORM_DATA });

// 查询参数初始化
const INIT_QUERY_PARAMS = {
  pageNum: 1,
  pageSize: 10,
  noticeTitle: undefined,
  noticeType: undefined,
  senderName: undefined,
  priority: undefined,
  readStatus: undefined,  // 阅读状态筛选（''全部 '0未读 '1已读）
  sendTimeRange: undefined  // 发送时间范围
};
const queryParams = reactive<{ pageNum: number; pageSize: number; noticeTitle?: string; noticeType?: string; senderName?: string; priority?: string; readStatus?: string; sendTimeRange?: string }>({ ...INIT_QUERY_PARAMS });

// 标题
const title = ref('')

// VXE Table 相关
const noticeTable = ref<VxeTableInstance>()
const toolbarRef = ref<VxeToolbarInstance>()

const rowConfig: VxeTablePropTypes.RowConfig = {
  isHover: true,
}

const columnConfig: VxeTablePropTypes.ColumnConfig = {
  resizable: true,
}

// ========== 工具方法 ==========

/**
 * 获取优先级标签类型
 */
function getPriorityTagType(priority?: string) {
  switch (priority) {
    case '3': return 'danger';  // 紧急 - 红色
    case '2': return 'warning'; // 重要 - 橙色
    default: return 'info';     // 普通 - 灰色
  }
}

/**
 * 获取优先级文本
 */
function getPriorityText(priority?: string) {
  switch (priority) {
    case '3': return '紧急';
    case '2': return '重要';
    default: return '普通';
  }
}

// ========== 查询相关 ==========

/** 查询列表 */
async function getList() {
  loading.value = true;
  try {
    // 直接传递 queryParams，包含 sendTimeRange 字段（@Between 注解自动处理）
    const response = await getMyMessages(queryParams);
    noticeList.value = response.rows;
    total.value = response.total;
  } finally {
    loading.value = false;
  }
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
function resetQuery() {
  queryForm.value?.resetFields();
  Object.keys(queryParams).forEach(key => {
    if (key !== 'pageNum' && key !== 'pageSize') {
      queryParams[key] = undefined;
    }
  });
  handleQuery();
}

// ========== 选择相关 ==========

/** 全选事件 */
function selectAllEvent({ checked }: { checked: boolean }) {
  if (checked) {
    selectedRows.value = [...noticeList.value];
    ids.value = noticeList.value.map(item => item.receiverId);
  } else {
    selectedRows.value = [];
    ids.value = [];
  }
  multiple.value = ids.value.length === 0;
}

/** 复选框选中事件 */
function handleSelectionChange({ checked, row }: { checked: boolean; row: SystemNoticeApiModel.SysNoticeReceiver }) {
  if (checked) {
    selectedRows.value.push(row);
    ids.value.push(row.receiverId);
  } else {
    const index = selectedRows.value.findIndex(item => item.receiverId === row.receiverId);
    if (index > -1) {
      selectedRows.value.splice(index, 1);
      ids.value.splice(ids.value.indexOf(row.receiverId), 1);
    }
  }
  multiple.value = ids.value.length === 0;
}

// ========== 详情查看 ==========

/** 查看详情 */
async function handleView(row: SystemNoticeApiModel.SysNoticeReceiver) {
  try {
    open.value = true;
    openLoading.value = true;
    title.value = '消息详情';

    // 调用 API 获取完整消息数据
    const response = await getMyMessageByNoticeId(row.noticeId);
    if (response.data) {
      // ✅ 后端通过 XML 关联查询直接返回完整数据（包含附件）
      Object.keys(response.data).forEach(key => {
        (form as any)[key] = response.data[key];
      });

      // 如果消息未读，自动标记已读
      if (response.data.readStatus === '0') {
        await markAsRead(response.data.receiverId);
        // 更新列表中的已读状态
        const listItem = noticeList.value.find(item => item.receiverId === response.data.receiverId);
        if (listItem) {
          listItem.readStatus = '1';
        }
      }
    }
  } catch (error) {
    console.error('获取消息详情失败:', error);
    ElMessage.error('获取消息详情失败');
  } finally {
    openLoading.value = false;
  }
}

// ========== 标记已读 ==========

/** 全部标记已读 */
async function handleMarkAllRead() {
  // 获取所有未读消息
  const unreadNotices = noticeList.value.filter(item => item.readStatus === '0');
  if (unreadNotices.length === 0) {
    ElMessage.info('暂无未读消息');
    return;
  }

  try {
    await ElMessageBox.confirm(`确认要标记 ${unreadNotices.length} 条消息为已读吗？`, '提示', {
      type: 'info'
    });

    await batchMarkAsRead(unreadNotices.map(item => item.noticeId));
    ElMessage.success('已全部标记为已读');
    getList();
  } catch (error) {
    // 用户取消操作
  }
}

/** 在 Drawer 中全部标记已读 */
async function handleMarkAllReadInDrawer() {
  await handleMarkAllRead();
  // 刷新当前详情的已读状态
  if (form.noticeId) {
    const response = await getMyMessageByNoticeId(form.noticeId);
    if (response.data) {
      form.readStatus = response.data.readStatus;
    }
  }
}

// ========== 删除操作 ==========

/** 删除单条消息 */
async function handleDelete(row: SystemNoticeApiModel.SysNoticeReceiver) {
  try {
    await ElMessageBox.confirm('确认要删除这条消息吗？', '提示', {
      type: 'warning'
    });

    await deleteMyMessage(row.receiverId);
    ElMessage.success('删除成功');
    getList();
  } catch (error) {
    // 用户取消操作
  }
}

/** 批量删除 */
async function handleBatchDelete() {
  if (ids.value.length === 0) {
    ElMessage.warning('请选择要删除的消息');
    return;
  }

  try {
    await ElMessageBox.confirm(`确认要删除选中的 ${ids.value.length} 条消息吗？`, '提示', {
      type: 'warning'
    });

    await deleteMyMessages(ids.value);
    ElMessage.success('删除成功');
    selectedRows.value = [];
    ids.value = [];
    multiple.value = true;
    getList();
  } catch (error) {
    // 用户取消操作
  }
}

/** 删除当前消息 */
async function handleDeleteCurrent() {
  if (form.receiverId) {
    await handleDelete({ receiverId: form.receiverId } as SystemNoticeApiModel.SysNoticeReceiver);
    cancel();
  }
}

/** 清空所有消息 */
async function handleClearAll() {
  try {
    await ElMessageBox.confirm('确认要清空所有消息吗？此操作不可恢复！', '警告', {
      type: 'error',
      confirmButtonText: '确认清空',
      cancelButtonText: '取消'
    });

    // 删除当前查询结果的所有消息
    const allReceiverIds = noticeList.value.map(item => item.receiverId);
    if (allReceiverIds.length > 0) {
      await deleteMyMessages(allReceiverIds);
      ElMessage.success('已清空所有消息');
      getList();
    } else {
      ElMessage.info('暂无消息可清空');
    }
  } catch (error) {
    // 用户取消操作
  }
}

// ========== Drawer 相关 ==========

/** 关闭 Drawer */
function handleDrawerClose() {
  // 重置表单
  Object.keys(INIT_FORM_DATA).forEach(key => {
    (form as any)[key] = INIT_FORM_DATA[key];
  });
}

/** 取消按钮 */
function cancel() {
  open.value = false;
  handleDrawerClose();
}

// ========== 排序相关 ==========

/** 排序事件 */
function sortChangeEvent({ sortField, sortOrder }: { sortField: string; sortOrder: string }) {
  // 后端排序，重新查询列表
  getList();
}

// ========== 生命周期 ==========

onMounted(() => {
  getList();
});
</script>

<style scoped>
/* ========== 详情页面样式 ========== */
.notice-header-detail {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 8px;
}

.notice-title-detail {
  font-size: 24px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0;
  line-height: 1.4;
  flex: 1;
}

.notice-tags-detail {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

/* ========== 元信息栏 ========== */
.meta-info-bar-detail {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  padding: 16px 0;
}

.meta-item-detail {
  display: flex;
  align-items: center;
  gap: 6px;
}

.meta-icon-detail {
  color: #909399;
  font-size: 18px;
}

.meta-text-detail {
  font-size: 14px;
  line-height: 1.5;
}

.meta-label-detail {
  color: #909399;
}

.meta-value-detail {
  color: #1a1a1a;
  font-weight: 500;
}

/* ========== 内容卡片 ========== */
.notice-content-detail {
  line-height: 1.8;
  color: #333;
  font-size: 15px;
  min-height: 200px;
}

/* 富文本样式 */
.notice-content-detail h1,
.notice-content-detail h2,
.notice-content-detail h3 {
  margin-top: 1.5em;
  margin-bottom: 0.8em;
  font-weight: 600;
  color: #1a1a1a;
}

.notice-content-detail h1 {
  font-size: 22px;
}

.notice-content-detail h2 {
  font-size: 19px;
}

.notice-content-detail h3 {
  font-size: 17px;
}

.notice-content-detail p {
  margin-bottom: 1em;
}

.notice-content-detail ul,
.notice-content-detail ol {
  margin-left: 1.5em;
  margin-bottom: 1em;
  padding-left: 1em;
}

.notice-content-detail li {
  margin-bottom: 0.5em;
}

.notice-content-detail img {
  max-width: 100%;
  height: auto;
  border-radius: 4px;
  margin: 12px 0;
}

.notice-content-detail table {
  width: 100%;
  border-collapse: collapse;
  margin: 16px 0;
}

.notice-content-detail table td,
.notice-content-detail table th {
  border: 1px solid #e0e0e0;
  padding: 10px;
  text-align: left;
}

.notice-content-detail table th {
  background: #f5f5f5;
  font-weight: 600;
}

.notice-content-detail pre {
  background: #f5f5f5;
  padding: 12px;
  border-radius: 4px;
  overflow-x: auto;
  font-family: 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.6;
}

.notice-content-detail code {
  background: #f5f5f5;
  padding: 3px 6px;
  border-radius: 3px;
  font-family: 'Courier New', monospace;
  font-size: 13px;
  color: #e74c3c;
}

/* ========== 附件区域 ========== */
.attachment-header-detail {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.attachment-title-detail {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

/* ========== 分页样式 ========== */
.pagination-wrapper {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

/* ========== 表格容器样式 ========== */
.table-wrapper {
  margin-top: 16px;
}

/* ========== 底部按钮居中 ========== */
.footer-buttons-center {
  display: flex;
  justify-content: center;
  gap: 12px;
  padding: 16px 20px;
}
</style>
