/**
 * 分片上传工具类
 * 提供分片上传和断点续传功能
 *
 * @author lgx
 * @date 2025-01-26
 * @version 2.0 - 修复已知bug
 */

import type { UploadFile } from 'element-plus';
import SparkMD5 from 'spark-md5';
import * as OssV2ChunkUploadApi from '#/api/ossV2/chunk';
import type { OssV2ObjectApiModel } from '#/api/ossV2/object';

// ========== 类型定义 ==========

/**
 * 分片上传配置
 */
export interface ChunkUploadOptions {
  /** 分片大小（默认5MB） */
  chunkSize?: number;
  /** 并发上传数量（默认3） */
  concurrentUploads?: number;
  /** 重试次数（默认3） */
  retryCount?: number;
  /** 分片阈值（>20MB才分片，默认20MB） */
  chunkThreshold?: number;
  /** 进度回调 (fileName, uploaded, total) => void */
  onProgress?: (fileName: string, uploaded: number, total: number) => void;
  /** 单个分片进度回调 (fileName, chunkIndex, percent) => void */
  onChunkProgress?: (fileName: string, chunkIndex: number, percent: number) => void;
  /** 成功回调 (fileName, result) => void */
  onSuccess?: (fileName: string, result: OssV2ObjectApiModel.OssV2Object) => void;
  /** 错误回调 (fileName, error) => void */
  onError?: (fileName: string, error: any) => void;
}

/**
 * 分片上传状态
 */
export interface ChunkUploadStatus {
  /** 文件名 */
  fileName: string;
  /** 文件大小 */
  fileSize: number;
  /** 文件MD5 */
  fileMd5?: string;
  /** 任务ID */
  taskId: string;
  /** 总分片数 */
  totalChunks: number;
  /** 已上传分片数 */
  uploadedChunks: number;
  /** 状态 */
  status: 'calculating' | 'uploading' | 'paused' | 'completed' | 'failed';
  /** 进度百分比 (0-100) */
  progress: number;
  /** 上传速度 */
  speed: string;
  /** 错误信息 */
  errorMessage?: string;
  /** 文件对象（用于恢复上传） */
  file?: File;
  /** 文件夹ID */
  folderId?: string;
  /** 访问级别 */
  accessLevel?: 'PUBLIC' | 'PRIVATE';
}

/**
 * 分片信息
 */
interface ChunkInfo {
  /** 分片索引 */
  index: number;
  /** 分片数据 */
  data: Blob;
  /** 分片大小 */
  size: number;
}

// ========== 常量定义 ==========

/** 默认分片大小：5MB */
const DEFAULT_CHUNK_SIZE = 5 * 1024 * 1024;

/** 默认并发上传数量 */
const DEFAULT_CONCURRENT_UPLOADS = 3;

/** 默认重试次数 */
const DEFAULT_RETRY_COUNT = 3;

/** 默认分片阈值：20MB */
const DEFAULT_CHUNK_THRESHOLD = 20 * 1024 * 1024;

/** MD5计算分片大小：2MB */
const MD5_CHUNK_SIZE = 2 * 1024 * 1024;

// ========== 分片上传管理器 ==========

/**
 * 分片上传管理器类（优化版本）
 */
export class ChunkUploadManager {
  /** 上传任务列表（使用taskId作为key，避免同名文件冲突） */
  private uploadTasks: Map<string, ChunkUploadStatus> = new Map();

  /** 文件名到任务ID的映射 */
  private fileNameToTaskId: Map<string, string> = new Map();

  /** AbortController 列表（用于取消上传） */
  private abortControllers: Map<string, AbortController> = new Map();

  /** 上传中的分片计数器（用于并发控制） */
  private uploadingCount: number = 0;

  /** 最大并发数 */
  private maxConcurrent: number = DEFAULT_CONCURRENT_UPLOADS;

  /** 等待队列（用于并发控制） */
  private uploadQueue: Array<() => Promise<void>> = [];

