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
            <el-form-item label="状态" prop="status">
              <aa-dict-select v-model="queryParams.status" dictType="sys_normal_disable" placeholder="请选择状态"
                :selectStyle="{ width: '240px' }"></aa-dict-select>
            </el-form-item>
            <el-form-item label="发送类型" prop="sendType">
              <aa-dict-select v-model="queryParams.sendType" dictType="sys_notice_send_type" placeholder="请选择发送类型"
                :selectStyle="{ width: '240px' }"></aa-dict-select>
            </el-form-item>
            <el-form-item label="优先级" prop="priority">
              <aa-dict-select v-model="queryParams.priority" dictType="sys_notice_priority" placeholder="请选择优先级"
                :selectStyle="{ width: '240px' }"></aa-dict-select>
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
                @click="handleAdd" v-access:code="['system:notice:add']">
                新增
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="success" :icon="Edit" plain
                :disabled="single" @click="handleUpdate" v-access:code="['system:notice:edit']">
                修改
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-tooltip
                v-if="hasSelectedSentNotices"
                content="已选中的消息中包含已发送的消息，已发送的消息不允许删除"
                placement="top">
                <el-button type="danger" :icon="Delete" plain :disabled="true"
                  v-access:code="['system:notice:remove']">
                  删除
                </el-button>
              </el-tooltip>
              <el-button v-else type="danger" :icon="Delete" plain :disabled="multiple"
                @click="handleDelete" v-access:code="['system:notice:remove']">
                删除
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button type="warning" :icon="Download" plain
                @click="handleExport" v-access:code="['system:notice:export']">
                导出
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
          @cell-click="cellClickEvent"
          @sort-change="sortChangeEvent">
            <vxe-column type="checkbox" width="40" />
            <vxe-column type="seq" title="序号" width="60" />
            <vxe-column field="noticeTitle" title="公告标题" sortable min-width="200" />
            <vxe-column field="noticeType" title="公告类型" sortable width="120">
              <template #default="{ row }">
                <aa-dict-view :value="row.noticeType" dictType="sys_notice_type" tag-type="success"></aa-dict-view>
              </template>
            </vxe-column>
            <vxe-column field="senderName" title="发送者" sortable width="120" />
            <vxe-column field="isSent" title="发送状态" sortable width="100" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.isSent === '1'" type="success" effect="plain">
                  <el-icon style="margin-right: 4px; vertical-align: middle;"><SuccessFilled /></el-icon>
                  已发送
                </el-tag>
                <el-tag v-else type="info" effect="plain">
                  <el-icon style="margin-right: 4px; vertical-align: middle;"><Document /></el-icon>
                  草稿
                </el-tag>
              </template>
            </vxe-column>
            <vxe-column field="priority" title="优先级" sortable width="100">
              <template #default="{ row }">
                <el-tag :type="getPriorityTagType(row.priority)" size="small">
                  {{ getPriorityText(row.priority) }}
                </el-tag>
              </template>
            </vxe-column>
            <vxe-column field="receiverCount" title="接收者" sortable width="100">
              <template #default="{ row }">
                <span>{{ row.receiverCount || 0 }} 人</span>
              </template>
            </vxe-column>
            <vxe-column field="status" title="状态" sortable width="100">
              <template #default="{ row }">
                <aa-dict-view :value="row.status" dictType="sys_normal_disable" tag-type="success"></aa-dict-view>
              </template>
            </vxe-column>
            <vxe-column field="createTime" title="创建时间" sortable width="160" />
            <vxe-column title="操作" align="center" width="260" fixed="right">
              <template #default="{ row }">
				<el-button
				  size="small"
				  type="info"
				  plain
				  @click="handleView(row)"
				  v-access:code="['system:notice:view']"
				>查看</el-button>
                <el-button
                  size="small"
                  type="success"
                  plain
                  @click="handleUpdate(row)"
                  v-access:code="['system:notice:edit']"
                >{{ row.isSent === '1' ? '编辑' : '修改' }}</el-button>
                <!-- 已发送的消息不显示删除按钮 -->
                <el-button
                  v-if="row.isSent !== '1'"
                  size="small"
                  type="danger"
                  plain
                  @click="handleDelete(row)"
                  v-access:code="['system:notice:remove']"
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

    <!-- 新增/修改公告对话框 -->
    <vxe-drawer :title="title" v-model="open" :width="drawerWidth" :loading="openLoading" @hide="cancel" resize show-footer esc-closable>
      <template #default>
        <!-- ⭐ 已发送消息警告提示 -->
        <el-alert
          v-if="form.isSent === '1' && !readonly"
          title="该消息已发送，只能修改过期时间、优先级和备注"
          type="warning"
          :closable="false"
          style="margin-bottom: 16px;"
        >
          <template #default>
            <p style="margin: 0;">发送时间：{{ form.sendTime }}</p>
          </template>
        </el-alert>

        <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" :disabled="readonly">
          <!-- ========== 基本信息 ========== -->
          <el-divider content-position="left">
            <el-icon style="margin-right: 8px; color: #409eff; vertical-align: middle;">
              <Document />
            </el-icon>
            <span style="font-size: 15px; font-weight: 600; color: #409eff;">基本信息</span>
          </el-divider>

          <el-row justify="start">
            <el-col :span="24">
              <el-form-item label="公告标题" prop="noticeTitle">
                <el-input
                  clearable
                  v-model="form.noticeTitle"
                  placeholder="请输入公告标题"
                  maxlength="100"
                  show-word-limit
                  :disabled="form.isSent === '1'"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="公告类型" prop="noticeType">
                <aa-dict-radio
                  v-model="form.noticeType"
                  dictType="sys_notice_type"
                  :disabled="form.isSent === '1'"
                ></aa-dict-radio>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="状态">
                <aa-dict-radio v-model="form.status" dictType="sys_normal_disable"></aa-dict-radio>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="公告内容" prop="noticeContent">
                <!-- 查看模式：纯文本显示 -->
                <div v-if="readonly"
                     class="notice-content-view"
                     v-html="form.noticeContent"
                     style="width: 100%; padding: 12px; border: 1px solid #dcdfe6; border-radius: 4px; min-height: 200px; line-height: 1.6;">
                </div>
                <!-- 已发送模式：只读显示 -->
                <div v-else-if="form.isSent === '1'"
                     class="notice-content-view"
                     v-html="form.noticeContent"
                     style="width: 100%; padding: 12px; border: 1px solid #e6a23c; background-color: #fdf6ec; border-radius: 4px; min-height: 200px; line-height: 1.6;">
                </div>
                <!-- 编辑模式：TinyMCE 富文本编辑器 -->
                <aa-tinymce-editor
                  v-else
                  v-model="form.noticeContent"
                  :height="500"
                  :toolbar="[
                    'undo redo | styles | bold italic underline strikethrough | alignleft aligncenter alignright alignjustify | bullist numlist outdent indent | link image | forecolor backcolor | formatselect fontselect fontsizeselect | table | removeformat code | fullscreen | help'
                  ]"
                  :plugins="[
                    'advlist', 'anchor', 'autolink', 'autoresize', 'charmap', 'code', 'fullscreen',
                    'help', 'image', 'insertdatetime', 'link', 'lists', 'media', 'preview',
                    'searchreplace', 'table', 'textcolor', 'visualblocks', 'wordcount', 'directionality'
                  ]"
                  placeholder="请输入公告内容"
                />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="备注">
                <el-input clearable v-model="form.remark" type="textarea" placeholder="请输入内容" show-word-limit maxlength="500"></el-input>
              </el-form-item>
            </el-col>
          </el-row>

          <!-- ========== 发送设置 ========== -->
          <el-divider content-position="left">
            <el-icon style="margin-right: 8px; color: #67c23a; vertical-align: middle;">
              <Promotion />
            </el-icon>
            <span style="font-size: 15px; font-weight: 600; color: #67c23a;">发送设置</span>
          </el-divider>

          <el-row justify="start">
            <el-col :span="12">
              <el-form-item label="发送类型" prop="sendType">
                <aa-dict-select
                  v-model="form.sendType"
                  dictType="sys_notice_send_type"
                  placeholder="请选择发送类型"
                  style="width: 100%;"
                  :disabled="form.isSent === '1'"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="优先级" prop="priority">
                <aa-dict-select
                  v-model="form.priority"
                  dictType="sys_notice_priority"
                  placeholder="请选择优先级"
                  style="width: 100%;"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="过期时间">
                <el-date-picker
                  v-model="form.expireTime"
                  type="datetime"
                  placeholder="选择过期时间"
                  style="width: 100%;"
                  value-format="YYYY-MM-DD HH:mm:ss"
                />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="接收对象" prop="receiverIds"
                            v-if="form.sendType && form.sendType !== 'ALL'">
                <!-- ===== 查看模式：显示接收对象信息 ===== -->
                <div v-if="readonly || form.isSent === '1'" class="receiver-info-view">
                  <!-- USER模式：显示用户列表 -->
                  <div v-if="form.sendType === 'USER' && form.receiverUsers && form.receiverUsers.length > 0">
                    <el-tag v-for="user in form.receiverUsers"
                            :key="user.userId"
                            type="success"
                            effect="plain"
                            style="margin: 4px;">
                      {{ user.nickName || user.userName }}
                      <span style="color: #909399; font-size: 12px; margin-left: 4px;">({{ user.userName }})</span>
                    </el-tag>
                    <span v-if="form.receiverUsers.length === 0" style="color: #909399;">暂无接收用户</span>
                  </div>

                  <!-- ROLE模式：显示角色列表 -->
                  <div v-else-if="form.sendType === 'ROLE'">
                    <!-- 显示角色 -->
                    <div v-if="form.receiverRoles && form.receiverRoles.length > 0" style="margin-bottom: 8px;">
                      <div style="font-size: 12px; color: #909399; margin-bottom: 4px;">角色：</div>
                      <el-tag v-for="role in form.receiverRoles"
                              :key="role.roleId"
                              type="warning"
                              effect="plain"
                              style="margin: 4px;">
                        {{ role.roleName }}
                        <span style="color: #909399; font-size: 12px; margin-left: 4px;">({{ role.roleKey }})</span>
                      </el-tag>
                    </div>
                    <!-- 显示该角色下的用户 -->
                    <div v-if="form.receiverUsers && form.receiverUsers.length > 0">
                      <div style="font-size: 12px; color: #909399; margin-bottom: 4px;">包含用户（共 {{ form.receiverUsers.length }} 人）：</div>
                      <el-tag v-for="user in form.receiverUsers"
                              :key="user.userId"
                              type="success"
                              effect="plain"
                              style="margin: 4px;">
                        {{ user.nickName || user.userName }}
                      </el-tag>
                    </div>
                    <span v-if="(!form.receiverRoles || form.receiverRoles.length === 0) && (!form.receiverUsers || form.receiverUsers.length === 0)"
                          style="color: #909399;">
                      暂无接收角色
                    </span>
                  </div>

                  <!-- DEPT模式：显示部门列表 -->
                  <div v-else-if="form.sendType === 'DEPT'">
                    <!-- 显示部门 -->
                    <div v-if="form.receiverDepts && form.receiverDepts.length > 0" style="margin-bottom: 8px;">
                      <div style="font-size: 12px; color: #909399; margin-bottom: 4px;">部门：</div>
                      <el-tag v-for="dept in form.receiverDepts"
                              :key="dept.deptId"
                              type="info"
                              effect="plain"
                              style="margin: 4px;">
                        {{ dept.deptName }}
                      </el-tag>
                    </div>
                    <!-- 显示该部门下的用户 -->
                    <div v-if="form.receiverUsers && form.receiverUsers.length > 0">
                      <div style="font-size: 12px; color: #909399; margin-bottom: 4px;">包含用户（共 {{ form.receiverUsers.length }} 人）：</div>
                      <el-tag v-for="user in form.receiverUsers"
                              :key="user.userId"
                              type="success"
                              effect="plain"
                              style="margin: 4px;">
                        {{ user.nickName || user.userName }}
                      </el-tag>
                    </div>
                    <span v-if="(!form.receiverDepts || form.receiverDepts.length === 0) && (!form.receiverUsers || form.receiverUsers.length === 0)"
                          style="color: #909399;">
                      暂无接收部门
                    </span>
                  </div>
                </div>

                <!-- ===== 编辑模式：选择器组件 ===== -->
                <div v-else style="width: 100%;">
                  <!-- USER模式：用户选择器 -->
                  <aa-user-select-drawer
                    v-if="form.sendType === 'USER'"
                    v-model="form.receiverIds"
                    placeholder="请选择用户（可多选）"
                    :multiple="true"
                    :max="50"
                    check-label="nickName"
                  />
                  
                  <!-- ROLE模式：角色多选 -->
                  <el-checkbox-group
                    v-else-if="form.sendType === 'ROLE'"
                    v-model="form.receiverIds"
                  >
                    <el-checkbox v-for="role in roleList"
                                 :key="role.roleId"
                                 :label="role.roleId"
                                 :disabled="role.status !== '0'"
                                 border>
                      {{ role.roleName }}
                    </el-checkbox>
                  </el-checkbox-group>

                  <!-- DEPT模式：部门选择器 -->
                  <aa-dept-select
                    v-else-if="form.sendType === 'DEPT'"
                    v-model="form.receiverIds"
                    placeholder="请选择部门（可多选，包含子部门）"
                    :multiple="true"
                    :check-strictly="true"
                    width="100%"
                  />
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="附件">
                <!-- ✅ 统一使用组件，根据 readonly 和 isSent 自动适配显示模式 -->
                <!-- 组件会自动查询附件详情并显示（通过 updateSelectedFiles 方法） -->
                <aa-oss-object-select-drawer
                  v-model="form.attachmentIdList"
                  :key="drawerKey"
                  :readonly="readonly || form.isSent === '1'"
                  placeholder="请选择附件（最多5个）"
                  :multiple="true"
                  :max="5"
                  @row-change="handleAttachmentChange"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
      <template #footer>
        <div class="footer-buttons-center">
          <!-- 只有未发送的消息才显示"发送"按钮 -->
          <el-button
            v-if="!readonly && form.isSent !== '1'"
            type="success"
            :icon="Promotion"
            @click="submitSend"
            :loading="openLoading">
            发送
          </el-button>
          <el-button
            v-if="!readonly"
            type="primary"
            @click="submitForm"
            :loading="openLoading">
            {{ form.isSent === '1' ? '保存修改' : '保存草稿' }}
          </el-button>
          <el-button @click="cancel">{{readonly?'关 闭':'取 消'}}  </el-button>
        </div>
      </template>
    </vxe-drawer>
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick, watch, computed } from 'vue'
import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
import { Page } from '@vben/common-ui';
import { Search, Refresh as ElRefresh, Plus, Edit, Delete, Download, Promotion, Document, SuccessFilled } from '@element-plus/icons-vue';
import { useUserStore } from '@vben/stores';
import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table';

