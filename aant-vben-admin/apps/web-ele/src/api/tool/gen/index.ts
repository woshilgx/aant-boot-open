import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace GenTableApiModel {
  /** 生成表实体 */
  export type GenTable = {
    /** 编号 */
    tableId?: number;
    /** 表名称 */
    tableName: string;
    /** 表描述 */
    tableComment: string;
    /** 实体类名称(首字母大写) */
    className: string;
    /** 使用的模板（crud单表操作 tree树表操作） */
    tplCategory?: string;
    /** 生成包路径 */
    packageName: string;
    /** 生成模块名 */
    moduleName: string;
    /** 生成业务名 */
    businessName: string;
    /** 生成功能名 */
    functionName: string;
    /** 生成作者 */
    functionAuthor: string;
    /** 主键信息 */
    pkColumn?: GenTableColumn;
    /** 表列信息 */
    columns: GenTableColumn[];
    /** 其它生成选项 */
    options?: string;
    /** 树编码字段 */
    treeCode?: string;
    /** 树父编码字段 */
    treeParentCode?: string;
    /** 树名称字段 */
    treeName?: string;
    /** 生成模版 */
    genTem?: string;
    /** vue api 生成路径 */
    pageApiPath?: string;
    /** vue 页面 生成路径 */
    pageViewPath?: string;
    /** vue 页面 名称 */
    viewName?: string;
    /** 父菜单id */
    menuId?: string;
    /** 权限标识 */
    permi?: string;
	 /** 创建人 */
	createBy?: string; 
	/** 创建时间 */
	createTime?: Date;  
	/** 更新人 */
	updateBy?: string;
	/** 更新时间 */
	updateTime?: Date;
	/** 备注 */	
	remark?: string;        
  };

  /** 生成表列信息 */
  export type GenTableColumn = {
    /** 列ID */
    columnId?: number;
    /** 表ID */
    tableId?: number;
    /** 列名称 */
    columnName: string;
    /** 列描述 */
    columnComment: string;
    /** 列类型 */
    columnType: string;
    /** JAVA类型 */
    javaType: string;
    /** JAVA字段名 */
    javaField: string;
    /** 是否主键（1是） */
    isPk?: string;
    /** 是否自增（1是） */
    isIncrement?: string;
    /** 是否必填（1是） */
    isRequired?: string;
    /** 是否为插入字段（1是） */
    isInsert?: string;
    /** 是否编辑字段（1是） */
    isEdit?: string;
    /** 是否列表字段（1是） */
    isList?: string;
    /** 是否查询字段（1是） */
    isQuery?: string;
    /** 查询方式（EQ等于、NE不等于、GT大于、LT小于、LIKE模糊、BETWEEN范围） */
    queryType?: string;
    /** 显示类型（input文本框、textarea文本域、select下拉框、checkbox复选框、radio单选框、datetime日期控件） */
    htmlType?: string;
    /** 字典类型 */
    dictType?: string;
    /** 排序 */
    sort?: number;
	/** 字典类型 */
	rowType: string;
  };

  /** 生成表查询参数 */
  export type GenTableQuery = PageParams & {
    /** 表名称 */
    tableName?: string;
    /** 表描述 */
    tableComment?: string;
  };

  /** 数据库表查询参数 */
  export type DbTableQuery = PageParams & {
    /** 表名称 */
    tableName?: string;
    /** 表描述 */
    tableComment?: string;
  };

  /** 预览代码响应 */
  export type PreviewCode = {
    [key: string]: string;
  };

  // 创建生成表初始值的工厂函数
  export function createGenTable(overrides: Partial<GenTable> = {}): GenTable {
    return {
      tableName: '',
      tableComment: '',
      className: '',
      packageName: '',
      moduleName: '',
      businessName: '',
      functionName: '',
      functionAuthor: '',
      columns: [],
      ...overrides
    };
  }

  // 创建生成表查询参数初始值的工厂函数
  export function createGenTableQuery(overrides: Partial<GenTableQuery> = {}): GenTableQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      tableName: undefined,
      tableComment: undefined,
      ...overrides
    };
  }

  // 创建数据库表查询参数初始值的工厂函数
  export function createDbTableQuery(overrides: Partial<DbTableQuery> = {}): DbTableQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      tableName: undefined,
      tableComment: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询生成表列表
 * @param query 查询参数
 * @returns 生成表分页列表
 */
export const listTable = (query: GenTableApiModel.GenTableQuery) => {
  return requestClient.get<PageResult<GenTableApiModel.GenTable>>('/tool/genV2/genList', {
    params: query
  });
};

/**
 * 查询数据库表列表
 * @param query 查询参数
 * @returns 数据库表分页列表
 */
export const listDbTable = (query: GenTableApiModel.DbTableQuery) => {
  return requestClient.get<PageResult<GenTableApiModel.GenTable>>('/tool/genV2/db/list', {
    params: query
  });
};

/**
 * 查询生成表详情
 * @param tableId 表ID
 * @returns 生成表详情
 */
export const getGenTable = (tableId: number) => {
  return requestClient.get<GenTableApiModel.GenTable>(`/tool/genV2/${tableId}`);
};

/**
 * 修改生成表信息
 * @param data 生成表数据
 * @returns 操作结果
 */
export const updateGenTable = (data: GenTableApiModel.GenTable) => {
  return requestClient.put('/tool/genV2', data);
};

/**
 * 导入表
 * @param tableNames 表名称数组
 * @returns 操作结果
 */
export const importTable = (tableNames: string[]) => {
  const tablesParam = tableNames.join(',');
  return requestClient.post(`/tool/genV2/importTable?tables=${encodeURIComponent(tablesParam)}`);
}

/**
 * 预览生成代码
 * @param tableId 表ID
 * @returns 预览代码
 */
export const previewTable = (tableId: number) => {
  return requestClient.get<GenTableApiModel.PreviewCode>(`/tool/genV2/preview/${tableId}`);
};

/**
 * 删除生成表
 * @param tableId 表ID
 * @returns 操作结果
 */
export const delTable = (tableId: number) => {
  return requestClient.delete(`/tool/genV2/${tableId}`);
};

/**
 * 批量生成代码并下载
 * @param tables 表名称字符串，多个表用逗号分隔
 * @returns 下载的 ZIP 文件
 */
export const batchGenCode = (tables: string) => {
  return downloadClient.get(`/tool/genV2/batchGenCode`, {
    params: { tables },
    responseType: 'blob' 
  });
};