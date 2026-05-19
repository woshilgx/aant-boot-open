import { requestClient,downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';
import type { SystemDeptApiModel } from '#/api/system/dept';

export namespace SystemUserApiModel {
  /** 用户实体类型 */
  export interface SysUser {
    /** 用户ID */
    userId: string;
    /** 部门ID */
    deptId?: string;
	/** 部门名称 */
	dept?: SystemDeptApiModel.SysDept;
    /** 用户账号 */
    userName: string;
    /** 用户昵称 */
    nickName?: string;
    /** 用户邮箱 */
    email?: string;
    /** 手机号码 */
    phonenumber?: string;
    /** 用户性别（0男 1女 ） */
    sex?: string;
    /** 用户头像 */
    avatar?: string;
    /** 密码过期时间 */
    passwordTimeout?: Date;
    /** 用户类型（00系统用户 01客户关联用户） */
    userType?: string;
    /** 帐号状态（0正常 1停用） */
    status?: string;
    /** 最后登陆IP */
    loginIp?: string;
    /** 最后登陆时间 */
    loginDate?: Date;
    /** 忙碌状态 */
    isBusy?: string;
	/** 确认密码 */
	confirmPassword?: string;
	/** 备注 */
	remark?: string;
	/** 角色ID数组 */
	roleIds?: string[];
	/** 岗位ID数组 */
	postIds?: string[];
	/** 主管ID */
	masterId?: string;
  }

  /** 用户查询参数类型 */
  export interface SysUserQuery extends PageParams {
    /** 用户账号 */
    userName?: string;
    /** 手机号码 */
    phonenumber?: string;
    /** 用户状态（0正常 1停用） */
    status?: string;
    /** 部门ID */
    deptId?: string;
    /** 用户ID列表（逗号分隔，用于批量查询用户详情） */
    userIds?: string;
  }

  /** 密码重置参数类型 */
  export interface ResetPwdParams {
    userId: string;
    password: string;
  }

  /** 状态修改参数类型 */
  export interface ChangeStatusParams {
    userId: string;
    status: string;
  }

  /** 密码修改参数类型 */
  export interface UpdatePwdParams {
    oldPassword: string;
    newPassword: string;
  }

  /** 批量设置忙碌状态参数 */
  export interface BatchBusyParams {
    userIds: string[];
    isBusy: string;
  }

  /** 创建默认用户对象 */
  export function createUser(overrides: Partial<SysUser> = {}): SysUser {
    return {
		userId: '',
		userName: '',
		nickName: '',
		deptId: '',
		status: '0',
		sex:'0',
		email: '',
		phonenumber: '',
		passwordTimeout: undefined,
		roleIds: [],
		postIds: [],
		confirmPassword: '',
		remark: '',
		...overrides,
    };
  }

  /** 创建默认查询参数 */
  export function createUserQuery(overrides: Partial<SysUserQuery> = {}): SysUserQuery {
    return {
		pageNum: 1,
		pageSize: 10,
		userName: '',
		...overrides,
    };
  }
}

// ==================== API 方法 =================== //

/**
 * 查询用户列表
 * @param query 查询参数
 */
export function listUser(query: SystemUserApiModel.SysUserQuery) {
  return requestClient.get<PageResult<SystemUserApiModel.SysUser>>('/system/user/list', {
    params: query,
  });
}

/**
 * 弹框选择用户 （列表查询）
 * @param query 查询参数
 */
export function selectUsers(query: SystemUserApiModel.SysUserQuery) {
  return requestClient.get<PageResult<SystemUserApiModel.SysUser>>('/system/user/selectUsers', {
    params: query,
  });
}

/**
 * 查询用户详情
 * @param userId 用户ID
 */
export function getUser(userId: string) {
  return requestClient.get<SystemUserApiModel.SysUser>(`/system/user/${userId}`);
}

/**
 * 新增用户
 * @param data 用户数据
 */
export function addUser(data: SystemUserApiModel.SysUser) {
  return requestClient.post('/system/user', data);
}

/**
 * 修改用户
 * @param data 用户数据
 */
export function updateUser(data: SystemUserApiModel.SysUser) {
  return requestClient.post('/system/user', data);
}

/**
 * 删除用户
 * @param userId 用户ID
 */
export function delUser(userId: string) {
  return requestClient.delete(`/system/user/${userId}`);
}


/**
 * 重置用户密码
 * @param data 密码重置参数
 */
export function resetUserPwd(data: SystemUserApiModel.ResetPwdParams) {
  return requestClient.post('/system/user/resetPwd', data);
}

/**
 * 修改用户状态
 * @param data 状态参数
 */
export function changeUserStatus(data: SystemUserApiModel.ChangeStatusParams) {
  return requestClient.post('/system/user/changeStatus', data);
}

/**
 * 获取当前用户信息
 */
export function getUserProfile() {
  return requestClient.get<SystemUserApiModel.SysUser>('/system/user/profile');
}

/**
 * 修改当前用户信息
 * @param data 用户数据
 */
export function updateUserProfile(data: SystemUserApiModel.SysUser) {
  return requestClient.post('/system/user/profile', data);
}

/**
 * 修改当前用户密码
 * @param data 密码参数
 */
export function updateUserPwd(data: SystemUserApiModel.UpdatePwdParams) {
  return requestClient.post('/system/user/profile/updatePwd', data);
}

/**
 * 密码过期时修改密码（需要验证码）
 * @param data 密码参数
 */
export function updateExpiredPassword(data: {
  username: string;
  oldPassword: string;
  newPassword: string;
  confirmPassword: string;
  code: string;
  uuid: string;
}) {
  return requestClient.post('/system/user/profile/password/expired', {
    ...data,
    scenario: 'PASSWORD_EXPIRED'  // 场景标识，防止接口滥用
  });
}

/**
 * 上传用户头像
 * @param data 头像文件数据
 */
export function uploadAvatar(data: FormData) {
  return requestClient.post('/system/user/profile/avatar', data, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
}


/**
 * 设置忙碌状态
 * @param val 状态值
 */
export function setIsBusy(val: string) {
  return requestClient.post(`/system/user/busy/set/${val}`);
}

/**
 * 批量设置忙碌状态
 * @param data 用户ID集合和状态
 */
export function setIsBusys(data: SystemUserApiModel.BatchBusyParams) {
  return requestClient.post('/system/user/busy/set/batch/ids', data);
}

/**
 * 获取忙碌状态
 */
export function getIsBusy() {
  return requestClient.get<string>('/system/user/busy/info');
}

/**
 * 获取密码过期时间
 */
export function getPasswordTimeout() {
  return requestClient.get<string>('/system/user/getPasswordTimeout');
}

/**
 * 导出用户数据
 * @param query 查询参数
 */
export function exportUser(query: SystemUserApiModel.SysUserQuery) {
  return downloadClient.get('/system/user/export', {
    params: query,
    responseType: 'blob', // 二进制文件流
  });
}

/**
 * 下载用户导入模板
 */
export function importTemplate() {
  return requestClient.get('/system/user/importTemplate', {
    responseType: 'blob', // 二进制文件流
  });
}