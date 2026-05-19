import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SystemIpWarnApiModel {
  /** IP预警记录实体 */
  export type SysIpWarn = {
    /** 主键 */
    id: string;

    /** IP地址 */
    ipAddress: string;

    /** 触发时的请求次数 */
    requestCount: number;

    /** 预警类型：frequency/login_fail */
    warnType: string;

    /** 预警级别：low/medium/high */
    warnLevel: string;

    /** 预警时间 */
    warnTime: Date;

    /** 处理状态：0未处理 1已拉黑 2已忽略 3已过期 */
    handleStatus: string;

    /** 处理人 */
    handleBy: string;

    /** 处理时间 */
    handleTime: Date;

    /** 处理备注 */
    handleRemark: string;

    createBy?: string;      /** 创建人 */
    createTime?: Date;      /** 创建时间 */
    updateBy?: string;      /** 更新人 */
    updateTime?: Date;      /** 更新时间 */
    remark?: string;        /** 备注 */
  };

  /** IP预警记录查询参数 */
  export type SysIpWarnQuery = PageParams & {
    /** IP地址 */
    ipAddress?: string;
    /** 预警类型 */
    warnType?: string;
    /** 预警级别 */
    warnLevel?: string;
    /** 处理状态 */
    handleStatus?: string;
  };

  // 创建模型初始值的工厂函数
  export function createIpWarn(overrides: Partial<SysIpWarn> = {}): SysIpWarn {
    return {
      id: '',
      ipAddress: '',
      requestCount: 0,
      warnType: '',
      warnLevel: '',
      warnTime: undefined,
      handleStatus: '0',
      handleBy: '',
      handleTime: undefined,
      handleRemark: '',
      createBy: '',
      createTime: undefined,
      updateBy: '',
      updateTime: undefined,
      remark: '',
      ...overrides
    };
  }

  // 创建查询参数初始值的工厂函数
  export function createIpWarnQuery(overrides: Partial<SysIpWarnQuery> = {}): SysIpWarnQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      ipAddress: undefined,
      warnType: undefined,
      warnLevel: undefined,
      handleStatus: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询IP预警记录分页列表
 * @param query 查询参数
 * @returns IP预警记录分页列表
 */
export const listIpWarn = (query: SystemIpWarnApiModel.SysIpWarnQuery) => {
  return requestClient.get<PageResult<SystemIpWarnApiModel.SysIpWarn>>('/system/ipWarn/page', {
    params: query
  });
};

/**
 * 查询IP预警记录详情
 * @param id 预警记录ID
 * @returns 预警记录详情
 */
export const getIpWarn = (id: string) => {
  return requestClient.get<SystemIpWarnApiModel.SysIpWarn>('/system/ipWarn/detail', {
    params: { id }
  });
};

/**
 * 忽略预警
 * @param id 预警记录ID
 * @param remark 忽略备注
 * @returns 操作结果
 */
export const ignoreIpWarn = (id: string, remark: string) => {
  return requestClient.post('/system/ipWarn/ignore', { id, remark });
};

/**
 * 删除IP预警记录
 * @param ids 预警记录ID数组
 * @returns 操作结果
 */
export const delIpWarn = (ids: string[]) => {
  return requestClient.post('/system/ipWarn/delete', { ids });
};

/**
 * 导出IP预警记录数据
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportIpWarn = (query: SystemIpWarnApiModel.SysIpWarnQuery) => {
  return downloadClient.get('/system/ipWarn/export', {
    params: query,
    responseType: 'blob'
  });
};
