<template>
  <div class="aa-oss-upload">
    <!-- 访问级别选择器（可选） -->
    <el-form v-if="showAccessLevel" :model="uploadForm" label-width="100px" class="access-level-form">
      <el-form-item label="访问级别">
        <el-radio-group v-model="uploadForm.accessLevel">
          <el-radio label="PUBLIC">公开</el-radio>
          <el-radio label="PRIVATE">私有</el-radio>
        </el-radio-group>
        <div class="form-tip">公开文件可直接访问，私有文件需要通过Token验证</div>
      </el-form-item>
    </el-form>

    <!-- 拖拽上传区域 -->
    <el-upload
      ref="uploadRef"
      class="upload-demo"
      :class="{ 'hide-file-list': true }"
      :drag="drag"
      :multiple="multiple"
      :limit="maxCount"
      :accept="computedAccept"
      :auto-upload="false"
      :disabled="disabled"
      :on-exceed="handleExceed"
      :before-upload="beforeUpload"
      :on-change="handleFileChange"
      :on-remove="handleFileRemove"
    >
      <el-icon class="el-icon--upload"><upload-filled /></el-icon>
      <div class="el-upload__text">
        {{ uploadButtonText }}
      </div>
      <template #tip>
        <div class="el-upload__tip">
          {{ computedTipText }}
        </div>
      </template>
    </el-upload>

    <!-- 操作按钮 -->
    <div v-if="!autoUpload && uploadingFileList.length > 0" class="upload-actions">
      <el-button type="primary" :loading="isUploading" @click="submitUpload">
        开始上传
      </el-button>
      <el-button @click="clearFiles">清空</el-button>
    </div>

    <!-- 上传文件列表（两行紧凑布局） -->
    <div v-if="uploadingFileList.length > 0" class="upload-file-list">
      <div
        v-for="file in uploadingFileList"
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

            <!-- 快速上传标识 -->
            <el-icon v-if="file.isFastUpload" class="fast-upload-icon">
              <Lightning />
            </el-icon>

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
            <el-icon v-else-if="file.progress === 100 && file.statusText && file.statusText.includes('合并')" class="status-icon uploading-icon is-spin">
              <Loading />
            </el-icon>
          </div>

          <!-- 删除按钮 -->
          <div class="remove-section">
            <el-icon v-if="file.status !== 'success'" class="remove-icon" @click="removeUploadingFile(file.uid)">
              <Close />
            </el-icon>
          </div>
        </div>

        <!-- 第二行：文件大小 + 速度 + 状态文本 -->
        <div class="file-row-details">
          <span class="detail-item">{{ formatFileSize(file.size) }}</span>
          <span v-if="file.speed" class="detail-item">{{ file.speed }}</span>
          <span v-if="file.statusText" class="detail-item status-text">{{ file.statusText }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, reactive, computed, onMounted, watch, nextTick } from 'vue';
import {
  ElUpload,
  ElMessage,
  ElMessageBox,
  ElButton,
  ElForm,
  ElFormItem,
  ElRadioGroup,
  ElRadio,
  ElIcon,
  ElProgress,
  type UploadInstance,
  type UploadUserFile,
  type UploadProps,
  type UploadStatus
} from 'element-plus';
import {
  UploadFilled,
  Picture,
  VideoCamera,
  Document,
  CircleCheck,
  CircleClose,
  Close,
  Loading,
  Lightning
} from '@element-plus/icons-vue';

// 导入分片上传工具
import {
  chunkUploadManager,
  calculateFileMD5,
  type ChunkUploadStatus
} from '#/utils/chunkUploadUtil';

// 导入 API
import * as OssV2ObjectApi from '#/api/ossV2/object';
import * as OssV2FolderApi from '#/api/ossV2/folder';
import * as OssV2ChunkUploadApi from '#/api/ossV2/chunk';
import { checkFileExists, fastUpload, getAccessUrl, listOssV2ObjectsByIds, uploadToFolder } from '#/api/ossV2/object';
import { getAllConfig } from '#/api/ossV2/config';
import type { OssV2ConfigApiModel } from '#/api/ossV2/config';
import type { OssV2ObjectApiModel } from '#/api/ossV2/object';

