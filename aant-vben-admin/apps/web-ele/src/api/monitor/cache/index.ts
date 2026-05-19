import { requestClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SystemCacheApiModel {
  /** 缓存实体 */
  export type SysCache = {
    /** 缓存名称 */
    cacheName: string;
    
    /** 缓存键名 */
    cacheKey: string;
    
    /** 缓存值 */
    cacheValue: string;
    
    /** 备注 */
    remark: string;
  };

  /** 缓存键名查询参数 */
  export type CacheKeyQuery = PageParams & {
    /** 搜索键名 */
    searchKey?: string;
  };

  /** 缓存信息返回结果 */
  export type CacheInfo = {
    /** Redis信息 */
    info: Record<string, any>;
    /** 数据库大小 */
    dbSize: number;
    /** 命令统计 */
    commandStats: Array<{
      name: string;
      value: string;
    }>;
  };

  /** 缓存键名分页结果 */
  export type CacheKeyPageResult = {
    /** 键名列表 */
    keys: string[];
    /** 总条数 */
    total: number;
    /** 当前页码 */
    pageNum: number;
    /** 每页大小 */
    pageSize: number;
    /** 总页数 */
    totalPages: number;
  };
  
  // 创建缓存实体初始值的工厂函数
  export function createCache(overrides: Partial<SysCache> = {}): SysCache {
    return {
      cacheName: '',
      cacheKey: '',
      cacheValue: '',
      remark: '',
      ...overrides
    };
  }
  
  // 创建缓存键名查询参数初始值的工厂函数
  export function createCacheKeyQuery(overrides: Partial<CacheKeyQuery> = {}): CacheKeyQuery {
    return {
      pageNum: 1,
      pageSize: 20,
      searchKey: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询缓存详细信息
 * @returns 缓存服务器信息
 */
export const getCacheInfo = () => {
  return requestClient.get<SystemCacheApiModel.CacheInfo>('/monitor/cache');
};

/**
 * 查询缓存名称列表
 * @returns 缓存分类列表
 */
export const listCacheName = () => {
  return requestClient.get<SystemCacheApiModel.SysCache[]>('/monitor/cache/getNames');
};

/**
 * 查询所有缓存键名（分页）
 * @param query 查询参数
 * @returns 缓存键名分页列表
 */
export const pageCacheKeys = (query: SystemCacheApiModel.CacheKeyQuery) => {
  return requestClient.get<SystemCacheApiModel.CacheKeyPageResult>('/monitor/cache/getAllKeys', {
    params: query
  });
};

/**
 * 查询指定缓存名称的键名列表
 * @param cacheName 缓存名称
 * @returns 键名列表
 */
export const listCacheKey = (cacheName: string) => {
  return requestClient.get<string[]>(`/monitor/cache/getKeys/${cacheName}`);
};

/**
 * 查询缓存内容
 * @param cacheKey 缓存键名
 * @returns 缓存内容
 */
export const getCacheValue = (cacheKey: string) => {
  return requestClient.get<SystemCacheApiModel.SysCache>(`/monitor/cache/getValue/${cacheKey}`);
};

/**
 * 清理指定名称缓存
 * @param cacheName 缓存名称
 * @returns 操作结果
 */
export const clearCacheName = (cacheName: string) => {
  return requestClient.delete(`/monitor/cache/clearCacheName/${cacheName}`);
};

/**
 * 清理指定键名缓存
 * @param cacheKey 缓存键名
 * @returns 操作结果
 */
export const clearCacheKey = (cacheKey: string) => {
  return requestClient.delete(`/monitor/cache/clearCacheKey/${cacheKey}`);
};

/**
 * 根据键名删除缓存
 * @param cacheKey 缓存键名
 * @returns 操作结果
 */
export const deleteByKey = (cacheKey: string) => {
  return requestClient.delete(`/monitor/cache/deleteByKey/${cacheKey}`);
};

/**
 * 批量删除缓存
 * @param cacheKeys 缓存键名列表
 * @returns 操作结果
 */
export const batchDelete = (cacheKeys: string[]) => {
  return requestClient.delete('/monitor/cache/batchDelete', {
    params: {
      cacheKeys: cacheKeys.join(',')
    },
    paramsSerializer: {
      indexes: null // 禁用数组索引格式
    }
  });
};

/**
 * 清理全部缓存
 * @returns 操作结果
 */
export const clearCacheAll = () => {
  return requestClient.delete('/monitor/cache/clearCacheAll');
};