// 工具函数
import { DownloadUtil } from '#/utils/downloadUtil'
// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight();
// 使用响应式 drawer 宽度
import { useResponsiveDrawer } from '#/utils/drawerResponsive'
const { drawerWidth } = useResponsiveDrawer('900px')

// 导入公告通知API
import {
  listNotice,
  getNotice,
  delNotice,
  addNotice,
  updateNotice,
  exportNotice,
  sendNotice
} from '#/api/system/notice/index';

import { SystemNoticeApiModel } from '#/api/system/notice';

// 导入角色API
import { listRole } from '#/api/system/role/index';
import { SystemRoleApiModel } from '#/api/system/role';

// 状态管理
const loading = ref(true)
const open = ref(false)
const openLoading = ref(false)
const readonly = ref(false)
const total = ref(0)
const noticeList = ref<SystemNoticeApiModel.SysNotice[]>([])
const ids = ref<string[]>([])
const multiple = ref(true)
const single = ref(true)
const selectedAttachments = ref<any[]>([])  // 选中的附件文件对象列表
const drawerKey = ref(0)  // 抽屉key，用于强制刷新组件
const selectedRows = ref<SystemNoticeApiModel.SysNotice[]>([])  // 选中的行数据

// 计算属性：检查选中行中是否包含已发送的消息
const hasSelectedSentNotices = computed(() => {
  return selectedRows.value.some(row => row.isSent === '1')
})

