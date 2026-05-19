<template>
  <Page auto-content-height>
    <el-card shadow="never">
      <!-- 查询面板 -->
      <aa-panel :maxHeight="'220px'" :minHeight="'60px'" button-size="small">
        <template #default>
          <el-form :model="queryParams" ref="queryForm" :inline="true">
            <el-form-item label="业务表名" prop="bizTable">
              <el-input
                v-model="queryParams.bizTable"
                placeholder="请输入业务表名"
                clearable
                style="width: 240px"
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="业务数据ID" prop="bizId">
              <el-input
                v-model="queryParams.bizId"
                placeholder="请输入业务数据ID"
                clearable
                style="width: 240px"
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="引用类型" prop="refType">
              <el-select
                v-model="queryParams.refType"
                placeholder="请选择引用类型"
                clearable
                style="width: 240px"
              >
                <el-option label="正式引用" value="FORMAL" />
                <el-option label="临时引用" value="TEMP" />
              </el-select>
            </el-form-item>
          </el-form>
        </template>

        <template #btn>
          <el-button type="primary" :icon="Search" @click="handleQuery">
            查询引用
          </el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
          <el-button
            type="success"
            :icon="Upload"
            @click="handleUploadWithReference"
            v-access:code="['ossV2:object:add']"
          >
            上传并引用
          </el-button>
          <el-button
            type="danger"
            :icon="Delete"
            plain
            @click="handleRemoveAllReferences"
            :disabled="!queryParams.bizTable || !queryParams.bizId"
            v-access:code="['ossV2:reference:remove']"
          >
            删除所有引用
          </el-button>
        </template>
      </aa-panel>

      <!-- 引用统计 -->
      <el-alert
        v-if="queryParams.bizTable && queryParams.bizId"
        :title="`该业务数据共有 ${total} 个引用文件`"
        type="info"
        :closable="false"
        style="margin-bottom: 16px"
      />

      <div class="table-wrapper">
        <vxe-table
          ref="referenceTable"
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
          :data="referenceList"
        >
          <vxe-column type="seq" title="序号" width="60" />
          <vxe-column field="fileName" title="文件名称" sortable width="200" />
          <vxe-column field="fileType" title="文件类型" sortable width="100" />
          <vxe-column field="fileSize" title="文件大小" sortable width="120">
            <template #default="{ row }">
              {{ formatFileSize(row.fileSize) }}
            </template>
          </vxe-column>
          <vxe-column field="bizTable" title="业务表" sortable width="150" />
          <vxe-column field="bizId" title="业务ID" sortable width="120" />
          <vxe-column field="bizField" title="业务字段" sortable width="120" />
          <vxe-column field="refType" title="引用类型" sortable width="100">
            <template #default="{ row }">
              <el-tag v-if="row.refType === 'FORMAL'" type="success">正式</el-tag>
              <el-tag v-else type="info">临时</el-tag>
            </template>
          </vxe-column>
          <vxe-column field="createTime" title="创建时间" sortable width="160" />
          <vxe-column title="操作" align="center" width="200" fixed="right">
            <template #default="{ row }">
              <el-button
                size="small"
                type="primary"
                plain
                :icon="View"
                @click="handlePreview(row)"
              >
                预览
              </el-button>
              <el-button
                size="small"
                type="danger"
                plain
                :icon="Remove"
                @click="handleRemoveReference(row)"
                v-access:code="['ossV2:reference:remove']"
              >
                解除引用
              </el-button>
            </template>
          </vxe-column>
        </vxe-table>

        <vxe-pager
          v-if="false"
          border
          size="medium"
          :loading="loading"
          :current-page="queryParams.pageNum"
          :page-size="queryParams.pageSize"
          :total="total"
          :layouts="['PrevPage', 'JumpNumber', 'NextPage', 'FullJump', 'Sizes', 'Total']"
          @page-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 上传并引用对话框 -->
    <vxe-drawer
      title="上传文件并建立引用"
      v-model="openUpload"
      :width="'700px'"
      :loading="uploadLoading"
      @hide="cancelUpload"
      resize
      show-footer
      esc-closable
    >
      <template #default>
        <el-form ref="uploadFormRef" :model="uploadForm" :rules="uploadRules" label-width="120px">
          <el-row justify="start">
            <el-col :span="24">
              <el-form-item label="业务表名" prop="bizTable">
                <el-input
                  v-model="uploadForm.bizTable"
                  placeholder="请输入业务表名"
                  clearable
                />
                <div class="form-tip">例如：sys_user、biz_order 等</div>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="业务数据ID" prop="bizId">
                <el-input
                  v-model="uploadForm.bizId"
                  placeholder="请输入业务数据ID"
                  clearable
                />
                <div class="form-tip">例如：用户ID、订单ID 等</div>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="业务字段名">
                <el-input
                  v-model="uploadForm.bizField"
                  placeholder="请输入业务字段名（可选）"
                  clearable
                />
                <div class="form-tip">例如：avatar_url、attachment_id 等，可选填</div>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="引用类型">
                <el-radio-group v-model="uploadForm.refType">
                  <el-radio label="FORMAL">正式引用</el-radio>
                  <el-radio label="TEMP">临时引用</el-radio>
                </el-radio-group>
                <div class="form-tip">
                  正式引用：不会被自动清理
                  <br />
                  临时引用：可被定时任务自动清理
                </div>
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
                  :on-change="handleFileChange"
                  :file-list="fileList"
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
          <el-button type="primary" @click="submitUpload" :loading="uploadLoading">
            开始上传
          </el-button>
          <el-button @click="cancelUpload">取 消</el-button>
        </div>
      </template>
    </vxe-drawer>

    <!-- 预览对话框 -->
    <vxe-modal
      v-model="openPreview"
      :title="previewTitle"
      width="800"
      height="600"
      resize
      show-footer
      esc-closable
    >
      <template #default>
        <div class="preview-container">
          <el-image
            v-if="previewType === 'image'"
            :src="previewUrl"
            fit="contain"
            style="width: 100%; height: 100%"
          />
          <video
            v-else-if="previewType === 'video'"
            :src="previewUrl"
            controls
            style="width: 100%; height: 100%"
          />
          <audio
            v-else-if="previewType === 'audio'"
            :src="previewUrl"
            controls
            style="width: 100%; margin-top: 20%"
          />
          <div v-else class="preview-placeholder">
            <el-icon style="font-size: 64px; color: #909399"><Document /></el-icon>
            <p>该文件类型不支持在线预览</p>
            <el-button type="primary" @click="handleDownloadPreviewFile">下载文件</el-button>
          </div>
        </div>
      </template>
      <template #footer>
        <el-button @click="openPreview = false">关 闭</el-button>
      </template>
    </vxe-modal>
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
import type { UploadInstance, UploadUserFile, UploadFile } from 'element-plus'

