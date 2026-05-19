import { ElMessage } from 'element-plus';

/**
 * 文件下载工具类
 */
export class DownloadUtil {
  /**
   * 下载 Blob 数据为文件
   * @param data Blob 数据
   * @param filename 文件名
   * @param mimeType MIME 类型，默认为 'application/octet-stream'
   */
  static downloadBlob(data: Blob, filename: string, mimeType: string = 'application/octet-stream'): void {
    // 创建 Blob 对象
    const blob = data instanceof Blob ? data : new Blob([data], { type: mimeType });
    
    // 创建下载链接
    const downloadUrl = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = downloadUrl;
    
    // 确保文件名有正确的扩展名
    filename = this.ensureFileExtension(filename, mimeType);
    link.download = filename;
    
    // 使用 style 隐藏链接元素
    link.style.display = 'none';
    
    // 触发下载
    document.body.appendChild(link);
    link.click();
    
    // 清理
    setTimeout(() => {
      document.body.removeChild(link);
      window.URL.revokeObjectURL(downloadUrl);
    }, 100);
  }
  
  /**
   * 下载二进制数据为文件
   * @param data 二进制数据
   * @param filename 文件名
   * @param mimeType MIME 类型，默认为 'application/octet-stream'
   */
  static downloadBinary(data: any, filename: string, mimeType: string = 'application/octet-stream'): void {
    const blob = new Blob([data], { type: mimeType });
    this.downloadBlob(blob, filename, mimeType);
  }
  
