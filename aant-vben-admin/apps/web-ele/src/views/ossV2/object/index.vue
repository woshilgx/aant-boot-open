<template>
  <Page auto-content-height>
    <el-card shadow="never">
      <!-- 查询面板 -->
      <aa-panel :maxHeight="'220px'" :minHeight="'60px'" button-size="small">
        <template #default>
          <el-form :model="queryParams" ref="queryForm" :inline="true">
            <el-form-item label="文件名称" prop="fileName">
              <el-input
                v-model="queryParams.fileName"
                placeholder="请输入文件名称"
                clearable
                style="width: 240px"
                @keyup.enter="handleQuery"
              />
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
            <el-form-item label="访问级别" prop="accessLevel">
              <el-select
                v-model="queryParams.accessLevel"
                placeholder="请选择访问级别"
                clearable
                style="width: 240px"
              >
                <el-option label="公开" value="PUBLIC" />
                <el-option label="私有" value="PRIVATE" />
              </el-select>
            </el-form-item>
            <el-form-item label="文件夹" prop="folderId">
              <el-tree-select
                v-model="queryParams.folderId"
                :data="folderTree"
                :props="{ value: 'id', label: 'folderName', children: 'children' }"
                placeholder="请选择文件夹"
                clearable
                check-strictly
                style="width: 240px"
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
                v-access:code="['ossV2:object:add']"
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
                v-access:code="['ossV2:object:remove']"
              >
                删除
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
          @cell-dblclick="handleCellDblclick"
        >
          <vxe-column type="checkbox" width="40" />
          <vxe-column type="seq" title="序号" width="60" />
          <vxe-column field="fileName" title="文件名称" sortable width="200" />
          <vxe-column title="缩略图" width="100">
            <template #default="{ row }">
              <!-- 图片类型：使用 VxeImage 组件 -->
              <vxe-image
                v-if="isImage(row.fileType) && row.fileUrl"
                :src="row.fileUrl"
                width="36"
                height="36"
                fit="cover"
                class="cursor-pointer"
                :show-preview="row.accessLevel === 'PUBLIC'"
                @click="handleImageClick(row)"
              ></vxe-image>
              <!-- 视频类型 -->
              <div v-else-if="isVideo(row.fileType)" style="font-size: 24px; line-height: 36px;">🎥</div>
              <!-- PDF类型 -->
              <div v-else-if="isPDF(row.fileType)" style="font-size: 24px; line-height: 36px;">📄</div>
			  <!-- Office类型 -->
			  <div v-else-if="isOfficeDocument(row.fileType)" style="font-size: 24px; line-height: 36px;">📄</div>
              <!-- 其他类型 -->
              <span v-else style="color: #909399;">-</span>
            </template>
          </vxe-column>
          <vxe-column field="fileSize" title="文件大小" sortable width="100">
            <template #default="{ row }">
              {{ row.fileSizeFormat || formatFileSize(row.fileSize) }}
            </template>
          </vxe-column>
          <vxe-column field="fileType" title="文件类型" sortable width="100" />
          <vxe-column field="accessLevel" title="访问级别" sortable width="100">
            <template #default="{ row }">
              <el-tag v-if="row.accessLevel === 'PUBLIC'" type="success">公开</el-tag>
              <el-tag v-else type="info">私有</el-tag>
            </template>
          </vxe-column>
          <vxe-column field="folderName" title="文件夹" sortable width="150" />
          <vxe-column field="refCount" title="引用数" sortable width="80" align="center" />
          <vxe-column field="isCanDelete" title="可删除" width="80" align="center">
            <template #default="{ row }">
              <el-icon v-if="row.isCanDelete" style="color: #67c23a; font-size: 18px">
                <CircleCheck />
              </el-icon>
              <el-icon v-else style="color: #f56c6c; font-size: 18px">
                <CircleClose />
              </el-icon>
            </template>
          </vxe-column>
          <vxe-column field="createTime" title="创建时间" sortable width="160" />
          <vxe-column title="操作" align="center" width="250" fixed="right">
            <template #default="{ row }">
              <el-button
                size="small"
                type="primary"
                plain
                :icon="View"
                @click="handlePreview(row)"
                v-access:code="['ossV2:object:preview']"
              >
                预览
              </el-button>
              <el-button
                size="small"
                type="info"
                plain
                :icon="Download"
                @click="handleDownload(row)"
                v-access:code="['ossV2:object:download']"
              >
                下载
              </el-button>
              <el-dropdown @command="(cmd) => handleDropdownCommand(cmd, row)" style="padding-left: 8px;">
                <el-button size="small" plain>
                  更多<el-icon class="el-icon--right"><arrow-down /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="copyUrl" :icon="CopyDocument">
                      复制URL
                    </el-dropdown-item>
                    <el-dropdown-item command="references" :icon="Link">
                      查看引用
                    </el-dropdown-item>
                    <el-dropdown-item command="delete" :icon="Delete" divided>
                      删除
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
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
        />
      </div>
    </el-card>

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
              <el-form-item label="访问级别" prop="accessLevel">
                <el-radio-group v-model="uploadForm.accessLevel">
                  <el-radio label="PUBLIC">公开</el-radio>
                  <el-radio label="PRIVATE">私有</el-radio>
                </el-radio-group>
                <div class="form-tip">
                  公开文件可直接访问，私有文件需要通过Token验证
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="选择文件夹">
                <el-tree-select
                  v-model="uploadForm.folderId"
                  :data="folderTree"
                  :props="{ value: 'id', label: 'folderName', children: 'children' }"
                  placeholder="默认文件夹"
                  clearable
                  check-strictly
                  style="width: 100%"
                  show-checkbox
                />
                <div class="form-tip">不选择则上传到默认文件夹</div>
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

    <!-- 文件预览对话框 -->
    <vxe-drawer
      :title="previewTitle"
      v-model="openPreview"
      :width="'80%'"
      resize
      show-footer
      esc-closable
    >
      <template #default>
        <div class="preview-container">
          <!-- 图片预览 -->
          <el-image
            v-if="previewType === 'image'"
            :src="previewUrl"
            fit="contain"
            style="width: 100%; height: 100%"
          />
          <!-- PDF预览 -->
          <iframe v-else-if="previewType === 'pdf'" :src="previewUrl" style="width: 100%; height: 100%; border: none"></iframe>
          <!-- 视频预览 -->
          <video
            v-else-if="previewType === 'video'"
            :src="previewUrl"
            controls
            style="width: 100%; height: 100%"
          />
          <!-- 音频预览 -->
          <audio
            v-else-if="previewType === 'audio'"
            :src="previewUrl"
            controls
            style="width: 100%; margin-top: 20%"
          />
          <!-- 其他文件类型 -->
          <div v-else class="preview-placeholder">
            <el-icon style="font-size: 64px; color: #909399"><Document /></el-icon>
            <p>该文件类型不支持在线预览</p>
            <el-button type="primary" @click="handleDownload(previewRow)">下载文件</el-button>
          </div>
        </div>
      </template>
      <template #footer>
        <div class="footer-buttons-center">
          <el-button @click="openPreview = false">关 闭</el-button>
        </div>
      </template>
    </vxe-drawer>

    <!-- 引用关系对话框 -->
    <vxe-drawer
      title="引用关系"
      v-model="openReferences"
      :width="'600px'"
      :loading="referencesLoading"
      resize
      show-footer
      esc-closable
    >
      <template #default>
        <el-table :data="referencesList" border>
          <el-table-column prop="bizTable" label="业务表" width="150" />
          <el-table-column prop="bizId" label="业务ID" width="120" />
          <el-table-column prop="bizField" label="业务字段" width="120" />
          <el-table-column prop="refType" label="引用类型" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.refType === 'FORMAL'" type="success">正式</el-tag>
              <el-tag v-else type="info">临时</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" />
        </el-table>
      </template>
      <template #footer>
        <div class="footer-buttons-center">
          <el-button @click="openReferences = false">关 闭</el-button>
        </div>
      </template>
    </vxe-drawer>
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
import type { UploadInstance, UploadUserFile, UploadFile } from 'element-plus'

