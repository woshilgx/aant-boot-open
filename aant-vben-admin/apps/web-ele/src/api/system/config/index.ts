import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SystemConfigApiModel {
  /** 参数配置实体 */
  export type SysConfig = {
    /** 参数主键 */
    configId: string;
    
    /** 参数名称 */
    configName: string;
    
    /** 参数键名 */
    configKey: string;
    
    /** 参数键值 */
    configValue: string;
    
    /** 配置类型（1单一值 2多值） */
    configType: string;
    
    /** 备注 */
    remark?: string;
    
    createBy?: string;      /** 创建人 */
    createTime?: Date;      /** 创建时间 */
    updateBy?: string;      /** 更新人 */
    updateTime?: Date;      /** 更新时间 */
  };

  /** 参数配置查询参数 */
  export type SysConfigQuery = PageParams & {
    /** 参数名称 */
    configName?: string;
    /** 参数键名 */
    configKey?: string;
    /** 配置类型 */
    configType?: string;
  };
  
  // 创建模型初始值的工厂函数
  export function createConfig(overrides: Partial<SysConfig> = {}): SysConfig {
    return {
      configId: '',
      configName: '',
      configKey: '',
      configValue: '',
      configType: '1', // 默认单一值
      remark: '',
      createBy: '',
      createTime: undefined,
      updateBy: '',
      updateTime: undefined,
      ...overrides
    };
  }
  
  // 创建查询参数初始值的工厂函数
  export function createConfigQuery(overrides: Partial<SysConfigQuery> = {}): SysConfigQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      configName: undefined,
      configKey: undefined,
      configType: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询参数配置列表
 * @param query 查询参数
 * @returns 参数配置分页列表
 */
export const pageConfig = (query: SystemConfigApiModel.SysConfigQuery) => {
  return requestClient.get<PageResult<SystemConfigApiModel.SysConfig>>('/system/config/page', {
    params: query
  });
};

/**
 * 查询参数配置详情
 * @param configId 参数ID
 * @returns 参数配置详情
 */
export const getConfig = (configId: string) => {
  return requestClient.get<SystemConfigApiModel.SysConfig>(`/system/config/${configId}`);
};

/**
 * 新增参数配置
 * @param data 参数配置数据
 * @returns 操作结果
 */
export const addConfig = (data: SystemConfigApiModel.SysConfig) => {
  return requestClient.post('/system/config/add', data);
};

/**
 * 修改参数配置
 * @param data 参数配置数据
 * @returns 操作结果
 */
export const updateConfig = (data: SystemConfigApiModel.SysConfig) => {
  return requestClient.post('/system/config/edit', data);
};

/**
 * 删除参数配置
 * @param configId 参数ID
 * @returns 操作结果
 */
export const delConfig = (configIds: string) => {
  return requestClient.post(`/system/config/${configIds}`);
};

/**
 * 根据参数键名查询参数值
 * @param configKey 参数键名
 * @returns 参数值
 */
export const getConfigKey = (configKey: string) => {
  return requestClient.get<string>(`/system/config/configKey/${configKey}`);
};

/**
 * 导出参数配置数据
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportConfig = (query: SystemConfigApiModel.SysConfigQuery) => {
  return downloadClient.get('/system/config/export', {
    params: query,
    responseType: 'blob'
  });
};