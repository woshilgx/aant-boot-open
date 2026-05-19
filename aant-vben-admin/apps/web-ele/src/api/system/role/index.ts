import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SystemRoleApiModel {

 /** 角色实体 */
  export type SysRole = {
    /** 角色ID */
    roleId: string;
    
    /** 角色名称 */
    roleName: string;
    
    /** 角色权限 */
    roleKey: string;
    
    /** 角色排序 */
    roleSort: number;
    
    /** 角色状态（0正常 1停用） */
    status: string;
    
    /** 删除标志（0代表存在 1代表删除） */
    delFlag: string;
    
    /** 用户是否存在此角色标识 默认不存在 */
    flag?: boolean;
    
    /** 菜单组 */
    menuIds?: string[];
    
    /** 部门组 */
    deptIds?: string[];
	
	createBy?: string;      /** 创建人 */
	createTime?: Date;      /** 创建时间 */
	updateBy?: string;      /** 更新人 */
	updateTime?: Date;      /** 更新时间 */
	remark?: string;        /** 备注 */
  };

  /** 角色查询参数 */
  export type SysRoleQuery = PageParams & {
    /** 角色名称 */
    roleName?: string;
    /** 角色权限 */
    roleKey?: string;
    /** 角色状态（0正常 1停用） */
    status?: string;
  };
  
    // 创建模型初始值的工厂函数
  export function createRole(overrides: Partial<SysRole> = {}): SysRole {
      return {
        roleId: "",
        roleName: "",
        roleKey: "",
        roleSort: 0,
        status: '0',
        menuIds: [],
        deptIds: [],
        remark: "",
        ...overrides
      };
    }
  
    // 创建查询参数初始值的工厂函数
  export function createRoleQuery(overrides: Partial<SysRoleQuery> = {}): SysRoleQuery {
      return {
        pageNum: 1,
        pageSize: 10,
        roleName: undefined,
        roleKey: undefined,
        status: undefined,
        ...overrides
      };
  }
}

  // ================ API 方法 ================ //

  /**
   * 查询角色列表
   * @param query 查询参数
   * @returns 角色分页列表
   */
  export const listRole = (query: SystemRoleApiModel.SysRoleQuery) => {
    return requestClient.get<PageResult<SystemRoleApiModel.SysRole>>('/system/role/list', {
      params: query
    });
  };

  /**
   * 查询角色详情
   * @param roleId 角色ID
   * @returns 角色详情
   */
  export const getRole = (roleId: string) => {
    return requestClient.get<SystemRoleApiModel.SysRole>(`/system/role/${roleId}`);
  };

  /**
   * 新增角色
   * @param data 角色数据
   * @returns 操作结果
   */
  export const addRole = (data: SystemRoleApiModel.SysRole) => {
    return requestClient.post('/system/role', data);
  };

  /**
   * 修改角色
   * @param data 角色数据
   * @returns 操作结果
   */
  export const updateRole = (data: SystemRoleApiModel.SysRole) => {
    return requestClient.post('/system/role', data);
  };

  /**
   * 修改角色状态
   * @param roleId 角色ID
   * @param status 角色状态 (0正常 1停用)
   * @returns 操作结果
   */
  export const changeRoleStatus = (roleId: string, status: string) => {
    return requestClient.post('/system/role/changeStatus', {
      roleId,
      status
    });
  };

  /**
   * 删除角色
   * @param roleId 角色ID
   * @returns 操作结果
   */
  export const delRole = (roleId: string) => {
    return requestClient.post(`/system/role/${roleId}`);
  };

  /**
   * 导出角色数据
   * @param query 查询参数
   * @returns 导出文件
   */
  export const exportRole = (query: SystemRoleApiModel.SysRoleQuery) => {
    return downloadClient.get('/system/role/export', {
      params: query,
      responseType: 'blob' // 指定响应类型为二进制文件
    });
  };