// 角色列表数据
const roleList = ref<SystemRoleApiModel.SysRole[]>([])

// 表单引用
const formRef = ref<InstanceType<typeof ElForm>>()
const queryForm = ref<InstanceType<typeof ElForm>>()

// 表单初始化
const INIT_FORM_DATA = SystemNoticeApiModel.createNotice();
const form = reactive<SystemNoticeApiModel.SysNotice>({ ...INIT_FORM_DATA });

// 查询参数初始化
const INIT_QUERY_PARAMS = SystemNoticeApiModel.createNoticeQuery();
const queryParams = reactive<SystemNoticeApiModel.SysNoticeQuery>({ ...INIT_QUERY_PARAMS });

// 表单验证规则
const rules = reactive({
  noticeTitle: [{ required: true, message: '公告标题不能为空', trigger: 'blur' }],
  noticeType: [{ required: true, message: '公告类型不能为空', trigger: 'change' }],
  noticeContent: [{ required: true, message: '公告内容不能为空', trigger: 'blur' }],
  receiverIds: [
    {
      required: true,
      message: '请选择接收对象',
      trigger: 'change',
      validator: (rule: any, value: any, callback: any) => {
        if (form.sendType !== 'ALL' && (!value || value.length === 0)) {
          callback(new Error('请选择接收对象'))
        } else {
          callback()
        }
      }
    }
  ]
})

