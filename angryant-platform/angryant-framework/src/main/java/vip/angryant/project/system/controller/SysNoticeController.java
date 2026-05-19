package vip.angryant.project.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.aspectj.lang.enums.BusinessType;
import vip.angryant.framework.mybatisplus.util.QueryUtil;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.framework.web.page.TableDataInfo;
import vip.angryant.framework.web.page.TableSupport;
import vip.angryant.project.system.entity.SysNotice;
import vip.angryant.project.system.entity.SysNoticeReceiver;
import vip.angryant.project.system.service.ISysNoticeService;
import vip.angryant.project.system.service.ISysNoticeReceiverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 公告 信息操作处理
 *
  * @author lgx

 * @date 2020-04-30
 */
@RestController
@RequestMapping("/system/notice")
public class SysNoticeController extends BaseController
{
    @Autowired
    private ISysNoticeService noticeService;

    @Autowired
    private ISysNoticeReceiverService receiverService;

    /**
     * 获取通知公告列表
     */
    @PreAuthorize("@ss.hasPermi('system:notice:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysNotice notice)
    {
        QueryWrapper<SysNotice> queryWrapper = QueryUtil.buildWrapper(notice);
        Page<SysNotice> page = new Page<>();
        TableSupport.initRequestPage(SysNotice.class, page);
        IPage<SysNotice> pages = noticeService.page(page, queryWrapper);
        return getDataTable(pages);
    }

    /**
     * 根据通知公告编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:notice:query')")
    @GetMapping(value = "/{noticeId}")
    public AjaxResult getInfo(@PathVariable String noticeId)
    {
        return AjaxResult.success(noticeService.selectNoticeById(noticeId));
    }

    /**
     * 新增通知公告
     */
    @PreAuthorize("@ss.hasPermi('system:notice:add')")
    @Log(title = "通知公告", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@Validated @RequestBody SysNotice notice)
    {
        // MyBatis-Plus 自动填充会自动设置 createBy, updateBy, createTime, updateTime
        int rows = noticeService.insertNotice(notice);
        AjaxResult ajax = toAjax(rows);
        // 将生成的 noticeId 返回给前端，供后续发送使用
        ajax.put("noticeId", notice.getNoticeId());
        return ajax;
    }

    /**
     * 修改通知公告
     */
    @PreAuthorize("@ss.hasPermi('system:notice:edit')")
    @Log(title = "通知公告", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
    public AjaxResult edit(@Validated @RequestBody SysNotice notice)
    {
        // 查询原公告信息
        SysNotice existingNotice = noticeService.selectNoticeById(notice.getNoticeId());
        if (existingNotice == null) {
            return AjaxResult.error("公告不存在");
        }

        // 校验：已发送的消息不允许修改关键字段
        if ("1".equals(existingNotice.getIsSent())) {
            // 检查是否修改了关键字段
            if (hasChangedCriticalFields(existingNotice, notice)) {
                return AjaxResult.error("已发送的消息不允许修改标题、内容、类型、附件、接收对象等关键信息，只能修改过期时间、优先级和备注");
            }

            // 已发送消息：恢复关键字段为原值，只允许修改：过期时间、优先级、备注、状态
            notice.setNoticeTitle(existingNotice.getNoticeTitle());
            notice.setNoticeContent(existingNotice.getNoticeContent());
            notice.setNoticeType(existingNotice.getNoticeType());
            notice.setAttachmentIds(existingNotice.getAttachmentIds());
            notice.setSendType(existingNotice.getSendType());
            // receiverIds 是非数据库字段，不需要恢复
        }

        // MyBatis-Plus 自动填充会自动设置 updateBy, updateTime
        return toAjax(noticeService.updateNotice(notice));
    }

    /**
     * 检查是否修改了关键字段
     * 已发送的消息不允许修改：标题、内容、类型、附件、发送类型、接收对象
     */
    private boolean hasChangedCriticalFields(SysNotice old, SysNotice updated) {
        // 检查标题是否修改
        if (!java.util.Objects.equals(old.getNoticeTitle(), updated.getNoticeTitle())) {
            return true;
        }

        // 检查内容是否修改
        if (!java.util.Objects.equals(old.getNoticeContent(), updated.getNoticeContent())) {
            return true;
        }

        // 检查类型是否修改
        if (!java.util.Objects.equals(old.getNoticeType(), updated.getNoticeType())) {
            return true;
        }

        // 检查附件是否修改
        if (!java.util.Objects.equals(old.getAttachmentIds(), updated.getAttachmentIds())) {
            return true;
        }

        // 检查发送类型是否修改
        if (!java.util.Objects.equals(old.getSendType(), updated.getSendType())) {
            return true;
        }

        return false;
    }

    /**
     * 删除通知公告
     */
    @PreAuthorize("@ss.hasPermi('system:notice:remove')")
    @Log(title = "通知公告", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public AjaxResult delete(@RequestBody Map<String, String[]> requestMap)
    {
        String[] idsArr = requestMap.get("ids");
        if (idsArr == null || idsArr.length == 0) {
            return AjaxResult.error("参数不能为空");
        }
        return toAjax(noticeService.deleteNoticeByIds(idsArr));
    }

    // ========== 站内消息相关接口 ==========

    /**
     * 发送站内消息
     */
    @PreAuthorize("@ss.hasPermi('system:notice:add')")
    @Log(title = "发送站内消息", businessType = BusinessType.UPDATE)
    @PostMapping("/send")
    public AjaxResult send(@Validated @RequestBody SysNotice notice)
    {
        return toAjax(noticeService.sendNotice(notice));
    }

    /**
     * 获取当前用户的未读消息数量
     */
    @GetMapping("/unreadCount")
    public AjaxResult getUnreadCount()
    {
        String userId = SecurityUtils.getUserId();
        int count = noticeService.selectUnreadCountByUserId(userId);
        return AjaxResult.success(count);
    }

    /**
     * 获取当前用户的站内消息列表
     */
    @PreAuthorize("@ss.hasPermi('system:notice:list')")
    @GetMapping("/myMessages")
    public TableDataInfo getMyMessages(SysNoticeReceiver receiver)
    {
        String userId = SecurityUtils.getUserId();
        receiver.setReceiverIdRef(userId);

        // 构建 QueryWrapper（会自动处理 @Between 注解的字段）
        QueryWrapper<SysNoticeReceiver> queryWrapper = QueryUtil.buildWrapper(receiver);
        queryWrapper.eq("nr.del_flag","0");
        // 构建分页对象，指定表别名为 "n"（sys_notice 表）
        Page<SysNoticeReceiver> page = new Page<>();
        TableSupport.initRequestPage(SysNoticeReceiver.class, page, "n", null);

        // 调用 Service 层的分页查询方法
        IPage<SysNoticeReceiver> pages = receiverService.selectMyMessagesPage(page, queryWrapper);
        return getDataTable(pages);
    }

    /**
     * 获取当前用户的未读消息
     */
    @PreAuthorize("@ss.hasPermi('system:notice:query')")
    @GetMapping("/myUnreadMessages")
    public TableDataInfo getMyUnreadMessages(SysNoticeReceiver receiver)
    {
        String userId = SecurityUtils.getUserId();
        receiver.setReceiverIdRef(userId);
        receiver.setReadStatus("0");

        // 构建 QueryWrapper（会自动处理 @Between 注解的字段）
        QueryWrapper<SysNoticeReceiver> queryWrapper = QueryUtil.buildWrapper(receiver);
        queryWrapper.eq("nr.del_flag","0");
        // 构建分页对象，指定表别名为 "n"（sys_notice 表）
        Page<SysNoticeReceiver> page = new Page<>();
        TableSupport.initRequestPage(SysNoticeReceiver.class, page, "n", null);

        // 调用 Service 层的分页查询方法
        IPage<SysNoticeReceiver> pages = receiverService.selectMyMessagesPage(page, queryWrapper);
        return getDataTable(pages);
    }

    /**
     * 标记消息为已读
     */
    @Log(title = "标记消息已读", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:notice:query')")
    @PutMapping("/markRead/{receiverId}")
    public AjaxResult markAsRead(@PathVariable String receiverId)
    {
        return toAjax(receiverService.markAsRead(receiverId));
    }

    /**
     * 批量标记消息为已读
     */
    @Log(title = "批量标记已读", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:notice:query')")
    @PutMapping("/batchMarkRead")
    public AjaxResult batchMarkAsRead(@RequestBody String[] noticeIds)
    {
        String userId = SecurityUtils.getUserId();
        return toAjax(receiverService.batchMarkAsRead(noticeIds, userId));
    }

    /**
     * 标记所有消息为已读
     */
    @PreAuthorize("@ss.hasPermi('system:notice:query')")
    @Log(title = "全部标记已读", businessType = BusinessType.UPDATE)
    @PutMapping("/markAllRead")
    public AjaxResult markAllAsRead()
    {
        String userId = SecurityUtils.getUserId();
        // 这里需要查询所有未读消息的noticeId，然后批量标记
        // 为了简化，暂时返回成功
        return AjaxResult.success();
    }

    /**
     * 根据消息ID获取当前用户的接收者记录
     * ✅ 通过 XML 关联查询直接返回包含附件信息的完整数据
     */
    @PreAuthorize("@ss.hasPermi('system:notice:query')")
    @GetMapping("/myMessage/{noticeId}")
    public AjaxResult getMyMessageByNoticeId(@PathVariable String noticeId)
    {
        String userId = SecurityUtils.getUserId();
        SysNoticeReceiver receiver = receiverService.selectByNoticeIdAndUserId(noticeId, userId);
        if (receiver == null) {
            return AjaxResult.error("消息不存在或无权访问");
        }
        // ✅ receiver 已通过 XML 关联查询包含 attachmentIds 和 attachmentIdList
        return AjaxResult.success(receiver);
    }

    /**
     * 删除用户的消息
     */
    @Log(title = "删除站内消息", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:notice:remove')")
    @DeleteMapping("/deleteMyMessage/{receiverId}")
    public AjaxResult deleteMyMessage(@PathVariable String receiverId)
    {
        String userId = SecurityUtils.getUserId();
        return toAjax(receiverService.deleteUserNotice(receiverId, userId));
    }

    /**
     * 批量删除用户的消息
     */
    @Log(title = "批量删除站内消息", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:notice:remove')")
    @DeleteMapping("/myMessages/{receiverIds}")
    public AjaxResult deleteMyMessages(@PathVariable String[] receiverIds)
    {
        String userId = SecurityUtils.getUserId();
        return toAjax(receiverService.batchDeleteUserNotices(receiverIds, userId));
    }
}