import {
  Page,
  useVbenDrawer
} from '@vben/common-ui';
import {
  Search,
  Refresh,
  Upload,
  Delete,
  Download,
  Picture,
  VideoCamera,
  Document,
  View,
  CopyDocument,
  Link,
  ArrowDown,
  CircleCheck,
  CircleClose,
  Loading,
  Upload as UploadFilled
} from '@element-plus/icons-vue';


import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table';

// 工具函数
import { DownloadUtil } from '#/utils/downloadUtil'
// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight();

// 导入 ossV2 API
import {
  pageOssV2Object,
  getOssV2Object,
  deleteOssV2Object,
  batchDeleteOssV2Object,
  uploadToDefaultFolder,
  uploadToFolder,
  getAccessUrl,
  batchGetAccessUrl,
  downloadOssV2Object,
  downloadFileByUrl,
  OssV2ObjectApiModel
} from '#/api/ossV2/object';
import { getOssV2FolderTree } from '#/api/ossV2/folder';
import { getOssV2References } from '#/api/ossV2/reference';

// 导入上传工具函数
import {
  batchUploadFiles,
  isFileListEmpty,
  showEmptyFileListWarning
} from '#/utils/uploadUtil';

// 状态管理
const loading = ref(true)
const uploadLoading = ref(false)
const referencesLoading = ref(false)
const openUpload = ref(false)
const openPreview = ref(false)
const openReferences = ref(false)
const total = ref(0)
const objectList = ref<OssV2ObjectApiModel.OssV2Object[]>([])
const folderTree = ref<OssV2ObjectApiModel.OssV2Object[]>([])
const referencesList = ref<OssV2ObjectApiModel.OssV2ObjectReference[]>([])
const ids = ref<string[]>([])
const multiple = ref(true)
const single = ref(true)

