import { acceptHMRUpdate, defineStore } from 'pinia';

interface BasicUserInfo {
  [key: string]: any;
  /**
   * 头像
   */
  avatar: string;
  /**
   * 用户昵称
   */
  nickName: string;
  /**
   * 用户角色
   */
  roles?: Role[];
  /**
   * 用户角色
   */
  dept?: Dept;
  /**
   * 用户id
   */
  userId: string;
  /**
   * 用户名
   */
  userName: string;
  /**
   * 部门id
   */
  deptId: string;
  /**
   * 邮箱
   */
  email: string;
  /**
   * 联系电话
   */
  phonenumber: string;
  /**
   * 操作权限
   */
  permissions:string[];
  /**
   * 性别
   */
  sex:number;
}

/**
 * 用户角色
 */
interface Role {
  id: string;   // 角色ID
  roleId: string;        // 角色名称
  roleKey: string;       // 
  roleName: string; // 
  remark: string;  // 
}

/**
* 用户部门
*/
interface Dept{
	deptId: string;//
	deptName: string;
	leader: string;
	parentId: string;
	parentName: string 			
}


interface AccessState {
  /**
   * 用户信息
   */
  userInfo: BasicUserInfo | null;
  /**
   * 用户角色
   */
  userRoles: Role[];
  /**
   * 用户部门
   */
  userDept: Dept | null;
}

/**
 * @zh_CN 用户信息相关
 */
export const useUserStore = defineStore('core-user', {
  actions: {
    setUserInfo(userInfo: Record<string, any> | null) {
 
	  //处理空值情况
	  if (!userInfo) {
		this.userInfo = null;
		this.setUserRoles([]);
		this.setUserDept(null);
		return;
	  }
	  
	  const { user, permissions } = userInfo;
	  //  设置用户信息
	  this.userInfo = user ? {
		...user,
		permissions: Array.isArray(permissions) ? permissions : []
	  } : null;
	  
      // 设置角色信息
      this.setUserRoles(user?.roles ?? []);
	  // 设置部门信息
	  this.setUserDept(user?.dept ?? null);
    },
    setUserRoles(roles: Role[]) {
      this.userRoles = roles;
    },
	setUserDept(userDept: Dept | null) {
	  this.userDept = userDept;
	},
	/**
	 * 更新用户头像
	 * @param avatarUrl 新的头像URL
	 */
	updateUserAvatar(avatarUrl: string) {
	  if (this.userInfo) {
		this.userInfo.avatar = avatarUrl;
	  }
	},  
	/**
	 * 更新用户信息（通用方法）
	 * @param userInfo 部分用户信息
	 */
	updateUserInfo(userInfo: Partial<BasicUserInfo>) {
	  if (this.userInfo) {
		Object.assign(this.userInfo, userInfo);
	  }
	},
  },
  state: (): AccessState => ({
    userInfo: null,
    userRoles: [],
	userDept: null
  }),
});

// 解决热更新问题
const hot = import.meta.hot;
if (hot) {
  hot.accept(acceptHMRUpdate(useUserStore, hot));
}
