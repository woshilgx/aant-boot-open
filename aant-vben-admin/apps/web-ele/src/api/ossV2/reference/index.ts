import { requestClient } from '#/api/request';

export namespace OssV2ReferenceApiModel {
  /** 文件对象引用实体 */
  export type OssV2ObjectReference = {
    /** 主键ID */
    id?: string;

    /** 文件ID */
    objectId?: string;

    /** 业务表名 */
    bizTable?: string;

    /** 业务数据ID */
    bizId?: string;

    /** 业务字段名 */
    bizField?: string;

    /** 引用类型：FORMAL-正式引用，TEMP-临时引用 */
    refType?: string;

    /** 创建时间 */
    createTime?: Date;

    /** 更新时间 */
    updateTime?: Date;

    /** 关联的文件信息（扩展字段） */
    fileName?: string;
    fileType?: string;
    fileSize?: number;
  };

  /** 创建引用关系参数 */
  export type CreateReferenceParams = {
    /** 文件ID */
    objectId: string;

    /** 业务表名 */
    bizTable: string;

    /** 业务数据ID */
    bizId: string;

    /** 业务字段名 */
    bizField?: string;

    /** 引用类型：FORMAL/TEMP，默认FORMAL */
    refType?: string;
  };

  /** 批量创建引用关系参数 */
  export type BatchCreateReferencesParams = {
    /** 文件ID列表 */
    objectIds: string[];

    /** 业务表名 */
    bizTable: string;

    /** 业务数据ID */
    bizId: string;

    /** 业务字段名 */
    bizField?: string;

    /** 引用类型：FORMAL/TEMP，默认FORMAL */
    refType?: string;
  };

  /** 删除引用关系参数 */
  export type RemoveReferencesParams = {
    /** 业务表名 */
    bizTable: string;

    /** 业务数据ID */
    bizId: string;
  };

  /** 检查可删除响应 */
  export type CanDeleteResponse = {
    code: number;
    msg: string;
    data?: {
      canDelete: boolean;
    };
  };

  /**
   * 创建模型初始值的工厂函数
   */
  export function createOssV2ObjectReference(
    overrides: Partial<OssV2ObjectReference> = {}
  ): OssV2ObjectReference {
    return {
      id: undefined,
      objectId: undefined,
      bizTable: undefined,
      bizId: undefined,
      bizField: undefined,
      refType: undefined,
      createTime: undefined,
      updateTime: undefined,
      fileName: undefined,
      fileType: undefined,
      fileSize: undefined,
      ...overrides
    };
  }

  /**
   * 创建引用参数初始值的工厂函数
   */
  export function createCreateReferenceParams(
    overrides: Partial<CreateReferenceParams> = {}
  ): CreateReferenceParams {
    return {
      objectId: '',
      bizTable: '',
      bizId: '',
      bizField: undefined,
      refType: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 创建引用关系
 * @param params 引用参数
 * @returns 操作结果
 */
export const createOssV2Reference = (params: OssV2ReferenceApiModel.CreateReferenceParams) => {
  return requestClient.post('/ossV2/reference/create', params);
};

/**
 * 批量创建引用关系
 * @param params 批量引用参数
 * @returns 操作结果
 */
export const batchCreateOssV2References = (
  params: OssV2ReferenceApiModel.BatchCreateReferencesParams
) => {
  return requestClient.post('/ossV2/reference/batch', params);
};

/**
 * 删除业务数据的引用关系
 * @param bizTable 业务表名
 * @param bizId 业务数据ID
 * @returns 可物理删除的文件ID列表
 */
export const removeOssV2References = (bizTable: string, bizId: string) => {
  return requestClient.post<string[]>('/ossV2/reference/remove', null, {
    params: {
      bizTable,
      bizId
    }
  });
};

/**
 * 获取文件的引用列表
 * @param objectId 文件ID
 * @returns 引用关系列表
 */
export const getOssV2References = (objectId: string) => {
  return requestClient.get<OssV2ReferenceApiModel.OssV2ObjectReference[]>(
    `/ossV2/reference/list/${objectId}`
  );
};

/**
 * 检查文件是否可被所有者删除
 * @param objectId 文件ID
 * @returns 检查结果
 */
export const canOwnerDelete = (objectId: string) => {
  return requestClient.get<OssV2ReferenceApiModel.CanDeleteResponse>(
    `/ossV2/reference/can-delete/${objectId}`
  );
};

/**
 * 查询业务数据的所有引用关系
 * @param bizTable 业务表名
 * @param bizId 业务数据ID
 * @returns 引用关系列表
 */
export const queryReferencesByBiz = (bizTable: string, bizId: string) => {
  return requestClient.get<OssV2ReferenceApiModel.OssV2ObjectReference[]>('/ossV2/reference/query-by-biz', {
    params: {
      bizTable,
      bizId
    }
  });
};