// ========== Props 定义 ==========
interface Props {
  /** 绑定值（上传成功后返回的文件ID或ID列表） */
  modelValue?: string | string[];
  /** 是否支持多文件上传 */
  multiple?: boolean;
  /** 最大上传数量 */
  maxCount?: number;
  /** 允许的文件类型（扩展名或大类代码），如：['pdf', 'docx', 'image']，支持大类代码自动展开 */
  allowedTypes?: string[];
  /** 单文件最大大小（MB），0表示不限制 */
  maxSize?: number;
  /** 分片上传阈值（MB），超过此大小使用分片上传，默认20MB */
  chunkThreshold?: number;
  /** 默认访问级别：'PUBLIC' | 'PRIVATE'，默认PRIVATE */
  defaultAccessLevel?: 'PUBLIC' | 'PRIVATE';
  /** 是否显示访问级别选择器（默认false，使用defaultAccessLevel） */
  showAccessLevel?: boolean;
  /** 是否显示拖拽区域（默认true） */
  drag?: boolean;
  /** 上传按钮文本 */
  uploadButtonText?: string;
  /** 提示文本 */
  tipText?: string;
  /** 是否自动上传（选择文件后立即上传，默认false） */
  autoUpload?: boolean;
  /** 是否禁用 */
  disabled?: boolean;
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: '',
  multiple: false,
  maxCount: 5,
  allowedTypes: () => [],
  maxSize: 0,
  chunkThreshold: 20,
  defaultAccessLevel: 'PRIVATE',
  showAccessLevel: false,
  drag: true,
  uploadButtonText: '将文件拖到此处，或<em>点击上传</em>',
  tipText: '',
  autoUpload: false,
  disabled: false
});

// ========== Emits 定义 ==========
interface Emits {
  /** 更新绑定值 */
  'update:modelValue': [value: string | string[]];
  /** 上传成功事件 */
  'success': [file: OssV2ObjectApiModel.OssV2Object | OssV2ObjectApiModel.OssV2Object[]];
  /** 上传失败事件 */
  'error': [error: Error, file: File];
  /** 文件列表变化事件 */
  'change': [files: UploadFileWithProgress[]];
  /** 所有文件上传完成事件 */
  'complete': [results: OssV2ObjectApiModel.OssV2Object[]];
}

const emit = defineEmits<Emits>();

// ========== 类型定义 ==========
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
  /** 是否快速上传 */
  isFastUpload?: boolean;
  /** 分片上传状态 */
  chunkStatus?: ChunkUploadStatus;
}

interface UploadForm {
  files: File[];
  accessLevel: 'PUBLIC' | 'PRIVATE';
}

// ========== 响应式数据 ==========
const uploadRef = ref<UploadInstance>();
const isUploading = ref(false);
const uploadForm = ref<UploadForm>({
  files: [],
  accessLevel: props.defaultAccessLevel
});

// 上传文件列表
const uploadingFileList = ref<UploadFileWithProgress[]>([]);

// OSS 配置
const ossConfig = ref<OssV2ConfigApiModel.OssV2ConfigVO | null>(null);

// 默认文件夹ID
const defaultFolderId = ref<string>('');

// ========== 文件类型映射 ==========
/**
 * 文件类型映射表
 * 用于支持大类代码（如 'image'）展开为具体扩展名
 */
const FILE_TYPES = {
  IMAGE: ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg', 'ico', 'tif', 'tiff'],
  VIDEO: ['mp4', 'avi', 'mov', 'wmv', 'flv', 'mkv', 'webm', 'm4v', '3gp', 'rmvb'],
  AUDIO: ['mp3', 'wav', 'flac', 'aac', 'ogg', 'wma', 'm4a'],
  DOCUMENT: ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'txt', 'rtf']
} as const;

// ========== 计算属性 ==========
/**
 * 解析 allowedTypes，支持大类代码展开
 * @example
 * 'image' → ['jpg', 'jpeg', 'png', ...]
 * '.pdf' → ['pdf']
 * 'pdf' → ['pdf']
 */
