<template>
  <Page auto-content-height>
    <el-card shadow="never">
      <!-- 查询面板 -->
      <aa-panel :maxHeight="'220px'" :minHeight="'60px'" button-size="small">
        <template #default>
          <el-form :model="queryParams" ref="queryForm" :inline="true">
            <el-form-item label="存储类型" prop="storeType">
              <aa-dict-select 
                v-model="queryParams.storeType" 
                dictType="oss_store_type" 
                placeholder="请选择存储类型"
                :selectStyle="{ width: '240px' }"
                clearable
              ></aa-dict-select>
            </el-form-item>
            <el-form-item label="文件类型" prop="fileType">
              <el-input 
                v-model="queryParams.fileType" 
                placeholder="请输入文件类型" 
                clearable 
                style="width: 240px"
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="文件名称" prop="fileName">
              <el-input 
                v-model="queryParams.fileName" 
                placeholder="请输入文件名称" 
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
            搜索
          </el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </template>
      </aa-panel>
      
      <!-- 工具栏 -->
      <vxe-toolbar ref="toolbarRef" custom>
        <template #buttons>
          <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
              <el-button 
                type="primary" 
                :icon="Upload" 
                plain
                @click="handleAdd" 
                v-access:code="['oss:object:add']"
              >
                上传
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button 
                type="danger" 
                :icon="Delete" 
                plain 
                :disabled="multiple"
                @click="handleDelete" 
                v-access:code="['oss:object:remove']"
              >
                删除
              </el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button 
                type="warning" 
                :icon="Download" 
                plain
                @click="handleExport" 
                v-access:code="['oss:object:export']"
              >
                导出
              </el-button>
            </el-col>
          </el-row>
        </template>
      </vxe-toolbar>
      
      <div class="table-wrapper">
        <vxe-table
          ref="objectTable"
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
          :data="objectList"
          :sort-config="{trigger: 'cell', orders: ['desc', 'asc', null], remote: true}"
          @checkbox-all="selectAllEvent"
          @checkbox-change="handleSelectionChange"
          @sort-change="sortChangeEvent"
        >
          <vxe-column type="checkbox" width="40" />
          <vxe-column type="seq" title="序号" width="60" />
          <vxe-column field="fileName" title="文件名称" sortable width="120" />
          <vxe-column field="logo" title="缩略图" width="100">
            <template #default="{ row }">
              <el-image
                style="width: 32px; height: 32px"
                :src="row.logo"
                :preview-src-list="[row.logo]"
                lazy
                v-if="row.logo"
              >
                <template #error>
                  <div class="image-slot">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
              <span v-else>-</span>
            </template>
          </vxe-column>
          <vxe-column field="fileType" title="文件类型" sortable width="100"/>
          <vxe-column field="storeType" title="存储类型" sortable width="120">
            <template #default="{ row }">
              <aa-dict-view :value="row.storeType" dictType="oss_store_type" tag-type="info"></aa-dict-view>
            </template>
          </vxe-column>
          <vxe-column field="fileUrl" title="文件链接" sortable width="180">
            <template #default="{ row }">
              <a 
                :href="row.fileUrl" 
                class="link" 
                target="_blank"
                v-if="row.fileUrl"
              >
                {{ formatUrlDisplay(row.fileUrl) }}
              </a>
              <span v-else>-</span>
            </template>
          </vxe-column>
          <vxe-column field="fileSize" title="文件大小" sortable width="100">
            <template #default="{ row }">
              {{ formatFileSize(row.fileSize) }}
            </template>
          </vxe-column>
          <vxe-column field="remark" title="文件备注" sortable width="180"/>
		  <vxe-column field="bizTable" title="业务表" sortable  width="100"/>
		  <vxe-column field="bizId" title="业务id" sortable  width="100"/>
		  <vxe-column field="bizType" title="业务状态" sortable  width="100"/>
          <vxe-column field="userId" title="操作用户" sortable  width="120"/>
          <vxe-column field="updateTime" title="更新时间" sortable width="120"/>
          <vxe-column title="操作" align="center" width="200" fixed="right">
            <template #default="{ row }">
              <el-button
                size="small"
                type="info"
                plain
                :icon="Download"
                @click="handleDownload(row)"
                v-access:code="['oss:object:download']"
              >
                下载
              </el-button>
              <el-button
                size="small"
                type="success"
                plain
                :icon="Edit"
                @click="handleUpdate(row)"
                v-access:code="['oss:object:edit']"
              >
                修改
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
          :layouts="['PrevPage', 'JumpNumber', 'NextPage', 'FullJump', 'Sizes', 'Total']"
          @page-change="handlePageChange"
        >
        </vxe-pager>
      </div>
    </el-card>
    
    <!-- 修改文件备注对话框 -->
    <vxe-drawer 
      :title="title" 
      v-model="open" 
      :width="drawerWidth" 
      :loading="openLoading" 
      @hide="cancel" 
      resize 
      show-footer 
      esc-closable
    >
      <template #default>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
          <el-row justify="start">
            <el-col :span="24">
              <el-form-item label="文件备注" prop="remark">
                <el-input 
                  v-model="form.remark" 
                  type="textarea" 
                  placeholder="请输入文件备注" 
                  show-word-limit 
                  maxlength="200"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
      <template #footer>
        <div class="footer-buttons-center">
          <el-button type="primary" @click="submitForm" :loading="openLoading">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </vxe-drawer>
    
    <!-- 上传文件对话框 -->
    <vxe-drawer 
      title="上传文件" 
      v-model="openUpload" 
      :width="'700px'" 
      :loading="uploadLoading" 
      @hide="cancelUpload" 
      resize 
      show-footer 
      esc-closable
    >
      <template #default>
        <el-form ref="uploadFormRef" :model="uploadForm" label-width="120px">
          <el-row justify="start">
            <el-col :span="24">
              <el-form-item label="文件备注" prop="remark">
                <el-input 
                  v-model="uploadForm.remark" 
                  placeholder="请输入文件备注" 
                  clearable
                />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="上传文件">
                <el-upload
                  ref="uploadRef"
                  class="upload-demo"
                  drag
                  multiple
                  :limit="5"
                  :on-exceed="handleExceed"
                  :before-upload="beforeUpload"
                  :auto-upload="false"
                  :on-success="handleUploadSuccess"
                  :on-error="handleUploadError"
                  :action="uploadUrl"
                  :headers="headers"
                  :data="uploadForm"
                >
                  <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                  <div class="el-upload__text">
                    将文件拖到此处，或<em>点击上传</em>
                  </div>
                  <template #tip>
                    <div class="el-upload__tip">
                      可上传任意格式文件，最多上传5个，且每个不超过100MB
                    </div>
                  </template>
                </el-upload>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
      <template #footer>
        <div class="footer-buttons-center">
          <el-button type="primary" @click="submitUpload" :loading="uploadLoading">开始上传</el-button>
          <el-button @click="cancelUpload">取 消</el-button>
        </div>
      </template>
    </vxe-drawer>
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElForm, ElMessage, ElMessageBox} from 'element-plus'

