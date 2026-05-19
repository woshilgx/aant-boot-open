import type { RouteRecordStringComponent } from '@vben/types';

import { requestClient } from '#/api/request';

import type { Recordable } from '@vben/types';

export namespace SystemMenusApi {
	
	/** 菜单参数 */
	export interface SearchParams {
	  menuName?: string;
	}
	
	/** 菜单对象 */
	export interface SystemMenusVo {
	    menuId: string;          // 菜单ID
	    menuName: string;        // 菜单名称
	    parentId: string;        // 父菜单ID  					
	    menuType: 'M' | 'C' | 'F' | 'E' | 'L'; // 菜单类型 (M:目录 C:菜单 F:按钮 E:内嵌 L:外链)
	    icon: string;            // 菜单图标
	    path: string;            // 路由地址
	    component: string;       // 组件路径
	    perms: string;           // 权限标识
	    orderNum: string;        // 显示顺序
	    visible: '0' | '1';      // 菜单状态 (0隐藏 1显示)
	    isFrame: string;         // 是否为外链 (0是 1否)
	    createBy: string;        // 创建者
	    createTime: string;      // 创建时间
	    updateBy: string;        // 更新者
	    updateTime: string | null; // 更新时间
	    remark: string;          // 备注
	    children?: SystemMenusVo[];     // 子菜单
		/** 以下为vben对应需要的属性，更多属性playground/src/api/system/menu.ts 下查看 */
		/** 后端权限标识=perms */
		authCode: string;
		/** 路由名称 */
		name: string;
		  /** 固定在标签栏 */
		affixTab?: boolean;
		  /** 在标签栏固定的顺序 */
		affixTabOrder?: number;
		/** 额外的路由参数 */
		query?: Recordable<any>;
		/** 内嵌Iframe的URL */
		iframeSrc?: string;
		/** 是否缓存页面 */
		keepAlive?: boolean;
		/** 外链页面的URL */
		link?: string;
		/** 无需基础布局 */
		noBasicLayout?: boolean;
		/** 是否在新窗口打开 */
		openInNewWindow?: boolean;
		/** 徽标内容(当徽标类型为normal时有效) */
		badge?: string;
		/** 徽标类型 */
		badgeType?: 'dot' | 'normal'; // dot：点  normal：文字
		/** 徽标颜色 */
		badgeVariants?: 'default' | 'destructive'| 'primary' | 'success' | 'warning',
	}

 export function createDefaultMenu(): SystemMenusVo {
    return {};
  }
  
}

/**
 * 获取用户所有菜单
 */
export async function getAllMenusApi() {
  return requestClient.get<RouteRecordStringComponent[]>('/getRoutersByVben');
}

/**
 * 获取用户所有菜单
 */
export async function getSystemMenusList() {
  return requestClient.get<SystemMenusApi.SystemMenusVo[]>('/system/menu/list');
}

// 查询菜单详细
export async function getSystemMenu(menuId: string) {
  return requestClient.get<SystemMenusApi.SystemMenusVo[]>('/system/menu/' + menuId);
}

// 新增或者修改菜单
export async function updateSystemMenu(data: SystemMenusApi.SystemMenusVo) {
  return requestClient.post<SystemMenusApi.SystemMenusVo>('/system/menu', data);
}

// 删除菜单
export async function delMenu(menuId: string) {
  return requestClient.post('/system/menu/' + menuId);
}

// 查询菜单下拉树结构
export async function menuTreeselect() {
  return requestClient.get<SystemMenusApi.SystemMenusVo[]>('/system/menu/treeselect');
}

// 根据角色ID查询菜单下拉树结构
export async function roleMenuTreeselect(roleId: string) {
  return requestClient.get('/system/menu/roleMenuTreeselect/' + roleId);
}