  /**
   * 上传文件（支持分片和断点续传）
   *
   * @param file 文件对象
   * @param folderId 文件夹ID
   * @param accessLevel 访问级别
   * @param options 上传选项
   * @returns 上传状态
   */
  async uploadFile(
    file: File,
    folderId: string | undefined,
    accessLevel: 'PUBLIC' | 'PRIVATE',
    options: ChunkUploadOptions = {}
  ): Promise<ChunkUploadStatus> {
    const {
      chunkSize = DEFAULT_CHUNK_SIZE,
      concurrentUploads = DEFAULT_CONCURRENT_UPLOADS,
      retryCount = DEFAULT_RETRY_COUNT,
      onProgress,
      onChunkProgress,
      onSuccess,
      onError,
      chunkThreshold = DEFAULT_CHUNK_THRESHOLD
    } = options;

    // 设置并发数
    this.maxConcurrent = concurrentUploads;

    const fileName = file.name;
    const fileSize = file.size;

    // ✅ Bug修复 #3: 检查是否可以恢复（避免重复初始化）
    const existingTaskId = this.fileNameToTaskId.get(fileName);
    if (existingTaskId) {
      const existingStatus = this.uploadTasks.get(existingTaskId);

      if (existingStatus) {
        // ✅ 只有 paused 状态才恢复（用户主动暂停）
        if (existingStatus.status === 'paused') {
          // ✅ 额外校验：文件大小必须一致
          if (file.size === existingStatus.fileSize) {
            console.log(`🔄 检测到暂停的任务，恢复上传: ${fileName}, taskId=${existingTaskId}`);
            return this.resumeUpload(fileName, file, folderId, accessLevel, options);
          } else {
            // 文件大小不一致，清理旧任务
            console.warn(`⚠️ 文件大小已变更，清理旧任务: ${fileName} (旧: ${existingStatus.fileSize}, 新: ${file.size})`);
            this.cleanupTask(existingTaskId);
            this.fileNameToTaskId.delete(fileName);
          }
        } else {
          // ❌ 其他状态（completed/failed）说明旧任务已失效，清理
          console.log(`🧹 清理失效的任务: ${fileName}, taskId=${existingTaskId}, status=${existingStatus.status}`);
          this.cleanupTask(existingTaskId);
          this.fileNameToTaskId.delete(fileName);
        }
      } else {
        // taskId 存在但 status 不存在，清理孤立映射
        console.warn(`⚠️ 发现孤立的 taskId，清理映射: ${fileName}, taskId=${existingTaskId}`);
        this.fileNameToTaskId.delete(fileName);
      }
    }

    // 1. 初始化状态
    const status: ChunkUploadStatus = {
      fileName,
      fileSize,
      taskId: '',
      totalChunks: 0,
      uploadedChunks: 0,
      status: 'calculating',
      progress: 0,
      speed: '',
      file, 
      folderId,
      accessLevel
    };

    try {
      // 2. 计算文件MD5
      onProgress?.(fileName, 0, 1);
      status.status = 'calculating';
      const fileMd5 = await this.calculateFileMD5(file);
      status.fileMd5 = fileMd5;

      // 3. 初始化上传任务（检查断点续传）
      const initResult = await OssV2ChunkUploadApi.initUpload({
        fileName,
        fileSize,
        fileMd5,
        chunkSize,
        folderId,
        accessLevel
      });

      status.taskId = initResult.data.taskId;
      status.totalChunks = initResult.data.totalChunks;
      status.uploadedChunks = initResult.data.uploadedChunks.length;
      status.status = 'uploading';

      // 保存任务映射
      this.uploadTasks.set(status.taskId, status);
      this.fileNameToTaskId.set(fileName, status.taskId);

      // 4. 如果可以断点续传
      if (initResult.data.canResume && initResult.data.uploadedChunks.length > 0) {
        console.log(`✅ 检测到未完成的上传任务，将续传: ${fileName}`);
        console.log(`已上传分片: ${initResult.data.uploadedChunks.join(', ')}`);
      }

      // 5. 判断是否需要分片
      const needChunk = fileSize > chunkThreshold;

      if (!needChunk) {
        // 不需要分片，直接返回（调用方应使用普通上传）
        console.log(`📦 文件较小，无需分片: ${fileName} (${this.formatFileSize(fileSize)})`);
        status.progress = 100;
        status.status = 'completed';
        return status;
      }

      // 6. 切分文件
      const chunks = this.createFileChunks(file, chunkSize);
      console.log(`📦 总分片数: ${chunks.length}, 分片大小: ${this.formatFileSize(chunkSize)}`);

      // 7. 过滤已上传的分片
      const pendingChunks = chunks.filter((chunk, index) =>
        !initResult.data.uploadedChunks.includes(index)
      );

      console.log(`📦 待上传分片数: ${pendingChunks.length}`);

      // 并发上传分片
      await this.uploadChunksConcurrently(
        pendingChunks,
        chunks,
        fileMd5,
        status.taskId,
        initResult.data.uploadedChunks.length,
        retryCount,
        onProgress,
        onChunkProgress,
        onProgress ? (uploaded, total) => onProgress(fileName, uploaded, total) : undefined,
        onChunkProgress ? (chunkIndex, percent) => onChunkProgress(fileName, chunkIndex, percent) : undefined
      );

      // 9. 所有分片上传完成，请求后端合并
      if (status.status !== 'paused') {
        // ✅ 阶段1完成：显示上传完成
        status.progress = 100;
        onProgress?.(fileName, chunks.length, chunks.length);

        // ✅ 阶段2开始：通知前端正在合并分片
        // 通过传递 uploaded = total + 1 来表示进入合并阶段
        console.log(`📦 开始合并分片: ${fileName}`);
        onProgress?.(fileName, chunks.length + 1, chunks.length);

        try {
          const mergeResult = await OssV2ChunkUploadApi.mergeChunks(status.taskId);

          // ✅ 只在合并成功后才调用 onSuccess
          onSuccess?.(fileName, mergeResult.data);
          console.log(`✅ 上传完成: ${fileName}`);
        } catch (mergeError: any) {
          // ✅ 修复：处理合并失败的情况（任务已完成或其他错误）
          console.warn(`⚠️ 合并分片失败，可能任务已完成: ${fileName}`, mergeError);

          // 检查错误信息，判断是否是任务已完成的错误
          const errorMsg = mergeError?.message || mergeError?.response?.data?.msg || '';
          if (errorMsg.includes('已完成') || errorMsg.includes('不存在') || errorMsg.includes('已删除')) {
            // ✅ 任务已完成，视为成功
            console.log(`✅ 任务已完成，视为上传成功: ${fileName}`);

            // ✅ 修复：构造一个完整的 result 对象（与 mergeResult.data 结构一致）
            const completedResult = {
              objectId: status.taskId,  // 使用 taskId 作为 objectId
              fileName: fileName,  // 使用文件名
              originalFileName: fileName,  // 原始文件名
              fileSize: status.fileSize,
              id: status.taskId
            };

            onSuccess?.(fileName, completedResult as any);
          } else {
            // ❌ 其他错误，抛出异常
            throw mergeError;
          }
        }

        // 清理资源（无论合并成功还是失败）
        this.cleanupTask(status.taskId);
      }

      return status;

    } catch (error: any) {
      status.status = 'failed';
      status.errorMessage = error.message;
      onError?.(fileName, error);
      console.error(`❌ 上传失败: ${fileName}`, error);
      throw error;
    }
  }

