import { requestClient, downloadClient } from '#/api/request';
import type { PageParams, PageResult } from '#/api/commonModel';

export namespace SystemNoticeApiModel {
  /** 公告通知实体 */
  export type SysNotice = {
    /** 公告ID */
    noticeId: string;

    /** 公告标题 */
    noticeTitle: string;

    /** 公告类型（1通知 2公告） */
    noticeType: string;

    /** 公告内容 */
    noticeContent: string;

    /** 公告状态（0正常 1关闭） */
    status: string;

    /** 发送类型（USER用户/ROLE角色/DEPT部门/ALL全员） */
    sendType?: string;

    /** 发送者ID */
    senderId?: string;

    /** 发送者名称 */
    senderName?: string;

    /** 发送时间 */
    sendTime?: Date;

    /** 是否已发送（0未发送 1已发送） */
    isSent?: string;

    /** 消息优先级（1普通 2重要 3紧急） */
    priority?: string;

    /** 过期时间 */
    expireTime?: Date;

    /** 接收者数量 */
    receiverCount?: number;

    /** 已读数量 */
    readCount?: number;

    /** 附件ID列表（逗号分隔） */
    attachmentIds?: string;

    /** 接收者ID列表（非数据库字段，用于接收前端数组） */
    receiverIds?: string[];

    /** 附件ID列表（非数据库字段，用于接收前端数组） */
    attachmentIdList?: string[];

    /** 阅读状态（非数据库字段，用于查询我的消息） */
    readStatus?: string;

    /** 接收用户列表（非数据库字段，用于返回前端） */
    receiverUsers?: any[];

    /** 接收角色列表（非数据库字段，用于返回前端） */
    receiverRoles?: any[];

    /** 接收部门列表（非数据库字段，用于返回前端） */
    receiverDepts?: any[];

    createBy?: string;      /** 创建人 */
    createTime?: Date;      /** 创建时间 */
    updateBy?: string;      /** 更新人 */
    updateTime?: Date;      /** 更新时间 */
    remark?: string;        /** 备注 */
  };

  /** 消息接收者实体（用于"我的消息"接口） */
  export type SysNoticeReceiver = {
    /** 接收者ID（关联表主键） */
    receiverId: string;

    /** 消息ID */
    noticeId: string;

    /** 接收者类型（USER用户/ROLE角色/DEPT部门） */
    receiverType?: string;

    /** 接收者ID（用户ID/角色ID/部门ID） */
    receiverIdRef?: string;

    /** 接收者名称 */
    receiverName?: string;

    /** 阅读状态（0未读 1已读） */
    readStatus?: string;

    /** 阅读时间 */
    readTime?: Date;

    /** 消息标题 */
    noticeTitle?: string;

    /** 消息内容 */
    noticeContent?: string;

    /** 发送时间 */
    sendTime?: Date;

    /** 发送者ID */
    senderId?: string;

    /** 发送者名称 */
    senderName?: string;

    /** 发送者头像 */
    senderAvatar?: string;

    /** 消息优先级（1普通 2重要 3紧急） */
    priority?: string;

    /** 过期时间 */
    expireTime?: Date;

    /** 附件ID列表（逗号分隔） */
    attachmentIds?: string;

    /** 附件ID列表（数组） */
    attachmentIdList?: string[];

    /** 创建时间 */
    createTime?: Date;

    /** 备注 */
    remark?: string;
  };

  /** 公告通知查询参数 */
  export type SysNoticeQuery = PageParams & {
    /** 公告标题 */
    noticeTitle?: string;
    /** 公告类型（1通知 2公告） */
    noticeType?: string;
    /** 状态（0正常 1关闭） */
    status?: string;
    /** 发送类型（USER用户/ROLE角色/DEPT部门/ALL全员） */
    sendType?: string;
    /** 发送者ID */
    senderId?: string;
    /** 发送者名称 */
    senderName?: string;
    /** 是否已发送（0未发送 1已发送） */
    isSent?: string;
    /** 优先级（1普通 2重要 3紧急） */
    priority?: string;
    /** 发送时间范围（格式：yyyy-MM-dd HH:mm:ss,yyyy-MM-dd HH:mm:ss） */
    sendTimeRange?: string;
  };

  // 创建模型初始值的工厂函数
  export function createNotice(overrides: Partial<SysNotice> = {}): SysNotice {
    return {
      noticeId: '',
      noticeTitle: '',
      noticeType: '1',
      noticeContent: '',
      status: '0',
      sendType: 'ALL',
      senderId: '',
      senderName: '',
      sendTime: undefined,
      isSent: '0',
      priority: '1',
      expireTime: undefined,
      receiverCount: 0,
      readCount: 0,
      attachmentIds: '',
      receiverIds: [],
      attachmentIdList: [],
      readStatus: undefined,
      createBy: '',
      createTime: undefined,
      updateBy: '',
      updateTime: undefined,
      remark: '',
      ...overrides
    };
  }

