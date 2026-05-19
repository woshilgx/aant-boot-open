import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SystemIpBlacklistApiModel {
  /** IP黑名单实体 */
  export type SysIpBlacklist = {
    /** 主键 */
    id: string;

    /** IP地址 */
    ipAddress: string;

    /** 来源：manual/warn/auto */
    source: string;

    /** 拉黑原因 */
    reason: string;

    /** 状态(0启用 1停用) */
    status: string;

    /** 过期时间（NULL=永久） */
    expireTime: Date;

    createBy?: string;      /** 创建人 */
    createTime?: Date;      /** 创建时间 */
    updateBy?: string;      /** 更新人 */
    updateTime?: Date;      /** 更新时间 */
    remark?: string;        /** 备注 */
  };

  /** IP黑名单查询参数 */
  export type SysIpBlacklistQuery = PageParams & {
    /** IP地址 */
    ipAddress?: string;
    /** 来源 */
    source?: string;
    /** 状态 */
    status?: string;
  };

  // 创建模型初始值的工厂函数
  export function createIpBlacklist(overrides: Partial<SysIpBlacklist> = {}): SysIpBlacklist {
    return {
      id: '',
      ipAddress: '',
      source: 'manual',
      reason: '',
      status: '0',
      expireTime: undefined,
      createBy: '',
      createTime: undefined,
      updateBy: '',
      updateTime: undefined,
      remark: '',
      ...overrides
    };
  }

  // 创建查询参数初始值的工厂函数
  export function createIpBlacklistQuery(overrides: Partial<SysIpBlacklistQuery> = {}): SysIpBlacklistQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      ipAddress: undefined,
      source: undefined,
      status: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询IP黑名单分页列表
 * @param query 查询参数
 * @returns IP黑名单分页列表
 */
export const listIpBlacklist = (query: SystemIpBlacklistApiModel.SysIpBlacklistQuery) => {
  return requestClient.get<PageResult<SystemIpBlacklistApiModel.SysIpBlacklist>>('/system/ipBlacklist/page', {
    params: query
  });
};

/**
 * 查询IP黑名单详情
 * @param id 黑名单ID
 * @returns 黑名单详情
 */
export const getIpBlacklist = (id: string) => {
  return requestClient.get<SystemIpBlacklistApiModel.SysIpBlacklist>('/system/ipBlacklist/detail', {
    params: { id }
  });
};

/**
 * 将预警IP加入黑名单
 * @param id 预警记录ID
 * @param reason 拉黑原因
 * @returns 操作结果
 */
export const blockFromWarn = (id: string, reason: string) => {
  return requestClient.post('/system/ipBlacklist/blockFromWarn', { id, reason });
};

/**
 * 批量将预警IP加入黑名单
 * @param ids 预警记录ID数组
 * @param reason 拉黑原因
 * @returns 操作结果
 */
export const batchBlockFromWarn = (ids: string[], reason: string) => {
  return requestClient.post('/system/ipBlacklist/batchBlockFromWarn', { ids, reason });
};

/**
 * 根据IP地址拉黑（从登录日志等场景调用）
 * @param ipAddress IP地址
 * @param reason 拉黑原因
 * @returns 操作结果
 */
export const blockByIp = (ipAddress: string, reason: string) => {
  return requestClient.post('/system/ipBlacklist/blockByIp', { ipAddress, reason });
};

/**
 * 批量根据IP地址拉黑
 * @param ipAddresses IP地址数组
 * @param reason 拉黑原因
 * @returns 操作结果
 */
export const batchBlockByIp = (ipAddresses: string[], reason: string) => {
  return requestClient.post('/system/ipBlacklist/batchBlockByIp', { ipAddresses, reason });
};

/**
 * 新增IP黑名单
 * @param data IP黑名单数据
 * @returns 操作结果
 */
export const addIpBlacklist = (data: SystemIpBlacklistApiModel.SysIpBlacklist) => {
  return requestClient.post('/system/ipBlacklist/add', data);
};

/**
 * 修改IP黑名单
 * @param data IP黑名单数据
 * @returns 操作结果
 */
export const updateIpBlacklist = (data: SystemIpBlacklistApiModel.SysIpBlacklist) => {
  return requestClient.post('/system/ipBlacklist/edit', data);
};

/**
 * 删除IP黑名单
 * @param ids 黑名单ID数组
 * @returns 操作结果
 */
export const delIpBlacklist = (ids: string[]) => {
  return requestClient.post('/system/ipBlacklist/delete', { ids });
};

/**
 * 导出IP黑名单数据
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportIpBlacklist = (query: SystemIpBlacklistApiModel.SysIpBlacklistQuery) => {
  return downloadClient.get('/system/ipBlacklist/export', {
    params: query,
    responseType: 'blob'
  });
};
