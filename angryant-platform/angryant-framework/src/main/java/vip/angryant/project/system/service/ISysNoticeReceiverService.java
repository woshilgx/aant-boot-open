package vip.angryant.project.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.angryant.project.system.entity.SysNoticeReceiver;

import java.util.List;

/**
 * 站内消息接收者关联表 服务层
 *
 * @author Claude
 * @date 2026-03-03
 */
public interface ISysNoticeReceiverService extends IService<SysNoticeReceiver> {
    /**
     * 查询站内消息接收者关联表
     *
     * @param receiverId 站内消息接收者关联表主键
     * @return 站内消息接收者关联表
     */
    public SysNoticeReceiver selectSysNoticeReceiverById(String receiverId);

    /**
     * 查询站内消息接收者关联表列表
     *
     * @param sysNoticeReceiver 站内消息接收者关联表
     * @return 站内消息接收者关联表集合
     */
    public List<SysNoticeReceiver> selectSysNoticeReceiverList(SysNoticeReceiver sysNoticeReceiver);

    /**
     * 新增站内消息接收者关联表
     *
     * @param sysNoticeReceiver 站内消息接收者关联表
     * @return 结果
     */
    public int insertSysNoticeReceiver(SysNoticeReceiver sysNoticeReceiver);

    /**
     * 修改站内消息接收者关联表
     *
     * @param sysNoticeReceiver 站内消息接收者关联表
     * @return 结果
     */
    public int updateSysNoticeReceiver(SysNoticeReceiver sysNoticeReceiver);

    /**
     * 批量删除站内消息接收者关联表
     *
     * @param receiverIds 需要删除的站内消息接收者关联表主键集合
     * @return 结果
     */
    public int deleteSysNoticeReceiverByIds(String[] receiverIds);

    /**
     * 删除站内消息接收者关联表信息
     *
     * @param receiverId 站内消息接收者关联表主键
     * @return 结果
     */
    public int deleteSysNoticeReceiverById(String receiverId);

    /**
     * 批量新增接收者
     *
     * @param receivers 接收者列表
     * @return 结果
     */
    public int batchInsertReceivers(List<SysNoticeReceiver> receivers);

    /**
     * 根据消息ID删除接收者
     *
     * @param noticeId 消息ID
     * @return 结果
     */
    public int deleteReceiversByNoticeId(String noticeId);

    /**
     * 查询用户的未读消息数量
     *
     * @param userId 用户ID
     * @return 未读消息数量
     */
    public int selectUnreadCountByUserId(String userId);

    /**
     * 标记消息为已读
     *
     * @param receiverId 接收者ID
     * @return 结果
     */
    public int markAsRead(String receiverId);

    /**
     * 批量标记消息为已读
     *
     * @param noticeIds 消息ID列表
     * @param userId 用户ID
     * @return 结果
     */
    public int batchMarkAsRead(String[] noticeIds, String userId);

    /**
     * 查询用户的消息列表
     *
     * @param userId 用户ID
     * @param readStatus 阅读状态（null-全部 0-未读 1-已读）
     * @return 消息接收者列表
     */
    public List<SysNoticeReceiver> selectUserNotices(String userId, String readStatus);

    /**
     * 删除用户的消息
     *
     * @param receiverId 接收者ID
     * @param userId 当前用户ID
     * @return 结果
     */
    public int deleteUserNotice(String receiverId, String userId);

    /**
     * 批量删除用户的消息
     *
     * @param receiverIds 接收者ID列表
     * @param userId 当前用户ID
     * @return 结果
     */
    public int batchDeleteUserNotices(String[] receiverIds, String userId);

    /**
     * 查询当前用户的消息列表（包含发送者和消息详情）
     *
     * @param receiver 查询条件
     * @return 消息列表
     */
    public List<SysNoticeReceiver> selectMyMessages(SysNoticeReceiver receiver);

    /**
     * 分页查询当前用户的消息列表（包含发送者和消息详情）
     *
     * @param page 分页对象
     * @param receiver 查询条件
     * @return 分页结果
     */
    public IPage<SysNoticeReceiver> selectMyMessagesPage(Page<SysNoticeReceiver> page, QueryWrapper<SysNoticeReceiver> queryWrapper);

    /**
     * 根据消息ID和用户ID查询接收者记录
     *
     * @param noticeId 消息ID
     * @param userId 用户ID
     * @return 接收者记录
     */
    public SysNoticeReceiver selectByNoticeIdAndUserId(String noticeId, String userId);
}
