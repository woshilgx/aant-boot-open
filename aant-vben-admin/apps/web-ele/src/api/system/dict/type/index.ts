import { requestClient } from '#/api/request';

import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SystemApiModel {
  /** 字典类型(与后台实体名称一致) */
  export type SysDictType = {
    dictId: string;     /** 字典主键 */
    dictName: string;   /** 字典名称 */
    dictType: string;   /** 字典类型 */
    remark?: string;    /** 备注 */
    status?: string;    /** 状态 */
	isSys?: string;     /**是否系统字典（Y：是 N：否） */
	updateTime:Date;    /** 更新时间 */
    createTime?: Date;  /** 创建时间 */
    updateBy?: string;  /** 更新人 */
    createBy?: string;  /** 创建人 */
  };
  
  /** 字典类型查询参数 */
  export type SysDictTypeQuery = PageParams &{
    dictName?: string;  /** 字典名称 */
    dictType?: string;  /** 字典类型 */
    status?: string;    /** 状态 */
	isSys?: string;     /**是否系统字典（Y：是 N：否） */
  };
}

/**
 * 查询字典类型列表（分页）
 * @param params 查询参数
 */
export function getDictTypePage(params: SystemApiModel.SysDictTypeQuery) {    
    return requestClient.get<PageResult<SystemApiModel.SysDictType>>('/system/dict/type/list', { 
      params: params
    });
}

/**
 * 查询字典类型详细
 * @param dictId 字典ID
 */
export function getDictType(dictId: string) {
  return requestClient.get<SystemApiModel.SysDictType>(`/system/dict/type/${dictId}`);
}

/**
 * 新增字典类型
 * @param data 字典类型数据
 */
export function createDictType(data: SystemApiModel.SysDictType) {
  return requestClient.post('/system/dict/type', data);
}

/**
 * 修改字典类型
 * @param data 字典类型数据
 */
export function updateDictType(data: SystemApiModel.SysDictType) {
  return requestClient.post('/system/dict/type', data);
}

/**
 * 删除字典类型
 * @param dictIds 字典ID数组
 */
export function deleteDictType(dictIds: string[]) {
  return requestClient.post(`/system/dict/type/${dictIds.join(',')}`)
}

/**
 * 获取字典选择框列表
 */
export function getDictTypeOptions() {
  return requestClient.get<SystemApiModel.SysDictType[]>('/system/dict/type/optionselect');
}

/**
 * 导出字典类型
 * @param params 查询参数
 */
export function exportDictType(params: SystemApiModel.SysDictTypeQuery) {
  return requestClient.get('/system/dict/type/export', {
    params,
    responseType: 'blob' // 用于文件下载
  });
}