import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SysOpenAppApiModel {
  /** 第三方开放应用实体 */
export type SysOpenApp = {
        /** ID */
        id: string;
        /** 应用ID(对外标识) */
        appId: string;
        /** 应用密钥(BCrypt加密存储) */
        appSecret: string;
        /** 应用名称 */
        appName: string;
        /** 企业名称 */
        companyName: string;
        /** 联系人 */
        contactPerson: string;
        /** 联系电话 */
        contactPhone: string;
        /** 联系邮箱 */
        contactEmail: string;
        /** 状态(0正常 1停用) */
        appStatus: string;
        /** IP白名单(逗号分隔) */
        ipWhitelist: string;
        /** 限流(每分钟请求数) */
        rateLimit: number;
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

  /** 第三方开放应用查询参数 */
export type SysOpenAppQuery = PageParams & {
        /** 应用ID(对外标识) */
        appId?: string;

        /** 应用名称 */
        appName?: string;

        /** 企业名称 */
        companyName?: string;

        /** 联系人 */
        contactPerson?: string;

        /** 联系电话 */
        contactPhone?: string;

        /** 联系邮箱 */
        contactEmail?: string;

        /** 状态(0正常 1停用) */
        appStatus?: string;

};


// 创建模型初始值的工厂函数
export function createOpenApp(overrides: Partial<SysOpenApp> = {}): SysOpenApp {
    return {
        id: '',
        appId: '',
        appSecret: '',
        appName: '',
        companyName: '',
        contactPerson: '',
        contactPhone: '',
        contactEmail: '',
        appStatus: '0',
        ipWhitelist: '',
        rateLimit: 100,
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
  export function createOpenAppQuery(overrides: Partial<SysOpenAppQuery> = {}): OpenAppQuery {
    return {
        pageNum: 1,
        pageSize: 10,
        appId: undefined,
        appName: undefined,
        companyName: undefined,
        contactPerson: undefined,
        contactPhone: undefined,
        contactEmail: undefined,
        appStatus: undefined,
        ...overrides
  };
  }
}

// ================ API 方法 ================ //

/**
 * 查询第三方开放应用列表
 * @param query 查询参数
 * @returns 第三方开放应用分页列表
 */
export const pageOpenApp = (query: SysOpenAppApiModel.SysOpenAppQuery) => {
    return requestClient.get<PageResult<SysOpenAppApiModel.SysOpenApp>>('/system/openApp/page', {
        params: query
    });
};

/**
 * 查询第三方开放应用详情
 * @param id 第三方开放应用ID
 * @returns 第三方开放应用详情
 */
export const getOpenApp = (id: string) => {
  return requestClient.get<SysOpenAppApiModel.SysOpenApp>('/system/openApp/detail', {
    params: { id: id }
  });
};

/**
 * 新增第三方开放应用
 * @param data 第三方开放应用数据
 * @returns 操作结果
 */
export const addOpenApp = (data: SysOpenAppApiModel.SysOpenApp) => {
  return requestClient.post('/system/openApp/add', data);
};

/**
 * 修改第三方开放应用
 * @param data 第三方开放应用数据
 * @returns 操作结果
 */
export const updateOpenApp = (data: SysOpenAppApiModel.SysOpenApp) => {
  return requestClient.post('/system/openApp/edit', data);
};

/**
 * 删除第三方开放应用
 * @param id 第三方开放应用ID
 * @returns 操作结果
 */
export const delOpenApp = (ids: string) => {
  return requestClient.post('/system/openApp/delete', {
    ids: ids
  });
};

/**
 * 导出第三方开放应用数据
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportOpenApp = (query: SysOpenAppApiModel.SysOpenAppQuery) => {
  return downloadClient.get('/system/openApp/export', {
    params: query,
    responseType: 'blob' // 指定响应类型为二进制文件
  });
};