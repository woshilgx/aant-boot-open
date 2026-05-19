import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SysOpenApiResourceApiModel {
  /** 开放API资源权限实体 */
export type SysOpenApiResource = {
        /** ID */
        id: string;
        /** 父资源ID(0为根节点) */
        parentId: string;
        /** 资源名称 */
        resourceName: string;
        /** 资源编码(唯一标识) */
        resourceCode: string;
        /** 资源类型(0目录 1接口) */
        resourceType: string;
        /** 接口路径 */
        apiPath: string;
        /** 请求方式(GET/POST/PUT/DELETE) */
        requestMethod: string;
        /** 接口描述 */
        apiDesc: string;
        /** 是否启用(0正常 1停用) */
        isEnabled: string;
        /** 是否需要认证(0是 1否) */
        requireAuth: string;
        /** 显示顺序 */
        orderNum: number;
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

  /** 开放API资源权限查询参数 */
export type SysOpenApiResourceQuery = PageParams & {
        /** 父资源ID(0为根节点) */
        parentId?: string;

        /** 资源名称 */
        resourceName?: string;

        /** 资源编码(唯一标识) */
        resourceCode?: string;

        /** 资源类型(0目录 1接口) */
        resourceType?: string;

        /** 接口路径 */
        apiPath?: string;

        /** 请求方式(GET/POST/PUT/DELETE) */
        requestMethod?: string;

        /** 接口描述 */
        apiDesc?: string;

        /** 是否启用(0正常 1停用) */
        isEnabled?: string;

        /** 是否需要认证(0是 1否) */
        requireAuth?: string;

};


// 创建模型初始值的工厂函数
export function createOpenApiResource(overrides: Partial<SysOpenApiResource> = {}): SysOpenApiResource {
    return {
        id: '',
        parentId: undefined,
        resourceName: '',
        resourceCode: '',
        resourceType: '',
        apiPath: '',
        requestMethod: '',
        apiDesc: '',
        isEnabled: '',
        requireAuth: '',
        orderNum: 0,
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
  export function createOpenApiResourceQuery(overrides: Partial<SysOpenApiResourceQuery> = {}): OpenApiResourceQuery {
    return {
        pageNum: 1,
        pageSize: 10,
        parentId: undefined,
        resourceName: undefined,
        resourceCode: undefined,
        resourceType: undefined,
        apiPath: undefined,
        requestMethod: undefined,
        apiDesc: undefined,
        isEnabled: undefined,
        requireAuth: undefined,
        ...overrides
  };
  }
}

// ================ API 方法 ================ //

/**
 * 查询开放API资源权限列表
 * @param query 查询参数
 * @returns 开放API资源权限分页列表
 */
export const pageOpenApiResource = (query: SysOpenApiResourceApiModel.SysOpenApiResourceQuery) => {
    return requestClient.get<PageResult<SysOpenApiResourceApiModel.SysOpenApiResource>>('/system/openApiResource/page', {
        params: query
    });
};

/**
 * 查询开放API资源权限详情
 * @param id 开放API资源权限ID
 * @returns 开放API资源权限详情
 */
export const getOpenApiResource = (id: string) => {
  return requestClient.get<SysOpenApiResourceApiModel.SysOpenApiResource>('/system/openApiResource/detail', {
    params: { id: id }
  });
};

/**
 * 新增开放API资源权限
 * @param data 开放API资源权限数据
 * @returns 操作结果
 */
export const addOpenApiResource = (data: SysOpenApiResourceApiModel.SysOpenApiResource) => {
  return requestClient.post('/system/openApiResource/add', data);
};

/**
 * 修改开放API资源权限
 * @param data 开放API资源权限数据
 * @returns 操作结果
 */
export const updateOpenApiResource = (data: SysOpenApiResourceApiModel.SysOpenApiResource) => {
  return requestClient.post('/system/openApiResource/edit', data);
};

/**
 * 删除开放API资源权限
 * @param id 开放API资源权限ID
 * @returns 操作结果
 */
export const delOpenApiResource = (ids: string) => {
  return requestClient.post('/system/openApiResource/delete', {
    ids: ids
  });
};

/**
 * 导出开放API资源权限数据
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportOpenApiResource = (query: SysOpenApiResourceApiModel.SysOpenApiResourceQuery) => {
  return downloadClient.get('/system/openApiResource/export', {
    params: query,
    responseType: 'blob' // 指定响应类型为二进制文件
  });
};

/**
 * 获取API资源树形结构（用于下拉选择父资源）
 * @returns API资源树
 */
export const getOpenApiResourceTreeselect = () => {
  return requestClient.get<SysOpenApiResourceApiModel.SysOpenApiResource[]>('/system/openApiResource/treeselect');
};