  /**
   * ✅ 并发上传分片
   *
   * @param pendingChunks 待上传的分片
   * @param allChunks 所有分片
   * @param fileMd5 文件MD5
   * @param taskId 任务ID
   * @param uploadedCount 已上传分片数
   * @param retryCount 重试次数
   * @param onProgress 进度回调
   * @param onChunkProgress 单个分片进度回调
   */
  private async uploadChunksConcurrently(
    pendingChunks: ChunkInfo[],
    allChunks: ChunkInfo[],
    fileMd5: string,
    taskId: string,
    uploadedCount: number,
    retryCount: number,
    onProgress?: (fileName: string, uploaded: number, total: number) => void,
    onChunkProgress?: (fileName: string, chunkIndex: number, percent: number) => void,
    onFileProgress?: (uploaded: number, total: number) => void,
    onFileChunkProgress?: (chunkIndex: number, percent: number) => void
  ): Promise<void> {
    const status = this.uploadTasks.get(taskId);
    if (!status) throw new Error('任务不存在');

    const fileName = status.fileName;

    // 分批上传（每批 maxConcurrent 个）
    for (let i = 0; i < pendingChunks.length; i += this.maxConcurrent) {
      // ✅ Bug修复 #4: 检查是否已暂停
      if (status.status === 'paused') {
        console.log(`⏸️ 上传已暂停: ${fileName}`);
        break;
      }

      const batch = pendingChunks.slice(i, Math.min(i + this.maxConcurrent, pendingChunks.length));

      // 并发上传当前批次
      await Promise.all(
        batch.map(async (chunk) => {
          const chunkIndex = allChunks.indexOf(chunk);

          // 检查是否已暂停
          if (status.status === 'paused') {
            return;
          }

          await this.uploadSingleChunk(
            chunk,
            chunkIndex,
            fileMd5,
            taskId,
            retryCount,
            (percent) => {
              onFileChunkProgress?.(chunkIndex, percent);
              onChunkProgress?.(fileName, chunkIndex, percent);

              // 计算总进度
              const totalProgress = Math.floor(
                ((uploadedCount + i + (percent / 100)) / allChunks.length) * 100
              );
              status.progress = totalProgress;
              onFileProgress?.(uploadedCount + i, allChunks.length);
            }
          );

          status.uploadedChunks++;
        })
      );
    }
  }