// 上传相关
const uploadRef = ref<UploadInstance>()
const uploadFormRef = ref<InstanceType<typeof ElForm>>()
const fileList = ref<UploadUserFile[]>([])

// 表单引用
const queryForm = ref<InstanceType<typeof ElForm>>()

// 上传表单
const uploadForm = reactive({
  accessLevel: 'PRIVATE' as 'PUBLIC' | 'PRIVATE',
  folderId: ''
});

// 预览相关
const previewTitle = ref('')
const previewUrl = ref('')
const previewType = ref<'image' | 'pdf' | 'video' | 'audio' | 'other'>('other')
const previewRow = ref<OssV2ObjectApiModel.OssV2Object>({} as OssV2ObjectApiModel.OssV2Object);

// 查询参数初始化
const INIT_QUERY_PARAMS = OssV2ObjectApiModel.createOssV2ObjectQuery();
const queryParams = reactive<OssV2ObjectApiModel.OssV2ObjectQuery>({ ...INIT_QUERY_PARAMS });

// 表格配置
const objectTable = ref<VxeTableInstance>();
const toolbarRef = ref<VxeToolbarInstance>()

const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
  isHover: true,
  keyField: 'id',
  isCurrent: true,
  isChecked: true
});

const columnConfig = reactive<VxeTablePropTypes.ColumnConfig>({
  resizable: true
});

// 文件类型常量
const FILE_TYPES = {
  IMAGE: ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg', 'ico', 'tif', 'tiff', 'psd', 'raw'],
  VIDEO: ['mp4', 'avi', 'mov', 'wmv', 'flv', 'mkv', 'webm', 'm4v', '3gp', 'rmvb', 'rm'],
  AUDIO: ['mp3', 'wav', 'flac', 'aac', 'ogg', 'wma', 'm4a'],
  DOCUMENT: ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'txt', 'rtf'],
  ARCHIVE: ['zip', 'rar', '7z', 'tar', 'gz', 'bz2']
} as const;

// 判断文件类型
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

const isPDF = (fileType?: string): boolean => {
  return fileType?.toLowerCase() === 'pdf';
};

