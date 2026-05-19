
/**
 * 通用分页参数
 */
export interface PageParams {
  pageNum?: number; // 当前页码
  pageSize?: number; // 每页大小
  orderByColumn?: string; // 排序字段
  isAscDesc?: string; // 排序方向 (asc/desc)
}

/**
 * 通用分页响应结果
 */
export interface PageResult<T> {
  rows: T[]; // 数据列表
  total: number; // 总记录数
  pageNum: number; // 当前页码
  pageSize: number; // 每页大小
}
