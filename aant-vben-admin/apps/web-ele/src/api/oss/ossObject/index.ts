import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace OssObjectApiModel {
  /** OSS对象实体 */
  export type OssObject = {
    /** 唯一标识 */
    id: string;
    
    /** 相册ID */
    albumId?: string;
    
    /** 缩略图 */
    logo?: string;
    
    /** 文件类型 */
    fileType?: string;
    
    /** 文件链接 */
    fileUrl?: string;
    
    /** 文件名称 */
    fileName?: string;
    
    /** 文件大小 */
    fileSize?: number;
    
    /** 显示顺序 */
    sort?: number;
    
    /** 收藏标记 */
    star?: string;
    
    /** 用户ID */
    userId?: string;
    
    /** 图片宽度 */
    imgWidth?: number;
    
    /** 图片高度 */
    imgHeight?: number;
    
    /** 视频时长 */
    mediaLen?: number;
    
    /** 存储类型 */
    storeType?: string;
    
    /** 物理地址 */
    physicsPath?: string;
    
    /** 业务ID */
    bizId?: string;
    
    /** 业务表名 */
    bizTable?: string;
	
    /** 业务状态 */
	bizType?: string;
    
    /** 备注 */
    remark?: string;
    
    /** 标签列表 */
    tagList?: string[];
    
    createBy?: string;
    createTime?: Date;
    updateBy?: string;
    updateTime?: Date;
  };

  /** OSS对象查询参数 */
  export type OssObjectQuery = PageParams & {
    /** 存储类型 */
    storeType?: string;
    
    /** 文件类型 */
    fileType?: string;
    
    /** 文件名称 */
    fileName?: string;
    
    /** 相册ID */
    albumId?: string;
    
    /** 排序字段 */
    orderByColumn?: string;
    
    /** 排序方向 */
    isAscDesc?: string;
  };
  
  /** 文件上传参数 */
  export type UploadParams = {
    /** 文件备注 */
    remark?: string;
    
    /** 其他自定义参数 */
    [key: string]: any;
  };
  
  /** 文件上传响应 */
  export type UploadResponse = {
    code: number;
    msg: string;
    data?: any;
  };
  
  // 创建模型初始值的工厂函数
  export function createOssObject(overrides: Partial<OssObject> = {}): OssObject {
    return {
      id: '',
      albumId: undefined,
      logo: undefined,
      fileType: undefined,
      fileUrl: undefined,
      fileName: undefined,
      fileSize: undefined,
      sort: undefined,
      star: undefined,
      userId: undefined,
      imgWidth: undefined,
      imgHeight: undefined,
      mediaLen: undefined,
      storeType: undefined,
      physicsPath: undefined,
      bizId: undefined,
      bizTable: undefined,
      remark: undefined,
      tagList: undefined,
      createBy: undefined,
      createTime: undefined,
      updateBy: undefined,
      updateTime: undefined,
      ...overrides
    };
  }
  
  // 创建查询参数初始值的工厂函数
  export function createOssObjectQuery(overrides: Partial<OssObjectQuery> = {}): OssObjectQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      storeType: undefined,
      fileType: undefined,
      fileName: undefined,
      albumId: undefined,
      orderByColumn: undefined,
      isAscDesc: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询OSS对象列表
 * @param query 查询参数
 * @returns OSS对象分页列表
 */
export const pageObject = (query: OssObjectApiModel.OssObjectQuery) => {
  return requestClient.get<PageResult<OssObjectApiModel.OssObject>>('/oss/object/page', {
    params: query
  });
};

/**
 * 查询OSS对象详情
 * @param id 对象ID
 * @returns OSS对象详情
 */
export const getObject = (id: string) => {
  return requestClient.get<OssObjectApiModel.OssObject>(`/oss/object/${id}`);
};

/**
 * 新增OSS对象
 * @param data OSS对象数据
 * @returns 操作结果
 */
export const addObject = (data: OssObjectApiModel.OssObject) => {
  return requestClient.post('/oss/object/add', data);
};

/**
 * 修改OSS对象
 * @param data OSS对象数据
 * @returns 操作结果
 */
export const updateObject = (data: OssObjectApiModel.OssObject) => {
  return requestClient.post('/oss/object/edit', data);
};

/**
 * 删除OSS对象
 * @param ids 对象ID或ID数组
 * @returns 操作结果
 */
export const delObject = (ids: string) => {
  return requestClient.delete(`/oss/object/${ids}`);
};

/**
 * 导出OSS对象数据
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportObject = (query: OssObjectApiModel.OssObjectQuery) => {
  return downloadClient.get('/oss/object/export', {
    params: query,
    responseType: 'blob'
  });
};

/**
 * 获取文件上传地址
 * @returns 上传地址
 */
export const getUploadUrl = () => {
  return `${import.meta.env.VITE_APP_BASE_API}/oss/object/upload`;
};

/**
 * 下载文件
 * @param fileUrl 文件URL
 * @param fileName 文件名称
 * @param fileType 文件类型
 */
export const downloadFile = async (fileUrl: string, fileName: string, fileType?: string) => {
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