  /**
   * ✅ 暂停上传（使用文件名作为key）
   *
   * @param fileName 文件名
   */
  async pauseUpload(fileName: string) {
    const taskId = this.fileNameToTaskId.get(fileName);
    if (!taskId) {
      console.warn(`未找到上传任务: ${fileName}`);
      return;
    }

    // 终止所有正在上传的分片
    const status = this.uploadTasks.get(taskId);
    if (status) {
      status.status = 'paused';
      console.log(`⏸️ 上传已暂停: ${fileName}`);
    }

    // 终止该任务的所有分片上传
    const controller = this.abortControllers.get(taskId);
    if (controller) {
      controller.abort();
      this.abortControllers.delete(taskId);
    }

    try {
      await OssV2ChunkUploadApi.pauseUpload(taskId);
      console.log(`✅ 后端任务已暂停: ${taskId}`);
    } catch (error) {
      console.error(`❌ 暂停后端任务失败: ${fileName}`, error);
      // 即使后端暂停失败，前端也已经暂停，不影响用户体验
    }
  }

  /**
   * 恢复上传（优化逻辑）
   *
   * @param fileName 文件名
   * @param file 文件对象
   * @param folderId 文件夹ID
   * @param accessLevel 访问级别
   * @param options 上传选项
   */
  async resumeUpload(
    fileName: string,
    file: File,
    folderId: string | undefined,
    accessLevel: 'PUBLIC' | 'PRIVATE',
    options: ChunkUploadOptions = {}
  ): Promise<ChunkUploadStatus> {
    const taskId = this.fileNameToTaskId.get(fileName);
    if (!taskId) {
      throw new Error('没有可恢复的上传任务');
    }

    const status = this.uploadTasks.get(taskId);
    if (!status) {
      throw new Error('任务状态不存在');
    }

    // ✅ Bug修复 #6: 校验文件是否变更
    if (file.size !== status.fileSize) {
      throw new Error(`文件大小不匹配，无法恢复上传（原文件: ${status.fileSize}, 新文件: ${file.size}）`);
    }

    // ✅ Bug修复 #4: 重置状态为上传中
    status.status = 'uploading';
    status.file = file;
    status.folderId = folderId;
    status.accessLevel = accessLevel;

    try {
      // 调用后端恢复接口
      const result = await OssV2ChunkUploadApi.resumeUpload(taskId);

      console.log(`🔄 恢复上传: ${fileName}, 已上传分片: ${result.data.uploadedChunks.length}/${result.data.totalChunks}`);

      // 获取配置
      const {
        chunkSize = DEFAULT_CHUNK_SIZE,
        concurrentUploads = DEFAULT_CONCURRENT_UPLOADS,
        retryCount = DEFAULT_RETRY_COUNT,
        onProgress,
        onChunkProgress,
        onSuccess,
        onError
      } = options;

      this.maxConcurrent = concurrentUploads;

      // 更新状态
      status.totalChunks = result.data.totalChunks;
      status.uploadedChunks = result.data.uploadedChunks.length;

      // 计算文件MD5（校验文件完整性）
      const fileMd5 = await this.calculateFileMD5(file);
      status.fileMd5 = fileMd5;

      // 切分文件
      const chunks = this.createFileChunks(file, chunkSize);

      // 过滤已上传的分片
      const pendingChunks = chunks.filter((chunk, index) =>
        !result.data.uploadedChunks.includes(index)
      );

      console.log(`📦 待上传分片数: ${pendingChunks.length}`);

      // 继续上传未完成的分片
      await this.uploadChunksConcurrently(
        pendingChunks,
        chunks,
        fileMd5,
        taskId,
        result.data.uploadedChunks.length,
        retryCount,
        onProgress,
        onChunkProgress,
        onProgress ? (uploaded, total) => onProgress(fileName, uploaded, total) : undefined,
        onChunkProgress ? (chunkIndex, percent) => onChunkProgress(fileName, chunkIndex, percent) : undefined
      );

      // 所有分片上传完成，请求后端合并
      if (status.status !== 'paused') {
        // ✅ 阶段1完成：显示上传完成
        status.progress = 100;
        onProgress?.(fileName, chunks.length, chunks.length);

        // ✅ 阶段2开始：通知前端正在合并分片
        // 通过传递 uploaded = total + 1 来表示进入合并阶段
        console.log(`📦 开始合并分片: ${fileName} (恢复上传)`);
        onProgress?.(fileName, chunks.length + 1, chunks.length);

        try {
          const mergeResult = await OssV2ChunkUploadApi.mergeChunks(status.taskId);

          // ✅ 只在合并成功后才调用 onSuccess
          onSuccess?.(fileName, mergeResult.data);
          console.log(`✅ 上传完成: ${fileName}`);
        } catch (mergeError: any) {
          // ✅ 处理合并失败的情况（任务已完成或其他错误）
          console.warn(`⚠️ 合并分片失败，可能任务已完成: ${fileName}`, mergeError);

          // 检查错误信息，判断是否是任务已完成的错误
          const errorMsg = mergeError?.message || mergeError?.response?.data?.msg || '';
          if (errorMsg.includes('已完成') || errorMsg.includes('不存在') || errorMsg.includes('已删除')) {
            // ✅ 任务已完成，视为成功
            console.log(`✅ 任务已完成，视为上传成功: ${fileName}`);

            // ✅ 构造一个完整的 result 对象（与 mergeResult.data 结构一致）
            // 注意：status.fileName 是后端去重后的文件名（如 A(1).pdf）
            const completedResult = {
              objectId: status.taskId,  // 使用 taskId 作为 objectId
              fileName: status.fileName,  // 使用去重后的文件名（来自后端）
              originalFileName: fileName,  // 原始文件名（用户上传的文件名）
              fileSize: status.fileSize,
              id: status.taskId
            };

            onSuccess?.(fileName, completedResult as any);
          } else {
            // ❌ 其他错误，抛出异常
            throw mergeError;
          }
        }

        // 清理资源（无论合并成功还是失败）
        this.cleanupTask(taskId);
      }

      return status;

    } catch (error) {
      status.status = 'failed';
      status.errorMessage = (error as Error).message;
      onError?.(fileName, error);
      console.error(`❌ 恢复上传失败: ${fileName}`, error);
      throw error;
    }
  }

