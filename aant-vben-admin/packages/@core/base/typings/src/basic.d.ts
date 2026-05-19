interface BasicOption {
  label: string;
  value: string;
}

type SelectOption = BasicOption;

type TabOption = BasicOption;

interface BasicUserInfo {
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

type ClassType = Array<object | string> | object | string;

export type { BasicOption, BasicUserInfo, ClassType, SelectOption, TabOption };
