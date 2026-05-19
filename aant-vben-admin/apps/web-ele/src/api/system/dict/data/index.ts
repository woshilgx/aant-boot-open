import { requestClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SystemApiModel {
  /** 字典数据 */
  export type SysDictData = {
    dictCode: string;       /** 字典编码 */
    dictSort?: number;      /** 字典排序 */
    dictLabel: string;      /** 字典标签 */
    dictValue: string;      /** 字典键值 */
    dictType: string;       /** 字典类型 */
    cssClass?: string;      /** 样式属性 */
    listClass?: string;     /** 表格字典样式 */
    isDefault?: string;     /** 是否默认（Y是 N否） */
    status?: string;        /** 状态（0正常 1停用） */
    createBy?: string;      /** 创建人 */
    createTime?: Date;      /** 创建时间 */
    updateBy?: string;      /** 更新人 */
    updateTime?: Date;      /** 更新时间 */
    remark?: string;        /** 备注 */
  };

  /** 字典数据查询参数 */
  export type SysDictDataQuery = PageParams & {
	dictCode: string;       /** 字典编码 */
    dictLabel?: string;     /** 字典标签 */
    dictType?: string;      /** 字典类型 */
    status?: string;        /** 状态 */
  };
}

/**
 * 分页查询字典数据列表
 * @param params 查询参数
 */
export function getDictDataPage(params: SystemApiModel.SysDictDataQuery) {
  return requestClient.get<PageResult<SystemApiModel.SysDictData>>('/system/dict/data/list', {
    params
  });
}

/**
 * 查询字典数据详情
 * @param dictCode 字典编码
 */
export function getDictData(dictCode: string) {
  return requestClient.get<SystemApiModel.SysDictData>(`/system/dict/data/${dictCode}`);
}

/**
 * 根据字典类型查询字典数据
 * @param dictType 字典类型
 */
export function getDictDataByType(dictType: string) {
  return requestClient.get<SystemApiModel.SysDictData[]>(`/system/dict/data/dictType/${dictType}`);
}

/**
 * 根据字典类型获取缓存字典
 * @param dictType 字典类型
 */
export function listDictByCache(dictType: string) {
  return requestClient.get<SystemApiModel.SysDictData[]>(`/system/dict/data/listDictByCache?dictType=${dictType}`);
}

/**
 * 新增字典数据
 * @param data 字典数据
 */
export function createDictData(data: SystemApiModel.SysDictData) {
  return requestClient.post('/system/dict/data', data);
}

/**
 * 修改字典数据
 * @param data 字典数据
 */
export function updateDictData(data: SystemApiModel.SysDictData) {
  return requestClient.post('/system/dict/data', data);
}

/**
 * 删除字典数据
 * @param dictCodes 字典编码数组
 */
export function deleteDictData(dictCodes: string[]) {
  return requestClient.post(`/system/dict/data/${dictCodes.join(',')}`);
}

/**
 * 导出字典数据
 * @param params 查询参数
 */
export function exportDictData(params: SystemApiModel.SysDictDataQuery) {
  return requestClient.get('/system/dict/data/export', {
    params,
    responseType: 'blob' // 文件下载
  });
}