const isOfficeDocument = (fileType?: string): boolean => {
  if (!fileType) return false;
  const officeTypes = ['doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx'];
  return officeTypes.includes(fileType.toLowerCase());
};

// 图片缩略图点击预览 - 调用现有的预览功能
const handleImagePreview = async (objectId: string) => {
  // 根据 objectId 查找对应的行数据
  const row = objectList.value.find(item => item.id === objectId);
  if (row) {
    // 调用现有的预览函数（会重新获取 token）
    await handlePreview(row);
  }
};

/**
 * 处理图片点击事件
 * 根据访问级别选择预览方式
 * - PUBLIC：使用原生预览（已通过 show-preview 自动触发）
 * - PRIVATE：重新获取URL后使用编程式预览
 */
const handleImageClick = async (row: OssV2ObjectApiModel.OssV2Object) => {
  // 私有图片需要重新获取token
  if (row.accessLevel === 'PRIVATE') {
    await handlePrivateImagePreview(row);
  }
  // 公开图片不需要处理，原生预览会自动触发
};

/**
 * 私有图片预览（需要重新获取token）
 */
const handlePrivateImagePreview = async (row: OssV2ObjectApiModel.OssV2Object) => {
  try {
    // 1. 获取新的访问URL（带新token）
    const response = await getAccessUrl(row.id!);
    const newUrl = response.data?.url;

    if (!newUrl) {
      ElMessage.warning('无法获取预览URL');
      return;
    }

    // 2. 调用 VxeUI 预览API
    const { VxeUI } = await import('vxe-pc-ui');
    console.log('VxeUI instance:', VxeUI);
    console.log('newUrl:', newUrl);
    if (VxeUI) {
      await VxeUI.previewImage({
        activeIndex: 0,
        urlList: [{ url: newUrl }],
        // 可选：自定义工具栏
        toolbarConfig: {
          zoomIn: true,
          zoomOut: true,
          rotate: true,
          print: true,
          download: true,
        }
      });
    } else {
      ElMessage.error('预览组件未初始化');
    }
  } catch (error) {
    console.error('预览私有图片失败:', error);
    ElMessage.error('预览图片失败');
  }
};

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
  Object.assign(queryParams, INIT_QUERY_PARAMS);
  if (queryForm.value) {
    queryForm.value.resetFields();
  }
  handleQuery();
};

// 查询文件列表
const getList = async () => {
  loading.value = true;
  try {
    const response = await pageOssV2Object(queryParams);
    const rows = response.rows || [];
    total.value = response.total || 0;

    // 批量获取文件访问URL
    if (rows.length > 0) {
      try {
        const objectIds = rows.map(item => item.id!).filter(id => id);
        const urlResponse = await batchGetAccessUrl(objectIds);

        console.log('批量获取URL响应:', urlResponse);

        // 合并URL到列表数据（注意：urlResponse 可能已经是 data 部分，也可能是完整的 AjaxResult）
        const urlMap = (urlResponse as any).data || urlResponse;
        objectList.value = rows.map(item => ({
          ...item,
          fileUrl: urlMap[item.id!] || undefined
        }));

        console.log('合并后的数据:', objectList.value);
      } catch (error) {
        console.error('批量获取URL失败，使用空URL:', error);
        // 失败时仍然显示列表，只是没有URL
        objectList.value = rows;
      }
    } else {
      objectList.value = rows;
    }
  } catch (error) {
    console.error('获取文件列表失败:', error);
    ElMessage.error('获取列表失败');
  } finally {
    loading.value = false;
  }
};

// 获取文件夹树
const getFolderTree = async () => {
  try {
    const response = await getOssV2FolderTree();
    folderTree.value = response.data || [];
  } catch (error) {
    console.error('获取文件夹树失败:', error);
  }
};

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
  ids.value = selectRecords.map(item => item.id!);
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

// 搜索按钮操作
const handleQuery = () => {
  queryParams.pageNum = 1;
  getList();
};