const resolvedAllowedTypes = computed(() => {
  if (!props.allowedTypes) {
    return []; // 不限制
  }

  // ✅ 类型兼容处理：支持字符串和数组格式
  let types: string[];
  if (typeof props.allowedTypes === 'string') {
    // 字符串格式：'image' 或 'pdf,jpg'
    types = props.allowedTypes.split(',').map(t => t.trim());
  } else if (Array.isArray(props.allowedTypes)) {
    // 数组格式
    types = props.allowedTypes;
  } else {
    return []; // 不支持的格式
  }

  if (types.length === 0) {
    return [];
  }

  const result: string[] = [];

  types.forEach(type => {
    const typeUpper = type.toUpperCase().replace(/^\./, ''); // 移除开头的点并转大写

    // 判断是否为大类代码（如 'IMAGE', 'VIDEO'）
    if (FILE_TYPES[typeUpper as keyof typeof FILE_TYPES]) {
      // 是大类：展开所有扩展名
      result.push(...FILE_TYPES[typeUpper as keyof typeof FILE_TYPES]);
    } else {
      // 直接扩展名（移除开头的点）
      const ext = type.replace(/^\./, '').toLowerCase();
      if (ext && !result.includes(ext)) {
        result.push(ext);
      }
    }
  });

  return [...new Set(result)]; // 去重
});

/** 计算接受的文件类型（用于 el-upload 的 accept 属性） */
const computedAccept = computed(() => {
  const types = resolvedAllowedTypes.value;
  if (types && types.length > 0) {
    // 转换为带点的格式，符合 HTML accept 属性标准
    return types.map(ext => `.${ext}`).join(',');
  }
  return '';
});

/** 计算提示文本 */
const computedTipText = computed(() => {
  if (props.tipText) {
    return props.tipText;
  }

  const tips = [];
  if (props.allowedTypes) {
    const types = resolvedAllowedTypes.value;
    if (types.length > 0) {
      if (types.length > 5) {
        // 类型太多，显示大类名称
        // 获取原始输入类型（用于显示）
        let inputTypes: string[] = [];
        if (typeof props.allowedTypes === 'string') {
          inputTypes = props.allowedTypes.split(',').map(t => t.trim().toUpperCase());
        } else if (Array.isArray(props.allowedTypes)) {
          inputTypes = props.allowedTypes.map(t => t.toString().trim().toUpperCase());
        }

        const typeSet = new Set(inputTypes);
        if (typeSet.has('IMAGE')) {
          tips.push('支持图片类型');
        } else if (typeSet.has('DOCUMENT')) {
          tips.push('支持文档类型');
        } else if (typeSet.has('VIDEO')) {
          tips.push('支持视频类型');
        } else if (typeSet.has('AUDIO')) {
          tips.push('支持音频类型');
        } else {
          tips.push(`支持类型：${types.length}种`);
        }
      } else {
        // 类型较少，显示具体类型
        tips.push(`支持类型：${types.join(', ')}`);
      }
    }
  }
  if (props.maxSize > 0) {
    tips.push(`最大${props.maxSize}MB`);
  }
  if (props.multiple && props.maxCount > 0) {
    tips.push(`最多${props.maxCount}个文件`);
  }

  return tips.join(' | ') || '支持拖拽上传';
});

// ========== 生命周期 ==========
onMounted(async () => {
  await loadOssConfig();
  await loadDefaultFolder();
});

// ========== 方法 ==========

/**
 * 加载 OSS 配置
 */
const loadOssConfig = async () => {
  try {
    const response = await getAllConfig();
    ossConfig.value = response.data;
    console.log('✅ OSS配置加载成功');
  } catch (error) {
    console.error('❌ 加载OSS配置失败:', error);
  }
};

/**
 * 加载默认文件夹ID
 */
const loadDefaultFolder = async () => {
  try {
    const response = await OssV2FolderApi.getMyTree();
    if (response.data && response.data.length > 0) {
      // 获取第一个用户节点的第一个文件夹
      const firstUser = response.data[0];
      if (firstUser.children && firstUser.children.length > 0) {
        defaultFolderId.value = firstUser.children[0].id;
        console.log('✅ 默认文件夹ID:', defaultFolderId.value);
      }
    }
  } catch (error) {
    console.error('❌ 加载默认文件夹失败:', error);
  }
};

/**
 * 文件上传前的校验
 */