  /**
   * 下载响应数据为文件（适用于 axios 响应）
   * @param response axios 响应对象
   * @param defaultFilename 默认文件名
   * @param mimeType MIME 类型，默认为 'application/octet-stream'
   * @param forceUseDefault 是否强制使用默认文件名（忽略服务器返回的文件名）
   */
  static downloadResponse(
    response: any, 
    defaultFilename: string, 
    mimeType: string = 'application/octet-stream',
    forceUseDefault: boolean = true
  ): void {
    let filename = defaultFilename;
    
    // 如果不强制使用默认文件名，尝试从响应头获取文件名
    if (!forceUseDefault) {
      const contentDisposition = response.headers?.['content-disposition'] || '';
      
      if (contentDisposition) {
        // 改进的文件名提取逻辑
        const filenameMatch = contentDisposition.match(/filename\*?=["']?(?:UTF-\d["']*)?([^;"']*)["']?/i) ||
                             contentDisposition.match(/filename=["']?([^;"']*)["']?/i);
        
        if (filenameMatch && filenameMatch[1]) {
          // 解码 URL 编码的文件名
          try {
            filename = decodeURIComponent(filenameMatch[1]);
          } catch (e) {
            filename = filenameMatch[1];
          }
        }
      }
    }
    
    // 确保文件名有正确的扩展名
    filename = this.ensureFileExtension(filename, mimeType);
    
    this.downloadBinary(response.data, filename, mimeType);
  }
  
  /**
   * 生成带时间戳的文件名
   * @param prefix 文件名前缀
   * @param extension 文件扩展名
   */
  static generateTimestampFilename(prefix: string, extension: string = 'zip'): string {
		const now = new Date();
		const year = now.getFullYear();
		const month = String(now.getMonth() + 1).padStart(2, '0');
		const day = String(now.getDate()).padStart(2, '0');
		const hours = String(now.getHours()).padStart(2, '0');
		const minutes = String(now.getMinutes()).padStart(2, '0');
		const seconds = String(now.getSeconds()).padStart(2, '0');
		//const milliseconds = String(now.getMilliseconds()).padStart(3, '0');

		const formattedDate = `${year}${month}${day}_${hours}_${minutes}_${seconds}`;
		return `${prefix}-${formattedDate}.${extension}`;
  }
  
  // 在 DownloadUtil 类中添加以下方法
  /**
   * 下载 Excel 响应数据（适用于 axios 响应）
   * @param response axios 响应对象
   * @param defaultFilename 默认文件名
   * @param forceUseDefault 是否强制使用默认文件名（忽略服务器返回的文件名）
   */
  static async downloadExcelResponse(
    response: any, 
    defaultFilename: string,
    forceUseDefault: boolean = true
  ): Promise<void> {
    const contentType = response.headers?.['content-type'] || response.headers?.['Content-Type'];
    
    // 检查响应是否为 JSON（错误响应）
    if (contentType && contentType.includes('application/json')) {
      const text = await response.data.text();
      try {
        const errorData = JSON.parse(text);
        throw new Error(errorData.msg || '导出失败');
      } catch (e) {
        throw new Error('导出失败，服务器返回未知错误格式');
      }
    }
    
    // 处理成功响应
    let filename = defaultFilename;
    
    // 如果不强制使用默认文件名，尝试从响应头获取文件名
    if (!forceUseDefault) {
      const contentDisposition = response.headers?.['content-disposition'] || '';
      
      if (contentDisposition) {
        const filenameMatch = contentDisposition.match(/filename\*?=["']?(?:UTF-\d["']*)?([^;"']*)["']?/i) ||
                             contentDisposition.match(/filename=["']?([^;"']*)["']?/i);
        
        if (filenameMatch && filenameMatch[1]) {
          try {
            filename = decodeURIComponent(filenameMatch[1]);
          } catch (e) {
            filename = filenameMatch[1];
          }
        }
      }
    }
    
    // 确保文件名有正确的扩展名
    filename = this.ensureFileExtension(filename, 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet');
    
    this.downloadBinary(response.data, filename, 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet');
  }
  
  /**
   * 确保文件名有正确的扩展名
   * @param filename 文件名
   * @param mimeType MIME 类型
   */
  private static ensureFileExtension(filename: string, mimeType: string): string {
    // 如果文件名已经有扩展名，直接返回
    if (filename.includes('.')) {
      return filename;
    }

    // 根据 MIME 类型添加适当的扩展名
    const extensionMap: Record<string, string> = {
      'application/zip': 'zip',
      'application/pdf': 'pdf',
      'application/vnd.ms-excel': 'xls',
      'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet': 'xlsx',
      'application/msword': 'doc',
      'application/vnd.openxmlformats-officedocument.wordprocessingml.document': 'docx',
      'text/plain': 'txt',
      'text/csv': 'csv',
      'image/jpeg': 'jpg',
      'image/png': 'png',
      'image/gif': 'gif'
    };

    const extension = extensionMap[mimeType] || 'bin';
    return `${filename}.${extension}`;
  }

  /**
   * 通过 API Promise 下载文件（通用方法）
   *
   * @param apiCall 返回 Promise<Blob> 的 API 调用函数
   * @param options 配置选项
   * @returns Promise<void>
   *
   * @example
   * ```typescript
   * // OSS 文件下载
   * await DownloadUtil.downloadFromApi(
   *   () => downloadOssV2Object(objectId),
   *   { filename: 'example.jpg' }
   * );
   *
   * // Excel 导出
   * await DownloadUtil.downloadFromApi(
   *   () => exportUserList(params),
   *   {
   *     filename: '用户列表.xlsx',
   *     successMessage: '导出成功',
   *     minValidSize: 500
   *   }
   * );
   * ```
   */
  static async downloadFromApi(
    apiCall: () => Promise<Blob>,
    options: {
      /** 文件名 */
      filename: string;
      /** 成功提示消息，默认"下载开始" */
      successMessage?: string;
      /** 错误提示消息前缀，默认"文件下载失败" */
      errorMessage?: string;
      /** 是否显示成功提示，默认 true */
      showSuccessMessage?: boolean;
      /** 是否启用错误检查（检查 text/html 和 text/plain），默认 true */
      enableErrorCheck?: boolean;
      /** 最小有效文件大小（字节），用于检测空响应，默认 1000 */
      minValidSize?: boolean;
    } = {}
  ): Promise<void> {
    const {
      filename,
      successMessage = '下载开始',
      errorMessage = '文件下载失败',
      showSuccessMessage = true,
      enableErrorCheck = true,
      minValidSize = true
    } = options;

    try {
      // 调用 API 获取 Blob
      const blob = await apiCall();

      // 验证响应是否为 Blob 对象
      if (!(blob instanceof Blob)) {
        console.error('响应不是 Blob 对象:', blob);
        ElMessage.error(`${errorMessage}：服务器返回了无效的响应`);
        throw new Error('服务器返回了无效的响应');
      }

      // 检查是否是错误响应（HTML页面）
      // 注意：text/plain 是 txt 文件的正常 MIME 类型，不应被当作错误
      if (enableErrorCheck && blob.type === 'text/html') {
        const text = await blob.text();
        console.error('返回了错误页面:', text);
        const errorMsg = text || '未授权或文件不存在';
        ElMessage.error(`${errorMessage}：${errorMsg}`);
        throw new Error(errorMsg);
      }

      // 下载文件
      this.downloadBlob(blob, filename, blob.type);

      // 显示成功提示
      if (showSuccessMessage) {
        ElMessage.success(successMessage);
      }
    } catch (error: any) {
      // 如果是已经抛出的错误，不再重复处理
      if (error.message === '服务器返回了无效的响应' || error.message === '未授权或文件不存在') {
        throw error;
      }

      console.error('下载失败:', error);

      // 处理 axios 错误
      if (error?.response) {
        const status = error.response.status;
        const data = error.response.data;
        let errorMsg = `${errorMessage} (${status})`;

        // 尝试从响应中提取错误消息
        if (data instanceof Blob) {
          try {
            const text = await data.text();
            errorMsg = text || errorMsg;
          } catch {
            // Blob 读取失败，使用默认消息
          }
        } else if (typeof data === 'string') {
          errorMsg = data || errorMsg;
        }

        ElMessage.error(errorMsg);
      } else {
        // 网络错误或其他错误
        ElMessage.error(`${errorMessage}：${error?.message || '网络错误'}`);
      }

      // 重新抛出错误，允许调用方进一步处理
      throw error;
    }
  }
}