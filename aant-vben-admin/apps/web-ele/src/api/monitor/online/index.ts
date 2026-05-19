import { requestClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SystemOnlineApiModel {
  /** 在线用户实体 */
  export type SysUserOnline = {
    /** 会话编号 */
    tokenId: string;
    
    /** 部门名称 */
    deptName: string;
    
    /** 用户名称 */
    userName: string;
    
    /** 昵称 */
    nickName: string;
    
    /** 登录IP地址 */
    ipaddr: string;
    
    /** 登录地址 */
    loginLocation: string;
    
    /** 浏览器类型 */
    browser: string;
    
    /** 操作系统 */
    os: string;
    
    /** 登录时间 */
    loginTime: number;
  };

  /** 在线用户查询参数 */
  export type SysUserOnlineQuery = PageParams & {
    /** 登录地址 */
    ipaddr?: string;
    /** 用户名称 */
    userName?: string;
  };
  
  // 创建模型初始值的工厂函数
  export function createOnline(overrides: Partial<SysUserOnline> = {}): SysUserOnline {
    return {
      tokenId: '',
      deptName: '',
      userName: '',
      nickName: '',
      ipaddr: '',
      loginLocation: '',
      browser: '',
      os: '',
      loginTime: 0,
      ...overrides
    };
  }
  
  // 创建查询参数初始值的工厂函数
  export function createOnlineQuery(overrides: Partial<SysUserOnlineQuery> = {}): SysUserOnlineQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      ipaddr: undefined,
      userName: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询在线用户列表
 * @param query 查询参数
 * @returns 在线用户分页列表
 */
export const pageOnline = (query: SystemOnlineApiModel.SysUserOnlineQuery) => {
  return requestClient.get<PageResult<SystemOnlineApiModel.SysUserOnline>>('/monitor/online/list', {
    params: query
  });
};

/**
 * 强退用户
 * @param tokenId 会话ID
 * @returns 操作结果
 */
export const forceLogout = (tokenId: string) => {
  return requestClient.delete(`/monitor/online/${tokenId}`);
};