// 新增按钮操作（打开上传对话框）
const handleAdd = () => {
  uploadForm.accessLevel = 'PRIVATE';
  uploadForm.folderId = '';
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

// 提交上传
const submitUpload = async () => {
  // 1. 检查文件列表
  if (isFileListEmpty(fileList.value)) {
    showEmptyFileListWarning();
    return;
  }

  uploadLoading.value = true;

  try {
    // 2. 批量上传
    const result = await batchUploadFiles(
      fileList.value,
      async (fileData) => {
        // 根据表单选择上传方式
        if (uploadForm.folderId) {
          // 上传到指定文件夹
          return await uploadToFolder({
            file: fileData,
            folderId: uploadForm.folderId,
            accessLevel: uploadForm.accessLevel
          });
        } else {
          // 上传到默认文件夹
          return await uploadToDefaultFolder({
            file: fileData,
            accessLevel: uploadForm.accessLevel
          });
        }
      },
      {
        onSuccess: (result) => {
          if (result.successCount > 0) {
            openUpload.value = false;
            getList(); // 刷新列表
          }
        }
      }
    );
  } finally {
    uploadLoading.value = false;
  }
};

// 取消上传
const cancelUpload = () => {
  openUpload.value = false;
  fileList.value = [];
  uploadForm.folderId = '';
};

// 预览文件
const handlePreview = async (row: OssV2ObjectApiModel.OssV2Object) => {
  previewRow.value = row;
  previewTitle.value = row.fileName || '文件预览';

  // 获取访问URL
  try {
    const response = await getAccessUrl(row.id!);
    previewUrl.value = response.data?.url || '';

    // 判断文件类型（优先判断特殊格式）
    if (isPDF(row.fileType)) {
      previewType.value = 'pdf';
    } else if (isImage(row.fileType)) {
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

// 下载文件
const handleDownload = async (row: OssV2ObjectApiModel.OssV2Object) => {
  await DownloadUtil.downloadFromApi(
    () => downloadOssV2Object(row.id!),
    {
      filename: row.fileName || 'download',
      successMessage: '下载开始'
    }
  );
};

// 更多操作命令
const handleDropdownCommand = async (command: string, row: OssV2ObjectApiModel.OssV2Object) => {
  switch (command) {
    case 'copyUrl':
      await handleCopyUrl(row);
      break;
    case 'references':
      await handleViewReferences(row);
      break;
    case 'delete':
      await handleDelete(row);
      break;
  }
};

// 复制URL
const handleCopyUrl = async (row: OssV2ObjectApiModel.OssV2Object) => {
  try {
    const response = await getAccessUrl(row.id!);
    const url = response.data?.url;

    if (url) {
      // 复制到剪贴板
      await navigator.clipboard.writeText(url);
      ElMessage.success('URL已复制到剪贴板');
    } else {
      ElMessage.warning('该文件暂无访问URL');
    }
  } catch (error) {
    console.error('复制URL失败:', error);
    ElMessage.error('复制URL失败');
  }
};

// 查看引用关系
const handleViewReferences = async (row: OssV2ObjectApiModel.OssV2Object) => {
  referencesLoading.value = true;
  openReferences.value = true;

  try {
    const response = await getOssV2References(row.id!);
    referencesList.value = response.data || [];
  } catch (error) {
    console.error('获取引用关系失败:', error);
    ElMessage.error('获取引用关系失败');
  } finally {
    referencesLoading.value = false;
  }
};

// 删除按钮操作
const handleDelete = async (row?: OssV2ObjectApiModel.OssV2Object) => {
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

    if (row) {
      await deleteOssV2Object(objectIds);
    } else {
      await batchDeleteOssV2Object(ids.value);
    }

    ElMessage.success('删除成功');
    getList();
  } catch (error) {
    // 用户取消操作
    console.log('取消删除');
  }
};

// 双击单元格预览
const handleCellDblclick = ({ row }: any) => {
  handlePreview(row);
};

// 初始化
onMounted(() => {
  getList();
  getFolderTree();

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

.cursor-pointer {
  cursor: pointer;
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

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.preview-container {
  width: 100%;
  height: 70vh;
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
