import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SysOpenAppApiApiModel {
  /** 开放应用API权限关联实体 */
export type SysOpenAppApi = {
        /** ID */
        id: string;
        /** 应用ID */
        appId: string;
        /** 资源ID */
        resourceId: string;
        /** 创建者 */
        createBy: string;
        /** 创建时间 */
        createTime: string;
        /** 更新者 */
        updateBy: string;
        /** 更新时间 */
        updateTime: string;
        /** 备注 */
        remark: string;
        /** 删除标志(0存在 1删除) */
        delFlag: string;
};

  /** 开放应用API权限关联查询参数 */
export type SysOpenAppApiQuery = PageParams & {
        /** 应用ID */
        appId?: string;

        /** 资源ID */
        resourceId?: string;

};


// 创建模型初始值的工厂函数
export function createOpenAppApi(overrides: Partial<SysOpenAppApi> = {}): SysOpenAppApi {
    return {
        id: '',
        appId: '',
        resourceId: '',
        createBy: '',
        createTime: '',
        updateBy: '',
        updateTime: '',
        remark: '',
        delFlag: '0',
    ...overrides
    };
    }

  // 创建查询参数初始值的工厂函数
  export function createOpenAppApiQuery(overrides: Partial<SysOpenAppApiQuery> = {}): OpenAppApiQuery {
    return {
        pageNum: 1,
        pageSize: 10,
        appId: undefined,
        resourceId: undefined,
        ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询开放应用API权限关联列表
 * @param query 查询参数
 * @returns 开放应用API权限关联分页列表
 */
export const pageOpenAppApi = (query: SysOpenAppApiApiModel.SysOpenAppApiQuery) => {
    return requestClient.get<PageResult<SysOpenAppApiApiModel.SysOpenAppApi>>('/sys/openAppApi/page', {
        params: query
    });
};

/**
 * 查询开放应用API权限关联详情
 * @param id 开放应用API权限关联ID
 * @returns 开放应用API权限关联详情
 */
export const getOpenAppApi = (id: string) => {
  return requestClient.get<SysOpenAppApiApiModel.SysOpenAppApi>('/sys/openAppApi/detail', {
    params: { id: id }
  });
};

/**
 * 新增开放应用API权限关联
 * @param data 开放应用API权限关联数据
 * @returns 操作结果
 */
export const addOpenAppApi = (data: SysOpenAppApiApiModel.SysOpenAppApi) => {
  return requestClient.post('/sys/openAppApi/add', data);
};

/**
 * 修改开放应用API权限关联
 * @param data 开放应用API权限关联数据
 * @returns 操作结果
 */
export const updateOpenAppApi = (data: SysOpenAppApiApiModel.SysOpenAppApi) => {
  return requestClient.post('/sys/openAppApi/edit', data);
};

/**
 * 删除开放应用API权限关联
 * @param id 开放应用API权限关联ID
 * @returns 操作结果
 */
export const delOpenAppApi = (ids: string) => {
  return requestClient.post('/sys/openAppApi/delete', {
    ids: ids
  });
};

/**
 * 导出开放应用API权限关联数据
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportOpenAppApi = (query: SysOpenAppApiApiModel.SysOpenAppApiQuery) => {
    return downloadClient.get('/sys/openAppApi/export', {
        params: query,
        responseType: 'blob' // 指定响应类型为二进制文件
    });
};

// ================ 权限配置相关 API ================ //

/**
 * 获取API资源树形结构
 * @returns API资源树
 */
export const treeselectResources = () => {
    return requestClient.get('/system/openApiResource/treeselect');
};

/**
 * 根据应用ID查询已授权的资源ID列表
 * @param appId 应用ID
 * @returns 已授权的资源ID列表
 */
export const listResourceIdsByAppId = (appId: string) => {
    return requestClient.get('/sys/openAppApi/listByAppId', {
        params: { appId }
    });
};

/**
 * 批量分配API资源权限给应用
 * @param data 包含appId和resourceIds
 * @returns 操作结果
 */
export const assignResources = (data: { appId: string; resourceIds: string[] }) => {
    return requestClient.post('/sys/openAppApi/assignResources', data);
};