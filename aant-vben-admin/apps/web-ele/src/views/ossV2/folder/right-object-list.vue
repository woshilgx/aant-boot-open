<template>
  <Page>
    <div class="page-content">
      <!-- 查询面板 -->
      <aa-panel :maxHeight="'220px'" :minHeight="'50px'" button-size="small">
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
            <el-form-item>
              <template #label>
                <div style="display: flex; align-items: center">
                  <span>文件类型</span>
                  <el-tooltip placement="top" :show-after="200">
                    <template #content>
                      <div style="max-width: 400px; line-height: 1.8">
                        <div><b>📷 图片：</b>jpg, jpeg, png, gif, bmp, webp, svg, ico, tif, tiff, psd, raw</div>
                        <div><b>📄 文档：</b>pdf, doc, docx, xls, xlsx, ppt, pptx, txt, rtf, odt, ods</div>
                        <div><b>🎬 视频：</b>mp4, avi, mov, wmv, flv, mkv, webm, m4v, 3gp, rmvb</div>
                        <div><b>🎵 音频：</b>mp3, wav, flac, aac, ogg, wma, m4a, opus</div>
                        <div><b>📦 压缩包：</b>zip, rar, 7z, tar, gz, bz2, xz, cab, iso</div>
                        <div style="color: #409eff; font-size: 12px; margin-top: 6px">
                          💡 可选择大类，也可直接输入单个类型，如：zip、pdf、mp3
                        </div>
                      </div>
                    </template>
                    <el-icon style="margin-left: 4px; cursor: help; color: #909399">
                      <QuestionFilled />
                    </el-icon>
                  </el-tooltip>
                </div>
              </template>

              <el-select
                v-model="fileTypeSelectValue"
                placeholder="支持手动输入单个类型"
                filterable
                allow-create
                clearable
                style="width: 240px"
                @change="handleFileTypeChange"
              >
                <el-option
                  v-for="group in fileTypeGroups"
                  :key="group.value"
                  :label="group.label"
                  :value="group.value"
                >
                  <span style="float: left">{{ group.icon }} {{ group.label }}</span>
                  <span style="float: right; color: #8492a6; font-size: 12px">
                    {{ group.count }} 种
                  </span>
                </el-option>
              </el-select>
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
          <vxe-column type="seq" title="序号" width="50" />
          <vxe-column field="fileName" title="文件名称" sortable width="200" />
          <vxe-column title="缩略图" width="80">
            <template #default="{ row }">
              <div class="thumbnail-wrapper">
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
              </div>
            </template>
          </vxe-column>
          <vxe-column field="fileSize" title="文件大小" sortable width="100">
            <template #default="{ row }">
              {{ row.fileSizeFormat || formatFileSize(row.fileSize) }}
            </template>
          </vxe-column>
		  <vxe-column field="folderName" title="文件夹" sortable width="150" />
          <vxe-column field="fileType" title="文件类型" sortable width="100" />
          <vxe-column field="accessLevel" title="访问级别" sortable width="100">
            <template #default="{ row }">
              <el-tag v-if="row.accessLevel === 'PUBLIC'" type="success">公开</el-tag>
              <el-tag v-else type="info">私有</el-tag>
            </template>
          </vxe-column>
          <vxe-column field="deletedOwner" title="状态" sortable width="100" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.deletedOwner === 1" type="warning" size="small">
                用户已删除
              </el-tag>
              <el-tag v-else type="success" size="small">
                正常
              </el-tag>
            </template>
          </vxe-column>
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
                    <el-dropdown-item
                      v-if="hasAccessByCodes(['ossV2:object:copyUrl'])"
                      command="copyUrl"
                      :icon="CopyDocument"
                    >
                      复制URL
                    </el-dropdown-item>
                    <el-dropdown-item
                      command="references"
                      :icon="Link"
					  v-if="hasAccessByCodes(['ossV2:object:viewReferences'])"
                    >
                      查看引用
                    </el-dropdown-item>
                    <el-dropdown-item
                      command="edit"
                      :icon="Edit"
                      divided
					  v-if="hasAccessByCodes(['ossV2:object:edit'])"
                    >
                      修改
                    </el-dropdown-item>
                    <el-dropdown-item
                      command="delete"
                      :icon="Delete"
					  v-if="hasAccessByCodes(['ossV2:object:remove'])"
                    >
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

    <!-- 上传文件对话框 -->
    <vxe-drawer
      title="上传文件"
      v-model="openUpload"
      :width="'700px'"
      @close="handleCloseClick"
      @cancel="handleCancelClick"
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
                  :default-expand-all="true"
                  placeholder="默认文件夹"
                  clearable
                  check-strictly
                  style="width: 100%"
                />
                <div class="form-tip">不选择则上传到默认文件夹</div>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="上传文件">
                <el-upload
                  ref="uploadDialogRef"
                  class="upload-demo hide-file-list"
                  drag
                  multiple
                  :limit="maxUploadCount"
                  :accept="uploadAccept"
                  :on-exceed="handleExceed"
                  :before-upload="beforeUpload"
                  :auto-upload="false"
                  :on-change="handleFileChange"
                  :on-remove="handleFileRemove"
                  :on-progress="handleProgress"
                  :on-success="handleUploadSuccess"
                  :on-error="handleUploadError"
                >
                  <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                  <div class="el-upload__text">
                    将文件拖到此处，或<em>点击上传</em>
                  </div>
                  <template #tip>
                    <div class="el-upload__tip">
                      {{ uploadTipText }}
                    </div>
                  </template>
                </el-upload>

                <!-- 文件列表（两行紧凑布局） -->
                <div v-if="fileList.length > 0" class="upload-file-list">
                  <div
                    v-for="(file, index) in fileList"
                    :key="file.uid"
                    class="upload-file-item-compact"
                  >
                    <!-- 第一行：文件名 + 进度条 + 状态图标 + 删除按钮 -->
                    <div class="file-row-main">
                      <!-- 文件图标和名称 -->
                      <div class="file-name-section">
                        <el-icon v-if="isImageFile(file.name)" class="file-type-icon image-icon">
                          <Picture />
                        </el-icon>
                        <el-icon v-else-if="isVideoFile(file.name)" class="file-type-icon video-icon">
                          <VideoCamera />
                        </el-icon>
                        <el-icon v-else class="file-type-icon default-icon">
                          <Document />
                        </el-icon>
                        <span class="file-name-text" :title="file.name">{{ file.name }}</span>
                      </div>

                      <!-- 进度条 -->
                      <div class="progress-section">
                        <el-progress
                          :percentage="getChunkProgress(file)"
                          :color="getProgressColor(getChunkProgress(file), file.status)"
                          :stroke-width="8"
                          :text-inside="false"
                          :show-text="true"
                          class="compact-progress"
                        />
                      </div>

                      <!-- 状态图标 + 分片上传操作按钮 -->
                      <div class="status-icon-section">
                        <!-- 分片上传操作按钮 -->
                        <template v-if="file.isChunkUpload">
                          <el-button
                            v-if="file.status === 'uploading'"
                            type="warning"
                            size="small"
                            link
                            @click="pauseChunkUpload(file)"
                          >
                            暂停
                          </el-button>
                          <el-button
                            v-else-if="file.status === 'paused'"
                            type="primary"
                            size="small"
                            link
                            @click="resumeChunkUpload(file)"
                          >
                            继续
                          </el-button>
                          <el-button
                            v-else-if="file.status === 'exception'"
                            type="danger"
                            size="small"
                            link
                            @click="retryChunkUpload(file)"
                          >
                            重试
                          </el-button>
                        </template>

                        <!-- 状态图标 -->
                        <el-icon v-if="file.status === 'success'" class="status-icon success-icon">
                          <CircleCheck />
                        </el-icon>
                        <el-icon v-else-if="file.status === 'error'" class="status-icon error-icon">
                          <CircleClose />
                        </el-icon>
                        <el-icon v-else-if="file.progress && file.progress > 0 && file.progress < 100" class="status-icon uploading-icon is-spin">
                          <Loading />
                        </el-icon>
                        <!-- ✅ 合并阶段：显示旋转的加载图标（progress=100 但 statusText包含"合并"） -->
                        <el-icon v-else-if="file.progress === 100 && file.statusText && file.statusText.includes('合并')" class="status-icon uploading-icon is-spin">
                          <Loading />
                        </el-icon>
                      </div>

                      <!-- 删除按钮 -->
                      <div class="delete-section">
                        <el-icon
                          class="delete-btn"
                          @click="removeFile(file.uid)"
                        >
                          <Close />
                        </el-icon>
                      </div>
                    </div>

                    <!-- 第二行：文件详情 -->
                    <div class="file-row-details">
                      <span class="file-size-text">{{ formatFileSize(file.size) }}</span>
                      <span v-if="file.speed && file.progress && file.progress < 100" class="upload-speed-text">
                        <el-icon><Lightning /></el-icon>
                        {{ file.speed }}
                      </span>
                      <span v-if="file.statusText" class="status-text-small">
                        {{ file.statusText }}
                      </span>
    </div>
                  </div>
                </div>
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
          <el-button @click="handleCancelClick">取 消</el-button>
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
      :width="'800px'"
      :loading="referencesLoading"
      resize
      show-footer
      esc-closable
    >
      <template #default>
        <vxe-table
          :data="referencesList"
          border
          round
          show-overflow
          size="medium"
          :max-height="500"
          :row-config="{ isHover: true }"
        >
          <vxe-column field="bizTable" title="业务表" width="150" />
          <vxe-column field="bizId" title="业务ID" width="120" />
          <vxe-column field="bizField" title="业务字段" width="120" />
          <vxe-column field="refType" title="引用类型" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.refType === 'FORMAL'" type="success">正式</el-tag>
              <el-tag v-else type="info">临时</el-tag>
            </template>
          </vxe-column>
          <vxe-column field="createTime" title="创建时间" min-width="160" />
        </vxe-table>
      </template>
      <template #footer>
        <div class="footer-buttons-center">
          <el-button @click="openReferences = false">关 闭</el-button>
        </div>
      </template>
    </vxe-drawer>

    <!-- 修改文件对话框 -->
    <vxe-drawer
      title="修改文件"
      v-model="openEdit"
      :width="drawerWidth"
      :loading="editLoading"
      resize
      show-footer
      esc-closable
    >
      <template #default>
        <el-form :model="editForm" label-width="100px">
          <el-form-item label="当前文件">
            <div v-if="editForm.fileName" style="color: #606266;">
              {{ editForm.fileName }}
            </div>
            <div v-else style="color: #909399;">暂无文件</div>
          </el-form-item>

          <el-form-item label="重新上传">
            <el-upload
              ref="uploadRef"
              :auto-upload="false"
              :limit="1"
              :accept="uploadAccept"
              :file-list="editFileList"
              :on-change="handleEditFileChange"
			  :on-exceed="handleEditExceed"
              :on-remove="handleEditFileRemove"
              drag
            >
              <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
              <div class="el-upload__text">
                将文件拖到此处，或<em>点击上传</em>
              </div>
              <template #tip>
                <div class="el-upload__tip">
                  {{ fileTypeTipText }}（可选：如需重新上传文件，请选择新文件）
                </div>
              </template>
            </el-upload>
          </el-form-item>

          <el-form-item label="访问级别">
            <el-radio-group v-model="editForm.accessLevel">
              <el-radio label="PUBLIC">公开</el-radio>
              <el-radio label="PRIVATE">私有</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="备注">
            <el-input
              v-model="editForm.remark"
              type="textarea"
              :rows="3"
              placeholder="请输入备注信息"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </template>
      <template #footer>
        <div class="footer-buttons-center">
          <el-button type="primary" @click="handleEditSubmit" :loading="editLoading">确 定</el-button>
          <el-button @click="handleEditCancel">取 消</el-button>
        </div>
      </template>
    </vxe-drawer>
    </div>
  </Page>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick, watch, computed } from 'vue'