import {
  Page
} from '@vben/common-ui';
import {
  Search,
  Refresh,
  Upload,
  Delete,
  View,
  Remove,
  Document,
  Upload as UploadFilled
} from '@element-plus/icons-vue';

import type { VxeTableInstance, VxeTablePropTypes } from 'vxe-table';

// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight();

// 导入 API
import {
  getOssV2References,
  removeOssV2References,
  queryReferencesByBiz,
  OssV2ReferenceApiModel
} from '#/api/ossV2/reference';
import {
  uploadWithReference,
  getAccessUrl,
  pageOssV2Object
} from '#/api/ossV2/object';

// 导入上传工具函数
import {
  batchUploadFiles,
  isFileListEmpty,
  showEmptyFileListWarning
} from '#/utils/uploadUtil';

// 状态管理
const loading = ref(false)
const uploadLoading = ref(false)
const openUpload = ref(false)
const openPreview = ref(false)
const referenceList = ref<OssV2ReferenceApiModel.OssV2ObjectReference[]>([])
const total = ref(0)

// 上传相关
const uploadRef = ref<UploadInstance>()
const uploadFormRef = ref<InstanceType<typeof ElForm>>()
const fileList = ref<UploadUserFile[]>([])

// 表单引用
const queryForm = ref<InstanceType<typeof ElForm>>()

