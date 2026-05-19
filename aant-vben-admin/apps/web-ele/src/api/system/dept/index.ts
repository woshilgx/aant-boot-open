import { requestClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SystemDeptApiModel {
  /** 部门实体 */
  export type SysDept = {
    /** 部门ID */
    deptId?: string;
    /** 部门编码 */
    deptCode?: string;
    /** 部门类型 */
    deptType?: string;
    /** 父部门ID */
    parentId?: string;
    /** 祖级列表 */
    ancestors?: string;
    /** 部门名称 */
    deptName: string;
    /** 显示顺序 */
    orderNum: string;
    /** 负责人 */
    leader?: string;
    /** 联系电话 */
    phone?: string;
    /** 节点深度 */
    deep?: number;
    /** 邮箱 */
    email?: string;
    /** 部门状态（0正常 1停用） */
    status?: string;
    /** 删除标志（0存在 2删除） */
    delFlag?: string;
  };

  /** 部门查询参数 */
  export type SysDeptQuery = PageParams & {
    deptName?: string;
    status?: string;
    parentId?: string;
  };

  /** 树形部门节点 */
  export type DeptTreeNode = {
    id: string;
    label: string;
    children: DeptTreeNode[];
  };

  /** 角色部门树选择结构 */
  export type RoleDeptTreeSelect = {
    checkedKeys: string[];
    depts: DeptTreeNode[];
  };

  // 创建模型初始值的工厂函数
  export function createDept(overrides: Partial<SysDept> = {}): SysDept {
    return {
      deptId: undefined,
      deptCode: undefined,
      deptType: undefined,
      parentId: undefined,
      ancestors: undefined,
      deptName: '',
      orderNum: '0',
      leader: undefined,
      phone: undefined,
      deep: undefined,
      email: undefined,
      status: '0',
      delFlag: '0',
      ...overrides,
    };
  }

  // 创建查询参数初始值的工厂函数
  export function createDeptQuery(overrides: Partial<SysDeptQuery> = {}): SysDeptQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      deptName: undefined,
      status: undefined,
      parentId: undefined,
      ...overrides,
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询部门列表
 * @param query 查询参数
 * @returns 部门分页列表
 */
export const listDept = (query: SystemDeptApiModel.SysDeptQuery) => {
  return requestClient.get<PageResult<SystemDeptApiModel.SysDept>>('/system/dept/list', {
    params: query,
  });
};

/**
 * 查询部门详情
 * @param deptId 部门ID
 * @returns 部门详情
 */
export const getDept = (deptId: string) => {
  return requestClient.get<SystemDeptApiModel.SysDept>(`/system/dept/${deptId}`);
};

/**
 * 查询部门下拉树结构
 * @returns 部门树结构
 */
export const treeselect = () => {
  return requestClient.get<SystemDeptApiModel.DeptTreeNode[]>('/system/dept/treeselect');
};

/**
 * 根据角色ID查询部门树结构
 * @param roleId 角色ID
 * @returns 角色关联的部门树结构
 */
export const roleDeptTreeselect = (roleId: string) => {
  return requestClient.get<SystemDeptApiModel.RoleDeptTreeSelect>(
    `/system/dept/roleDeptTreeselect/${roleId}`
  );
};

/**
 * 新增部门
 * @param data 部门数据
 * @returns 操作结果
 */
export const addDept = (data: SystemDeptApiModel.SysDept) => {
  return requestClient.post('/system/dept', data);
};

/**
 * 修改部门
 * @param data 部门数据
 * @returns 操作结果
 */
export const updateDept = (data: SystemDeptApiModel.SysDept) => {
  return requestClient.post('/system/dept', data);
};

/**
 * 删除部门
 * @param deptId 部门ID
 * @returns 操作结果
 */
export const delDept = (deptId: string) => {
  return requestClient.delete(`/system/dept/${deptId}`);
};

/**
 * 查询子部门列表
 * @param parentId 父部门ID
 * @returns 子部门列表
 */
export const children = (parentId: string) => {
  return requestClient.get<SystemDeptApiModel.SysDept[]>(`/system/dept/children/${parentId}`);
};