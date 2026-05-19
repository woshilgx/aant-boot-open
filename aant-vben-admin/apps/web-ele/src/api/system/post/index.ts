import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SystemPostApiModel {
  /** 岗位实体 */
  export type SysPost = {
    /** 岗位序号 */
    postId: string;
    
    /** 岗位编码 */
    postCode: string;
    
    /** 岗位名称 */
    postName: string;
    
    /** 岗位排序 */
    postSort: string;
    
    /** 状态（0正常 1停用） */
    status: string;
    
    /** 用户是否存在此岗位标识 默认不存在 */
    flag?: boolean;
    
    createBy?: string;      /** 创建人 */
    createTime?: Date;      /** 创建时间 */
    updateBy?: string;      /** 更新人 */
    updateTime?: Date;      /** 更新时间 */
    remark?: string;        /** 备注 */
  };

  /** 岗位查询参数 */
  export type SysPostQuery = PageParams & {
    /** 岗位编码 */
    postCode?: string;
    /** 岗位名称 */
    postName?: string;
    /** 状态（0正常 1停用） */
    status?: string;
  };
  
  // 创建模型初始值的工厂函数
  export function createPost(overrides: Partial<SysPost> = {}): SysPost {
	  return {
		postId: '',
		postCode: '',
		postName: '',
		postSort: '0',
		status: '0',
		flag: false,
		createBy: '',
		createTime: undefined,
		updateBy: '',
		updateTime: undefined,
		remark: '',
		...overrides
	  };
  }
  
  // 创建查询参数初始值的工厂函数
  export function createPostQuery(overrides: Partial<SysPostQuery> = {}): SysPostQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      postCode: undefined,
      postName: undefined,
      status: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询岗位列表
 * @param query 查询参数
 * @returns 岗位分页列表
 */
export const pagePost = (query: SystemPostApiModel.SysPostQuery) => {
  return requestClient.get<PageResult<SystemPostApiModel.SysPost>>('/system/post/page', {
    params: query
  });
};

/**
 * 查询岗位详情
 * @param postId 岗位ID
 * @returns 岗位详情
 */
export const getPost = (postId: string) => {
  return requestClient.get<SystemPostApiModel.SysPost>(`/system/post/${postId}`);
};

/**
 * 新增岗位
 * @param data 岗位数据
 * @returns 操作结果
 */
export const addPost = (data: SystemPostApiModel.SysPost) => {
  return requestClient.post('/system/post/add', data);
};

/**
 * 修改岗位
 * @param data 岗位数据
 * @returns 操作结果
 */
export const updatePost = (data: SystemPostApiModel.SysPost) => {
  return requestClient.post('/system/post/edit', data);
};

/**
 * 删除岗位
 * @param postId 岗位ID
 * @returns 操作结果
 */
export const delPost = (postIds: string) => {
  return requestClient.post(`/system/post/${postIds}`);
};

/**
 * 导出岗位数据
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportPost = (query: SystemPostApiModel.SysPostQuery) => {
  return downloadClient.get('/system/post/export', {
    params: query,
    responseType: 'blob' // 指定响应类型为二进制文件
  });
};