const beforeUpload: UploadProps['beforeUpload'] = (rawFile) => {
  // 文件类型校验
  if (props.allowedTypes) {
    const isValidType = checkFileType(rawFile);
    if (!isValidType) {
      const types = resolvedAllowedTypes.value;
      const typeMsg = types.length > 5
        ? `${formatAllowedTypesInput()}（已展开为${types.length}种扩展名）`
        : types.join(', ');
      ElMessage.error(`只允许上传以下类型：${typeMsg}`);
      return false;
    }
  }

  // 文件大小校验
  if (props.maxSize > 0) {
    const isValidSize = rawFile.size / 1024 / 1024 <= props.maxSize;
    if (!isValidSize) {
      ElMessage.error(`文件大小不能超过 ${props.maxSize}MB`);
      return false;
    }
  }

  return true;
};

/**
 * 格式化 allowedTypes 输入（用于显示）
 */
const formatAllowedTypesInput = (): string => {
  if (typeof props.allowedTypes === 'string') {
    return props.allowedTypes;
  } else if (Array.isArray(props.allowedTypes)) {
    return props.allowedTypes.join(', ');
  }
  return '';
};

/**
 * 检查文件类型
 */
const checkFileType = (file: File): boolean => {
  const fileName = file.name.toLowerCase();
  const fileExt = fileName.split('.').pop(); // 获取文件扩展名

  // 使用 resolvedAllowedTypes 进行检查
  const allowedTypes = resolvedAllowedTypes.value;

  if (!allowedTypes || allowedTypes.length === 0) {
    return true; // 没有限制
  }

  return allowedTypes.includes(fileExt);
};

/**
 * 处理文件选择
 */
const handleFileChange: UploadProps['onChange'] = (uploadFile, uploadFiles) => {
  // 更新文件列表
  uploadingFileList.value = uploadFiles as UploadFileWithProgress[];

  // 触发change事件
  emit('change', uploadingFileList.value);

  // 如果是自动上传，立即触发上传
  if (props.autoUpload) {
    submitUpload();
  }
};

/**
 * 处理文件移除
 */
const handleFileRemove: UploadProps['onRemove'] = (uploadFile) => {
  const index = uploadingFileList.value.findIndex((f) => f.uid === uploadFile.uid);
  if (index > -1) {
    uploadingFileList.value.splice(index, 1);
    emit('change', uploadingFileList.value);
  }
};

/**
 * 处理超出数量限制
 */
const handleExceed: UploadProps['onExceed'] = (files, uploadFiles) => {
  ElMessage.warning(`最多只能上传 ${props.maxCount} 个文件`);
};

/**
 * 提交上传（主入口）
 */
const submitUpload = async () => {
  if (!defaultFolderId.value) {
    ElMessage.error('未找到默认文件夹，请刷新页面重试');
    return;
  }

  if (uploadingFileList.value.length === 0) {
    ElMessage.warning('请先选择文件');
    return;
  }

  isUploading.value = true;

  try {
    // 逐个上传文件
    const results: OssV2ObjectApiModel.OssV2Object[] = [];

    for (const file of uploadingFileList.value) {
      if (file.status === 'success') {
        // 已经上传成功的文件，跳过
        continue;
      }

      const result = await uploadSingleFile(file);
      if (result) {
        results.push(result);
      }
    }

    // 触发完成事件
    if (results.length > 0) {
      emit('complete', results);
      ElMessage.success(`成功上传 ${results.length} 个文件`);
    }

  } catch (error) {
    console.error('❌ 上传失败:', error);
    ElMessage.error('上传失败');
  } finally {
    isUploading.value = false;
  }
};

/**
 * 上传单个文件
 */
const uploadSingleFile = async (file: UploadFileWithProgress): Promise<OssV2ObjectApiModel.OssV2Object | null> => {
  try {
    const rawFile = file.raw as File;
    const fileSizeMB = rawFile.size / 1024 / 1024;

    // 判断是否使用分片上传
    if (fileSizeMB > props.chunkThreshold) {
      return await chunkedUpload(file, rawFile);
    } else {
      return await normalUpload(file, rawFile);
    }
  } catch (error) {
    console.error('❌ 文件上传失败:', file.name, error);
    file.status = 'error';
    file.statusText = '上传失败';
    emit('error', error as Error, file.raw as File);
    return null;
  }
};

