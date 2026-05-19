package vip.angryant.project.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.mybatisplus.annotation.Between;
import vip.angryant.framework.mybatisplus.annotation.Eq;
import vip.angryant.framework.mybatisplus.annotation.Like;
import vip.angryant.framework.mybatisplus.BetweenType;
import vip.angryant.framework.web.entity.BaseEntity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 站内消息接收者关联表 sys_notice_receiver
 *
 * @author lgx
 * @date 2026-03-03
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_notice_receiver")
public class SysNoticeReceiver extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 接收者ID */
    @TableId(type = IdType.ASSIGN_UUID)
    private String receiverId;

    /** 消息ID */
    private String noticeId;

    /** 接收者类型（USER用户/ROLE角色/DEPT部门） */
    @Excel(name = "接收者类型", readConverterExp = "USER=用户,ROLE=角色,DEPT=部门")
    @Eq
    private String receiverType;

    /** 接收者ID（用户ID/角色ID/部门ID） */
    @Eq
    private String receiverIdRef;

    /** 接收者名称 */
    @Excel(name = "接收者")
    private String receiverName;

    /** 阅读状态（0未读 1已读） */
    @Excel(name = "阅读状态", readConverterExp = "0=未读,1=已读")
    @Eq
    private String readStatus;

    /** 阅读时间 */
    @Excel(name = "阅读时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date readTime;

    // ========== 以下字段不在数据库表中，通过联表查询获取 ==========

    /** 消息标题 */
    @TableField(exist = false)
    @Like(propName = "n.notice_title")
    private String noticeTitle;

    /** 消息类型（1通知 2公告） */
    @TableField(exist = false)
    @Eq(propName = "n.notice_type")
    private String noticeType;

    /** 消息内容 */
    @TableField(exist = false)
    @Eq(propName = "n.notice_content")
    private String noticeContent;

    /** 发送时间 */
    @TableField(exist = false)
    @Eq(propName = "n.send_time")
    private Date sendTime;

    /** 发送者ID */
    @TableField(exist = false)
    @Eq(propName = "n.sender_id")
    private String senderId;

    /** 发送者名称 */
    @TableField(exist = false)
    @Like(propName = "u.nick_name")
    private String senderName;

    /** 发送者头像 */
    @TableField(exist = false)
    @Eq(propName = "u.avatar")
    private String senderAvatar;

    /** 消息优先级（1普通 2重要 3紧急） */
    @TableField(exist = false)
    @Eq(propName = "n.priority")
    private String priority;

    /** 过期时间 */
    @TableField(exist = false)
    @Eq(propName = "n.expire_time")
    private Date expireTime;

    /** 附件ID列表（逗号分隔，如：id1,id2,id3） */
    @TableField(exist = false)
    private String attachmentIds;

    /** 附件ID列表（非数据库字段，用于返回前端数组） */
    @TableField(exist = false)
    private List<String> attachmentIdList;

    // ========== 自动转换逻辑：attachmentIdList <-> attachmentIds ==========

    /**
     * 设置附件ID列表（前端传入）
     * 自动转换为数据库存储的逗号分隔字符串
     */
    public void setAttachmentIdList(List<String> attachmentIdList) {
        this.attachmentIdList = attachmentIdList;
        // 自动转换
        if (attachmentIdList != null && !attachmentIdList.isEmpty()) {
            this.attachmentIds = String.join(",", attachmentIdList);
        } else {
            this.attachmentIds = null;
        }
    }

    /**
     * 获取附件ID列表（返回给前端）
     * 自动从数据库字符串解析为数组
     */
    public List<String> getAttachmentIdList() {
        if (this.attachmentIdList == null) {
            // 从 attachmentIds 解析
            if (this.attachmentIds != null && !this.attachmentIds.isEmpty()) {
                this.attachmentIdList = Arrays.asList(this.attachmentIds.split(","));
            } else {
                this.attachmentIdList = new ArrayList<>();
            }
        }
        return this.attachmentIdList;
    }

    // ========== 以下字段不在数据库表中，用于查询条件 ==========

    /** 发送时间范围查询（Spring MVC 自动将逗号分隔的字符串转换为 List） */
    @TableField(exist = false)
    @Between(propName = "n.send_time", type = BetweenType.DATE)
    private List<String> sendTimeRange;

}