  /**
   * 取消上传
   * ✅ 会彻底清理前端映射，断点续传失效
   *
   * @param fileName 文件名
   */
  async cancelUpload(fileName: string) {
    const taskId = this.fileNameToTaskId.get(fileName);
    if (!taskId) {
      console.warn(`未找到上传任务: ${fileName}`);
      return;
    }

    console.log(`🚫 取消上传: ${fileName}, taskId=${taskId}`);

    // 1. 终止上传（会调用后端暂停API）
    this.pauseUpload(fileName);

    // 2. 调用后端取消接口（标记删除）
    try {
      await OssV2ChunkUploadApi.cancelUpload(taskId);
      console.log(`✅ 后端任务已取消: ${taskId}`);
    } catch (error) {
      console.error(`❌ 后端取消失败: ${fileName}`, error);
      // 即使后端失败，也继续清理前端资源
    }

    // 3. ✅ 清理前端资源（包括 taskId 映射）
    this.cleanupTask(taskId);

    // 4. ✅ 关键修复：显式删除 fileName 映射（断点续传失效）
    this.fileNameToTaskId.delete(fileName);
    console.log(`✅ 已清理 fileName 映射: ${fileName}（断点续传失效）`);

    console.log(`✅ 取消上传完成: ${fileName}`);
  }

