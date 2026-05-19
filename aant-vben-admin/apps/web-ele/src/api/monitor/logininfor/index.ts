// logininfor.ts
import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SystemLogininforApiModel {
  /** 登录日志实体 */
  export type SysLogininfor = {
    /** ID */
    infoId: string;
    
    /** 用户账号 */
    userName: string;
    
    /** 登录状态 0成功 1失败 */
    status: string;
    
    /** 登录IP地址 */
    ipaddr: string;
    
    /** 登录地点 */
    loginLocation: string;
    
    /** 浏览器类型 */
    browser: string;
    
    /** 操作系统 */
    os: string;
    
    /** 提示消息 */
    msg: string;
    
    /** 访问时间 */
    loginTime: Date;
    
    /** 删除标志（0代表存在 1代表删除） */
    delFlag: string;
    
    /** 开始时间（查询条件） */
    beginTime?: string;
    
    /** 结束时间（查询条件） */
    endTime?: string;
    
    /** 是否开启默认字段填充 */
    openFill?: boolean;
  };

  /** 登录日志查询参数 */
  export type SysLogininforQuery = PageParams & {
    /** 用户账号 */
    userName?: string;
    /** 登录状态 */
    status?: string;
    /** 登录IP地址 */
    ipaddr?: string;
    /** 登录地点 */
    loginLocation?: string;
    /** 开始时间 */
    beginTime?: string;
    /** 结束时间 */
    endTime?: string;
	/** 访问时间 */
	loginTimeBetween?: string[];
  };
  
  // 创建登录日志实体初始值的工厂函数
  export function createLogininfor(overrides: Partial<SysLogininfor> = {}): SysLogininfor {
    return {
      infoId: '',
      userName: '',
      status: '',
      ipaddr: '',
      loginLocation: '',
      browser: '',
      os: '',
      msg: '',
      loginTime: new Date(),
      delFlag: '0',
      beginTime: undefined,
      endTime: undefined,
      openFill: true,
      ...overrides
    };
  }
  
  // 创建查询参数初始值的工厂函数
  export function createLogininforQuery(overrides: Partial<SysLogininforQuery> = {}): SysLogininforQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      userName: undefined,
      status: undefined,
      ipaddr: undefined,
      loginLocation: undefined,
      beginTime: undefined,
      endTime: undefined,
	  loginTimeBetween: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询登录日志列表
 * @param query 查询参数
 * @returns 登录日志分页列表
 */
export const listLogininfor = (query: SystemLogininforApiModel.SysLogininforQuery) => {
  return requestClient.get<PageResult<SystemLogininforApiModel.SysLogininfor>>('/monitor/logininfor/list', {
    params: query
  });
};

/**
 * 删除登录日志
 * @param infoId 登录日志ID
 * @returns 操作结果
 */
export const delLogininfor = (infoId: string) => {
  return requestClient.delete(`/monitor/logininfor/${infoId}`);
};

/**
 * 清空登录日志
 * @returns 操作结果
 */
export const cleanLogininfor = () => {
  return requestClient.delete('/monitor/logininfor/clean');
};

/**
 * 导出登录日志
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportLogininfor = (query: SystemLogininforApiModel.SysLogininforQuery) => {
  return downloadClient.get('/monitor/logininfor/export', {
    params: query,
    responseType: 'blob'
  });
};