/**
 * 普通上传（支持快速上传）
 */
const normalUpload = async (
  file: UploadFileWithProgress,
  rawFile: File
): Promise<OssV2ObjectApiModel.OssV2Object> => {
  file.status = 'uploading';
  file.statusText = '计算MD5...';
  file.startTime = Date.now();

  try {
    // 1. 计算文件MD5
    const md5 = await calculateFileMD5(rawFile);
    console.log('📁 文件MD5:', md5);

    // 2. 检查文件是否已存在（快速上传）
    file.statusText = '检查文件...';
    const existsResponse = await checkFileExists(md5, rawFile.name, uploadForm.value.accessLevel);

    if (existsResponse.data.exists) {
      // 文件已存在，使用快速上传
      file.isFastUpload = true;
      file.statusText = '快速上传...';

      // ✅ 修复：使用4个独立参数（而非对象）
      const fastResponse = await fastUpload(
        existsResponse.data.objectId!,   // existingObjectId
        rawFile.name,                     // fileName
        defaultFolderId.value,            // folderId
        uploadForm.value.accessLevel      // accessLevel
      );

      file.status = 'success';
      file.progress = 100;
      file.statusText = '快速上传成功';

      const result = fastResponse.data as OssV2ObjectApiModel.OssV2Object;
      updateModelValue(result.id);
      emit('success', result);

      console.log('⚡ 快速上传成功:', result);
      return result;
    }

    // 3. 文件不存在，执行普通上传
    file.isFastUpload = false;
    file.statusText = '上传中...';

    // ✅ 使用 uploadToFolder API（自动处理token和进度）
    const uploadResponse = await uploadToFolder(
      {
        file: rawFile,
        folderId: defaultFolderId.value,
        accessLevel: uploadForm.value.accessLevel
      },
      (percent) => {
        file.progress = percent;
      }
    );

    if (uploadResponse.data) {
      file.status = 'success';
      file.progress = 100;
      file.statusText = '上传成功';

      // 从响应中提取文件对象
      const uploadedFile: OssV2ObjectApiModel.OssV2Object = {
        id: uploadResponse.data.objectId,
        fileName: uploadResponse.data.fileName,
        fileSize: uploadResponse.data.fileSize,
        fileType: rawFile.name.split('.').pop() || '',
        accessLevel: uploadForm.value.accessLevel,
        folderId: defaultFolderId.value
      };

      updateModelValue(uploadedFile.id!);
      emit('success', uploadedFile);

      console.log('✅ 上传成功:', uploadedFile);
      return uploadedFile;
    } else {
      throw new Error(uploadResponse.msg || '上传失败');
    }

  } catch (error) {
    console.error('❌ 上传失败:', error);
    throw error;
  }
};

/**
 * 分片上传
 */
const chunkedUpload = async (
  file: UploadFileWithProgress,
  rawFile: File
): Promise<OssV2ObjectApiModel.OssV2Object> => {
  file.isChunkUpload = true;
  file.status = 'calculating';
  file.statusText = '计算MD5...';

  try {
    // 1. 计算文件MD5
    const md5 = await calculateFileMD5(rawFile);
    console.log('📁 文件MD5:', md5);

    // 2. 检查文件是否已存在
    file.statusText = '检查文件...';
    const existsResponse = await checkFileExists(md5, rawFile.name, uploadForm.value.accessLevel);

    if (existsResponse.data.exists) {
      // 文件已存在，使用快速上传
      file.isFastUpload = true;
      file.isChunkUpload = false;

      // ✅ 修复：使用4个独立参数（而非对象）
      const fastResponse = await fastUpload(
        existsResponse.data.objectId!,   // existingObjectId
        rawFile.name,                     // fileName
        defaultFolderId.value,            // folderId
        uploadForm.value.accessLevel      // accessLevel
      );

      file.status = 'success';
      file.progress = 100;
      file.statusText = '快速上传成功';

      const result = fastResponse.data as OssV2ObjectApiModel.OssV2Object;
      updateModelValue(result.id);
      emit('success', result);

      console.log('⚡ 快速上传成功:', result);
      return result;
    }

    // 3. 分片上传
    file.isFastUpload = false;
    file.statusText = '初始化上传...';

    const chunkOptions: ChunkUploadOptions = {
      file: rawFile,
      folderId: defaultFolderId.value,
      accessLevel: uploadForm.value.accessLevel,
      chunkSize: 5 * 1024 * 1024, // 5MB per chunk
      onProgress: (progress, speed) => {
        file.progress = progress;
        file.speed = speed;
        file.statusText = `上传中 ${progress}%`;
      },
      onSuccess: (result) => {
        file.status = 'success';
        file.progress = 100;
        file.statusText = '上传成功';

        updateModelValue(result.objectId);
        emit('success', result);

        console.log('✅ 分片上传成功:', result);
      },
      onError: (error) => {
        file.status = 'exception';
        file.statusText = '上传失败';
        console.error('❌ 分片上传失败:', error);
        throw error;
      }
    };

    const result = await chunkUploadManager.upload(chunkOptions);
    file.chunkStatus = chunkUploadManager.getTaskStatus(result.taskId);

    return result;

  } catch (error) {
    console.error('❌ 分片上传失败:', error);
    throw error;
  }
};

