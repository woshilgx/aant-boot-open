import { requestClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace OssV2FolderApiModel {
  /** 文件夹实体 */
  export type OssV2Folder = {
    /** 主键ID */
    id?: string;

    /** 文件夹名称 */
    folderName?: string;

    /** 父级文件夹ID */
    parentId?: string;

    /** 用户ID */
    userId?: string;

    /** 文件夹类型：DEFAULT-默认文件夹，CUSTOM-自定义文件夹 */
    folderType?: string;

    /** 文件夹路径 */
    path?: string;

    /** 排序 */
    sortOrder?: number;

    /** 图标 */
    icon?: string;

    /** 备注 */
    remark?: string;

    /** 文件数量 */
    fileCount?: number;

    /** 创建时间 */
    createTime?: Date;

    /** 更新时间 */
    updateTime?: Date;

    /** 子文件夹（树形结构） */
    children?: OssV2Folder[];
  };

  /** 文件夹查询参数 */
  export type OssV2FolderQuery = PageParams & {
    /** 文件夹名称 */
    folderName?: string;

    /** 文件夹类型 */
    folderType?: string;

    /** 父级ID */
    parentId?: string;

    /** 用户ID */
    userId?: string;

    /** 排序字段 */
    orderByColumn?: string;

    /** 排序方向 */
    isAscDesc?: string;
  };

  /** 创建文件夹参数（完善版） */
  export type CreateFolderParams = {
    /** 文件夹名称 */
    folderName: string;

    /** 父级文件夹ID，默认为"0"（根目录） */
    parentId?: string;

    /** 备注 */
    remark?: string;

    /** 排序 */
    sortOrder?: number;
  };

  /** 修改文件夹参数（完善版） */
  export type UpdateFolderParams = {
    folderId: string;
    folderName: string;
    remark?: string;
    sortOrder?: number;
  };

  /** 树节点类型 */
  export type TreeNodeType = 'USER' | 'FOLDER';

  /** 混合树节点（用户+文件夹）- 完善版 */
  export type TreeNode = {
    /** 节点ID */
    id: string;

    /** 节点显示名称 */
    label: string;

    /** 节点类型：USER-用户节点，FOLDER-文件夹节点 */
    type: TreeNodeType;

    /** 用户ID（type=USER时有效） */
    userId?: string;

    /** 文件夹ID（type=FOLDER时有效） */
    folderId?: string;

    /** ✅ 文件夹类型（type=FOLDER时有效）：DEFAULT/CUSTOM */
    folderType?: string;

    /** ✅ 文件夹路径（用于计算层级深度） */
    path?: string;

    /** 文件数量统计（包括子文件夹） */
    fileCount?: number;

    /** 子节点列表 */
    children?: TreeNode[];
  };

  /**
   * 创建模型初始值的工厂函数
   */
  export function createOssV2Folder(overrides: Partial<OssV2Folder> = {}): OssV2Folder {
    return {
      id: undefined,
      folderName: undefined,
      parentId: undefined,
      userId: undefined,
      folderType: undefined,
      path: undefined,
      sortOrder: undefined,
      icon: undefined,
      remark: undefined,
      fileCount: undefined,
      createTime: undefined,
      updateTime: undefined,
      children: undefined,
      ...overrides
    };
  }

  /**
   * 创建查询参数初始值的工厂函数
   */
  export function createOssV2FolderQuery(overrides: Partial<OssV2FolderQuery> = {}): OssV2FolderQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      folderName: undefined,
      folderType: undefined,
      parentId: undefined,
      userId: undefined,
      orderByColumn: undefined,
      isAscDesc: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 创建文件夹（完善版）
 * @param params 创建参数
 * @returns 操作结果
 */
export const createOssV2Folder = (params: OssV2FolderApiModel.CreateFolderParams) => {
  return requestClient.post<OssV2FolderApiModel.OssV2Folder>(
    '/ossV2/folder/create',
    null,
    {
      params: {
        folderName: params.folderName,
        parentId: params.parentId || '0',
        remark: params.remark,
        sortOrder: params.sortOrder
      }
    }
  );
};

/**
 * 获取文件夹树
 * @returns 文件夹树
 */
export const getOssV2FolderTree = () => {
  return requestClient.get<OssV2FolderApiModel.OssV2Folder[]>('/ossV2/folder/tree');
};

/**
 * 获取我的文件夹树（组件专用）
 * @returns TreeNode[] - 混合树（用户节点 + 文件夹节点）
 */
export const getMyTree = () => {
  return requestClient.get<OssV2FolderApiModel.TreeNode[]>('/ossV2/folder/getMyTree');
};

/**
 * 查询文件夹列表（分页）
 * @param query 查询参数
 * @returns 文件夹分页列表
 */
export const pageOssV2Folder = (query: OssV2FolderApiModel.OssV2FolderQuery) => {
  return requestClient.get<PageResult<OssV2FolderApiModel.OssV2Folder>>('/ossV2/folder/page', {
    params: query
  });
};

/**
 * 删除文件夹
 * @param folderId 文件夹ID
 * @returns 操作结果
 */
export const deleteOssV2Folder = (folderId: string) => {
  return requestClient.post('/ossV2/folder/delete', {
    folderId: [folderId]
  });
};

/**
 * 获取文件夹下的文件数量
 * @param folderId 文件夹ID
 * @returns 文件数量
 */
export const getOssV2FolderFileCount = (folderId: string) => {
  return requestClient.get<number>(`/ossV2/folder/${folderId}/getFileCount`);
};

/**
 * 获取用户+文件夹混合树
 * 后台根据用户权限返回对应的数据：
 * - 管理员：返回所有用户的文件夹树
 * - 普通用户：只返回自己的文件夹树
 * @returns 混合树数据
 */
export const getOssV2FolderTreeWithUsers = () => {
  return requestClient.get<OssV2FolderApiModel.TreeNode[]>('/ossV2/folder/getOssV2FolderTreeWithUsers');
};

/**
 * 获取文件夹详情
 * @param folderId 文件夹ID
 * @returns 文件夹信息
 */
export const getOssV2FolderInfo = (folderId: string) => {
  return requestClient.get<OssV2FolderApiModel.OssV2Folder>(
    `/ossV2/folder/${folderId}`
  );
};

/**
 * 修改文件夹（完善版）
 * @param params 修改参数
 * @returns 操作结果
 */
export const updateOssV2Folder = (params: OssV2FolderApiModel.UpdateFolderParams) => {
  return requestClient.put<void>(
    `/ossV2/folder/${params.folderId}`,
    null,
    {
      params: {
        folderName: params.folderName,
        remark: params.remark,
        sortOrder: params.sortOrder
      }
    }
  );
};

/**
 * 检查文件夹是否可删除
 * @param folderId 文件夹ID
 * @returns 是否可删除
 */
export const checkOssV2FolderDeletable = (folderId: string) => {
  return requestClient.get<boolean>(`/ossV2/folder/${folderId}/checkDeletable`);
};
