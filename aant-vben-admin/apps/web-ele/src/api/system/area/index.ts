import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SysAreaApiModel {
  /** 区域实体 */
export type SysArea = {
        /** 编号 */
        id: string;
        /** 父级编号 */
        parentId: string;
        /** 所有父级编号 */
        parentIds: string;
        /** 名称 */
        name: string;
        /** 排序 */
        doSort: number;
        /** 区域编码 */
        code: string;
        /** 区域类型 */
        type: string;
        /** 创建者 */
        createBy: string;
        /** 创建时间 */
        createTime: string;
        /** 更新者 */
        updateBy: string;
        /** 更新时间 */
        updateTime: string;
        /** 备注信息 */
        remark: string;
        /** 删除标记 */
        delFlag: string;
};

  /** 区域查询参数 */
export type SysAreaQuery = PageParams & {
        /** 名称 */
        name?: string;

        /** 区域编码 */
        code?: string;

};

  // 创建模型初始值的工厂函数
  export function createArea(overrides: Partial<SysArea> = {}): SysArea {
    return {
        id: '',
        parentId: '',
        parentIds: '',
        name: '',
        doSort: 0,
        code: '',
        type: '',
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
  export function createAreaQuery(overrides: Partial<SysAreaQuery> = {}): AreaQuery {
    return {
        pageNum: 1,
        pageSize: 10,
        name: undefined,
        code: undefined,
        ...overrides
  };
  }
}

// ================ API 方法 ================ //

/**
 * 查询区域列表
 * @param query 查询参数
 * @returns 区域列表
 */
export const listArea = (query: SysAreaApiModel.SysAreaQuery) => {
    return requestClient.get<SysAreaApiModel.SysArea[]>('/system/area/list/all', {
        params: query
    });
};

/**
 * 查询区域详情
 * @param id 区域ID
 * @returns 区域详情
 */
export const getArea = (id: string) => {
  return requestClient.get<SysAreaApiModel.SysArea>('/system/area/detail', {
    params: { id: id }
  });
};

/**
 * 新增区域
 * @param data 区域数据
 * @returns 操作结果
 */
export const addArea = (data: SysAreaApiModel.SysArea) => {
  return requestClient.post('/system/area/add', data);
};

/**
 * 修改区域
 * @param data 区域数据
 * @returns 操作结果
 */
export const updateArea = (data: SysAreaApiModel.SysArea) => {
  return requestClient.post('/system/area/edit', data);
};

/**
 * 删除区域
 * @param id 区域ID
 * @returns 操作结果
 */
export const delArea = (ids: string) => {
  return requestClient.post('/system/area/delete', {
    ids: ids
  });
};

/**
 * 导出区域数据
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportArea = (query: SysAreaApiModel.SysAreaQuery) => {
  return downloadClient.get('/system/area/export', {
    params: query,
    responseType: 'blob' // 指定响应类型为二进制文件
  });
};