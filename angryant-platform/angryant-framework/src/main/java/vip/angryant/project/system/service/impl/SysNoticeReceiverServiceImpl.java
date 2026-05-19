package vip.angryant.project.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.project.system.entity.SysNoticeReceiver;
import vip.angryant.project.system.mapper.SysNoticeReceiverMapper;
import vip.angryant.project.system.service.ISysNoticeReceiverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 站内消息接收者关联表 服务层实现
 *
 * @author Claude
 * @date 2026-03-03
 */
@Service
public class SysNoticeReceiverServiceImpl extends ServiceImpl<SysNoticeReceiverMapper, SysNoticeReceiver> implements ISysNoticeReceiverService {
    @Autowired
    private SysNoticeReceiverMapper receiverMapper;

    /**
     * 查询站内消息接收者关联表
     *
     * @param receiverId 站内消息接收者关联表主键
     * @return 站内消息接收者关联表
     */
    @Override
    public SysNoticeReceiver selectSysNoticeReceiverById(String receiverId) {
        return receiverMapper.selectSysNoticeReceiverById(receiverId);
    }

    /**
     * 查询站内消息接收者关联表列表
     *
     * @param sysNoticeReceiver 站内消息接收者关联表
     * @return 站内消息接收者关联表
     */
    @Override
    public List<SysNoticeReceiver> selectSysNoticeReceiverList(SysNoticeReceiver sysNoticeReceiver) {
        return receiverMapper.selectSysNoticeReceiverList(sysNoticeReceiver);
    }

    /**
     * 新增站内消息接收者关联表
     *
     * @param sysNoticeReceiver 站内消息接收者关联表
     * @return 结果
     */
    @Override
    public int insertSysNoticeReceiver(SysNoticeReceiver sysNoticeReceiver) {
        return receiverMapper.insertSysNoticeReceiver(sysNoticeReceiver);
    }

    /**
     * 修改站内消息接收者关联表
     *
     * @param sysNoticeReceiver 站内消息接收者关联表
     * @return 结果
     */
    @Override
    public int updateSysNoticeReceiver(SysNoticeReceiver sysNoticeReceiver) {
        sysNoticeReceiver.setUpdateBy(SecurityUtils.getUsername());
        return receiverMapper.updateSysNoticeReceiver(sysNoticeReceiver);
    }

    /**
     * 批量删除站内消息接收者关联表
     *
     * @param receiverIds 需要删除的站内消息接收者关联表主键
     * @return 结果
     */
    @Override
    public int deleteSysNoticeReceiverByIds(String[] receiverIds) {
        return receiverMapper.deleteSysNoticeReceiverByIds(receiverIds);
    }

    /**
     * 删除站内消息接收者关联表信息
     *
     * @param receiverId 站内消息接收者关联表主键
     * @return 结果
     */
    @Override
    public int deleteSysNoticeReceiverById(String receiverId) {
        return receiverMapper.deleteSysNoticeReceiverById(receiverId);
    }

    /**
     * 批量新增接收者
     *
     * @param receivers 接收者列表
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchInsertReceivers(List<SysNoticeReceiver> receivers) {
        if (receivers == null || receivers.isEmpty()) {
            return 0;
        }
        return receiverMapper.batchInsertReceivers(receivers);
    }

    /**
     * 根据消息ID删除接收者
     *
     * @param noticeId 消息ID
     * @return 结果
     */
    @Override
    public int deleteReceiversByNoticeId(String noticeId) {
        return receiverMapper.deleteReceiversByNoticeId(noticeId);
    }

    /**
     * 查询用户的未读消息数量
     *
     * @param userId 用户ID
     * @return 未读消息数量
     */
    @Override
    public int selectUnreadCountByUserId(String userId) {
        return receiverMapper.selectUnreadCountByUserId(userId);
    }

    /**
     * 标记消息为已读
     *
     * @param receiverId 接收者ID
     * @return 结果
     */
    @Override
    public int markAsRead(String receiverId) {
        return receiverMapper.markAsRead(receiverId);
    }

    /**
     * 批量标记消息为已读
     *
     * @param noticeIds 消息ID列表
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchMarkAsRead(String[] noticeIds, String userId) {
        if (noticeIds == null || noticeIds.length == 0 || StringUtils.isEmpty(userId)) {
            return 0;
        }
        return receiverMapper.batchMarkAsRead(noticeIds, userId);
    }

    /**
     * 查询用户的消息列表
     *
     * @param userId 用户ID
     * @param readStatus 阅读状态（null-全部 0-未读 1-已读）
     * @return 消息接收者列表
     */
    @Override
    public List<SysNoticeReceiver> selectUserNotices(String userId, String readStatus) {
        return receiverMapper.selectUserNotices(userId, readStatus);
    }

    /**
     * 删除用户的消息
     *
     * @param receiverId 接收者ID
     * @param userId 当前用户ID
     * @return 结果
     */
    @Override
    public int deleteUserNotice(String receiverId, String userId) {
        // 验证是否是用户自己的消息
        SysNoticeReceiver receiver = receiverMapper.selectSysNoticeReceiverById(receiverId);
        if (receiver == null) {
            return 0;
        }
        if (!userId.equals(receiver.getReceiverIdRef()) || !"USER".equals(receiver.getReceiverType())) {
            throw new RuntimeException("无权删除他人的消息");
        }
        return receiverMapper.deleteSysNoticeReceiverById(receiverId);
    }

    /**
     * 批量删除用户的消息
     *
     * @param receiverIds 接收者ID列表
     * @param userId 当前用户ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchDeleteUserNotices(String[] receiverIds, String userId) {
        if (receiverIds == null || receiverIds.length == 0) {
            return 0;
        }
        int count = 0;
        for (String receiverId : receiverIds) {
            count += deleteUserNotice(receiverId, userId);
        }
        return count;
    }

    /**
     * 查询当前用户的消息列表（包含发送者和消息详情）
     *
     * @param receiver 查询条件
     * @return 消息列表
     */
    @Override
    public List<SysNoticeReceiver> selectMyMessages(SysNoticeReceiver receiver) {
        return receiverMapper.selectMyMessages(receiver);
    }

    /**
     * 分页查询当前用户的消息列表（包含发送者和消息详情）
     *
     * @param page 分页对象
     * @param receiver 查询条件
     * @return 分页结果
     */
    @Override
    public IPage<SysNoticeReceiver> selectMyMessagesPage(Page<SysNoticeReceiver> page, QueryWrapper<SysNoticeReceiver> queryWrapper) {
        return receiverMapper.selectMyMessagesPage(page, queryWrapper);
    }

    /**
     * 根据消息ID和用户ID查询接收者记录
     *
     * @param noticeId 消息ID
     * @param userId 用户ID
     * @return 接收者记录
     */
    @Override
    public SysNoticeReceiver selectByNoticeIdAndUserId(String noticeId, String userId) {
        return receiverMapper.selectByNoticeIdAndUserId(noticeId, userId);
    }
}