import type { UploadInstance } from 'element-plus'

import { 
  Page, 
  useVbenDrawer 
} from '@vben/common-ui';
import { 
  Search, 
  Refresh, 
  Upload, 
  Edit, 
  Delete, 
  Download,
  Picture,
  Upload as UploadFilled
} from '@element-plus/icons-vue';

import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table';

// 工具函数
import { DownloadUtil } from '#/utils/downloadUtil'
// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight();
// 使用响应式 drawer 宽度
import { useResponsiveDrawer } from '#/utils/drawerResponsive' 
const { drawerWidth } = useResponsiveDrawer('500px')

// 导入 OSS 对象 API
import {
  pageObject,
  getObject,
  delObject,
  addObject,
  updateObject,
  exportObject,
  getUploadUrl,
  downloadFile,
  OssObjectApiModel
} from '#/api/oss/ossObject';

// 状态管理
const loading = ref(true)
const open = ref(false)
const openUpload = ref(false)
const openLoading = ref(false)
const uploadLoading = ref(false)
const total = ref(0)
const objectList = ref<OssObjectApiModel.OssObject[]>([])
const ids = ref<string[]>([])
const multiple = ref(true)
const single = ref(true)

// 上传相关
const uploadUrl = ref(getUploadUrl())
const headers = ref<Record<string, string>>({})
const uploadRef = ref<UploadInstance>()
const uploadFormRef = ref<InstanceType<typeof ElForm>>()