// 标题
const title = ref('')

// 表单重置
const reset = () => {
  // 获取新的初始数据
  const newFormData = SystemNoticeApiModel.createNotice();

  // ✅ 安全地重置表单数据 - 遍历并赋值每个属性
  Object.keys(newFormData).forEach(key => {
    form[key] = newFormData[key];
  });

  // ✅ 明确重置附件相关字段
  const emptyArray: string[] = [];
  form.attachmentIdList = emptyArray;
  form.attachmentIds = '';

  // 重置接收者ID列表
  form.receiverIds = [];

  // 重置附件选择对象
  selectedAttachments.value = [];

  // ✅ 递增 key 值，强制组件重新渲染
  drawerKey.value++;

  // 重置表单验证
  if (formRef.value) {
    nextTick(() => {
      formRef.value?.clearValidate();
    });
  }

  console.log('表单已重置，attachmentIdList:', form.attachmentIdList, 'drawerKey:', drawerKey.value);
}

// 获取角色列表
const getRoleList = async () => {
  try {
    const response = await listRole({ pageNum: 1, pageSize: 1000, status: '0' });
    roleList.value = response.rows || [];
  } catch (error) {
    console.error('获取角色列表失败:', error);
    ElMessage.error('获取角色列表失败');
  }
};

// 监听sendType变化，清空receiverIds
watch(() => form.sendType, (newVal, oldVal) => {
  if (newVal !== oldVal) {
    form.receiverIds = [];

    // 如果切换到ROLE模式，加载角色列表
    if (newVal === 'ROLE') {
      getRoleList();
    }

    // 清除receiverIds的验证错误
    if (formRef.value) {
      nextTick(() => {
        formRef.value?.clearValidate('receiverIds');
      });
    }
  }
});

