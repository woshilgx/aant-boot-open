package vip.angryant.project.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.websocket.WebSocketPushService;
import vip.angryant.project.system.entity.SysNotice;
import vip.angryant.project.system.entity.SysNoticeReceiver;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.entity.SysRole;
import vip.angryant.project.system.entity.SysDept;
import vip.angryant.project.system.mapper.SysNoticeMapper;
import vip.angryant.project.system.mapper.SysUserMapper;
import vip.angryant.project.system.service.ISysNoticeService;
import vip.angryant.project.system.service.ISysNoticeReceiverService;
import vip.angryant.project.system.service.ISysUserService;
import vip.angryant.project.system.service.ISysRoleService;
import vip.angryant.project.system.service.ISysDeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 公告 服务层实现
 *
  * @author lgx

 * @date 2020-04-30
 */
@Service
public class SysNoticeServiceImpl extends ServiceImpl<SysNoticeMapper, SysNotice> implements ISysNoticeService {
    @Autowired
    private SysNoticeMapper noticeMapper;

    @Autowired
    private ISysNoticeReceiverService receiverService;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private WebSocketPushService webSocketPushService;

    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private ISysDeptService deptService;

    /**
     * 查询公告信息（增强版：包含接收对象信息）
     *
     * @param noticeId 公告ID
     * @return 公告信息
     */
    @Override
    public SysNotice selectNoticeById(String noticeId) {
        // 1. 查询公告基本信息
        SysNotice notice = noticeMapper.selectNoticeById(noticeId);
        if (notice == null) {
            return null;
        }

        // 2. 根据发送类型填充接收对象信息
        fillReceiverInfo(notice);

        return notice;
    }

    /**
     * 填充接收对象信息（非数据库字段，仅用于返回前端）
     * 从 sys_notice_receiver 表查询接收者记录，并根据类型查询详细信息
     *
     * @param notice 公告对象
     */
    private void fillReceiverInfo(SysNotice notice) {
        String sendType = notice.getSendType();

        if ("ALL".equals(sendType)) {
            // 全员：不填充具体对象
            return;
        }

        // 从 sys_notice_receiver 表查询该消息的所有接收者
        SysNoticeReceiver queryReceiver = new SysNoticeReceiver();
        queryReceiver.setNoticeId(notice.getNoticeId());
        queryReceiver.setDelFlag("0");  // 只查询未删除的记录

        List<SysNoticeReceiver> receiverList = receiverService.selectSysNoticeReceiverList(queryReceiver);
        if (receiverList == null || receiverList.isEmpty()) {
            return;
        }

        // 根据 receiverType 字段分组处理
        if ("USER".equals(sendType)) {
            // 指定用户：从 receiverType="USER" 的记录中提取用户ID
            List<String> userIds = new ArrayList<>();
            for (SysNoticeReceiver receiver : receiverList) {
                if ("USER".equals(receiver.getReceiverType()) && StringUtils.isNotEmpty(receiver.getReceiverIdRef())) {
                    userIds.add(receiver.getReceiverIdRef());
                }
            }

            if (!userIds.isEmpty()) {
                List<SysUser> users = userService.selectUsersByIds(userIds);
                // 🔒 安全修复：清除用户密码字段，防止密码泄露到前端
                clearUserPasswords(users);
                notice.setReceiverUsers(users);
                // 🔑 关键修复：同时设置 receiverIds 字段，用于编辑模式回显
                notice.setReceiverIds(userIds);
            }
        }
        else if ("ROLE".equals(sendType)) {
            // 指定角色：从 receiverType="ROLE" 的记录中提取角色ID，并查询角色详情和用户
            List<String> roleIds = new ArrayList<>();
            for (SysNoticeReceiver receiver : receiverList) {
                if ("ROLE".equals(receiver.getReceiverType()) && StringUtils.isNotEmpty(receiver.getReceiverIdRef())) {
                    roleIds.add(receiver.getReceiverIdRef());
                }
            }

            if (!roleIds.isEmpty()) {
                // 查询角色详情
                List<SysRole> roles = roleService.selectRoleByIds(roleIds);
                notice.setReceiverRoles(roles);
                // 🔑 关键修复：同时设置 receiverIds 字段，用于编辑模式回显
                notice.setReceiverIds(roleIds);

                // 查询角色下的用户
                String[] roleIdArray = roleIds.toArray(new String[0]);
                List<String> userIds = userService.selectUserIdsByRoleIds(roleIdArray);
                if (userIds != null && !userIds.isEmpty()) {
                    List<SysUser> users = userService.selectUsersByIds(userIds);
                    // 🔒 安全修复：清除用户密码字段，防止密码泄露到前端
                    clearUserPasswords(users);
                    notice.setReceiverUsers(users);
                }
            }
        }
        else if ("DEPT".equals(sendType)) {
            // 指定部门：从 receiverType="DEPT" 的记录中提取部门ID，并查询部门详情和用户
            List<String> deptIds = new ArrayList<>();
            for (SysNoticeReceiver receiver : receiverList) {
                if ("DEPT".equals(receiver.getReceiverType()) && StringUtils.isNotEmpty(receiver.getReceiverIdRef())) {
                    deptIds.add(receiver.getReceiverIdRef());
                }
            }

            if (!deptIds.isEmpty()) {
                // 查询部门详情
                List<SysDept> depts = deptService.selectDeptByIds(deptIds);
                notice.setReceiverDepts(depts);
                // 🔑 关键修复：同时设置 receiverIds 字段，用于编辑模式回显
                notice.setReceiverIds(deptIds);

                // 查询部门下的用户（包含子部门）
                List<SysUser> users = userService.selectUsersByDeptIds(deptIds);
                // 🔒 安全修复：清除用户密码字段，防止密码泄露到前端
                clearUserPasswords(users);
                notice.setReceiverUsers(users);
            }
        }
    }

