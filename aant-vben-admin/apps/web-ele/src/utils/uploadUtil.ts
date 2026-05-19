/**
 * 文件上传工具类
 * 提供文件验证、上传处理、结果提示等通用功能
 *
 * @author Claude
 * @date 2025-01-26
 */

import type { UploadFile } from 'element-plus';
import type { UploadResponse } from '#/api/ossV2/object';
import { ElMessage } from 'element-plus';

// ========== 类型定义 ==========

/**
 * 文件上传结果
 */
export interface FileUploadResult {
  /** 成功数量 */
  successCount: number;
  /** 失败数量 */
  failCount: number;
  /** 重命名数量 */
  renamedCount: number;
  /** 失败的文件列表 */
  failedFiles: string[];
  /** 重命名的文件列表（格式: "原文件名 → 新文件名"） */
  renamedFiles: string[];
}

/**
 * 文件验证结果
 */
export interface FileValidationResult {
  /** 是否有效 */
  valid: boolean;
  /** 文件对象（如果有效） */
  file?: File;
  /** 错误信息（如果无效） */
  error?: string;
  /** 显示名称（用于错误提示） */
  displayName: string;
}

/**
 * 上传配置选项
 */
export interface UploadOptions {
  /** 成功后的回调函数 */
  onSuccess?: (result: FileUploadResult) => void;
  /** 失败后的回调函数 */
  onError?: (error: any) => void;
  /** 是否显示详细提示（默认true） */
  showDetailedMessage?: boolean;
  /** 进度回调函数 */
  onProgress?: (fileIndex: number, percent: number) => void;
}

// ========== 文件验证函数 ==========

/**
 * 验证上传文件对象
 *
 * @param fileItem Element Plus 上传文件对象
 * @returns 验证结果
 *
 * @example
 * const result = validateUploadFile(fileItem);
 * if (!result.valid) {
 *   console.error(result.error);
 *   return;
 * }
 * const fileData = result.file!;
 */
export function validateUploadFile(fileItem: UploadFile): FileValidationResult {
  const displayName = fileItem.name || '未知文件';

  // 检查文件对象是否存在
  if (!fileItem.raw || !(fileItem.raw instanceof File)) {
    return {
      valid: false,
      displayName,
      error: '文件对象无效'
    };
  }

  const fileData = fileItem.raw as File;

  // 二次验证文件数据
  if (!fileData.name || fileData.size === 0) {
    return {
      valid: false,
      displayName,
      error: '文件数据无效'
    };
  }

  return {
    valid: true,
    file: fileData,
    displayName
  };
}

/**
 * 批量验证上传文件
 *
 * @param fileList Element Plus 上传文件列表
 * @returns 验证结果列表
 */
export function validateUploadFiles(fileList: UploadFile[]): FileValidationResult[] {
  return fileList.map(validateUploadFile);
}

// ========== 重命名检测函数 ==========

/**
 * 检查文件是否被重命名并提取重命名信息
 *
 * @param response 上传响应对象
 * @param fileData 原始文件对象
 * @returns 重命名信息（如果被重命名）或 null
 *
 * @example
 * const renameInfo = extractRenameInfo(response, fileData);
 * if (renameInfo) {
 *   console.log(`${renameInfo.originalName} → ${renameInfo.newName}`);
 * }
 */
export interface RenameInfo {
  /** 原始文件名 */
  originalName: string;
  /** 新文件名 */
  newName: string;
  /** 格式化的重命名信息 */
  formatted: string;
}

export function extractRenameInfo(
  response: UploadResponse,
  fileData: File
): RenameInfo | null {
  if (!response.data?.fileRenamed) {
    return null;
  }

  const originalName = response.data.originalFileName || fileData.name;
  const newName = response.data.fileName || fileData.name;

  return {
    originalName,
    newName,
    formatted: `${originalName} → ${newName}`
  };
}

// ========== 上传结果提示函数 ==========

/**
 * 显示上传结果提示消息
 *
 * @param result 上传结果
 * @param options 提示选项
 *
 * @example
 * showUploadResultMessage({
 *   successCount: 3,
 *   failCount: 1,
 *   renamedCount: 2,
 *   failedFiles: ['error.txt'],
 *   renamedFiles: ['a.png → a(1).png', 'b.png → b(1).png']
 * });
 */
export function showUploadResultMessage(
  result: FileUploadResult,
  options: UploadOptions = {}
): void {
  const { successCount, failCount, renamedCount, failedFiles, renamedFiles } = result;
  const showDetailed = options.showDetailedMessage !== false;

  // 场景1: 全部成功，无重命名
  if (failCount === 0 && renamedCount === 0) {
    ElMessage.success(`全部上传成功！共 ${successCount} 个文件`);
    return;
  }

  // 场景2: 全部成功，有重命名
  if (failCount === 0 && renamedCount > 0) {
    let message = `上传成功 ${successCount} 个文件`;
    if (showDetailed && renamedCount > 0) {
      message += `，其中 ${renamedCount} 个文件已自动重命名：`;
      renamedFiles.slice(0, 3).forEach(rename => {
        message += `\n• ${rename}`;
      });
      if (renamedFiles.length > 3) {
        message += `\n• 还有 ${renamedFiles.length - 3} 个文件...`;
      }
    }
    ElMessage.success({
      message,
      duration: 5000,
      dangerouslyUseHTMLString: false
    });
    return;
  }

  // 场景3: 全部失败
  if (successCount === 0) {
    const failedInfo = failedFiles.length > 0 ? `（${failedFiles.join(', ')}）` : '';
    ElMessage.error(`全部上传失败！共 ${failCount} 个文件${failedInfo}`);
    return;
  }

  // 场景4: 部分成功，部分失败
  let message = `上传完成：成功 ${successCount} 个，失败 ${failCount} 个`;
  if (renamedCount > 0) {
    message += `\n其中 ${renamedCount} 个文件已自动重命名`;
  }
  if (showDetailed && failedFiles.length > 0) {
    message += `\n失败文件：${failedFiles.join(', ')}`;
  }
  ElMessage.warning({
    message,
    duration: 5000,
    dangerouslyUseHTMLString: false
  });
}

