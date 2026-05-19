import { requestClient } from '#/api/request';
import type { OssV2ObjectApiModel } from '../object';

/**
 * OSS V2 分片上传 API
 */

export namespace OssV2ChunkUploadApiModel {
  // ========== 请求参数 ==========

  /**
   * 初始化上传参数
   */
  export interface InitUploadParam {
    /** 文件名 */
    fileName: string;
    /** 文件大小(字节) */
    fileSize: number;
    /** 文件MD5 */
    fileMd5: string;
    /** 分片大小(字节) */
    chunkSize: number;
    /** 文件夹ID */
    folderId?: string;
    /** 访问级别:PUBLIC/PRIVATE */
    accessLevel?: 'PUBLIC' | 'PRIVATE';
  }

  /**
   * 上传分片参数
   */
  export interface UploadChunkParam {
    /** 任务ID */
    taskId: string;
    /** 分片序号 */
    chunkNumber: number;
    /** 分片MD5 */
    chunkMd5: string;
    /** 分片文件(Blob) */
    file: Blob;
  }

  // ========== 响应结果 ==========

  /**
   * 初始化上传结果
   */
  export interface InitUploadResult {
    /** 任务ID */
    taskId: string;
    /** 是否可以断点续传 */
    canResume: boolean;
    /** 已上传的分片序号列表 */
    uploadedChunks: number[];
    /** 总分片数 */
    totalChunks: number;
    /** 分片大小 */
    chunkSize: number;
  }

  /**
   * 任务状态
   */
  export interface TaskStatus {
    /** 任务ID */
    taskId: string;
    /** 是否可以断点续传 */
    canResume: boolean;
    /** 已上传的分片序号列表 */
    uploadedChunks: number[];
    /** 总分片数 */
    totalChunks: number;
    /** 分片大小 */
    chunkSize: number;
  }
}

// ========== API 方法 ==========

/**
 * 初始化上传任务
 * @param param 初始化参数
 * @returns 上传任务信息
 */
export const initUpload = (param: OssV2ChunkUploadApiModel.InitUploadParam) => {
  return requestClient.post<OssV2ChunkUploadApiModel.InitUploadResult>(
    '/ossV2/upload/init',
    param
  );
};

/**
 * 上传单个分片
 * @param param 上传参数
 * @param onProgress 进度回调函数
 * @returns 上传结果 {needMerge: boolean}
 */
export const uploadChunk = (
  param: OssV2ChunkUploadApiModel.UploadChunkParam,
  onProgress?: (percent: number) => void
) => {
  const formData = new FormData();
  formData.append('file', param.file);
  formData.append('taskId', param.taskId);
  formData.append('chunkNumber', String(param.chunkNumber));
  formData.append('chunkMd5', param.chunkMd5);

  return requestClient.post<{ needMerge: boolean }>(
    '/ossV2/upload/chunk',
    formData,
    {
      headers: { 'Content-Type': 'multipart/form-data' },
      onUploadProgress: (progressEvent) => {
        if (progressEvent.total && onProgress) {
          const percent = Math.floor((progressEvent.loaded / progressEvent.total) * 100);
          onProgress(percent);
        }
      }
    }
  );
};

/**
 * 合并分片
 * @param taskId 任务ID
 * @returns 合并后的文件对象
 */
export const mergeChunks = (taskId: string) => {
  return requestClient.post<OssV2ObjectApiModel.OssV2Object>(
    '/ossV2/upload/merge',
    null,
    {
      params: { taskId }
    }
  );
};

/**
 * 取消上传任务
 * @param taskId 任务ID
 * @returns 操作结果
 */
export const cancelUpload = (taskId: string) => {
  return requestClient.delete(`/ossV2/upload/task/${taskId}`);
};

/**
 * 查询任务状态
 * @param taskId 任务ID
 * @returns 任务状态信息
 */
export const getTaskStatus = (taskId: string) => {
  return requestClient.get<OssV2ChunkUploadApiModel.TaskStatus>(
    `/ossV2/upload/task/${taskId}`
  );
};

/**
 * 暂停上传
 * @param taskId 任务ID
 * @returns 操作结果
 */
export const pauseUpload = (taskId: string) => {
  return requestClient.post(`/ossV2/upload/pause/${taskId}`);
};

/**
 * 恢复上传
 * @param taskId 任务ID
 * @returns 任务信息（包含已上传分片列表）
 */
export const resumeUpload = (taskId: string) => {
  return requestClient.post<OssV2ChunkUploadApiModel.InitUploadResult>(
    `/ossV2/upload/resume/${taskId}`
  );
};