/**
 * 更新绑定值
 */
const updateModelValue = (fileId: string) => {
  if (props.multiple) {
    const currentIds = Array.isArray(props.modelValue) ? [...props.modelValue] : [];
    if (!currentIds.includes(fileId)) {
      const newIds = [...currentIds, fileId];
      emit('update:modelValue', newIds);
    }
  } else {
    emit('update:modelValue', fileId);
  }
};

/**
 * 移除上传中的文件
 */
const removeUploadingFile = (uid: number | string) => {
  const index = uploadingFileList.value.findIndex((f) => f.uid === uid);
  if (index > -1) {
    const file = uploadingFileList.value[index];

    // 如果是分片上传，需要取消
    if (file.isChunkUpload && file.chunkStatus) {
      chunkUploadManager.cancelTask(file.chunkStatus.taskId);
    }

    uploadingFileList.value.splice(index, 1);
    emit('change', uploadingFileList.value);

    // 清除el-upload内部状态
    uploadRef.value?.handleRemove(file);
  }
};

/**
 * 清空文件列表
 */
const clearFiles = () => {
  // 取消所有分片上传任务
  uploadingFileList.value.forEach((file) => {
    if (file.isChunkUpload && file.chunkStatus) {
      chunkUploadManager.cancelTask(file.chunkStatus.taskId);
    }
  });

  uploadingFileList.value = [];
  uploadRef.value?.clearFiles();
  emit('change', uploadingFileList.value);
};

/**
 * 暂停分片上传
 */
const pauseChunkUpload = (file: UploadFileWithProgress) => {
  if (file.chunkStatus) {
    chunkUploadManager.pauseTask(file.chunkStatus.taskId);
    file.status = 'paused';
    file.statusText = '已暂停';
  }
};

/**
 * 继续分片上传
 */
const resumeChunkUpload = (file: UploadFileWithProgress) => {
  if (file.chunkStatus) {
    chunkUploadManager.resumeTask(file.chunkStatus.taskId);
    file.status = 'uploading';
    file.statusText = '上传中...';
  }
};

/**
 * 重试分片上传
 */
const retryChunkUpload = (file: UploadFileWithProgress) => {
  if (file.chunkStatus) {
    chunkUploadManager.retryTask(file.chunkStatus.taskId);
    file.status = 'uploading';
    file.statusText = '重新上传...';
  }
};

/**
 * 获取分片上传进度
 */
const getChunkProgress = (file: UploadFileWithProgress): number => {
  if (file.isChunkUpload && file.chunkStatus) {
    return file.chunkStatus.progress;
  }
  return file.progress || 0;
};

/**
 * 获取进度条颜色
 */
const getProgressColor = (progress: number, status?: UploadStatus): string => {
  if (status === 'success') return '#67c23a';
  if (status === 'exception') return '#f56c6c';
  if (progress === 100) return '#67c23a';
  return '#409eff';
};

/**
 * 判断是否为图片文件
 */
const isImageFile = (fileName: string): boolean => {
  return /\.(jpg|jpeg|png|gif|webp|bmp|svg)$/i.test(fileName);
};