// ========== 批量上传辅助函数 ==========

/**
 * 批量上传文件的通用逻辑
 *
 * @param fileList 上传文件列表
 * @param uploadFn 单个文件上传函数（支持进度回调）
 * @param options 上传选项
 * @returns 上传结果
 *
 * @example
 * const result = await batchUploadFiles(
 *   fileList.value,
 *   async (fileData, onProgress) => {
 *     return await uploadToFolder(
 *       { file: fileData, folderId: 'xxx', accessLevel: 'PRIVATE' },
 *       onProgress
 *     );
 *   },
 *   {
 *     onProgress: (fileIndex, percent) => {
 *       console.log(`文件 ${fileIndex} 上传进度: ${percent}%`);
 *     },
 *     onSuccess: (result) => {
 *       if (result.successCount > 0) {
 *         openUpload.value = false;
 *         getList();
 *       }
 *     }
 *   }
 * );
 */
export async function batchUploadFiles(
  fileList: UploadFile[],
  uploadFn: (fileData: File, onProgress?: (percent: number) => void) => Promise<UploadResponse>,
  options: UploadOptions = {}
): Promise<FileUploadResult> {
  const result: FileUploadResult = {
    successCount: 0,
    failCount: 0,
    renamedCount: 0,
    failedFiles: [],
    renamedFiles: []
  };

  try {
    // 逐个上传文件
    for (let i = 0; i < fileList.length; i++) {
      const fileItem = fileList[i];

      try {
        // 1. 验证文件
        const validation = validateUploadFile(fileItem);
        if (!validation.valid) {
          result.failCount++;
          result.failedFiles.push(validation.displayName);
          console.error('文件验证失败:', validation.displayName, validation.error);
          continue;
        }

        // 2. 执行上传（带进度回调）
        const response = await uploadFn(validation.file!, (percent) => {
          // 触发进度回调
          if (options.onProgress) {
            options.onProgress(i, percent);
          }
        });

        // 3. 检查重命名
        const renameInfo = extractRenameInfo(response, validation.file!);
        if (renameInfo) {
          result.renamedCount++;
          result.renamedFiles.push(renameInfo.formatted);
        }

        // 4. 成功计数
        result.successCount++;

      } catch (error: any) {
        result.failCount++;
        result.failedFiles.push(fileItem.name || '未知文件');
        console.error(`文件 ${fileItem.name} 上传失败:`, error);
      }
    }

    // 5. 显示结果提示
    showUploadResultMessage(result, options);

    // 6. 执行成功回调
    if (result.successCount > 0 && options.onSuccess) {
      options.onSuccess(result);
    }

  } catch (error) {
    console.error('批量上传过程出错:', error);
    if (options.onError) {
      options.onError(error);
    }
  }

  return result;
}

/**
 * 检查文件列表是否为空
 *
 * @param fileList 上传文件列表
 * @returns 是否为空
 */
export function isFileListEmpty(fileList: UploadFile[]): boolean {
  return fileList.length === 0;
}

/**
 * 显示文件列表为空提示
 */
export function showEmptyFileListWarning(): void {
  ElMessage.warning('请选择要上传的文件');
}

// ========== 文件类型工具函数 ==========

/**
 * 获取文件扩展名
 *
 * @param fileName 文件名
 * @returns 扩展名（小写，不含点）
 *
 * @example
 * getFileExtension('example.PNG') // 'png'
 */
export function getFileExtension(fileName: string): string {
  if (!fileName) return '';
  const lastDotIndex = fileName.lastIndexOf('.');
  if (lastDotIndex === -1) return '';
  return fileName.substring(lastDotIndex + 1).toLowerCase();
}

/**
 * 根据文件扩展名判断文件类型
 *
 * @param fileName 文件名
 * @returns 文件类型（image/video/audio/other）
 */
export function getFileType(fileName: string): 'image' | 'video' | 'audio' | 'other' {
  const ext = getFileExtension(fileName);

  const imageExts = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg', 'ico', 'tif', 'tiff'];
  const videoExts = ['mp4', 'avi', 'mov', 'wmv', 'flv', 'mkv', 'webm', 'm4v'];
  const audioExts = ['mp3', 'wav', 'flac', 'aac', 'ogg', 'wma', 'm4a'];

  if (imageExts.includes(ext)) return 'image';
  if (videoExts.includes(ext)) return 'video';
  if (audioExts.includes(ext)) return 'audio';
  return 'other';
}

// ========== 文件大小格式化 ==========

/**
 * 格式化文件大小
 *
 * @param bytes 字节数
 * @returns 格式化后的文件大小
 *
 * @example
 * formatFileSize(1024) // '1.00 KB'
 * formatFileSize(1048576) // '1.00 MB'
 */
export function formatFileSize(bytes: number): string {
  if (bytes === 0) return '0 B';

  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));

  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
}

// ========== 导出默认配置 ==========

/**
 * 默认的上传选项
 */
export const DEFAULT_UPLOAD_OPTIONS: UploadOptions = {
  showDetailedMessage: true
};
