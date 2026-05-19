import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SystemJobApiModel {
  /** 定时任务实体 */
  export type SysJob = {
    /** 任务ID */
    jobId: string;
    
    /** 任务名称 */
    jobName: string;
    
    /** 任务组名 */
    jobGroup: string;
    
    /** 调用目标字符串 */
    invokeTarget: string;
    
    /** cron执行表达式 */
    cronExpression: string;
    
    /** cron计划策略 */
    misfirePolicy: string;
    
    /** 是否并发执行（0允许 1禁止） */
    concurrent: string;
    
    /** 任务状态（0正常 1暂停） */
    status: string;
    
    /** 租户 */
    tenant?: string;
    
    /** 下次执行时间 */
    nextValidTime?: Date;
    
    createBy?: string;      /** 创建人 */
    createTime?: Date;      /** 创建时间 */
    updateBy?: string;      /** 更新人 */
    updateTime?: Date;      /** 更新时间 */
    remark?: string;        /** 备注 */
  };

  /** 定时任务查询参数 */
  export type SysJobQuery = PageParams & {
    /** 任务名称 */
    jobName?: string;
    /** 任务组名 */
    jobGroup?: string;
    /** 任务状态 */
    status?: string;
  };
  
  /** 任务状态修改参数 */
  export type ChangeJobStatusParams = {
    jobId: string;
    status: string;
  };
  
  /** 执行任务参数 */
  export type RunJobParams = {
    jobId: string;
    jobGroup: string;
  };
  
  // 创建模型初始值的工厂函数
  export function createJob(overrides: Partial<SysJob> = {}): SysJob {
    return {
      jobId: '',
      jobName: '',
      jobGroup: '',
      invokeTarget: '',
      cronExpression: '',
      misfirePolicy: '1',
      concurrent: '1',
      status: '0',
      createBy: '',
      createTime: undefined,
      updateBy: '',
      updateTime: undefined,
      remark: '',
      ...overrides
    };
  }
  
  // 创建查询参数初始值的工厂函数
  export function createJobQuery(overrides: Partial<SysJobQuery> = {}): SysJobQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      jobName: undefined,
      jobGroup: undefined,
      status: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询定时任务列表
 * @param query 查询参数
 * @returns 定时任务分页列表
 */
export const pageJob = (query: SystemJobApiModel.SysJobQuery) => {
  return requestClient.get<PageResult<SystemJobApiModel.SysJob>>('/monitor/job/list', {
    params: query
  });
};

/**
 * 查询定时任务详情
 * @param jobId 任务ID
 * @returns 任务详情
 */
export const getJob = (jobId: string) => {
  return requestClient.get<SystemJobApiModel.SysJob>(`/monitor/job/${jobId}`);
};

/**
 * 新增定时任务
 * @param data 任务数据
 * @returns 操作结果
 */
export const addJob = (data: SystemJobApiModel.SysJob) => {
  return requestClient.post('/monitor/job', data);
};

/**
 * 修改定时任务
 * @param data 任务数据
 * @returns 操作结果
 */
export const updateJob = (data: SystemJobApiModel.SysJob) => {
  return requestClient.put('/monitor/job', data);
};

/**
 * 删除定时任务
 * @param jobId 任务ID
 * @returns 操作结果
 */
export const delJob = (jobId: string) => {
  return requestClient.delete(`/monitor/job/${jobId}`);
};

/**
 * 导出定时任务数据
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportJob = (query: SystemJobApiModel.SysJobQuery) => {
  return downloadClient.get('/monitor/job/export', {
    params: query,
    responseType: 'blob'
  });
};

/**
 * 修改任务状态
 * @param data 状态修改参数
 * @returns 操作结果
 */
export const changeJobStatus = (data: SystemJobApiModel.ChangeJobStatusParams) => {
  return requestClient.put('/monitor/job/changeStatus', data);
};

/**
 * 立即执行一次任务
 * @param data 执行参数
 * @returns 操作结果
 */
export const runJob = (data: SystemJobApiModel.RunJobParams) => {
  return requestClient.put('/monitor/job/run', data);
};