/**
 * 判断是否为视频文件
 */
const isVideoFile = (fileName: string): boolean => {
  return /\.(mp4|avi|mov|wmv|flv|mkv)$/i.test(fileName);
};

/**
 * 格式化文件大小
 */
const formatFileSize = (bytes?: number): string => {
  if (!bytes) return '0 B';
  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return Math.round((bytes / Math.pow(k, i)) * 100) / 100 + ' ' + sizes[i];
};

// ========== 监听访问级别变化 ==========
watch(
  () => props.defaultAccessLevel,
  (newVal) => {
    uploadForm.value.accessLevel = newVal;
  }
);

// ========== 暴露方法给父组件 ==========
defineExpose({
  submitUpload,
  clearFiles
});
</script>

<style scoped lang="scss">
.aa-oss-upload {
  width: 100%;

  .access-level-form {
    margin-bottom: 16px;
  }

  .form-tip {
    font-size: 12px;
    color: var(--el-text-color-secondary);
    margin-top: 4px;
  }

  // 隐藏原生文件列表
  :deep(.hide-file-list .el-upload-list) {
    display: none;
  }

  // 上传区域样式
  .upload-demo {
    width: 100%;

    :deep(.el-upload) {
      width: 100%;
    }

    :deep(.el-upload-dragger) {
      width: 100%;
      padding: 40px 20px;
    }

    .el-icon--upload {
      font-size: 67px;
      color: #c0c4cc;
      margin-bottom: 16px;
    }

    .el-upload__text {
      font-size: 14px;
      color: #606266;
      em {
        color: #409eff;
        font-style: normal;
      }
    }

    .el-upload__tip {
      font-size: 12px;
      color: #909399;
      margin-top: 8px;
      line-height: 1.5;
    }
  }

  // 操作按钮
  .upload-actions {
    margin-top: 16px;
    display: flex;
    gap: 8px;
  }

  // ========== 文件列表样式 ==========
  .upload-file-list {
    margin-top: 16px;

    .upload-file-item-compact {
      border: 1px solid var(--el-border-color-light);
      border-radius: 4px;
      padding: 8px 12px;
      margin-bottom: 8px;
      background-color: var(--el-fill-color-blank);
      transition: all 0.2s;

      &:hover {
        border-color: var(--el-border-color);
        box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
      }

      .file-row-main {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 6px;

        .file-name-section {
          flex: 0 0 30%;
          display: flex;
          align-items: center;
          gap: 6px;
          min-width: 0;

          .file-type-icon {
            font-size: 18px;
            flex-shrink: 0;

            &.image-icon {
              color: #67c23a;
            }

            &.video-icon {
              color: #409eff;
            }

            &.default-icon {
              color: #909399;
            }
          }

          .file-name-text {
            flex: 1;
            font-size: 13px;
            color: var(--el-text-color-primary);
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }
        }

        .progress-section {
          flex: 1;
          min-width: 0;

          .compact-progress {
            :deep(.el-progress__text) {
              font-size: 12px !important;
            }
          }
        }

        .status-icon-section {
          flex-shrink: 0;
          display: flex;
          align-items: center;
          gap: 4px;

          .el-button {
            padding: 0;
            font-size: 12px;
          }

          .fast-upload-icon {
            font-size: 16px;
            color: #e6a23c;
            margin-right: 2px;
          }

          .status-icon {
            font-size: 18px;

            &.success-icon {
              color: #67c23a;
            }

            &.error-icon {
              color: #f56c6c;
            }

            &.uploading-icon {
              color: #409eff;

              &.is-spin {
                animation: spin 1s linear infinite;
              }
            }
          }
        }

        .remove-section {
          flex-shrink: 0;

          .remove-icon {
            font-size: 16px;
            color: var(--el-text-color-secondary);
            cursor: pointer;
            transition: color 0.2s;

            &:hover {
              color: var(--el-color-danger);
            }
          }
        }
      }

      .file-row-details {
        display: flex;
        align-items: center;
        gap: 12px;
        padding-left: 24px;

        .detail-item {
          font-size: 12px;
          color: var(--el-text-color-secondary);

          &.status-text {
            color: var(--el-color-primary);
          }
        }
      }
    }
  }
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