// 表单引用
const formRef = ref<InstanceType<typeof ElForm>>()
const queryForm = ref<InstanceType<typeof ElForm>>()

// 表单初始化
const INIT_FORM_DATA = OssObjectApiModel.createOssObject();
const form = reactive<OssObjectApiModel.OssObject>({ ...INIT_FORM_DATA });

// 上传表单
const uploadForm = reactive<OssObjectApiModel.UploadParams>({
  remark: ''
});

// 查询参数初始化
const INIT_QUERY_PARAMS = OssObjectApiModel.createOssObjectQuery();
const queryParams = reactive<OssObjectApiModel.OssObjectQuery>({ ...INIT_QUERY_PARAMS });

// 表单验证规则
const rules = reactive({
  remark: [
    { max: 200, message: '备注不能超过200个字符', trigger: 'blur' }
  ]
})

// 标题
const title = ref('')

// 设置请求头（如果需要认证）
const setAuthHeaders = () => {
  // 这里可以根据实际需求设置认证头
  // 例如：headers.value['Authorization'] = `Bearer ${token}`
}

// 格式化文件大小
const formatFileSize = (size?: number): string => {
  if (!size) return '-';
  
  const units = ['B', 'KB', 'MB', 'GB', 'TB'];
  let index = 0;
  let fileSize = size;
  
  while (fileSize >= 1024 && index < units.length - 1) {
    fileSize /= 1024;
    index++;
  }
  
  return `${fileSize.toFixed(2)} ${units[index]}`;
};

// 格式化URL显示
const formatUrlDisplay = (url: string): string => {
  try {
    const urlObj = new URL(url);
    return urlObj.pathname.split('/').pop() || url;
  } catch {
    return url;
  }
};

// 表单重置
const reset = () => {
  const newFormData = OssObjectApiModel.createOssObject();
  Object.keys(form).forEach(key => {
    delete form[key];
  });
  Object.assign(form, newFormData);
  
  if (formRef.value) {
    nextTick(() => {
      formRef.value?.clearValidate();
    });
  }
};

// 重置上传表单
const resetUploadForm = () => {
  uploadForm.remark = '';
  if (uploadRef.value) {
    uploadRef.value.clearFiles();
  }
  if (uploadFormRef.value) {
    uploadFormRef.value.clearValidate();
  }
};

// 重置按钮操作
const resetQuery = () => {
  Object.assign(queryParams, INIT_QUERY_PARAMS);
  if (queryForm.value) {
    queryForm.value.resetFields();
  }
  handleQuery();
};

////////////////////////////////////////table///开始///////////////////////////////////////

const objectTable = ref<VxeTableInstance>();
const toolbarRef = ref<VxeToolbarInstance>()

// 表格配置
const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'id',
  isCurrent: true,
  isChecked: true
});

const columnConfig = reactive<VxeTablePropTypes.ColumnConfig>({
  resizable: true
});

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
  if (!objectTable.value) return [];
  
  const selectRecords = objectTable.value.getCheckboxRecords();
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

// 排序事件
const sortChangeEvent = ({ property, order }: { property: string; order: 'asc' | 'desc' | null }) => {
  queryParams.orderByColumn = property;
  queryParams.isAscDesc = order === 'asc' ? 'asc' : 'desc';
  getList();
};

////////////////////////////////////////table////结束//////////////////////////////////////

// 查询OSS对象列表
const getList = async () => {
  loading.value = true;
  try {
    const params = { ...queryParams };
    const response = await pageObject(params);
    objectList.value = response.rows || [];
    total.value = response.total || 0;
  } catch (error) {
    console.error('获取OSS对象列表失败:', error);
    ElMessage.error('获取列表失败');
  } finally {
    loading.value = false;
  }
};

// 取消按钮
const cancel = () => {
  open.value = false;
  reset();
};

// 取消上传
const cancelUpload = () => {
  openUpload.value = false;
  resetUploadForm();
  uploadLoading.value = false;
};

// 搜索按钮操作
const handleQuery = () => {
  queryParams.pageNum = 1;
  getList();
};

// 新增按钮操作（打开上传对话框）
const handleAdd = () => {
  resetUploadForm();
  setAuthHeaders();
  openUpload.value = true;
  uploadLoading.value = false;
};