// 重置按钮操作
const resetQuery = () => {
  Object.assign(queryParams, INIT_QUERY_PARAMS);
  if (queryForm.value) {
    queryForm.value.resetFields()
  }
  handleQuery()
}

////////////////////////////////////////table///开始///////////////////////////////////////

const noticeTable = ref<VxeTableInstance>(); // 初始化表格引用
const toolbarRef = ref<VxeToolbarInstance>()

// 完善 rowConfig 的类型声明
const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'noticeId', // 推荐添加唯一键字段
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
  if (!noticeTable.value) return [];

  const selectRecords = noticeTable.value.getCheckboxRecords();
  ids.value = selectRecords.map(item => item.noticeId);
  selectedRows.value = selectRecords;  // 保存选中的行数据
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

const cellClickEvent: VxeTableEvents.CellClick<SystemNoticeApiModel.SysNotice> = ({ row, column }) => {
  // 可以添加单元格点击处理逻辑
}

// 排序事件
const sortChangeEvent = ({ property, order }: { property: string; order: 'asc' | 'desc' | null }) => {
  queryParams.orderByColumn = property;
  queryParams.isAscDesc = order === 'asc' ? 'asc' : 'desc';
  getList();
};

////////////////////////////////////////table////结束//////////////////////////////////////

// 查询公告通知列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    const response = await listNotice(params)
    noticeList.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    console.error('获取公告通知列表失败:', error)
    ElMessage.error('获取公告通知列表失败')
  } finally {
    loading.value = false
  }
}

// 取消按钮
const cancel = () => {
  open.value = false
  reset()
}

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

// 搜索按钮操作
const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

// 新增按钮操作
const handleAdd = () => {
  // 先打开抽屉
  open.value = true
  readonly.value = false
  title.value = '添加公告'

  // 使用 nextTick 确保抽屉打开后再重置表单
  nextTick(() => {
    reset()
  })
}

