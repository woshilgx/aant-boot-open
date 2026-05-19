import { requestClient } from '#/api/request';

export namespace OssSettingApiModel {
  /** 设置项输入类型枚举 */
  export enum InputType {
    INPUT = 'INPUT',
    INPUT_NUMBER = 'INPUT_NUMBER',
    RADIO = 'RADIO',
    CHECK_BOX = 'CHECK_BOX',
    SELECT = 'SELECT',
    SWITCH = 'SWITCH',
    TEXT_AREA = 'TEXT_AREA',
    UPLOAD = 'UPLOAD',
    FILE = 'FILE',
    FILE1 = 'FILE1',
    IMAGE = 'IMAGE',
    RICH_TEXT = 'RICH_TEXT',
    JSON = 'JSON',
    DICT = 'DICT',
    TIME_RANGE = 'TIME_RANGE',
    DEPT = 'DEPT',
    ROLE_SINGLE = 'ROLE_SINGLE',
    ROLE_MULT = 'ROLE_MULT'
  }

  /** 设置项选项 */
  export type SettingOption = {
    label: string;
    key: string;
  };

  /** 设置项实体 */
  export type SettingItem = {
    /** 主键ID */
    id?: string;
    
    /** 设置名称 */
    settingName: string;
    
    /** 设置类型 */
    settingType: string;
    
    /** 设置键 */
    settingKey: string;
    
    /** 设置值 */
    settingValue: string;
    
    /** 输入类型 */
    inputType: InputType;
    
    /** 选项列表（用于 SELECT, RADIO, CHECK_BOX 等类型） */
    options?: SettingOption[];
    
    /** 分组名称 */
    groupName?: string;
    
    /** 组件名称 */
    componentName?: string;
    
    /** JSON 项类名 */
    jsonItemClass?: string;
    
    /** 描述 */
    desc?: string;
    
    /** 字典类型（当 inputType 为 DICT 时使用） */
    dictType?: string;
    
    /** 备注 */
    remark?: string;
    
    /** 创建时间 */
    createTime?: string;
    
    /** 更新时间 */
    updateTime?: string;
    
    /** 其他可能的字段 */
    [key: string]: any;
  };

  /** 设置保存参数 */
  export type SaveSettingParams = SettingItem[];
  
  /** 设置查询响应 */
  export type SettingResponse = {
    code: number;
    msg: string;
    data: SettingItem[];
  };
  
  /** 分组的设置项 */
  export type GroupedSettings = {
    [groupName: string]: SettingItem[];
  };
  
  // 创建设置项初始值的工厂函数
  export function createSettingItem(overrides: Partial<SettingItem> = {}): SettingItem {
    return {
      settingName: '',
      settingType: '',
      settingKey: '',
      settingValue: '',
      inputType: InputType.INPUT,
      options: undefined,
      groupName: undefined,
      componentName: undefined,
      jsonItemClass: undefined,
      desc: undefined,
      dictType: undefined,
      remark: undefined,
      ...overrides
    };
  }
  
  // 将设置项按分组整理
  export function groupSettingsByGroupName(settings: SettingItem[]): GroupedSettings {
    const grouped: GroupedSettings = {};
    
    settings.forEach(setting => {
      const group = setting.groupName || '未分组';
      if (!grouped[group]) {
        grouped[group] = [];
      }
      grouped[group].push(setting);
    });
    
    return grouped;
  }
  
  // 根据 inputType 判断是否需要选项
  export function requiresOptions(inputType: InputType): boolean {
    return [
      InputType.SELECT,
      InputType.RADIO,
      InputType.CHECK_BOX,
      InputType.DICT
    ].includes(inputType);
  }
  
  // 根据 inputType 判断是否是文件/图片类型
  export function isFileType(inputType: InputType): boolean {
    return [
      InputType.FILE,
      InputType.FILE1,
      InputType.IMAGE,
      InputType.UPLOAD
    ].includes(inputType);
  }
  
  // 根据 inputType 判断是否是 JSON 类型
  export function isJsonType(inputType: InputType): boolean {
    return inputType === InputType.JSON;
  }
  
  // 根据 inputType 判断是否是富文本类型
  export function isRichTextType(inputType: InputType): boolean {
    return inputType === InputType.RICH_TEXT;
  }
  
  // 根据 inputType 判断是否需要特殊组件
  export function requiresSpecialComponent(inputType: InputType): boolean {
    return [
      InputType.DEPT,
      InputType.ROLE_SINGLE,
      InputType.ROLE_MULT,
      InputType.TIME_RANGE
    ].includes(inputType);
  }
}

// ================ API 方法 ================ //

/**
 * 获取 OSS 设置
 * @returns 设置项列表
 */
export const getSetting = () => {
  return requestClient.get<OssSettingApiModel.SettingItem[]>('/oss/setting');
};

/**
 * 保存 OSS 设置
 * @param data 设置数据
 * @returns 操作结果
 */
export const saveSetting = (data: OssSettingApiModel.SaveSettingParams) => {
  return requestClient.post<{ code: number; msg: string; data?: any }>('/oss/setting/save', data);
};