  // 创建查询参数初始值的工厂函数
  export function createNoticeQuery(overrides: Partial<SysNoticeQuery> = {}): SysNoticeQuery {
    return {
      pageNum: 1,
      pageSize: 10,
      noticeTitle: undefined,
      noticeType: undefined,
      status: undefined,
      sendType: undefined,
      senderId: undefined,
      senderName: undefined,
      isSent: undefined,
      priority: undefined,
      sendTimeRange: undefined,
      ...overrides
    };
  }
}

// ================ API 方法 ================ //

/**
 * 查询公告通知列表
 * @param query 查询参数
 * @returns 公告通知分页列表
 */
export const listNotice = (query: SystemNoticeApiModel.SysNoticeQuery) => {
  return requestClient.get<PageResult<SystemNoticeApiModel.SysNotice>>('/system/notice/list', {
    params: query
  });
};

/**
 * 查询公告通知详情
 * @param noticeId 公告ID
 * @returns 公告通知详情
 */
export const getNotice = (noticeId: string) => {
  return requestClient.get<SystemNoticeApiModel.SysNotice>(`/system/notice/${noticeId}`);
};

/**
 * 新增公告通知
 * @param data 公告通知数据
 * @returns 操作结果
 */
export const addNotice = (data: SystemNoticeApiModel.SysNotice) => {
  return requestClient.post('/system/notice/add', data);
};

/**
 * 修改公告通知
 * @param data 公告通知数据
 * @returns 操作结果
 */
export const updateNotice = (data: SystemNoticeApiModel.SysNotice) => {
  return requestClient.post('/system/notice/edit', data);
};

/**
 * 删除公告通知
 * @param noticeIds 公告ID（支持单个ID或ID数组）
 * @returns 操作结果
 */
export const delNotice = (noticeIds: string | string[]) => {
  const ids = Array.isArray(noticeIds) ? noticeIds : [noticeIds];
  return requestClient.post('/system/notice/delete', { ids: ids });
};

/**
 * 导出公告通知数据
 * @param query 查询参数
 * @returns 导出文件
 */
export const exportNotice = (query: SystemNoticeApiModel.SysNoticeQuery) => {
  return downloadClient.get('/system/notice/export', {
    params: query,
    responseType: 'blob'
  });
};

/**
 * 发送站内消息
 * @param data 公告通知数据
 * @returns 操作结果
 */
export const sendNotice = (data: SystemNoticeApiModel.SysNotice) => {
  return requestClient.post('/system/notice/send', data);
};

/**
 * 获取当前用户的未读消息数量
 * @returns 未读消息数量
 */
export const getUnreadCount = () => {
  return requestClient.get<number>('/system/notice/unreadCount');
};

/**
 * 获取当前用户的站内消息列表
 * @param query 查询参数
 * @returns 站内消息分页列表
 */
export const getMyMessages = (query: SystemNoticeApiModel.SysNoticeQuery) => {
  return requestClient.get<PageResult<SystemNoticeApiModel.SysNoticeReceiver>>('/system/notice/myMessages', {
    params: query
  });
};

/**
 * 获取当前用户的未读消息
 * @param query 查询参数
 * @returns 未读消息分页列表
 */
export const getMyUnreadMessages = (query: SystemNoticeApiModel.SysNoticeQuery) => {
  return requestClient.get<PageResult<SystemNoticeApiModel.SysNoticeReceiver>>('/system/notice/myUnreadMessages', {
    params: query
  });
};

/**
 * 标记消息为已读
 * @param receiverId 接收者ID
 * @returns 操作结果
 */
export const markAsRead = (receiverId: string) => {
  return requestClient.put(`/system/notice/markRead/${receiverId}`);
};

/**
 * 批量标记消息为已读
 * @param noticeIds 公告ID数组
 * @returns 操作结果
 */
export const batchMarkAsRead = (noticeIds: string[]) => {
  return requestClient.put('/system/notice/batchMarkRead', noticeIds);
};

/**
 * 标记所有消息为已读
 * @returns 操作结果
 */
export const markAllAsRead = () => {
  return requestClient.put('/system/notice/markAllRead');
};

/**
 * 删除用户的消息
 * @param receiverId 接收者ID
 * @returns 操作结果
 */
export const deleteMyMessage = (receiverId: string) => {
  return requestClient.delete(`/system/notice/deleteMyMessage/${receiverId}`);
};

/**
 * 批量删除用户的消息
 * @param receiverIds 接收者ID数组
 * @returns 操作结果
 */
export const deleteMyMessages = (receiverIds: string[]) => {
  return requestClient.delete(`/system/notice/myMessages/${receiverIds}`);
};

/**
 * 根据消息ID获取当前用户的接收者记录（包含receiverId）
 * @param noticeId 消息ID
 * @returns 接收者记录
 */
export const getMyMessageByNoticeId = (noticeId: string) => {
  return requestClient.get<SystemNoticeApiModel.SysNoticeReceiver>(`/system/notice/myMessage/${noticeId}`);
};
