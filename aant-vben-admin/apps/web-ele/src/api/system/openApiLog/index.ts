import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SysOpenApiLogApiModel {
  /** 开放接口调用日志实体 */
export type SysOpenApiLog = {
        /** ID */
        id: string;
        /** 应用ID */
        appId: string;
        /** 接口路径 */
        apiPath: string;
        /** 请求方式 */
        requestMethod: string;
        /** 请求参数 */
        requestParams: string;
        /** 请求签名 */
        signature: string;
        /** 随机数 */
        nonce: string;
        /** 请求时间戳 */
        timestamp: number;
        /** 响应时长(ms) */
        responseTime: number;
        /** 响应状态(0成功 1失败) */
        responseStatus: string;
        /** 错误码 */
        errorCode: string;
        /** 错误信息 */
        errorMessage: string;
        /** 请求IP */
        requestIp: string;
        /** 请求时间 */
        requestTime: string;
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

  /** 开放接口调用日志查询参数 */
export type SysOpenApiLogQuery = PageParams & {
        /** 应用ID */
        appId?: string;

        /** 接口路径 */
        apiPath?: string;

        /** 请求方式 */
        requestMethod?: string;

        /** 响应时长(ms) */
        responseTime?: number;

        /** 响应状态(0成功 1失败) */
        responseStatus?: string;

        /** 错误码 */
        errorCode?: string;

        /** 错误信息 */
        errorMessage?: string;

        /** 请求IP */
        requestIp?: string;

};


// 创建模型初始值的工厂函数
export function createOpenApiLog(overrides: Partial<SysOpenApiLog> = {}): SysOpenApiLog {
    return {
        id: '',
        appId: '',
        apiPath: '',
        requestMethod: '',
        requestParams: '',
        signature: '',
        nonce: '',
        timestamp: 0,
        responseTime: 0,
        responseStatus: '',
        errorCode: '',
        errorMessage: '',
        requestIp: '',
        requestTime: '',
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
  export function createOpenApiLogQuery(overrides: Partial<SysOpenApiLogQuery> = {}): OpenApiLogQuery {
    return {
        pageNum: 1,
        pageSize: 10,
        appId: undefined,
        apiPath: undefined,
        requestMethod: undefined,
        responseTime: undefined,
        responseStatus: undefined,
        errorCode: undefined,
        errorMessage: undefined,
        requestIp: undefined,
        ...overrides
  };
  }
}

// ================ API 方法 ================ //

/**
 * 查询开放接口调用日志列表
 * @param query 查询参数
 * @returns 开放接口调用日志分页列表
 */
export const pageOpenApiLog = (query: SysOpenApiLogApiModel.SysOpenApiLogQuery) => {
    return requestClient.get<PageResult<SysOpenApiLogApiModel.SysOpenApiLog>>('/system/openApiLog/page', {
        params: query
    });
};

/**
 * 查询开放接口调用日志详情
 * @param id 开放接口调用日志ID
 * @returns 开放接口调用日志详情
 */
export const getOpenApiLog = (id: string) => {
  return requestClient.get<SysOpenApiLogApiModel.SysOpenApiLog>('/system/openApiLog/detail', {
    params: { id: id }
  });
};

/**
 * 新增开放接口调用日志
 * @param data 开放接口调用日志数据
 * @returns 操作结果
 */
export const addOpenApiLog = (data: SysOpenApiLogApiModel.SysOpenApiLog) => {
  return requestClient.post('/system/openApiLog/add', data);
};

/**
 * 修改开放接口调用日志
 * @param data 开放接口调用日志数据
 * @returns 操作结果
 */
export const updateOpenApiLog = (data: SysOpenApiLogApiModel.SysOpenApiLog) => {
  return requestClient.post('/system/openApiLog/edit', data);
};

/**
 * 删除开放接口调用日志
 * @param id 开放接口调用日志ID
 * @returns 操作结果
 */
export const delOpenApiLog = (ids: string) => {
  return requestClient.post('/system/openApiLog/delete', {
    ids: ids
  });
};

/**
 * 导出开放接口调用日志数据
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportOpenApiLog = (query: SysOpenApiLogApiModel.SysOpenApiLogQuery) => {
  return downloadClient.get('/system/openApiLog/export', {
    params: query,
    responseType: 'blob' // 指定响应类型为二进制文件
  });
};