    /**
     * 清除用户列表中的密码字段
     * 🔒 安全措施：防止用户密码泄露到前端
     *
     * @param users 用户列表
     */
    private void clearUserPasswords(List<SysUser> users) {
        if (users == null || users.isEmpty()) {
            return;
        }
        for (SysUser user : users) {
            user.setPassword(null);
        }
    }

    /**
     * 查询公告列表
     *
     * @param notice 公告信息
     * @return 公告集合
     */
    @Override
    public List<SysNotice> selectNoticeList(SysNotice notice) {
        return noticeMapper.selectNoticeList(notice);
    }

    /**
     * 新增公告
     *
     * @param notice 公告信息
     * @return 结果
     */
    @Override
    @Transactional
    public int insertNotice(SysNotice notice) {
        // 使用 MyBatis-Plus 的 save 方法，自动处理所有字段（包括 attachmentIds）
        boolean success = this.save(notice);
        return success ? 1 : 0;
    }

    /**
     * 修改公告
     *
     * @param notice 公告信息
     * @return 结果
     */
    @Override
    @Transactional
    public int updateNotice(SysNotice notice) {
        // 使用 MyBatis-Plus 的 updateById 方法，自动处理所有字段（包括 attachmentIds）
        boolean success = this.updateById(notice);
        return success ? 1 : 0;
    }

    /**
     * 删除公告对象
     *
     * @param noticeId 公告ID
     * @return 结果
     */
    @Override
    public int deleteNoticeById(String noticeId) {
        return noticeMapper.deleteNoticeById(noticeId);
    }

    /**
     * 批量删除公告信息
     *
     * @param noticeIds 需要删除的公告ID
     * @return 结果
     */
    public int deleteNoticeByIds(String[] noticeIds) {
        return noticeMapper.deleteNoticeByIds(noticeIds);
    }

