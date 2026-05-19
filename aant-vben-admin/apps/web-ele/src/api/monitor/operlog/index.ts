import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SystemOperLogApiModel {
  /** 操作日志实体 */
  export type SysOperLog = {
    /** 日志主键 */
    operId: string;
    
    /** 操作模块 */
    title: string;
    
    /** 操作分组 */
    operGroup: string;
    
    /** 业务ID */
    businessId: string;
    
    /** 业务类型（0其它 1新增 2修改 3删除） */
    businessType: number;
    
    /** 业务类型数组 */
    businessTypes?: number[];
    
    /** 请求方法 */
    method: string;
    
    /** 请求方式 */
    requestMethod: string;
    
    /** 操作类别（0其它 1后台用户 2手机端用户） */
    operatorType: number;
    
    /** 操作人员 */
    operName: string;
    
    /** 部门名称 */
    deptName: string;
    
    /** 请求url */
    operUrl: string;
    
    /** 操作地址 */
    operIp: string;
    
    /** 操作地点 */
    operLocation: string;
    
    /** 请求参数 */
    operParam: string;
    
    /** 返回参数 */
    jsonResult: string;
    
    /** 操作状态（0正常 1异常） */
    status: number;
    
    /** 错误消息 */
    errorMsg: string;
    
    /** 操作时间 */
    operTime: Date;
    
    /** 操作时间范围查询 */
    operTimeBetween?: string[];
    
    /** 搜索值 */
    searchValue?: string;
    
    /** 开始时间 */
    beginTime?: string;
    
    /** 结束时间 */
    endTime?: string;
  };

  /** 操作日志查询参数 */
  export type SysOperLogQuery = PageParams & {
    /** 操作模块 */
    title?: string;
    /** 操作分组 */
    operGroup?: string;
    /** 业务类型 */
    businessType?: number;
    /** 业务类型数组 */
    businessTypes?: number[];
    /** 请求方法 */
    method?: string;
    /** 请求方式 */
    requestMethod?: string;
    /** 操作类别 */
    operatorType?: number;
    /** 操作人员 */
    operName?: string;
    /** 部门名称 */
    deptName?: string;
    /** 操作地址 */
    operIp?: string;
    /** 操作状态 */
    status?: number;
    /** 操作时间范围 */
    operTimeBetween?: string[];
    /** 开始时间 */
    beginTime?: string;
    /** 结束时间 */
    endTime?: string;
  };
  
  // 创建操作日志实体初始值的工厂函数
  export function createOperLog(overrides: Partial<SysOperLog> = {}): SysOperLog {
    return {
      operId: '',
      title: '',
      operGroup: '',
      businessId: '',
      businessType: 0,
      method: '',
      requestMethod: '',
      operatorType: 0,
      operName: '',
      deptName: '',
      operUrl: '',
      operIp: '',
      operLocation: '',
      operParam: '',
      jsonResult: '',
      status: 0,
      errorMsg: '',
      operTime: new Date(),
      ...overrides
    };
  }
  
  // 创建查询参数初始值的工厂函数
  export function createOperLogQuery(overrides: Partial<SysOperLogQuery> = {}): SysOperLogQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      title: undefined,
      operGroup: undefined,
      businessType: undefined,
      method: undefined,
      requestMethod: undefined,
      operatorType: undefined,
      operName: undefined,
      deptName: undefined,
      operIp: undefined,
      status: undefined,
      beginTime: undefined,
      endTime: undefined,
	  operTimeBetween: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询操作日志列表
 * @param query 查询参数
 * @returns 操作日志分页列表
 */
export const listOperLog = (query: SystemOperLogApiModel.SysOperLogQuery) => {
  return requestClient.get<PageResult<SystemOperLogApiModel.SysOperLog>>('/monitor/operlog/list', {
    params: query
  });
};

/**
 * 删除操作日志
 * @param operId 操作日志ID
 * @returns 操作结果
 */
export const delOperLog = (operId: string) => {
  return requestClient.delete(`/monitor/operlog/${operId}`);
};

/**
 * 清空操作日志
 * @param data 清空条件
 * @returns 操作结果
 */
export const cleanOperLog = (data?: any) => {
  return requestClient.delete('/monitor/operlog/clean', {
    data
  });
};

/**
 * 导出操作日志
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportOperLog = (query: SystemOperLogApiModel.SysOperLogQuery) => {
  return downloadClient.get('/monitor/operlog/export', {
    params: query,
    responseType: 'blob'
  });
};