import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
import type { UploadInstance, UploadUserFile, UploadFile, UploadProps, UploadStatus } from 'element-plus'

import {
  Page,
  useVbenDrawer
} from '@vben/common-ui';
import { useAccess } from '@vben/access';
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
  Lightning,
  Close,
  Edit,
  Upload as UploadFilled,
  QuestionFilled
} from '@element-plus/icons-vue';


import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table';

// 工具函数
import { DownloadUtil } from '#/utils/downloadUtil'
// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight(400,385);
// 使用响应式 drawer 宽度
import { useResponsiveDrawer } from '#/utils/drawerResponsive' 
const { drawerWidth } = useResponsiveDrawer('650px')

// 导入 ossV2 API
import {
  pageOssV2Object,
  getOssV2Object,
  updateOssV2Object,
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
import { checkFileExists, fastUpload } from '#/api/ossV2/object';
import { getOssV2FolderTree, OssV2FolderApiModel } from '#/api/ossV2/folder';
import { getOssV2References } from '#/api/ossV2/reference';
import type { TreeNode } from '#/api/ossV2/folder';
import { getAllConfig } from '#/api/ossV2/config';
import type { OssV2ConfigApiModel } from '#/api/ossV2/config';

// 导入上传工具函数
import {
  batchUploadFiles,
  isFileListEmpty,
  showEmptyFileListWarning
} from '#/utils/uploadUtil';
// 导入分片上传工具
import {
  chunkUploadManager,
  calculateFileMD5,
  type ChunkUploadStatus,
  type ChunkUploadOptions
} from '#/utils/chunkUploadUtil';
// 导入分片上传 API
import * as OssV2ChunkUploadApi from '#/api/ossV2/chunk';

// Props 定义
const props = defineProps<{
  selectedFolder: TreeNode | null;
}>();

// Emit 定义
const emit = defineEmits<{
  (e: 'reset'): void;
}>();

// 权限控制
const { hasAccessByCodes } = useAccess();

// 状态管理
const loading = ref(true)
const uploadLoading = ref(false)  // 上传按钮 loading 状态
const referencesLoading = ref(false)
const openUpload = ref(false)
const openPreview = ref(false)
const openReferences = ref(false)
const total = ref(0)
const objectList = ref<OssV2ObjectApiModel.OssV2Object[]>([])
const folderTree = ref<OssV2FolderApiModel.OssV2Folder[]>([])
const referencesList = ref<OssV2ObjectApiModel.OssV2ObjectReference[]>([])
const ids = ref<string[]>([])
const multiple = ref(true)
const single = ref(true)

// OSS 配置
const ossConfig = ref<OssV2ConfigApiModel.OssV2ConfigVO | null>(null)
const allowedFileTypes = ref<string[]>([])  // 允许的文件类型列表
const maxFileSize = ref<number>(100)  // 单文件最大大小（MB）
const maxUploadCount = ref<number>(5)  // 批量上传最大数量
const chunkThreshold = ref<number>(20)  // 分片阈值（MB），默认20MB
const defaultAccessLevel = ref<'PUBLIC' | 'PRIVATE'>('PRIVATE')  // 默认访问级别

// 上传相关
const uploadRef = ref<UploadInstance>()  // 编辑文件上传
const uploadDialogRef = ref<UploadInstance>()  // ⭐ 新增：上传对话框
const uploadFormRef = ref<InstanceType<typeof ElForm>>()

// ========== 扩展文件类型定义 ==========

/**
 * 扩展的上传文件类型（添加进度追踪）
 */
interface UploadFileWithProgress extends UploadUserFile {
  /** 进度百分比 (0-100) */
  progress?: number;
  /** 上传速度 (如 "2.5 MB/s") */
  speed?: string;
  /** 状态文本 */
  statusText?: string;
  /** 上传开始时间（用于计算速度） */
  startTime?: number;
  /** 是否分片上传 */
  isChunkUpload?: boolean;
  /** 是否秒传 */
  isFastUpload?: boolean;
  /** 分片上传状态 */
  chunkStatus?: ChunkUploadStatus;
}

const fileList = ref<UploadFileWithProgress[]>([])

// 表单引用
const queryForm = ref<InstanceType<typeof ElForm>>()

// 上传表单
const uploadForm = reactive({
  accessLevel: 'PRIVATE' as 'PUBLIC' | 'PRIVATE',
  folderId: ''
});

// 修改对话框相关
const openEdit = ref(false);
const editLoading = ref(false);
const editForm = reactive({
  objectId: '',
  fileName: '',
  file: undefined as File | undefined,
  remark: '',
  accessLevel: 'PRIVATE' as 'PUBLIC' | 'PRIVATE'
});
const editFileList = ref<UploadUserFile[]>([])

// 预览相关
const previewTitle = ref('')
const previewUrl = ref('')
const previewType = ref<'image' | 'pdf' | 'video' | 'audio' | 'other'>('other')
const previewRow = ref<OssV2ObjectApiModel.OssV2Object>({} as OssV2ObjectApiModel.OssV2Object);

// 查询参数初始化
const INIT_QUERY_PARAMS = OssV2ObjectApiModel.createOssV2ObjectQuery();
const queryParams = reactive<OssV2ObjectApiModel.OssV2ObjectQuery>({
  ...INIT_QUERY_PARAMS,
  userId: '',      // 用户ID（选中USER节点时使用）
  folderId: ''     // 文件夹ID（选中FOLDER节点时使用）
});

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

// ========== 文件类型选择 ==========
const fileTypeSelectValue = ref('');

const fileTypeGroups = [
  { value: 'image', label: '图片', icon: '📷', count: 15 },
  { value: 'document', label: '文档', icon: '📄', count: 12 },
  { value: 'video', label: '视频', icon: '🎬', count: 12 },
  { value: 'audio', label: '音频', icon: '🎵', count: 8 },
  { value: 'archive', label: '压缩包', icon: '📦', count: 9 }
];

/**
 * 获取 OSS 配置
 */
const fetchOssConfig = async () => {
  try {
    const response = await getAllConfig();
    if (response.data) {
      ossConfig.value = response.data;

      // 处理允许的文件类型（支持字符串或数组格式）
      if (typeof response.data.allowedTypes === 'string') {
        // 字符串格式: "jpg,png,gif" 或 ".jpg,.png,.gif"
        allowedFileTypes.value = response.data.allowedTypes
          .split(',')
          .map(type => type.trim().replace(/^\./, ''))  // 移除开头的点
          .filter(type => type.length > 0);
      } else if (Array.isArray(response.data.allowedTypes)) {
        // 数组格式: ["jpg", "png", "gif"]
        allowedFileTypes.value = response.data.allowedTypes;
      } else {
        // 默认允许所有类型
        allowedFileTypes.value = [];
      }

      // 单文件最大大小（MB）
      maxFileSize.value = response.data.maxFileSize || 100;

      // 批量上传最大数量
      maxUploadCount.value = response.data.maxUploadCount || 5;

      // ✅ 默认访问级别（从配置中读取）
      defaultAccessLevel.value = (response.data.defaultAccessLevel as 'PUBLIC' | 'PRIVATE') || 'PRIVATE';

      // 分片阈值（MB）- 从本地存储配置中读取（强制转换为数字）
      const threshold = response.data.localConfig?.chunkThreshold;
      chunkThreshold.value = Number(threshold) || 20;

      // 验证配置值是否有效
      if (chunkThreshold.value <= 0 || chunkThreshold.value > 10240) {
        console.warn(`⚠️ 分片阈值配置异常: ${threshold}MB，使用默认值20MB`);
        chunkThreshold.value = 20;
      }

      console.log(`✅ 配置加载成功: defaultAccessLevel=${defaultAccessLevel.value}, chunkThreshold=${chunkThreshold.value}MB, maxFileSize=${maxFileSize.value}MB`);
    }
  } catch (error) {
    console.error('获取 OSS 配置失败:', error);
    // 使用默认值
    allowedFileTypes.value = [];
    maxFileSize.value = 100;
    maxUploadCount.value = 5;
    defaultAccessLevel.value = 'PRIVATE';
    chunkThreshold.value = 20;
  }
};

/**
 * 计算属性：生成 el-upload 的 accept 字符串
 * 格式：.jpg,.png,.gif
 */
const uploadAccept = computed(() => {
  if (allowedFileTypes.value.length === 0) {
    return '';  // 空字符串表示不限制
  }
  return allowedFileTypes.value.map(ext => `.${ext}`).join(',');
});

/**
 * 计算属性：生成文件类型提示文本
 */
const fileTypeTipText = computed(() => {
  if (allowedFileTypes.value.length === 0) {
    return '可上传任意格式文件';
  }
  const types = allowedFileTypes.value.join('、');
  return `仅支持 ${types} 格式`;
});

/**
 * 计算属性：生成上传提示文本
 */
const uploadTipText = computed(() => {
  const typeTip = fileTypeTipText.value;
  const sizeTip = `每个不超过${maxFileSize.value}MB`;
  const countTip = `最多上传${maxUploadCount.value}个`;
  return `${typeTip}，${countTip}，${sizeTip}`;
});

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
  // 1. 重置查询参数
  Object.assign(queryParams, INIT_QUERY_PARAMS);

  // 2. 重置文件类型选择值
  fileTypeSelectValue.value = '';

  // 3. 重置表单字段
  if (queryForm.value) {
    queryForm.value.resetFields();
  }

  // 4. ✅ 通知父组件清空左侧树选中状态
  emit('reset');

  // 5. 不直接调用 handleQuery()，等待父组件清空 selectedFolder 后，watcher 会自动触发查询
};