// 下载文件
const handleDownload = async (row: OssObjectApiModel.OssObject) => {
  if (!row.fileUrl) {
    ElMessage.warning('文件链接不存在');
    return;
  }
  
  try {
    openLoading.value = true;
    await downloadFile(row.fileUrl, row.fileName || '', row.fileType);
    ElMessage.success('下载开始');
  } catch (error) {
    console.error('下载失败:', error);
    ElMessage.error('下载失败');
  } finally {
    openLoading.value = false;
  }
};

// 修改按钮操作
const handleUpdate = async (row: OssObjectApiModel.OssObject) => {
  reset();
  open.value = true;
  title.value = '修改文件备注';
  openLoading.value = true;
  
  const id = row.id || ids.value[0];
  try {
    const response = await getObject(id);
    Object.assign(form, response.data);
  } catch (error) {
    console.error('获取文件详情失败:', error);
    ElMessage.error('获取详情失败');
  } finally {
    openLoading.value = false;
  }
};

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return;
  
  const valid = await formRef.value.validate();
  if (!valid) return;
  
  openLoading.value = true;
  try {
    if (form.id) {
      await updateObject(form);
      ElMessage.success('修改成功');
    } else {
      await addObject(form);
      ElMessage.success('新增成功');
    }
    
    open.value = false;
    getList();
  } catch (error) {
    console.error('提交表单失败:', error);
  } finally {
    openLoading.value = false;
  }
};

// 删除按钮操作
const handleDelete = async (row?: OssObjectApiModel.OssObject) => {
  const objectIds = row?.id || ids.value.join(',');
  
  if (!objectIds) {
    ElMessage.warning('请选择要删除的文件');
    return;
  }
  
  try {
    await ElMessageBox.confirm('是否确认删除选中的文件?', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await delObject(objectIds);
    ElMessage.success('删除成功');
    getList();
  } catch (error) {
    // 用户取消操作
    console.log('取消删除');
  }
};

// 导出按钮操作
const handleExport = async () => {
  try {
    openLoading.value = true;
    const response = await exportObject(queryParams);
    
    // 使用 DownloadUtil 处理导出
    const filename = `OSS对象数据_${new Date().getTime()}`;
    await DownloadUtil.downloadExcelResponse(response, filename);
    
    ElMessage.success('导出成功');
  } catch (error) {
    console.error('导出失败:', error);
    ElMessage.error(error.message || '导出失败');
  } finally {
    openLoading.value = false;
  }
};

// 上传相关方法
const beforeUpload = (file: File): boolean => {
  const isLt100M = file.size / 1024 / 1024 < 100;
  if (!isLt100M) {
    ElMessage.error('上传文件大小不能超过 100MB!');
    return false;
  }
  return true;
};

const handleExceed = () => {
  ElMessage.warning('最多只能同时上传5个文件');
};

const submitUpload = () => {
  if (!uploadRef.value) return;
  
  if (uploadRef.value.uploadFiles.length === 0) {
    ElMessage.warning('请选择要上传的文件');
    return;
  }
  
  uploadLoading.value = true;
  uploadRef.value.submit();
};

const handleUploadSuccess = (response: OssObjectApiModel.UploadResponse) => {
  if (response.code === 200) {
    ElMessage.success('上传成功');
    openUpload.value = false;
    getList();
  } else {
    ElMessage.error(response.msg || '上传失败');
  }
  uploadLoading.value = false;
  resetUploadForm();
};

const handleUploadError = (error: any) => {
  console.error('上传失败:', error);
  ElMessage.error('上传失败');
  uploadLoading.value = false;
};

// 初始化
onMounted(() => {
  getList();
  setAuthHeaders();
  
  const $table = objectTable.value;
  const $toolbar = toolbarRef.value;
  if ($table && $toolbar) {
    $table.connect($toolbar);
  }
});
</script>

<style scoped>
.link {
  color: #409eff;
  text-decoration: none;
}

.link:hover {
  text-decoration: underline;
}

.upload-demo {
  width: 100%;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 32px;
  height: 32px;
  background: #f5f7fa;
  color: #909399;
  font-size: 20px;
}

.el-upload__tip {
  font-size: 12px;
  color: #606266;
  margin-top: 7px;
}

.footer-buttons-center {
  display: flex;
  justify-content: center;
  gap: 12px;
}
</style>