    /**
     * 发送站内消息
     *
     * @param notice 公告信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int sendNotice(SysNotice notice) {
        // 获取当前用户ID
        String userId = SecurityUtils.getUserId();
        String nickName = SecurityUtils.getLoginUser().getUser().getNickName();


        // 设置发送者信息
        notice.setSenderId(userId);
        notice.setSenderName(nickName);
        notice.setSendTime(new Date());
        notice.setIsSent("1");

        // 根据发送类型处理接收者
        List<SysNoticeReceiver> receivers = new ArrayList<>();
        String sendType = notice.getSendType();

        if ("ALL".equals(sendType)) {
            // 全员发送：查询所有用户
            SysUser queryUser = new SysUser();
            queryUser.setDelFlag("0");
            queryUser.setStatus("0");
            List<SysUser> allUsers = userMapper.selectUserList(queryUser);

            for (SysUser user : allUsers) {
                SysNoticeReceiver receiver = new SysNoticeReceiver();
                receiver.setReceiverId(IdUtils.simpleUUID());
                receiver.setNoticeId(notice.getNoticeId());
                receiver.setReceiverType("USER");
                receiver.setReceiverIdRef(user.getUserId());
                receiver.setReceiverName(user.getUserName());
                receiver.setReadStatus("0");
                receiver.setDelFlag("0");
                receiver.setCreateBy(userId);
                receivers.add(receiver);
            }
        } else if ("USER".equals(sendType)) {
            // 发送给指定用户（从receiverIds字段获取用户ID列表）
            List<String> targetUserIds = notice.getReceiverIds();
            if (targetUserIds != null && !targetUserIds.isEmpty()) {
                // 根据用户ID列表批量查询用户信息
                for (String targetUserId : targetUserIds) {
                    SysUser user = userMapper.selectUserById(targetUserId);
                    if (user != null && "0".equals(user.getDelFlag()) && "0".equals(user.getStatus())) {
                        SysNoticeReceiver receiver = new SysNoticeReceiver();
                        receiver.setReceiverId(IdUtils.simpleUUID());
                        receiver.setNoticeId(notice.getNoticeId());
                        receiver.setReceiverType("USER");
                        receiver.setReceiverIdRef(user.getUserId());
                        receiver.setReceiverName(user.getUserName());
                        receiver.setReadStatus("0");
                        receiver.setDelFlag("0");
                        receiver.setCreateBy(userId);
                        receivers.add(receiver);
                    }
                }
            }
        } else if ("ROLE".equals(sendType)) {
            // 发送给指定角色（从receiverIds字段获取角色ID列表）
            List<String> targetRoleIds = notice.getReceiverIds();
            if (targetRoleIds != null && !targetRoleIds.isEmpty()) {
                // 调用SysUserService的selectUserIdsByRoleIds方法获取用户ID列表
                String[] roleIdsArray = targetRoleIds.toArray(new String[0]);
                List<String> userIds = userService.selectUserIdsByRoleIds(roleIdsArray);

                // 根据用户ID列表查询用户详细信息并创建接收者记录
                for (String receiverUserId : userIds) {
                    SysUser user = userMapper.selectUserById(receiverUserId);
                    if (user != null) {
                        SysNoticeReceiver receiver = new SysNoticeReceiver();
                        receiver.setReceiverId(IdUtils.simpleUUID());
                        receiver.setNoticeId(notice.getNoticeId());
                        receiver.setReceiverType("ROLE");
                        receiver.setReceiverIdRef(user.getUserId());
                        receiver.setReceiverName(user.getUserName());
                        receiver.setReadStatus("0");
                        receiver.setDelFlag("0");
                        receiver.setCreateBy(userId);
                        receivers.add(receiver);
                    }
                }
            }
        } else if ("DEPT".equals(sendType)) {
            // 发送给指定部门（从receiverIds字段获取部门ID列表）
            List<String> targetDeptIds = notice.getReceiverIds();
            if (targetDeptIds != null && !targetDeptIds.isEmpty()) {
                // 调用SysUserService的selectUsersByDeptIds方法获取用户列表（包括子部门）
                List<SysUser> deptUsers = userService.selectUsersByDeptIds(targetDeptIds);

                // 创建接收者记录
                for (SysUser user : deptUsers) {
                    SysNoticeReceiver receiver = new SysNoticeReceiver();
                    receiver.setReceiverId(IdUtils.simpleUUID());
                    receiver.setNoticeId(notice.getNoticeId());
                    receiver.setReceiverType("DEPT");
                    receiver.setReceiverIdRef(user.getUserId());
                    receiver.setReceiverName(user.getUserName());
                    receiver.setReadStatus("0");
                    receiver.setDelFlag("0");
                    receiver.setCreateBy(userId);
                    receivers.add(receiver);
                }
            }
        }

        // 批量插入接收者
        if (!receivers.isEmpty()) {
            receiverService.batchInsertReceivers(receivers);
            notice.setReceiverCount(receivers.size());

            // 🔥 WebSocket 实时推送消息给在线用户
            try {
                // 提取接收者ID列表
                List<String> userIds = new ArrayList<>();
                for (SysNoticeReceiver receiver : receivers) {
                    userIds.add(receiver.getReceiverIdRef());
                }

                // 构造推送消息
                Map<String, Object> pushData = new HashMap<>();
                pushData.put("noticeId", notice.getNoticeId());
                pushData.put("noticeTitle", notice.getNoticeTitle());
                pushData.put("noticeContent", notice.getNoticeContent());
                pushData.put("senderName", notice.getSenderName());
                pushData.put("sendTime", notice.getSendTime());
                pushData.put("priority", notice.getPriority());
                pushData.put("sendType", notice.getSendType());

                // 异步推送给在线用户（不阻塞主流程）
                webSocketPushService.pushNewNotice(userIds, pushData);
            } catch (Exception e) {
                // 推送失败不影响主流程
                // 记录日志即可
                e.printStackTrace();
            }
        }

        // 更新消息信息
        return updateNotice(notice);
    }

    /**
     * 查询用户的未读消息数量
     *
     * @param userId 用户ID
     * @return 未读消息数量
     */
    @Override
    public int selectUnreadCountByUserId(String userId) {
        return receiverService.selectUnreadCountByUserId(userId);
    }
}