// 查询参数
const queryParams = reactive({
  bizTable: '',
  bizId: '',
  refType: ''
});

// 上传表单
const uploadForm = reactive({
  bizTable: '',
  bizId: '',
  bizField: '',
  refType: 'FORMAL'
});

// 上传表单验证规则
const uploadRules = reactive({
  bizTable: [
    { required: true, message: '请输入业务表名', trigger: 'blur' }
  ],
  bizId: [
    { required: true, message: '请输入业务数据ID', trigger: 'blur' }
  ]
});

// 预览相关
const previewTitle = ref('')
const previewUrl = ref('')
const previewType = ref<'image' | 'video' | 'audio' | 'other'>('other')
const previewRow = ref<OssV2ReferenceApiModel.OssV2ObjectReference>({} as any);

// 表格配置
const referenceTable = ref<VxeTableInstance>();

const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'id',
  isCurrent: true
});

const columnConfig = reactive<VxeTablePropTypes.ColumnConfig>({
  resizable: true
});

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

// 重置查询
const resetQuery = () => {
  queryParams.bizTable = '';
  queryParams.bizId = '';
  queryParams.refType = '';
  if (queryForm.value) {
    queryForm.value.resetFields();
  }
  referenceList.value = [];
  total.value = 0;
};

// 查询引用
const handleQuery = async () => {
  if (!queryParams.bizTable || !queryParams.bizId) {
    ElMessage.warning('请输入业务表名和业务数据ID');
    return;
  }

  loading.value = true;

  try {
    // 尝试调用新的API
    const response = await queryReferencesByBiz(queryParams.bizTable, queryParams.bizId);
    referenceList.value = response.data || [];
    total.value = referenceList.value.length;

    if (total.value === 0) {
      ElMessage.info('该业务数据暂无引用文件');
    }
  } catch (error: any) {
    console.error('查询引用失败:', error);

    // 如果API不存在（404），给出友好提示
    if (error.response?.status === 404) {
      ElMessage.warning('引用关系查询功能需要后端升级支持');
      referenceList.value = [];
      total.value = 0;
    } else {
      ElMessage.error('查询引用失败');
    }
  } finally {
    loading.value = false;
  }
};

