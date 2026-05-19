import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace DemoResumeApiModel {
  /** 个人简历管理实体 */
export type DemoResume = {
        /** 唯一标识 */
        id: string;
        /** 头像 */
        profilePhoto: string;
        /** 姓名 */
        name: string;
        /** 性别 */
        sex: string;
        /** 民族 */
        nation: string;
        /** 现在区域 */
        addressCode: string;
        /** 详细地址 */
        detailAddress: string;
        /** 所在位置 */
        mapPoint: string;
        /** 离职时间 */
        leaveTime: string;
        /** 期待薪水 */
        salary: number;
        /** 技能 */
        skill: string;
        /** 个人简介 */
        synopsis: string;
        /** 作品 */
        production: string;
        /** 创建人 */
        createBy: string;
        /** 创建时间 */
        createTime: string;
        /** 更新人 */
        updateBy: string;
        /** 更新时间 */
        updateTime: string;
        /** 备注 */
        remark: string
};

  /** 个人简历管理查询参数 */
export type DemoResumeQuery = PageParams & {
        /** 姓名 */
        name?: string;

        /** 性别 */
        sex?: string;

};

  // 创建模型初始值的工厂函数
  export function createResume(overrides: Partial<DemoResume> = {}): DemoResume {
    return {
        id: '',
        profilePhoto: '',
        name: '',
        sex: '',
        nation: '',
        addressCode: '',
        detailAddress: '',
        mapPoint: '',
        leaveTime: '',
        salary: 0,
        skill: '',
        synopsis: '',
        production: '',
        createBy: '',
        createTime: '',
        updateBy: '',
        updateTime: '',
        remark: '',
        ...overrides
  };
  }

  // 创建查询参数初始值的工厂函数
  export function createResumeQuery(overrides: Partial<DemoResumeQuery> = {}): ResumeQuery {
    return {
        pageNum: 1,
        pageSize: 10,
        name: undefined,
        sex: undefined,
        ...overrides
  };
  }
}

// ================ API 方法 ================ //

/**
 * 查询个人简历管理列表
 * @param query 查询参数
 * @returns 个人简历管理分页列表
 */
export const pageResume = (query: DemoResumeApiModel.DemoResumeQuery) => {
  return requestClient.get<PageResult<DemoResumeApiModel.DemoResume>>('/demo/resume/page', {
    params: query
  });
};

/**
 * 查询个人简历管理详情
 * @param id 个人简历管理ID
 * @returns 个人简历管理详情
 */
export const getResume = (id: string) => {
  return requestClient.get<DemoResumeApiModel.DemoResume>('/demo/resume/detail', {
    params: { id: id }
  });
};

/**
 * 新增个人简历管理
 * @param data 个人简历管理数据
 * @returns 操作结果
 */
export const addResume = (data: DemoResumeApiModel.DemoResume) => {
  return requestClient.post('/demo/resume/add', data);
};

/**
 * 修改个人简历管理
 * @param data 个人简历管理数据
 * @returns 操作结果
 */
export const updateResume = (data: DemoResumeApiModel.DemoResume) => {
  return requestClient.post('/demo/resume/edit', data);
};

/**
 * 删除个人简历管理
 * @param id 个人简历管理ID
 * @returns 操作结果
 */
export const delResume = (ids: string) => {
  return requestClient.post('/demo/resume/delete', {
    ids: ids
  });
};

/**
 * 导出个人简历管理数据
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportResume = (query: DemoResumeApiModel.DemoResumeQuery) => {
  return downloadClient.get('/demo/resume/export', {
    params: query,
    responseType: 'blob' // 指定响应类型为二进制文件
  });
};