// 查看按钮操作
const handleView = async (row: SystemNoticeApiModel.SysNotice) => {
  console.log('🔍 handleView 开始');
  reset()
  readonly.value = true
  title.value = '查看公告'
  openLoading.value = true
  // 🔑 关键修复：不要在这里打开抽屉，等数据加载完后再打开

  const noticeId = row.noticeId
  try {
    console.log('📍 ① 开始调用 getNotice, noticeId:', noticeId);
    const response = await getNotice(noticeId)
    console.log('📍 ② getNotice 返回');

    // 🔑 关键修复：先保存 receiverIds 到临时变量
    const tempReceiverIds = response.data.receiverIds ? [...response.data.receiverIds] : [];
    console.log('📍 ② 临时保存 receiverIds:', tempReceiverIds);

    // 🔑 关键修复：先赋值除了 receiverIds 之外的其他字段
    Object.keys(response.data).forEach(key => {
      if (key === 'receiverIds') return; // 跳过 receiverIds

      const value = response.data[key];
      if (Array.isArray(value)) {
        form[key] = [...value];
      } else if (value !== null && typeof value === 'object') {
        form[key] = { ...value };
      } else {
        form[key] = value;
      }
    });

    console.log('📍 ③ 基本字段赋值完成（不包含 receiverIds）');

    // 如果有附件ID列表，转换为数组格式供组件使用
    if (form.attachmentIds) {
      form.attachmentIdList = form.attachmentIds.split(',').filter(id => id.trim());
    } else {
      form.attachmentIdList = [];
    }

    // 🔑 关键修复：先打开抽屉
    console.log('📍 ④ 打开抽屉');
    open.value = true;

    // 🔑 关键修复：等待抽屉组件渲染完成后，再赋值 receiverIds
    await nextTick();
    console.log('📍 ⑤ 抽屉已打开，开始赋值 receiverIds:', tempReceiverIds);
    form.receiverIds = tempReceiverIds;
    console.log('📍 ⑥ receiverIds 赋值完成');

  } catch (error) {
    console.error('获取公告详情失败:', error)
    ElMessage.error('获取公告详情失败')
  }finally{
    openLoading.value = false
  }
}

// 修改按钮操作
const handleUpdate = async (row: SystemNoticeApiModel.SysNotice) => {
  console.log('🔍 handleUpdate 开始');
  reset() // 清空表单
  console.log('📍 ① reset() 后，form.receiverIds:', form.receiverIds);

  readonly.value = false
  openLoading.value = true
  // 🔑 关键修复：不要在这里打开抽屉，等数据加载完后再打开

  const noticeId = row.noticeId || ids.value[0]
  try {
    console.log('📍 ② 开始调用 getNotice, noticeId:', noticeId);
    const response = await getNotice(noticeId)
    console.log('📍 ③ getNotice 返回，response.data:', response.data);
    console.log('📍 ③ response.data.receiverIds:', response.data.receiverIds);

    // 🔑 关键修复：先保存 receiverIds 到临时变量
    const tempReceiverIds = response.data.receiverIds ? [...response.data.receiverIds] : [];
    console.log('📍 ③ 临时保存 receiverIds:', tempReceiverIds);

    // 🔑 关键修复：先赋值除了 receiverIds 之外的其他字段
    Object.keys(response.data).forEach(key => {
      if (key === 'receiverIds') return; // 跳过 receiverIds

      const value = response.data[key];
      if (Array.isArray(value)) {
        form[key] = [...value];
        console.log(`📍 [赋值] ${key} (数组):`, form[key]);
      } else if (value !== null && typeof value === 'object') {
        form[key] = { ...value };
        console.log(`📍 [赋值] ${key} (对象):`, form[key]);
      } else {
        form[key] = value;
        console.log(`📍 [赋值] ${key} (基本类型):`, form[key]);
      }
    });

    console.log('📍 ④ 基本字段赋值完成（不包含 receiverIds）');

    // ✅ 后端实体类 getter 自动处理 attachmentIds -> attachmentIdList 转换
    // 前端无需手动转换

    // 🔑 关键修复：先打开抽屉
    console.log('📍 ⑤ 打开抽屉');
    open.value = true;

    // 🔑 新增：根据是否已发送设置标题
    if (form.isSent === '1') {
      title.value = '编辑已发送公告（受限模式）';
    } else {
      title.value = '修改公告';
    }

    // 🔑 关键修复：等待抽屉组件渲染完成后，再赋值 receiverIds
    await nextTick();
    console.log('📍 ⑥ 抽屉已打开，开始赋值 receiverIds:', tempReceiverIds);
    form.receiverIds = tempReceiverIds;
    console.log('📍 ⑦ receiverIds 赋值完成，form.receiverIds:', form.receiverIds);

    // 再等待一个 tick，确保组件接收到新值
    await nextTick();
    console.log('📍 ⑧ 所有更新完成');

  } catch (error) {
    console.error('❌ 获取公告详情失败:', error)
    ElMessage.error('获取公告详情失败')
  }finally{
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
    // ✅ 后端实体类 getter/setter 自动处理 attachmentIdList <-> attachmentIds 转换
    // 前端无需手动转换

    if (form.noticeId) {
      await updateNotice(form)
      // 根据是否已发送显示不同的提示信息
      if (form.isSent === '1') {
        ElMessage.success('保存成功，只更新了可修改字段（优先级、过期时间等）')
      } else {
        ElMessage.success('草稿保存成功')
      }
    } else {
      await addNotice(form)
      ElMessage.success('草稿创建成功')
    }

    open.value = false
    getList()
  } catch (error) {
    console.error('提交表单失败:', error)
  } finally {
    openLoading.value = false
  }
}