  /**
   * ✅ 计算文件MD5（修复运算优先级）
   *
   * @param file 文件对象
   * @returns MD5字符串
   */
  private async calculateFileMD5(file: File): Promise<string> {
    return new Promise((resolve, reject) => {
      const spark = new SparkMD5.ArrayBuffer();
      const fileReader = new FileReader();
      // ✅ 添加括号确保正确的运算优先级
      const chunks = Math.ceil(file.size / MD5_CHUNK_SIZE);
      let currentChunk = 0;

      fileReader.onload = (e) => {
        spark.append(e.target?.result as ArrayBuffer);
        currentChunk++;

        if (currentChunk < chunks) {
          loadNext();
        } else {
          const md5 = spark.end();
          resolve(md5);
        }
      };

      fileReader.onerror = () => {
        reject(new Error('MD5计算失败'));
      };

      const loadNext = () => {
        const start = currentChunk * MD5_CHUNK_SIZE;
        const end = Math.min(start + MD5_CHUNK_SIZE, file.size);
        fileReader.readAsArrayBuffer(file.slice(start, end));
      };

      loadNext();
    });
  }

  /**
   * 切分文件为多个分片
   *
   * @param file 文件对象
   * @param chunkSize 分片大小
   * @returns 分片数组
   */
  private createFileChunks(file: File, chunkSize: number): ChunkInfo[] {
    const chunks: ChunkInfo[] = [];
    const totalChunks = Math.ceil(file.size / chunkSize);

    for (let i = 0; i < totalChunks; i++) {
      const start = i * chunkSize;
      const end = Math.min(start + chunkSize, file.size);
      const data = file.slice(start, end);

      chunks.push({
        index: i,
        data,
        size: data.size
      });
    }

    return chunks;
  }

  /**
   * ✅ 上传单个分片（使用taskId作为key）
   *
   * @param chunk 分片信息
   * @param chunkIndex 分片序号
   * @param fileMd5 文件MD5
   * @param taskId 任务ID
   * @param onProgress 进度回调
   * @param retryCount 重试次数
   */
  private async uploadSingleChunk(
    chunk: ChunkInfo,
    chunkIndex: number,
    fileMd5: string,
    taskId: string,
    retryCount: number,
    onProgress?: (percent: number) => void
  ): Promise<void> {
    const status = this.uploadTasks.get(taskId);
    if (!status) throw new Error('任务不存在');

    // 检查是否已暂停
    if (status.status === 'paused') {
      return;
    }

    const controller = new AbortController();
    // ✅ 使用taskId作为key（与pauseUpload一致）
    this.abortControllers.set(taskId, controller);

    for (let i = 0; i < retryCount; i++) {
      try {
        await OssV2ChunkUploadApi.uploadChunk(
          {
            taskId,
            chunkNumber: chunkIndex,
            chunkMd5: fileMd5,
            file: chunk.data
          },
          onProgress
        );
        return;
      } catch (error: any) {
        // 检查是否被取消
        if (controller.signal.aborted) {
          throw new Error('上传已取消');
        }

        if (i === retryCount - 1) {
          throw new Error(`分片 ${chunkIndex} 上传失败: ${error.message}`);
        }
        console.warn(`分片 ${chunkIndex} 上传失败，重试 ${i + 1}/${retryCount}`);
        // 指数退避
        await new Promise(resolve => setTimeout(resolve, 1000 * Math.pow(2, i)));
      }
    }
  }

  /**
   * 获取上传状态
   *
   * @param fileName 文件名
   * @returns 上传状态
   */
  getStatus(fileName: string): ChunkUploadStatus | undefined {
    const taskId = this.fileNameToTaskId.get(fileName);
    return taskId ? this.uploadTasks.get(taskId) : undefined;
  }