// 查询文件列表
const getList = async () => {
  loading.value = true;
  try {
    // ✅ 根据选中的节点类型设置查询条件
    if (props.selectedFolder) {
      if (props.selectedFolder.type === 'USER') {
        // 点击用户节点：查询该用户所有文件
        queryParams.userId = props.selectedFolder.userId || '';
        queryParams.folderId = '';
      } else if (props.selectedFolder.type === 'FOLDER') {
        // 点击文件夹节点：查询该文件夹的文件
        queryParams.folderId = props.selectedFolder.folderId || '';
        queryParams.userId = '';
      }
    } else {
      // 未选中节点时，清空查询条件（由后端根据权限决定查询范围）
      queryParams.userId = '';
      queryParams.folderId = '';
    }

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

/**
 * 文件类型变化事件
 * 支持大类查询（image/document/video/audio/archive）和单个类型查询（jpg/zip/mp3等）
 */
const handleFileTypeChange = (value: string) => {
  if (!value) {
    // 清空选择
    queryParams.fileType = '';
    queryParams.fileTypeGroup = '';
    handleQuery();
    return;
  }

  // 判断是大类还是单个类型
  const groups = ['image', 'document', 'video', 'audio', 'archive'];

  if (groups.includes(value)) {
    // ✅ 大类查询（如：audio、image）
    queryParams.fileTypeGroup = value;
    queryParams.fileType = '';
  } else {
    // ✅ 单个类型查询（如：mp3、zip、pdf）
    queryParams.fileType = value;
    queryParams.fileTypeGroup = '';
  }

  handleQuery();
};

// 搜索按钮操作
const handleQuery = () => {
  queryParams.pageNum = 1;
  getList();
};

// 新增按钮操作（打开上传对话框）
const handleAdd = async () => {
  // ✅ 刷新文件夹树（同步删除后的最新数据）
  await getFolderTree();

  // ✅ 使用配置的默认访问级别
  uploadForm.accessLevel = defaultAccessLevel.value;
  uploadForm.folderId = '';
  fileList.value = []; // 清空文件列表
  openUpload.value = true;

  // ✅ 清空 el-upload 组件内部状态（避免上次上传的文件残留）
  nextTick(() => {
    // ⭐ 修复：使用正确的 ref（uploadDialogRef 而不是 uploadRef）
    uploadDialogRef.value?.clearFiles();
    console.log('🧹 打开上传对话框时，已清空 el-upload 内部状态');
  });
};

// 上传相关方法
const beforeUpload = (file: File): boolean => {
  const isAllowedSize = file.size / 1024 / 1024 < maxFileSize.value;
  if (!isAllowedSize) {
    ElMessage.error(`上传文件大小不能超过 ${maxFileSize.value}MB!`);
    return false;
  }

  // 检查文件类型
  if (allowedFileTypes.value.length > 0) {
    const fileExt = file.name.split('.').pop()?.toLowerCase() || '';
    if (!allowedFileTypes.value.includes(fileExt)) {
      ElMessage.error(`不支持的文件类型: .${fileExt}`);
      return false;
    }
  }

  return true;
};

const handleExceed = () => {
  ElMessage.warning(`最多只能同时上传${maxUploadCount.value}个文件`);
};

const handleFileChange = (file: UploadFile, newFileList: UploadUserFile[]) => {
  // 限制文件数量
  if (newFileList.length > maxUploadCount.value) {
    ElMessage.warning(`最多只能同时上传${maxUploadCount.value}个文件`);
    newFileList.splice(maxUploadCount.value);
  }
  // 同步到组件的 fileList
  fileList.value = newFileList as UploadFileWithProgress[];

  // 初始化新文件的进度数据
  const fileIndex = fileList.value.findIndex(f => f.uid === file.uid);
  if (fileIndex !== -1) {
    // ✅ 创建新对象替换，触发 Vue 响应式更新
    fileList.value[fileIndex] = {
      ...fileList.value[fileIndex],
      progress: 0,
      startTime: undefined, // 尚未开始上传
      speed: undefined,
      statusText: '等待上传...'
    };
  }
};

/**
 * el-upload 组件的文件移除事件
 * ✅ 先暂停正在上传的文件，再询问用户是否确认删除
 */
const handleFileRemove: UploadProps['onRemove'] = async (file, uploadFiles) => {
  const uploadFile = file as UploadFileWithProgress;

  // 检查状态
  const statusProcessing = uploadFile.status === 'uploading' ||
                          uploadFile.status === 'calculating';

  // 检查是否在合并阶段
  const isMerging = uploadFile.progress === 100 &&
                   uploadFile.statusText &&
                   (uploadFile.statusText.includes('合并') || uploadFile.statusText.includes('保存'));

  // 如果文件正在处理，先暂停
  if (statusProcessing || isMerging) {
    console.log(`⏸️ 删除文件，先暂停上传: ${uploadFile.name}`);

    // 立即暂停上传（等待完成）
    if (uploadFile.isChunkUpload && uploadFile.name) {
      try {
        // ✅ 关键修复：使用 await 等待暂停完成
        await chunkUploadManager.pauseUpload(uploadFile.name);

        // ✅ 立即更新前端状态
        const idx = fileList.value.findIndex(f => f.uid === uploadFile.uid);
        if (idx !== -1) {
          fileList.value[idx] = {
            ...fileList.value[idx],
            status: 'paused',
            statusText: '已暂停'
          };
        }

        console.log(`✅ 文件已暂停: ${uploadFile.name}`);
      } catch (error) {
        console.error(`❌ 暂停失败: ${uploadFile.name}`, error);
      }
    }

    // 弹出确认对话框
    try {
      await ElMessageBox.confirm(
        `文件"${uploadFile.name}"已暂停（${uploadFile.statusText || '上传中'}），是否移除？`,
        '提示',
        {
          confirmButtonText: '移除文件',
          cancelButtonText: '保留文件',
          type: 'warning'
        }
      );

      // ✅ 用户确认移除，取消上传任务
      console.log(`🗑️ 用户确认移除文件: ${uploadFile.name}`);

      if (uploadFile.isChunkUpload && uploadFile.name) {
        try {
          await chunkUploadManager.cancelUpload(uploadFile.name);
          console.log(`✅ 已取消分片上传: ${uploadFile.name}`);
        } catch (error) {
          console.error(`❌ 取消分片上传失败: ${uploadFile.name}`, error);
        }
      }

      // 从列表中移除
      fileList.value = uploadFiles as UploadFileWithProgress[];
      ElMessage.info(`已移除文件：${uploadFile.name}`);
    } catch {
      // 用户选择保留文件，恢复上传
      console.log('▶️ 用户选择保留文件，恢复上传...');

      // ✅ 恢复上传
      if (uploadFile.isChunkUpload && uploadFile.raw && uploadFile.name) {
        resumeUploadWithCallbacks(uploadFile);
      }

      ElMessage.info('已恢复上传');

      // 阻止删除
      throw new Error('用户取消删除');
    }
  } else if (uploadFile.status === 'paused') {
    // ⚠️ 特殊情况：文件已经是暂停状态，直接询问是否删除
    try {
      await ElMessageBox.confirm(
        `文件"${uploadFile.name}"处于暂停状态，是否移除？`,
        '提示',
        {
          confirmButtonText: '移除文件',
          cancelButtonText: '保留文件',
          type: 'warning'
        }
      );

      // ✅ 用户确认移除
      if (uploadFile.isChunkUpload && uploadFile.name) {
        try {
          await chunkUploadManager.cancelUpload(uploadFile.name);
          console.log(`✅ 已取消分片上传: ${uploadFile.name}`);
        } catch (error) {
          console.error(`❌ 取消分片上传失败: ${uploadFile.name}`, error);
        }
      }

      fileList.value = uploadFiles as UploadFileWithProgress[];
      ElMessage.info(`已移除文件：${uploadFile.name}`);
    } catch {
      // 用户选择保留文件
      console.log('✅ 用户选择保留文件');
      throw new Error('用户取消删除');
    }
  } else {
    // 文件未在处理，直接移除
    fileList.value = uploadFiles as UploadFileWithProgress[];
  }
};

/**
 * 从列表中移除文件（自定义删除按钮）
 * ✅ 先暂停正在上传的文件，再询问用户是否确认删除
 */
const removeFile = async (fileUid: number | string) => {
  const index = fileList.value.findIndex(f => f.uid === fileUid);
  if (index !== -1) {
    const file = fileList.value[index];

    // 检查状态
    const statusProcessing = file.status === 'uploading' || file.status === 'calculating';

    // 检查是否在合并阶段
    const isMerging = file.progress === 100 &&
                     file.statusText &&
                     (file.statusText.includes('合并') || file.statusText.includes('保存'));

    // 如果文件正在处理，先暂停
    if (statusProcessing || isMerging) {
      console.log(`⏸️ 删除文件，先暂停上传: ${file.name}`);

      // 立即暂停上传（等待完成）
      if (file.isChunkUpload && file.name) {
        try {
          // ✅ 关键修复：使用 await 等待暂停完成
          await chunkUploadManager.pauseUpload(file.name);

          // ✅ 立即更新前端状态
          fileList.value[index] = {
            ...fileList.value[index],
            status: 'paused',
            statusText: '已暂停'
          };

          console.log(`✅ 文件已暂停: ${file.name}`);
        } catch (error) {
          console.error(`❌ 暂停失败: ${file.name}`, error);
        }
      }

      // 弹出确认对话框
      try {
        await ElMessageBox.confirm(
          `文件"${file.name}"已暂停（${file.statusText || '上传中'}），是否移除？`,
          '提示',
          {
            confirmButtonText: '移除文件',
            cancelButtonText: '保留文件',
            type: 'warning'
          }
        );

        // ✅ 用户确认移除，取消上传任务
        console.log(`🗑️ 用户确认移除文件: ${file.name}`);

        if (file.isChunkUpload && file.name) {
          try {
            await chunkUploadManager.cancelUpload(file.name);
            console.log(`✅ 已取消分片上传: ${file.name}`);
          } catch (error) {
            console.error(`❌ 取消分片上传失败: ${file.name}`, error);
          }
        }

        // 从列表中移除
        fileList.value.splice(index, 1);
        ElMessage.info(`已移除文件：${file.name}`);
      } catch {
        // 用户选择保留文件，恢复上传
        console.log('▶️ 用户选择保留文件，恢复上传...');

        // ✅ 恢复上传
        if (file.isChunkUpload && file.raw && file.name) {
          resumeUploadWithCallbacks(file);
        }

        ElMessage.info('已恢复上传');
      }
    } else if (file.status === 'paused') {
      // ⚠️ 特殊情况：文件已经是暂停状态，直接询问是否删除
      try {
        await ElMessageBox.confirm(
          `文件"${file.name}"处于暂停状态，是否移除？`,
          '提示',
          {
            confirmButtonText: '移除文件',
            cancelButtonText: '保留文件',
            type: 'warning'
          }
        );

        // ✅ 用户确认移除
        if (file.isChunkUpload && file.name) {
          try {
            await chunkUploadManager.cancelUpload(file.name);
            console.log(`✅ 已取消分片上传: ${file.name}`);
          } catch (error) {
            console.error(`❌ 取消分片上传失败: ${file.name}`, error);
          }
        }

        fileList.value.splice(index, 1);
        ElMessage.info(`已移除文件：${file.name}`);
      } catch {
        // 用户选择保留文件
        console.log('✅ 用户选择保留文件');
      }
    } else {
      // 文件未在处理，直接移除
      fileList.value.splice(index, 1);
    }
  }
};

// ========== 进度事件处理 ==========

/**
 * 上传进度事件
 * 实时更新文件上传进度和速度
 */
const handleProgress: UploadProps['onProgress'] = (event, file) => {
  const fileIndex = fileList.value.findIndex(f => f.uid === file.uid);
  if (fileIndex === -1) return;

  const currentFile = fileList.value[fileIndex];

  // 1. 记录开始时间（第一次进度更新时）
  if (!currentFile.startTime) {
    currentFile.startTime = Date.now();
  }

  // 2. 更新进度百分比
  currentFile.progress = event.percent;

  // 3. 计算上传速度
  if (currentFile.startTime && event.loaded > 0) {
    const elapsed = (Date.now() - currentFile.startTime) / 1000; // 秒
    if (elapsed > 0) {
      const bytesPerSecond = event.loaded / elapsed;
      currentFile.speed = formatUploadSpeed(bytesPerSecond);
    }
  }

  // 4. 更新状态文本
  if (event.percent === 100) {
    currentFile.statusText = '上传完成，正在处理...';
  } else {
    currentFile.statusText = '正在上传...';
  }

  // ✅ 创建新对象替换，触发 Vue 响应式更新
  fileList.value[fileIndex] = { ...currentFile };
};

/**
 * 上传成功事件
 */
const handleUploadSuccess: UploadProps['onSuccess'] = (response, file) => {
  const fileIndex = fileList.value.findIndex(f => f.uid === file.uid);
  if (fileIndex !== -1) {
    // ✅ 创建新对象替换，触发 Vue 响应式更新
    fileList.value[fileIndex] = {
      ...fileList.value[fileIndex],
      progress: 100,
      statusText: '✅ 上传成功'
    };
  }
};

/**
 * 上传失败事件
 */
const handleUploadError: UploadProps['onError'] = (error, file) => {
  const fileIndex = fileList.value.findIndex(f => f.uid === file.uid);
  if (fileIndex !== -1) {
    // ✅ 创建新对象替换，触发 Vue 响应式更新
    fileList.value[fileIndex] = {
      ...fileList.value[fileIndex],
      progress: 0,
      statusText: '❌ 上传失败'
    };
    console.error('文件上传失败:', file.name, error);
  }
};

// ========== 进度辅助函数 ==========

/**
 * 判断是否为图片文件
 */
const isImageFile = (fileName: string): boolean => {
  const ext = getFileExtension(fileName);
  const imageExts = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg', 'ico'];
  return imageExts.includes(ext.toLowerCase());
};

/**
 * 判断是否为视频文件
 */
const isVideoFile = (fileName: string): boolean => {
  const ext = getFileExtension(fileName);
  const videoExts = ['mp4', 'avi', 'mov', 'wmv', 'flv', 'mkv', 'webm'];
  return videoExts.includes(ext.toLowerCase());
};

/**
 * 获取文件扩展名
 */
const getFileExtension = (fileName: string): string => {
  if (!fileName) return '';
  const lastDotIndex = fileName.lastIndexOf('.');
  if (lastDotIndex === -1) return '';
  return fileName.substring(lastDotIndex + 1);
};

/**
 * 获取进度条颜色
 */
const getProgressColor = (percent?: number, status?: UploadStatus) => {
  if (status === 'success') return '#67c23a';
  if (status === 'error') return '#f56c6c';
  if (!percent) return '#409eff';
  if (percent < 30) return '#f56c6c';    // 红色：刚开始
  if (percent < 70) return '#e6a23c';    // 橙色：进行中
  if (percent < 100) return '#409eff';   // 蓝色：即将完成
  return '#67c23a';                       // 绿色：完成
};

/**
 * 获取进度条状态
 */
const getProgressStatus = (status?: UploadStatus) => {
  switch (status) {
    case 'success':
      return 'success';
    case 'error':
      return 'exception';
    default:
      return undefined;
  }
};

/**
 * 格式化上传速度
 * @param bytesPerSecond 每秒传输的字节数
 * @returns 格式化后的速度字符串 (如 "2.5 MB/s")
 */
const formatUploadSpeed = (bytesPerSecond: number): string => {
  const units = ['B/s', 'KB/s', 'MB/s', 'GB/s'];
  let index = 0;
  let speed = bytesPerSecond;

  while (speed >= 1024 && index < units.length - 1) {
    speed /= 1024;
    index++;
  }

  return `${speed.toFixed(2)} ${units[index]}`;
};

// 提交上传
const submitUpload = async () => {
  // 1. 检查文件列表
  if (isFileListEmpty(fileList.value)) {
    showEmptyFileListWarning();
    return;
  }

  // ⭐ 方案3：开始上传前，检查并清理所有 paused/exception 状态的文件
  const invalidFiles = fileList.value.filter(f =>
    f.status === 'paused' || f.status === 'exception'
  );

  if (invalidFiles.length > 0) {
    console.warn(`⚠️ 检测到 ${invalidFiles.length} 个无效状态的文件（暂停/失败），清理后重新上传`);
    console.log('🗑️ 清理的文件:', invalidFiles.map(f => `${f.name} (${f.status})`));

    // 移除所有无效状态的文件
    fileList.value = fileList.value.filter(f =>
      f.status !== 'paused' && f.status !== 'exception'
    );
  }

  // ⭐ 方案3：强制清空 el-upload 内部状态（确保清理残留）
  if (uploadDialogRef.value) {
    try {
      uploadDialogRef.value.clearFiles();
      console.log('🧹 开始上传前，已清空 el-upload 内部状态');
    } catch (error) {
      console.warn('⚠️ 清空 el-upload 状态失败（可能已清空）:', error);
    }
  }

  uploadLoading.value = true;
  const successFiles: string[] = [];
  const failedFiles: string[] = [];

  try {
    // 2. 逐个上传文件
    for (const fileItem of fileList.value) {
      try {
        // ✅ 先检查文件大小
        const fileSizeMB = fileItem.size / 1024 / 1024;
        if (fileSizeMB > maxFileSize.value) {
          // ✅ 通过索引更新，触发响应式
          const errorIdx = fileList.value.findIndex(f => f.uid === fileItem.uid);
          if (errorIdx !== -1) {
            fileList.value[errorIdx] = {
              ...fileList.value[errorIdx],
              status: 'exception',
              statusText: `文件超过${maxFileSize.value}MB限制`
            };
          }
          failedFiles.push(fileItem.name);
          console.warn(`文件 ${fileItem.name} 大小 ${fileSizeMB.toFixed(2)}MB 超过限制 ${maxFileSize.value}MB`);
          continue;  // 跳过此文件
        }

        // ✅ 秒传检查：计算MD5并检查文件是否已存在
        try {
          // ✅ 通过索引更新，触发响应式
          const checkIdx = fileList.value.findIndex(f => f.uid === fileItem.uid);
          if (checkIdx !== -1) {
            fileList.value[checkIdx] = {
              ...fileList.value[checkIdx],
              statusText: '检查文件...'
            };
          }

          const md5Hash = await calculateFileMD5(fileItem.raw!);

          // 调用后端API检查文件是否存在
          const checkResult = await checkFileExists(
            md5Hash,
            fileItem.name,
            uploadForm.folderId || undefined
          );

          if (checkResult.data.exists && checkResult.data.canFastUpload) {
            // ✅ 文件已存在，执行秒传
            try {
              // 使用后端返回的建议文件名（避免重复）
              const targetFileName = checkResult.data.suggestedFileName || fileItem.name;
              console.log(`⚡ 秒传文件: ${fileItem.name} -> ${targetFileName}`);

              const fastUploadResult = await fastUpload(
                checkResult.data.objectId!,
                targetFileName,  // ✅ 使用建议的新文件名（如 A(1).pdf）
                uploadForm.folderId || undefined,
                uploadForm.accessLevel
              );

              // 更新文件列表显示的文件名
              // ✅ 通过索引更新，触发响应式
              const successIdx = fileList.value.findIndex(f => f.uid === fileItem.uid);
              if (successIdx !== -1) {
                fileList.value[successIdx] = {
                  ...fileList.value[successIdx],
                  name: targetFileName,  // ✅ 显示新文件名
                  progress: 100,
                  status: 'success',
                  statusText: '秒传成功',
                  isFastUpload: true  // 标记为秒传
                };
              }
              successFiles.push(targetFileName);

              console.log(`✅ 秒传成功: ${targetFileName} -> ${fastUploadResult.data.objectId}`);
              continue;  // 跳过后续上传流程
            } catch (fastUploadError: any) {
              // ❌ 秒传执行失败（API错误、SQL错误等）
              console.error(`秒传执行失败: ${fileItem.name}`, fastUploadError);
              // ✅ 通过索引更新，触发响应式
              const errorIdx = fileList.value.findIndex(f => f.uid === fileItem.uid);
              if (errorIdx !== -1) {
                fileList.value[errorIdx] = {
                  ...fileList.value[errorIdx],
                  status: 'exception',
                  statusText: '秒传失败: ' + (fastUploadError.message || '未知错误')
                };
              }
              failedFiles.push(fileItem.name);
              continue;  // 跳过该文件，不继续上传
            }
          }
          // ✅ 文件不存在，继续执行下面的正常上传流程
        } catch (checkError: any) {
          // ❌ 秒传检查失败（网络错误、MD5计算错误等）
          // 这种情况下直接失败，不继续上传
          console.error(`秒传检查失败: ${fileItem.name}`, checkError);
          // ✅ 通过索引更新，触发响应式
          const errorIdx = fileList.value.findIndex(f => f.uid === fileItem.uid);
          if (errorIdx !== -1) {
            fileList.value[errorIdx] = {
              ...fileList.value[errorIdx],
              status: 'exception',
              statusText: '检查失败: ' + (checkError.message || '未知错误')
            };
          }
          failedFiles.push(fileItem.name);
          continue;  // 跳过该文件，不继续上传
        }

        // 判断是否需要分片上传（使用分片阈值配置）
        const NEED_CHUNK_SIZE = chunkThreshold.value * 1024 * 1024;  // ✅ 使用分片阈值配置

        // 🔍 调试日志：输出分片判断信息
        console.log(`📊 分片阈值: ${chunkThreshold.value}MB = ${NEED_CHUNK_SIZE}字节`);
        console.log(`📊 文件大小: ${fileItem.size}字节 (${formatFileSize(fileItem.size)})`);
        console.log(`📊 判断结果: ${fileItem.size} > ${NEED_CHUNK_SIZE} = ${fileItem.size > NEED_CHUNK_SIZE}`);

        if (fileItem.size && fileItem.size > NEED_CHUNK_SIZE) {
          // 分片上传
          console.log(`✅ 启用分片上传: ${fileItem.name}`);

          // ✅ 创建新对象替换，触发 Vue 响应式更新
          const index = fileList.value.findIndex(f => f.uid === fileItem.uid);
          if (index !== -1) {
            fileList.value[index] = {
              ...fileItem,
              isChunkUpload: true,
              status: 'uploading',  // ✅ 新增：设置上传状态（触发暂停按钮显示）
              statusText: '计算MD5...'
            };
          }

          await chunkUploadManager.uploadFile(
            fileItem.raw!,
            uploadForm.folderId || undefined,
            uploadForm.accessLevel,
            {
              onProgress: (fileName, uploaded, total) => {
                // ✅ 通过索引更新，触发响应式
                const idx = fileList.value.findIndex(f => f.uid === fileItem.uid);
                if (idx !== -1) {
                  // ✅ 检查是否在合并阶段（uploaded > total 表示正在合并）
                  const isMerging = uploaded > total;

                  // ✅ 计算进度，确保不超过100%
                  // 当 uploaded > total 时（合并阶段），强制设为100
                  let progress;
                  if (isMerging) {
                    progress = 100;
                  } else {
                    // 正常上传阶段，计算进度但不超过100
                    progress = Math.min(100, Math.floor((uploaded / total) * 100));
                  }

                  fileList.value[idx] = {
                    ...fileList.value[idx],
                    progress: progress,
                    statusText: isMerging ? '✅ 上传完成，正在保存中...' : '正在上传...'
                  };
                }
              },
              onChunkProgress: (fileName, chunkIndex, percent) => {
                console.log(`分片 ${chunkIndex}: ${percent}%`);
              },
              onSuccess: (fileName, result) => {
                // ✅ 通过索引更新，触发响应式
                const idx = fileList.value.findIndex(f => f.uid === fileItem.uid);
                if (idx !== -1) {
                  fileList.value[idx] = {
                    ...fileList.value[idx],
                    progress: 100,
                    statusText: '上传成功',
                    status: 'success'
                  };
                }
                successFiles.push(fileName);

                // ✅ 修复：检查是否所有文件都上传完成
                const totalFiles = fileList.value.length;
                const completedFiles = fileList.value.filter(
                  f => f.status === 'success'
                ).length;

                console.log(`📊 上传进度: ${completedFiles}/${totalFiles}`);

                if (completedFiles === totalFiles) {
                  // 所有文件都上传成功
                  console.log('✅ 所有文件上传完成，关闭对话框');
                  ElMessage.success(`全部上传成功！共 ${totalFiles} 个文件`);
                  openUpload.value = false;  // 关闭对话框
                  setTimeout(async () => {
                    await getList();  // 刷新文件列表
                  }, 100);
                }
              },
              onError: (fileName, error) => {
                // ✅ 通过索引更新，触发响应式
                const idx = fileList.value.findIndex(f => f.uid === fileItem.uid);
                if (idx !== -1) {
                  fileList.value[idx] = {
                    ...fileList.value[idx],
                    status: 'exception',
                    statusText: '上传失败'
                  };
                }
                failedFiles.push(fileName);
              }
            }
          );
        } else {
          // 普通上传（保持原有逻辑）
          console.log(`❌ 普通上传: ${fileItem.name} (未超过分片阈值)`);

          // ✅ 创建新对象替换，触发 Vue 响应式更新
          const index = fileList.value.findIndex(f => f.uid === fileItem.uid);
          if (index !== -1) {
            fileList.value[index] = {
              ...fileItem,
              isChunkUpload: false
            };
          }

          // 根据表单选择上传方式
          if (uploadForm.folderId) {
            await uploadToFolder(
              {
                file: fileItem.raw!,
                folderId: uploadForm.folderId,
                accessLevel: uploadForm.accessLevel
              },
              (percent) => {
                // ✅ 通过索引更新，触发响应式
                const idx = fileList.value.findIndex(f => f.uid === fileItem.uid);
                if (idx !== -1) {
                  fileList.value[idx] = {
                    ...fileList.value[idx],
                    progress: percent,
                    statusText: percent === 100
                      ? '上传完成，正在处理...'
                      : '正在上传...'
                  };
                }
              }
            );
          } else {
            await uploadToDefaultFolder(
              {
                file: fileItem.raw!,
                accessLevel: uploadForm.accessLevel
              },
              (percent) => {
                // ✅ 通过索引更新，触发响应式
                const idx = fileList.value.findIndex(f => f.uid === fileItem.uid);
                if (idx !== -1) {
                  fileList.value[idx] = {
                    ...fileList.value[idx],
                    progress: percent,
                    statusText: percent === 100
                      ? '上传完成，正在处理...'
                      : '正在上传...'
                  };
                }
              }
            );
          }

          // ✅ 上传完成，通过索引更新
          const finalIdx = fileList.value.findIndex(f => f.uid === fileItem.uid);
          if (finalIdx !== -1) {
            fileList.value[finalIdx] = {
              ...fileList.value[finalIdx],
              progress: 100,
              status: 'success',
              statusText: '上传成功'
            };
          }
          successFiles.push(fileItem.name);
        }
      } catch (error: any) {
        // ✅ 上传失败，通过索引更新
        const errorIdx = fileList.value.findIndex(f => f.uid === fileItem.uid);
        if (errorIdx !== -1) {
          fileList.value[errorIdx] = {
            ...fileList.value[errorIdx],
            status: 'exception',
            statusText: '上传失败'
          };
        }
        failedFiles.push(fileItem.name);
        console.error(`文件 ${fileItem.name} 上传失败:`, error);
      }
    }

    // 3. 显示结果提示
    if (successFiles.length > 0 && failedFiles.length === 0) {
      ElMessage.success(`全部上传成功！共 ${successFiles.length} 个文件`);
      openUpload.value = false;
      await getList();
    } else if (successFiles.length > 0 && failedFiles.length > 0) {
      ElMessage.warning(`上传完成：成功 ${successFiles.length} 个，失败 ${failedFiles.length} 个`);
    } else if (failedFiles.length > 0) {
      ElMessage.error(`全部上传失败！共 ${failedFiles.length} 个文件`);
    }
  } finally {
    uploadLoading.value = false;
  }
};

/**
 * 处理点击关闭按钮（右上角X按钮）
 * ✅ 先暂停正在上传的文件，再询问用户是否确认关闭
 */
const handleCloseClick = async () => {
  console.log('🖱️ 用户点击关闭按钮');

  // ✅ 检查是否有正在处理中的文件（逐一上传模式：最多1个）
  const processingFile = fileList.value.find(f => {
    // 检查状态
    const statusProcessing = f.status === 'uploading' || f.status === 'calculating';

    // 检查是否在合并阶段（progress=100 且 statusText 包含"合并"或"保存"）
    const isMerging = f.progress === 100 &&
                     f.statusText &&
                     (f.statusText.includes('合并') || f.statusText.includes('保存'));

    return statusProcessing || isMerging;
  });

  if (!processingFile) {
    // ✅ 没有正在处理的文件，直接关闭
    console.log('✅ 没有正在处理的文件，允许关闭');
    fileList.value = [];
    uploadForm.folderId = '';
    openUpload.value = false;  // 手动关闭
    return;
  }

  // ✅ 有文件正在处理，先暂停
  console.log(`⏸️ 检测到文件正在上传，立即暂停: ${processingFile.name}`);

  // 立即暂停上传（等待完成）
  if (processingFile.isChunkUpload && processingFile.name) {
    try {
      // ✅ 关键修复：使用 await 等待暂停完成
      await chunkUploadManager.pauseUpload(processingFile.name);

      // ✅ 立即更新前端状态
      const idx = fileList.value.findIndex(f => f.uid === processingFile.uid);
      if (idx !== -1) {
        fileList.value[idx] = {
          ...fileList.value[idx],
          status: 'paused',
          statusText: '已暂停'
        };
      }

      console.log(`✅ 文件已暂停: ${processingFile.name}`);
    } catch (error) {
      console.error(`❌ 暂停失败: ${processingFile.name}`, error);
    }
  }

  // ✅ 暂停完成后，弹出确认对话框
  try {
    await ElMessageBox.confirm(
      `文件"${processingFile.name}"已暂停，是否取消上传？`,
      '提示',
      {
        confirmButtonText: '取消上传',
        cancelButtonText: '继续上传',
        type: 'warning',
        distinguishCancelAndClose: true
      }
    );

    // ✅ 用户确认取消上传，取消任务
    console.log(`🚫 用户确认取消上传: ${processingFile.name}`);

    if (processingFile.isChunkUpload && processingFile.name) {
      try {
        await chunkUploadManager.cancelUpload(processingFile.name);
        console.log(`✅ 已取消分片上传: ${processingFile.name}`);
      } catch (error) {
        console.error(`❌ 取消分片上传失败: ${processingFile.name}`, error);
      }
    }

    // 清空文件列表和表单
    fileList.value = [];
    uploadForm.folderId = '';

    // ⭐ 方案1：强制清空 el-upload 内部状态
    if (uploadDialogRef.value) {
      uploadDialogRef.value.clearFiles();
      console.log('🧹 已清空 el-upload 内部状态');
    }

    ElMessage.info('已取消上传');

    // ✅ 手动关闭对话框
    openUpload.value = false;
  } catch (action) {
    // 用户点击"继续上传"或关闭确认框
    if (action === 'cancel') {
      console.log('▶️ 用户选择继续上传，恢复上传...');

      // ✅ 恢复上传
      if (processingFile.isChunkUpload && processingFile.raw && processingFile.name) {
        resumeUploadWithCallbacks(processingFile);
      }

      ElMessage.info('继续上传中...');
    } else {
      // 用户点击确认框的X或ESC键，也视为继续上传
      console.log('▶️ 用户取消确认，恢复上传...');

      // ✅ 恢复上传
      if (processingFile.isChunkUpload && processingFile.raw && processingFile.name) {
        resumeUploadWithCallbacks(processingFile);
      }
    }

    // ✅ 不设置 openUpload.value = false，保持对话框打开
  }
};

/**
 * 处理点击取消按钮（底部取消按钮）
 * ✅ 逻辑与 handleCloseClick 完全相同
 */
const handleCancelClick = async () => {
  console.log('🖱️ 用户点击取消按钮');

  // ✅ 复用相同的逻辑
  await handleCloseClick();
};

/**
 * ✅ 辅助函数：恢复上传时传入完整的回调函数
 * 用于用户取消关闭对话框后恢复上传
 */
const resumeUploadWithCallbacks = async (file: UploadFileWithProgress) => {
  try {
    await chunkUploadManager.resumeUpload(
      file.name,
      file.raw,
      uploadForm.folderId || undefined,
      uploadForm.accessLevel,
      {
        // ✅ 进度回调
        onProgress: (fileName, uploaded, total) => {
          const progressIdx = fileList.value.findIndex(f => f.uid === file.uid);
          if (progressIdx !== -1) {
            const isMerging = uploaded > total;
            let progress = isMerging ? 100 : Math.min(100, Math.floor((uploaded / total) * 100));

            fileList.value[progressIdx] = {
              ...fileList.value[progressIdx],
              progress: progress,
              statusText: isMerging ? '✅ 上传完成，正在保存中...' : '正在上传...'
            };
          }
        },
        // ✅ 分片进度回调（用于调试）
        onChunkProgress: (fileName, chunkIndex, percent) => {
          console.log(`分片 ${chunkIndex}: ${percent}%`);
        },
        // ✅ 成功回调
        onSuccess: async (fileName, result) => {
          const successIdx = fileList.value.findIndex(f => f.uid === file.uid);
          if (successIdx !== -1) {
            fileList.value[successIdx] = {
              ...fileList.value[successIdx],
              status: 'success',
              progress: 100,
              statusText: '上传成功'
            };
          }
          ElMessage.success(`${fileName} 上传成功`);

          // ✅ 检查是否所有文件都上传完成
          const totalFiles = fileList.value.length;
          const completedFiles = fileList.value.filter(f => f.status === 'success').length;

          if (completedFiles === totalFiles) {
            console.log('✅ 所有文件上传完成，关闭对话框');
            ElMessage.success(`全部上传成功！共 ${totalFiles} 个文件`);
            openUpload.value = false;
            setTimeout(async () => {
              await getList();
            }, 100);
          }
        },
        // ✅ 错误回调
        onError: (fileName, error) => {
          const errorIdx = fileList.value.findIndex(f => f.uid === file.uid);
          if (errorIdx !== -1) {
            fileList.value[errorIdx] = {
              ...fileList.value[errorIdx],
              status: 'exception',
              statusText: '上传失败: ' + (error as Error).message
            };
          }
          ElMessage.error(`${fileName} 上传失败: ${(error as Error).message}`);
        }
      }
    );
  } catch (error) {
    console.error(`❌ 恢复上传失败: ${file.name}`, error);
    const errorIdx = fileList.value.findIndex(f => f.uid === file.uid);
    if (errorIdx !== -1) {
      fileList.value[errorIdx] = {
        ...fileList.value[errorIdx],
        status: 'exception',
        statusText: '恢复失败'
      };
    }
    ElMessage.error('恢复上传失败');
  }
};

/**
 * 取消上传按钮（已弃用，保留作为备用）
 * @deprecated 请使用 handleCancelClick 代替
 */
const cancelUpload = () => {
  handleCancelClick();
};

// ========== 分片上传相关方法 ==========

/**
 * 暂停分片上传
 */
const pauseChunkUpload = (file: UploadFileWithProgress) => {
  if (file.isChunkUpload && file.name) {
    // ✅ 防止重复点击：检查是否已暂停
    const idx = fileList.value.findIndex(f => f.uid === file.uid);
    if (idx !== -1 && fileList.value[idx].status === 'paused') {
      console.warn('⚠️ 已暂停，请勿重复点击暂停按钮');
      return;
    }

    chunkUploadManager.pauseUpload(file.name);
    // ✅ 通过索引更新，触发响应式
    if (idx !== -1) {
      fileList.value[idx] = {
        ...fileList.value[idx],
        statusText: '已暂停',
        status: 'paused'
      };
    }
  }
};

/**
 * 恢复分片上传
 */
const resumeChunkUpload = async (file: UploadFileWithProgress) => {
  if (file.isChunkUpload && file.raw && file.name) {
    // ✅ 防止重复点击：检查是否已在执行中
    const idx = fileList.value.findIndex(f => f.uid === file.uid);
    if (idx !== -1 && fileList.value[idx].status === 'uploading') {
      console.warn('⚠️ 正在上传中，请勿重复点击继续按钮');
      return;
    }

    try {
      // ✅ 通过索引更新，触发响应式
      // ⭐ 关键修复：立即更新状态为 uploading，防止重复点击
      if (idx !== -1) {
        fileList.value[idx] = {
          ...fileList.value[idx],
          status: 'uploading',  // ⭐ 立即改为 uploading，按钮会立即变为"暂停"
          statusText: '恢复中...'
        };
      }

      // ✅ 修复：添加完整的 options 参数，包含进度、成功、失败回调
      await chunkUploadManager.resumeUpload(
        file.name,
        file.raw,
        uploadForm.folderId || undefined,
        uploadForm.accessLevel,
        {
          // ✅ 进度回调：实时更新进度条
          onProgress: (fileName, uploaded, total) => {
            const progressIdx = fileList.value.findIndex(f => f.uid === file.uid);
            if (progressIdx !== -1) {
              // ✅ 检查是否在合并阶段（uploaded > total 表示正在合并）
              const isMerging = uploaded > total;

              // ✅ 计算进度，确保不超过100%
              let progress;
              if (isMerging) {
                progress = 100;
              } else {
                progress = Math.min(100, Math.floor((uploaded / total) * 100));
              }

              fileList.value[progressIdx] = {
                ...fileList.value[progressIdx],
                progress: progress,
                statusText: isMerging ? '✅ 上传完成，正在保存中...' : '正在上传...'
              };
            }
          },
          // ✅ 分片进度回调（可选，用于调试）
          onChunkProgress: (fileName, chunkIndex, percent) => {
            console.log(`分片 ${chunkIndex}: ${percent}%`);
          },
          // ✅ 成功回调：上传完成后更新状态
          onSuccess: async (fileName, result) => {
            const successIdx = fileList.value.findIndex(f => f.uid === file.uid);
            if (successIdx !== -1) {
              fileList.value[successIdx] = {
                ...fileList.value[successIdx],
                status: 'success',
                progress: 100,
                statusText: '上传成功'
              };
            }
            ElMessage.success(`${fileName} 上传成功`);

            // ✅ 修复：检查是否所有文件都上传完成
            const totalFiles = fileList.value.length;
            const completedFiles = fileList.value.filter(
              f => f.status === 'success'
            ).length;

            console.log(`📊 上传进度: ${completedFiles}/${totalFiles}`);

            if (completedFiles === totalFiles) {
              // 所有文件都上传成功（包括恢复上传的情况）
              console.log('✅ 所有文件上传完成，关闭对话框');
              ElMessage.success(`全部上传成功！共 ${totalFiles} 个文件`);
              openUpload.value = false;  // 关闭对话框
              setTimeout(async () => {
                await getList();  // 刷新文件列表
              }, 100);
            } else {
              // 还有其他文件未完成，只刷新列表
              await getList();
            }
          },
          // ✅ 错误回调：处理上传失败
          onError: (fileName, error) => {
            const errorIdx = fileList.value.findIndex(f => f.uid === file.uid);
            if (errorIdx !== -1) {
              fileList.value[errorIdx] = {
                ...fileList.value[errorIdx],
                status: 'exception',
                statusText: '上传失败: ' + (error as Error).message
              };
            }
            ElMessage.error(`${fileName} 上传失败: ${(error as Error).message}`);
          }
        }
      );
    } catch (error) {
      // ❌ 兜底错误处理（通常不应该到这里，因为 onError 已经处理）
      const errorIdx = fileList.value.findIndex(f => f.uid === file.uid);
      if (errorIdx !== -1) {
        fileList.value[errorIdx] = {
          ...fileList.value[errorIdx],
          status: 'exception',
          statusText: '恢复失败'
        };
      }
      ElMessage.error('恢复上传失败');
    }
  }
};

/**
 * 重试分片上传
 */
const retryChunkUpload = async (file: UploadFileWithProgress) => {
  if (file.isChunkUpload && file.raw && file.name) {
    // ✅ 防止重复点击：检查是否已在执行中
    const idx = fileList.value.findIndex(f => f.uid === file.uid);
    if (idx !== -1 && fileList.value[idx].status === 'uploading') {
      console.warn('⚠️ 正在上传中，请勿重复点击重试按钮');
      return;
    }

    try {
      // ✅ 通过索引更新，触发响应式
      if (idx !== -1) {
        fileList.value[idx] = {
          ...fileList.value[idx],
          statusText: '重试中...',
          status: 'uploading'
        };
      }

      await chunkUploadManager.uploadFile(
        file.raw,
        uploadForm.folderId || undefined,
        uploadForm.accessLevel,
        {
          onProgress: (fileName, uploaded, total) => {
            // ✅ 通过索引更新，触发响应式
            const progressIdx = fileList.value.findIndex(f => f.uid === file.uid);
            if (progressIdx !== -1) {
              // ✅ 检查是否在合并阶段（uploaded > total 表示正在合并）
              const isMerging = uploaded > total;

              // ✅ 计算进度，确保不超过100%
              let progress;
              if (isMerging) {
                progress = 100;
              } else {
                progress = Math.min(100, Math.floor((uploaded / total) * 100));
              }

              fileList.value[progressIdx] = {
                ...fileList.value[progressIdx],
                progress: progress,
                statusText: isMerging ? '✅ 上传完成，正在保存中...' : '正在上传...'
              };
            }
          },
          onSuccess: (fileName, result) => {
            // ✅ 通过索引更新，触发响应式
            const successIdx = fileList.value.findIndex(f => f.uid === file.uid);
            if (successIdx !== -1) {
              fileList.value[successIdx] = {
                ...fileList.value[successIdx],
                progress: 100,
                statusText: '上传成功',
                status: 'success'
              };
            }
          },
          onError: (fileName, error) => {
            // ✅ 通过索引更新，触发响应式
            const errorIdx = fileList.value.findIndex(f => f.uid === file.uid);
            if (errorIdx !== -1) {
              fileList.value[errorIdx] = {
                ...fileList.value[errorIdx],
                status: 'exception',
                statusText: '上传失败'
              };
            }
          }
        }
      );
    } catch (error) {
      ElMessage.error('重试失败');
    }
  }
};

/**
 * 获取分片上传进度
 */
const getChunkProgress = (file: UploadFileWithProgress): number => {
  if (file.isChunkUpload && file.name) {
    const status = chunkUploadManager.getStatus(file.name);
    return status?.progress || 0;
  }
  return file.progress || 0;
};

/**
 * 获取分片信息文本
 */
const getChunkInfoText = (file: UploadFileWithProgress): string => {
  const status = chunkUploadManager.getStatus(file.name || '');
  if (status) {
    return `${status.uploadedChunks}/${status.totalChunks} 分片`;
  }
  return '';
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
    case 'edit':
      await handleEdit(row);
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

// 修改按钮操作
const handleEdit = async (row: OssV2ObjectApiModel.OssV2Object) => {
  try {
    const response = await getOssV2Object(row.id!);
    const objectData = response.data;

    if (objectData) {
      editForm.objectId = objectData.id!;
      editForm.fileName = objectData.fileName || '';
      editForm.remark = objectData.remark || '';
      editForm.accessLevel = (objectData.accessLevel as any) || 'PRIVATE';
      editForm.file = undefined;
      editFileList.value = [];
      openEdit.value = true;
    }
  } catch (error) {
    console.error('获取文件信息失败:', error);
    ElMessage.error('获取文件信息失败');
  }
};

// 提交修改
const handleEditSubmit = async () => {
  if (!editForm.objectId) {
    ElMessage.warning('请选择要修改的文件');
    return;
  }

  try {
    editLoading.value = true;

    const params: OssV2ObjectApiModel.UpdateParams = {
      remark: editForm.remark || '',
      accessLevel: editForm.accessLevel
    };

    if (editForm.file) {
      params.file = editForm.file;
    }

    await updateOssV2Object(editForm.objectId, params);
    ElMessage.success('修改成功');
    openEdit.value = false;
    getList();
  } catch (error) {
    console.error('修改文件失败:', error);
    ElMessage.error('修改文件失败');
  } finally {
    editLoading.value = false;
  }
};

// 取消修改
const handleEditCancel = () => {
  openEdit.value = false;
  editForm.objectId = '';
  editForm.fileName = '';
  editForm.remark = '';
  editForm.accessLevel = 'PRIVATE';
  editForm.file = undefined;
  editFileList.value = [];
};

// 处理修改对话框文件超过限制的情况
const handleEditExceed: UploadProps['onExceed'] = (files, uploadFiles) => {
  // 清空旧文件，直接添加新文件
  editFileList.value = [];
  nextTick(() => {
    // 创建新的上传文件对象
    const file = files[0];
    const uploadFile: UploadUserFile = {
      name: file.name,
      percentage: 0,
      status: 'ready',
      size: file.size,
      raw: file
    };
    editFileList.value = [uploadFile];
    editForm.file = file;
    
    ElMessage.info('已替换原有文件');
  });
};

// 修改原有的 handleEditFileChange 方法
const handleEditFileChange: UploadProps['onChange'] = (uploadFile, uploadFiles) => {
  console.log('文件变化:', uploadFile, uploadFiles);
  
  if (uploadFile.status === 'ready') {
    // 直接替换整个文件列表，而不是追加
    editFileList.value = [uploadFile];
    editForm.file = uploadFile.raw;
    
    // 强制刷新 el-upload 组件
    nextTick(() => {
      if (editUploadRef.value) {
        // 清空内部文件列表并重新设置
        editUploadRef.value.clearFiles();
        editUploadRef.value.handleStart(uploadFile.raw as File);
      }
    });
  }
};

// 修改原有的 handleEditFileRemove 方法
const handleEditFileRemove: UploadProps['onRemove'] = (uploadFile, uploadFiles) => {
  editFileList.value = uploadFiles;
  editForm.file = undefined;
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

// ✅ 监听左侧树选中的节点变化
watch(() => props.selectedFolder, (newVal, oldVal) => {
  // 只在节点真正变化时重新查询（避免重复查询）
  if (newVal?.id !== oldVal?.id) {
    queryParams.pageNum = 1;  // 重置页码
    getList();
  }
}, { immediate: true });

// 初始化
onMounted(() => {
  fetchOssConfig();  // 获取 OSS 配置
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
.page-content {
  height: 100%;
  display: flex;
  flex-direction: column;
}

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

.thumbnail-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 36px;
}

.upload-demo {
  width: 100%;
}

/* 隐藏 el-upload 自带的文件列表 */
.hide-file-list :deep(.el-upload-list) {
  display: none;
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

/* ========== 上传文件列表样式（两行紧凑布局）========== */

.upload-file-list {
  width: 100%;
  margin-top: 20px;
  max-height: 400px;
  overflow-y: auto;
  padding: 4px;
}

.upload-file-item-compact {
  display: flex;
  flex-direction: column;
  padding: 10px 12px;
  margin-bottom: 8px;
  background: #ffffff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  transition: all 0.2s ease;

  &:last-child {
    margin-bottom: 0;
  }

  &:hover {
    border-color: #409eff;
    background: #fafafa;
  }
}

/* 第一行：文件名 + 进度条 + 状态图标 + 删除按钮 */
.file-row-main {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.file-name-section {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
  flex: 1;
}

.file-type-icon {
  font-size: 18px;
  flex-shrink: 0;

  &.image-icon {
    color: #409eff;
  }

  &.video-icon {
    color: #67c23a;
  }

  &.default-icon {
    color: #909399;
  }
}

.file-name-text {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.progress-section {
  flex: 1;
  min-width: 120px;
  max-width: 200px;
}

.compact-progress {
  :deep(.el-progress) {
    .el-progress__text {
      font-size: 12px;
      font-weight: 600;
      min-width: 35px;
    }

    .el-progress-bar {
      .el-progress-bar__outer {
        height: 8px !important;
        border-radius: 4px;
      }

      .el-progress-bar__inner {
        border-radius: 4px;
      }
    }
  }
}

.status-icon-section {
  flex-shrink: 0;
  width: 20px;
  display: flex;
  justify-content: center;
}

.status-icon {
  font-size: 18px;

  &.success-icon {
    color: #67c23a;
    animation: scaleIn 0.3s ease-out;
  }

  &.error-icon {
    color: #f56c6c;
    animation: shake 0.3s ease-out;
  }

  &.uploading-icon {
    color: #409eff;
  }
}

.delete-section {
  flex-shrink: 0;
  margin-left: 4px;
}

.delete-btn {
  font-size: 16px;
  color: #909399;
  cursor: pointer;
  transition: all 0.2s ease;
  padding: 2px;

  &:hover {
    color: #f56c6c;
    transform: scale(1.2);
  }
}

/* 第二行：文件详情 */
.file-row-details {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-left: 26px;
  font-size: 12px;
  color: #909399;
}

.file-size-text {
  color: #606266;
  font-weight: 500;
}

.upload-speed-text {
  color: #67c23a;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 2px 8px;
  background: #f0f9ff;
  border-radius: 10px;

  .el-icon {
    font-size: 12px;
  }
}

.status-text-small {
  color: #409eff;
  font-weight: 500;
}

/* 分片信息文本 */
.chunk-info-text {
  color: #67c23a;
  font-size: 12px;
  font-weight: 500;
}

/* 动画 */
@keyframes scaleIn {
  0% {
    transform: scale(0);
    opacity: 0;
  }
  50% {
    transform: scale(1.2);
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

@keyframes shake {
  0%, 100% {
    transform: translateX(0);
  }
  25% {
    transform: translateX(-3px);
  }
  75% {
    transform: translateX(3px);
  }
}

.is-spin {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