// 发送公告
const submitSend = async () => {
  if (!formRef.value) return

  const valid = await formRef.value.validate()
  if (!valid) return

  // 如果已发送，提示用户
  if (form.isSent === '1') {
    ElMessage.warning('该公告已发送，无需重复发送')
    return
  }

  try {
    // 根据发送类型显示不同的确认提示
    let confirmMessage = '是否确认发送该公告？'
    if (form.sendType === 'ALL') {
      confirmMessage += '\n将发送给所有用户'
    } else if (form.sendType === 'USER') {
      confirmMessage += `\n将发送给 ${form.receiverIds?.length || 0} 个用户`
    } else if (form.sendType === 'ROLE') {
      confirmMessage += `\n将发送给选中角色的所有用户`
    } else if (form.sendType === 'DEPT') {
      confirmMessage += `\n将发送给选中部门的所有用户`
    }
    confirmMessage += '\n发送后将无法修改标题、内容、附件等关键信息，只能修改优先级和过期时间。'

    await ElMessageBox.confirm(confirmMessage, '确认发送', {
      confirmButtonText: '确定发送',
      cancelButtonText: '取消',
      type: 'warning',
      dangerouslyUseHTMLString: false
    })

    openLoading.value = true

    // 先保存
    if (form.noticeId) {
      await updateNotice(form)
    } else {
      const addRes = await addNotice(form)
      // 更新 form.noticeId，使用后端返回的 ID
      // 注意：后端返回的数据结构是 {code, msg, noticeId}，而不是 {code, msg, data: {noticeId}}
      if (addRes?.noticeId) {
        form.noticeId = addRes.noticeId
      }
    }

    // 再发送
    await sendNotice(form)
    ElMessage.success('消息发送成功！')

    open.value = false
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('发送公告失败:', error)
    }
  } finally {
    openLoading.value = false
  }
}

// 删除按钮操作
const handleDelete = async (row?: SystemNoticeApiModel.SysNotice) => {
  const noticeIds = row?.noticeId || ids.value

  // 检查是否包含已发送的消息
  const rowsToDelete = row ? [row] : selectedRows.value
  const hasSentNotices = rowsToDelete.some(r => r.isSent === '1')

  if (hasSentNotices) {
    ElMessage.warning('已发送的消息不允许删除，只能删除草稿状态的消息')
    return
  }

  try {
    const deleteCount = rowsToDelete.length
    await ElMessageBox.confirm(
      `是否确认删除选中的 ${deleteCount} 条公告？`,
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await delNotice(noticeIds)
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
		const response = await exportNotice(queryParams);

		// 使用 DownloadUtil 处理导出
		const filename = `公告通知数据_${new Date().getTime()}`;
		await DownloadUtil.downloadExcelResponse(response, filename);

		ElMessage.success('导出成功');
	  } catch (error) {
		console.error('导出失败:', error);
		ElMessage.error(error.message || '导出失败');
	  } finally {
		openLoading.value = false;
	  }
}

// 文件上传成功
// 附件选择变化处理
const handleAttachmentChange = (data: any) => {
  // data 可能是单个文件对象或文件对象数组
  selectedAttachments.value = Array.isArray(data) ? data : (data ? [data] : []);
  console.log('选中的附件:', selectedAttachments.value);
}

// 初始化
onMounted(() => {
  getList()

  const $table = noticeTable.value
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

:deep(.el-tabs--border-card) {
  box-shadow: none;
}
</style>