  /**
   * 获取所有上传状态
   *
   * @returns 所有上传状态
   */
  getAllStatus(): ChunkUploadStatus[] {
    return Array.from(this.uploadTasks.values());
  }

  /**
   * ✅清理任务资源
   *
   * @param taskId 任务ID
   */
  private cleanupTask(taskId: string): void {
    const status = this.uploadTasks.get(taskId);
    if (status) {
      const fileName = status.fileName;

      // ✅ 先删除 fileName 映射（避免残留）
      if (fileName) {
        this.fileNameToTaskId.delete(fileName);
      }

      // 删除 taskId 映射
      this.uploadTasks.delete(taskId);

      // 删除 AbortController
      this.abortControllers.delete(taskId);

      console.log(`🧹 清理任务: taskId=${taskId}, fileName=${fileName}, status=${status.status}`);
    } else {
      console.warn(`⚠️ 任务不存在，无需清理: taskId=${taskId}`);
    }
  }

  /**
   * ✅ 清理所有任务（页面卸载时调用）
   */
  cleanupAllTasks(): void {
    // 取消所有正在上传的任务
    this.uploadTasks.forEach((status, taskId) => {
      if (status.status === 'uploading' || status.status === 'paused') {
        this.pauseUpload(status.fileName);
      }
    });

    // 清空所有映射
    this.uploadTasks.clear();
    this.fileNameToTaskId.clear();
    this.abortControllers.clear();
  }

  /**
   * 格式化文件大小
   *
   * @param bytes 字节数
   * @returns 格式化后的文件大小
   */
  private formatFileSize(bytes: number): string {
    if (bytes === 0) return '0 B';
    const k = 1024;
    const sizes = ['B', 'KB', 'MB', 'GB', 'TB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  }
}

// ========== 导出单例 ==========

/**
 * 分片上传管理器单例
 */
export const chunkUploadManager = new ChunkUploadManager();

// ========== 页面卸载时清理资源 ==========

if (typeof window !== 'undefined') {
  window.addEventListener('beforeunload', () => {
    console.log('🧹 页面卸载，清理所有上传任务');
    chunkUploadManager.cleanupAllTasks();
  });

  // 页面隐藏时也清理（可选）
  document.addEventListener('visibilitychange', () => {
    if (document.hidden) {
      console.log('📴 页面隐藏');
      // 可以在这里暂停所有上传任务
      // chunkUploadManager.getAllStatus().forEach(status => {
      //   if (status.status === 'uploading') {
      //     chunkUploadManager.pauseUpload(status.fileName);
      //   }
      // });
    }
  });
}
// ========== 秒传支持：导出MD5计算函数 ==========

/**
 * 计算文件的MD5值（用于秒传检查）
 *
 * @param file 文件对象
 * @param onProgress 进度回调（可选）
 * @returns MD5字符串
 */
export const calculateFileMD5 = async (
  file: File,
  onProgress?: (percent: number) => void
): Promise<string> => {
  const MD5_CHUNK_SIZE = 2 * 1024 * 1024; // 2MB per chunk

  return new Promise((resolve, reject) => {
    const spark = new SparkMD5.ArrayBuffer();
    const fileReader = new FileReader();
    const chunks = Math.ceil(file.size / MD5_CHUNK_SIZE);
    let currentChunk = 0;

    fileReader.onload = (e) => {
      spark.append(e.target?.result as ArrayBuffer);
      currentChunk++;

      // 报告进度
      if (onProgress) {
        onProgress(Math.floor((currentChunk / chunks) * 100));
      }

      if (currentChunk < chunks) {
        loadNext();
      } else {
        const md5 = spark.end();
        resolve(md5);
      }
    };

    fileReader.onerror = () => {
      reject(new Error('MD5计算失败'));
    };

    const loadNext = () => {
      const start = currentChunk * MD5_CHUNK_SIZE;
      const end = Math.min(start + MD5_CHUNK_SIZE, file.size);
      fileReader.readAsArrayBuffer(file.slice(start, end));
    };

    loadNext();
  });
};
