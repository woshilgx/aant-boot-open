import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace OssV2ObjectApiModel {
  /** 文件对象实体 */
  export type OssV2Object = {
    /** 主键ID */
    id?: string;

    /** 对象键（S3路径） */
    objectKey?: string;

    /** 文件名称 */
    fileName?: string;

    /** 文件类型 */
    fileType?: string;

    /** 文件大小（字节） */
    fileSize?: number;

    /** 文件大小（格式化） */
    fileSizeFormat?: string;

    /** MIME类型 */
    contentType?: string;

    /** 存储桶名称 */
    bucketName?: string;

    /** 存储类型 */
    storeType?: string;

    /** 访问级别：PUBLIC-公开，PRIVATE-私有 */
    accessLevel?: string;

    /** 文件夹ID */
    folderId?: string;

    /** 文件夹名称 */
    folderName?: string;

    /** 用户ID */
    userId?: string;

    /** 引用计数 */
    refCount?: number;

    /** 是否被所有者在个人文件库删除：0-否，1-是 */
    deletedOwner?: number;

    /** 所有者删除时间 */
    deletedOwnerTime?: string;

    /** 所有者是否可删除：1-可删除，0-不可删除 */
    ownerCanDelete?: number;

    /** 是否可删除（业务逻辑） */
    isCanDelete?: boolean;

    /** 图片宽度 */
    width?: number;

    /** 图片高度 */
    height?: number;

    /** 视频/音频时长 */
    duration?: number;

    /** 备注 */
    remark?: string;

    /** 文件访问URL（动态生成） */
    fileUrl?: string;

    /** 访问URL（带token，私有文件） */
    accessUrl?: string;

    /** 是否需要token */
    needToken?: boolean;

    /** 创建时间 */
    createTime?: Date;

    /** 更新时间 */
    updateTime?: Date;
  };

  /** 文件对象查询参数 */
  export type OssV2ObjectQuery = PageParams & {
    /** 文件名称（模糊查询） */
    fileName?: string;

    /** 文件类型（精确查询，如：jpg、pdf） */
    fileType?: string;

    /** 文件类型组（image/document/video/audio/archive） */
    fileTypeGroup?: 'image' | 'document' | 'video' | 'audio' | 'archive';

    /** 访问级别 */
    accessLevel?: string;

    /** 文件夹ID */
    folderId?: string;

    /** 存储类型 */
    storeType?: string;

    /** 用户ID */
    userId?: string;

    /** 排序字段 */
    orderByColumn?: string;

    /** 排序方向 */
    isAscDesc?: string;
  };

  /** 文件上传参数 */
  export type UploadParams = {
    /** 文件（通过FormData上传） */
    file?: File;

    /** 访问级别：PUBLIC/PRIVATE，默认PRIVATE */
    accessLevel?: 'PUBLIC' | 'PRIVATE';

    /** 文件备注 */
    remark?: string;
  };

  /** 上传到指定文件夹参数 */
  export type UploadToFolderParams = {
    /** 文件（通过FormData上传） */
    file?: File;

    /** 文件夹ID */
    folderId: string;

    /** 访问级别：PUBLIC/PRIVATE，默认PRIVATE */
    accessLevel?: 'PUBLIC' | 'PRIVATE';
  };

  /** 上传并建立引用参数 */
  export type UploadWithReferenceParams = {
    /** 文件（通过FormData上传） */
    file?: File;

    /** 业务表名 */
    bizTable: string;

    /** 业务数据ID */
    bizId?: string;

    /** 业务字段名 */
    bizField: string;
  };

  /** 修改文件对象参数 */
  export type UpdateParams = {
    /** 文件（可选，通过FormData上传） */
    file?: File;

    /** 备注（可选） */
    remark?: string;

    /** 访问级别（可选）：PUBLIC/PRIVATE */
    accessLevel?: 'PUBLIC' | 'PRIVATE';
  };

  /** 文件上传响应 */
  export type UploadResponse = {
    code: number;
    msg: string;
    data?: {
      objectId: string;
      fileName: string;
      originalFileName?: string; // 原始文件名
      fileRenamed?: boolean; // 文件是否被重命名
      fileSize: number;
      fileType: string;
      accessLevel: string;
      fileUrl?: string;
      folderId?: string;
      needToken?: boolean;
      refCreated?: boolean;
    };
  };

  /** 获取访问URL响应 */
  export type AccessUrlResponse = {
    code: number;
    msg: string;
    data?: {
      url: string;
      objectId: string;
    };
  };

  /** 检查权限响应 */
  export type CheckPermissionResponse = {
    code: number;
    msg: string;
    data?: {
      hasPermission: boolean;
    };
  };

  /**
   * 创建模型初始值的工厂函数
   */
  export function createOssV2Object(overrides: Partial<OssV2Object> = {}): OssV2Object {
    return {
      id: undefined,
      objectKey: undefined,
      fileName: undefined,
      fileType: undefined,
      fileSize: undefined,
      fileSizeFormat: undefined,
      contentType: undefined,
      bucketName: undefined,
      storeType: undefined,
      accessLevel: undefined,
      folderId: undefined,
      folderName: undefined,
      userId: undefined,
      refCount: undefined,
      ownerCanDelete: undefined,
      isCanDelete: undefined,
      width: undefined,
      height: undefined,
      duration: undefined,
      remark: undefined,
      fileUrl: undefined,
      accessUrl: undefined,
      needToken: undefined,
      createTime: undefined,
      updateTime: undefined,
      ...overrides
    };
  }

  /**
   * 创建查询参数初始值的工厂函数
   */
  export function createOssV2ObjectQuery(overrides: Partial<OssV2ObjectQuery> = {}): OssV2ObjectQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      fileName: undefined,
      fileType: undefined,
      fileTypeGroup: undefined,
      accessLevel: undefined,
      folderId: undefined,
      storeType: undefined,
      userId: undefined,
      orderByColumn: undefined,
      isAscDesc: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询文件对象列表（分页）
 * @param query 查询参数
 * @returns 文件对象分页列表
 */
export const pageOssV2Object = (query: OssV2ObjectApiModel.OssV2ObjectQuery) => {
  return requestClient.get<PageResult<OssV2ObjectApiModel.OssV2Object>>('/ossV2/object/page', {
    params: query
  });
};

/**
 * 查询当前登录用户的文件对象列表（分页）
 * 专用于个人文件选择场景，强制只返回当前用户的文件，即使用户是管理员也只能看到自己的文件
 * @param query 查询参数
 * @returns 文件对象分页列表
 */
export const pageMyOssV2Objects = (query: OssV2ObjectApiModel.OssV2ObjectQuery) => {
  return requestClient.get<PageResult<OssV2ObjectApiModel.OssV2Object>>('/ossV2/object/myFiles', {
    params: query
  });
};

/**
 * 获取文件对象详情
 * @param objectId 文件对象ID
 * @returns 文件对象详情
 */
export const getOssV2Object = (objectId: string) => {
  return requestClient.get<OssV2ObjectApiModel.OssV2Object>(`/ossV2/object/${objectId}`);
};

/**
 * 根据ID列表批量获取文件对象详情
 * @param objectIds 文件对象ID列表或逗号分隔字符串
 * @returns 文件对象分页结果（rows 为详情列表）
 */
export const listOssV2ObjectsByIds = async (objectIds: string[] | string) => {
  const ids = Array.isArray(objectIds)
    ? objectIds.filter(Boolean)
    : objectIds.split(',').map(id => id.trim()).filter(Boolean);

  if (ids.length === 0) {
    return {
      rows: [],
      total: 0
    } as PageResult<OssV2ObjectApiModel.OssV2Object>;
  }

  const response = await requestClient.get<any>('/ossV2/object/listByIds', {
    params: {
      objectIds: ids.join(','),
      pageNum: 1,
      pageSize: ids.length
    }
  });

  const pageData = response?.rows
    ? response
    : (response?.data?.rows ? response.data : { rows: [], total: 0 });

  return {
    rows: pageData.rows || [],
    total: pageData.total || pageData.rows?.length || 0
  } as PageResult<OssV2ObjectApiModel.OssV2Object>;
};

/**
 * 修改文件对象
 * @param objectId 文件对象ID
 * @param params 修改参数
 * @returns 修改结果
 */
export const updateOssV2Object = (objectId: string, params: OssV2ObjectApiModel.UpdateParams) => {
  const formData = new FormData();
  if (params.file) {
    formData.append('file', params.file);
  }
  if (params.remark !== undefined) {
    formData.append('remark', params.remark);
  }
  if (params.accessLevel) {
    formData.append('accessLevel', params.accessLevel);
  }

  return requestClient.put<
    OssV2ObjectApiModel.UploadResponse & {
      data?: {
        objectId: string;
        fileName: string;
        fileSize: number;
        fileType: string;
        accessLevel: string;
        remark?: string;
      };
    }
  >(
    `/ossV2/object/${objectId}`,
    formData,
    {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    }
  );
};

/**
 * 上传文件到默认文件夹
 * @param params 上传参数
 * @param onProgress 进度回调函数
 * @returns 上传结果
 */
export const uploadToDefaultFolder = (
  params: OssV2ObjectApiModel.UploadParams,
  onProgress?: (percent: number) => void
) => {
  const formData = new FormData();
  if (params.file) {
    formData.append('file', params.file);
  }
  formData.append('accessLevel', params.accessLevel || 'PRIVATE');

  return requestClient.post<OssV2ObjectApiModel.UploadResponse>(
    '/ossV2/object/upload/default-folder',
    formData,
    {
      headers: {
        'Content-Type': 'multipart/form-data'
      },
      // 添加上传进度回调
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
 * 上传文件到指定文件夹
 * @param params 上传参数
 * @param onProgress 进度回调函数
 * @returns 上传结果
 */
export const uploadToFolder = (
  params: OssV2ObjectApiModel.UploadToFolderParams,
  onProgress?: (percent: number) => void
) => {
  const formData = new FormData();
  if (params.file) {
    formData.append('file', params.file);
  }
  formData.append('accessLevel', params.accessLevel || 'PRIVATE');

  return requestClient.post<OssV2ObjectApiModel.UploadResponse>(
    `/ossV2/object/upload/${params.folderId}`,
    formData,
    {
      headers: {
        'Content-Type': 'multipart/form-data'
      },
      // 添加上传进度回调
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
 * 上传文件并建立引用关系
 * @param params 上传参数
 * @returns 上传结果
 */
export const uploadWithReference = (params: OssV2ObjectApiModel.UploadWithReferenceParams) => {
  const formData = new FormData();
  if (params.file) {
    formData.append('file', params.file);
  }
  formData.append('bizTable', params.bizTable);
  if (params.bizId) {
    formData.append('bizId', params.bizId);
  }
  formData.append('bizField', params.bizField);

  return requestClient.post<OssV2ObjectApiModel.UploadResponse>(
    '/ossV2/object/upload/with-reference',
    formData,
    {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    }
  );
};

/**
 * 获取文件访问URL
 * @param objectId 文件对象ID
 * @param accessType 访问类型，默认PREVIEW
 * @returns 访问URL
 */
export const getAccessUrl = (objectId: string, accessType: string = 'PREVIEW') => {
  return requestClient.get<OssV2ObjectApiModel.AccessUrlResponse>(
    `/ossV2/object/get-access-url/${objectId}`,
    {
      params: { accessType }
    }
  );
};

/**
 * 批量获取访问URL
 * @param objectIds 文件对象ID列表
 * @returns URL映射
 */
export const batchGetAccessUrl = (objectIds: string[]) => {
  return requestClient.post<Record<string, string>>(
    '/ossV2/object/batch/get-access-url',
    objectIds
  );
};

/**
 * 下载文件
 * @param objectId 文件对象ID
 * @returns 文件流 (Blob)
 */
export const downloadOssV2Object = (objectId: string) => {
  return downloadClient.get<Blob>(`/ossV2/object/download/${objectId}`, {
    responseType: 'blob',
    responseReturn: 'raw'  // 返回完整响应，然后提取 data
  }).then(response => response.data);
};

/**
 * 删除文件（用户视角）
 * @param objectId 文件对象ID
 * @returns 操作结果
 */
export const deleteOssV2Object = (objectId: string) => {
  return requestClient.delete(`/ossV2/object/owner/delete/${objectId}`);
};

/**
 * 删除文件（所有者视角）- 个人文件库专用
 * @param objectId 文件对象ID
 * @returns 操作结果
 */
export const deleteByOwner = (objectId: string) => {
  return requestClient.delete(`/ossV2/object/owner/delete/${objectId}`);
};

/**
 * 批量删除文件
 * @param objectIds 文件对象ID列表
 * @returns 操作结果
 */
export const batchDeleteOssV2Object = (objectIds: string[]) => {
  return requestClient.delete('/ossV2/object/owner/delete', {
    data: objectIds
  });
};

/**
 * 检查用户权限
 * @param objectId 文件对象ID
 * @returns 权限检查结果
 */
export const checkPermission = (objectId: string) => {
  return requestClient.get<OssV2ObjectApiModel.CheckPermissionResponse>(
    `/ossV2/object/check-permission/${objectId}`
  );
};

/**
 * 获取文件上传地址（默认文件夹）
 * @returns 上传地址
 */
export const getUploadToDefaultFolderUrl = () => {
  return `${import.meta.env.VITE_APP_BASE_API}/ossV2/object/upload/default-folder`;
};

/**
 * 获取文件上传地址（指定文件夹）
 * @param folderId 文件夹ID
 * @returns 上传地址
 */
export const getUploadToFolderUrl = (folderId: string) => {
  return `${import.meta.env.VITE_APP_BASE_API}/ossV2/object/upload/${folderId}`;
};

/**
 * 获取文件上传地址（带引用）
 * @returns 上传地址
 */
export const getUploadWithReferenceUrl = () => {
  return `${import.meta.env.VITE_APP_BASE_API}/ossV2/object/upload/with-reference`;
};

/**
 * 检查文件是否存在（秒传检查）
 * @param md5Hash 文件MD5
 * @param fileName 文件名
 * @param folderId 文件夹ID（可选）
 * @returns 检查结果
 */
export const checkFileExists = async (
  md5Hash: string,
  fileName: string,
  folderId?: string
) => {
  return requestClient.post<{
    exists: boolean;
    objectId?: string;
    fileName?: string;
    fileSize?: number;
    uploadTime?: string;
    canFastUpload: boolean;
  }>('/ossV2/object/check-exists', null, {
    params: { md5Hash, fileName, folderId }
  });
};

/**
 * 秒传：使用已存在的文件
 * @param existingObjectId 已存在的文件ID
 * @param fileName 新文件名
 * @param folderId 文件夹ID（可选）
 * @param accessLevel 访问级别（可选，默认PRIVATE）
 * @returns 秒传结果
 */
export const fastUpload = async (
  existingObjectId: string,
  fileName: string,
  folderId?: string,
  accessLevel?: string
) => {
  return requestClient.post<{
    objectId: string;
    fileName: string;
    fileSize: number;
    fastUpload: boolean;
  }>('/ossV2/object/fast-upload', null, {
    params: { existingObjectId, fileName, folderId, accessLevel }
  });
};

/**
 * 下载文件（通过URL）
 * @param fileUrl 文件URL
 * @param fileName 文件名称
 * @param fileType 文件类型
 */
export const downloadFileByUrl = async (
  fileUrl: string,
  fileName: string,
  fileType?: string
) => {
  try {
    const response = await fetch(fileUrl);
    const blob = await response.blob();

    // 创建下载链接
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = fileName || `file${fileType ? '.' + fileType : ''}`;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    window.URL.revokeObjectURL(url);

    return true;
  } catch (error) {
    console.error('下载文件失败:', error);
    throw error;
  }
};
