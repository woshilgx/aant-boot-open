import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SystemJobLogApiModel {
  /** 定时任务调度日志实体 */
  export type SysJobLog = {
    /** 日志ID */
    jobLogId: string;
    /** 任务名称 */
    jobName: string;
    /** 任务组名 */
    jobGroup: string;
    /** 调用目标字符串 */
    invokeTarget: string;
    /** 日志信息 */
    jobMessage: string;
    /** 执行状态（0正常 1失败） */
    status: string;
    /** 异常信息 */
    exceptionInfo: string;
    /** 开始时间 */
    startTime?: Date;
    /** 停止时间 */
    stopTime?: Date;
    /** 创建极速 */
    createTime?: Date;
    /** 租户编码 */
    tenant?: string;
  };

  /** 任务日志查询参数 */
  export type SysJobLogQuery = PageParams & {
    /** 任务名称 */
    jobName?: string;
    /** 任务组名 */
    jobGroup?: string;
    /** 执行状态 */
    status?: string;
    /** 创建时间范围 */
    createBetween?: string[];
  };

  // 创建模型初始值的工厂函数
  export function createJobLog(overrides: Partial<SysJobLog> = {}): SysJobLog {
    return {
      jobLogId: '',
      jobName: '',
      jobGroup: '',
      invokeTarget: '',
      jobMessage: '',
      status: '',
      exceptionInfo: '',
      startTime: undefined,
      stopTime: undefined,
      createTime: undefined,
      tenant: '',
      ...overrides
    };
  }

  // 创建查询参数初始值的工厂函数
  export function createJobLogQuery(overrides: Partial<SysJobLogQuery> = {}): SysJobLogQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      jobName: undefined,
      jobGroup: undefined,
      status: undefined,
      createBetween: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询任务日志列表
 * @param query 查询参数
 * @returns 任务日志分页列表
 */
export const pageJobLog = (query: SystemJobLogApiModel.SysJobLogQuery) => {
  return requestClient.get<PageResult<SystemJobLogApiModel.SysJobLog>>('/monitor/jobLog/list', {
    params: query
  });
};

/**
 * 查询任务日志详情
 * @param jobLogId 任务日志ID
 * @returns 任务日志详情
 */
export const getJobLog = (jobLogId: string) => {
  return requestClient.get<SystemJobLogApiModel.SysJobLog>(`/monitor/jobLog/${jobLogId}`);
};

/**
 * 删除任务日志
 * @param jobLogIds 任务日志ID
 * @returns 操作结果
 */
export const delJobLog = (jobLogIds: string) => {
  return requestClient.delete(`/monitor/jobLog/${jobLogIds}`);
};

/**
 * 清空任务日志
 * @returns 操作结果
 */
export const cleanJobLog = () => {
  return requestClient.delete('/monitor/jobLog/clean');
};

/**
 * 导出任务日志数据
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportJobLog = (query: SystemJobLogApiModel.SysJobLogQuery) => {
  return downloadClient.get('/monitor/jobLog/export', {
    params: query,
    responseType: 'blob'
  });
};