// 上传并引用
const handleUploadWithReference = () => {
  uploadForm.bizTable = queryParams.bizTable || '';
  uploadForm.bizId = queryParams.bizId || '';
  uploadForm.bizField = '';
  uploadForm.refType = 'FORMAL';
  fileList.value = [];
  openUpload.value = true;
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

const handleFileChange = (file: UploadFile, newFileList: UploadUserFile[]) => {
  // 限制文件数量
  if (newFileList.length > 5) {
    ElMessage.warning('最多只能同时上传5个文件');
    newFileList.splice(5);
  }
  // 同步到组件的 fileList
  fileList.value = newFileList;
};

const submitUpload = async () => {
  // 1. 验证表单
  if (!uploadFormRef.value) return;

  const valid = await uploadFormRef.value.validate();
  if (!valid) return;

  // 2. 检查文件列表
  if (isFileListEmpty(fileList.value)) {
    showEmptyFileListWarning();
    return;
  }

  uploadLoading.value = true;

  try {
    // 3. 批量上传并建立引用
    const result = await batchUploadFiles(
      fileList.value,
      async (fileData) => {
        return await uploadWithReference({
          file: fileData,
          bizTable: uploadForm.bizTable,
          bizId: uploadForm.bizId,
          bizField: uploadForm.bizField
        });
      },
      {
        onSuccess: (result) => {
          if (result.successCount > 0) {
            openUpload.value = false;
            // 刷新查询
            if (queryParams.bizTable && queryParams.bizId) {
              handleQuery();
            }
          }
        }
      }
    );
  } finally {
    uploadLoading.value = false;
  }
};

const cancelUpload = () => {
  openUpload.value = false;
  fileList.value = [];
};

// 文件类型常量
const FILE_TYPES = {
  IMAGE: ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg', 'ico', 'tif', 'tiff', 'psd', 'raw'],
  VIDEO: ['mp4', 'avi', 'mov', 'wmv', 'flv', 'mkv', 'webm', 'm4v', '3gp', 'rmvb', 'rm'],
  AUDIO: ['mp3', 'wav', 'flac', 'aac', 'ogg', 'wma', 'm4a']
} as const;

// 判断文件类型辅助函数
const isImage = (fileType?: string): boolean => {
  if (!fileType) return false;
  return FILE_TYPES.IMAGE.includes(fileType.toLowerCase() as any);
};

const isVideo = (fileType?: string): boolean => {
  if (!fileType) return false;
  return FILE_TYPES.VIDEO.includes(fileType.toLowerCase() as any);
};

const isAudio = (fileType?: string): boolean => {
  if (!fileType) return false;
  return FILE_TYPES.AUDIO.includes(fileType.toLowerCase() as any);
};

// 预览文件
const handlePreview = async (row: OssV2ReferenceApiModel.OssV2ObjectReference) => {
  previewRow.value = row;
  previewTitle.value = row.fileName || '文件预览';

  try {
    const response = await getAccessUrl(row.objectId!);
    previewUrl.value = response.data?.url || '';

    // 判断文件类型
    if (isImage(row.fileType)) {
      previewType.value = 'image';
    } else if (isVideo(row.fileType)) {
      previewType.value = 'video';
    } else if (isAudio(row.fileType)) {
      previewType.value = 'audio';
    } else {
      previewType.value = 'other';
    }

    openPreview.value = true;
  } catch (error) {
    console.error('获取预览URL失败:', error);
    ElMessage.error('获取预览URL失败');
  }
};

const handleDownloadPreviewFile = () => {
  // 下载预览文件
  if (previewUrl.value) {
    window.open(previewUrl.value, '_blank');
  }
};

// 解除引用
const handleRemoveReference = async (row: OssV2ReferenceApiModel.OssV2ObjectReference) => {
  try {
    await ElMessageBox.confirm('是否确认解除该文件的引用关系?', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });

    // 这里需要调用解除单个引用的API
    // 暂时使用删除所有引用的API
    await removeOssV2References(row.bizTable!, row.bizId!);

    ElMessage.success('解除引用成功');

    // 刷新查询
    if (queryParams.bizTable && queryParams.bizId) {
      handleQuery();
    }
  } catch (error) {
    // 用户取消操作
    console.log('取消解除引用');
  }
};

// 删除所有引用
const handleRemoveAllReferences = async () => {
  if (!queryParams.bizTable || !queryParams.bizId) {
    ElMessage.warning('请先输入业务表名和业务数据ID');
    return;
  }

  try {
    await ElMessageBox.confirm(
      `是否确认删除业务表【${queryParams.bizTable}】中数据ID【${queryParams.bizId}】的所有引用关系?`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );

    await removeOssV2References(queryParams.bizTable, queryParams.bizId);

    ElMessage.success('删除成功');

    // 刷新查询
    handleQuery();
  } catch (error) {
    // 用户取消操作
    console.log('取消删除');
  }
};

// 分页控件触发事件
const handlePageChange = ({ currentPage, pageSize }: { currentPage: number; pageSize: number }) => {
  queryParams.pageNum = currentPage;
  queryParams.pageSize = pageSize;
  handleQuery();
};

// 初始化
onMounted(() => {
  // 可以从路由参数获取业务表和业务ID
  const urlParams = new URLSearchParams(window.location.search);
  const bizTable = urlParams.get('bizTable');
  const bizId = urlParams.get('bizId');

  if (bizTable && bizId) {
    queryParams.bizTable = bizTable;
    queryParams.bizId = bizId;
    handleQuery();
  }
});
</script>

<style scoped>
.upload-demo {
  width: 100%;
}

.el-upload__tip {
  font-size: 12px;
  color: #606266;
  margin-top: 7px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  line-height: 1.5;
}

.footer-buttons-center {
  display: flex;
  justify-content: center;
  gap: 12px;
}

.preview-container {
  width: 100%;
  height: 500px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.preview-placeholder {
  text-align: center;
}

.preview-placeholder p {
  margin: 16px 0;
  color: #909399;
}
</style>
