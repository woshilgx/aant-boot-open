package vip.angryant.project.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.mybatisplus.annotation.Eq;
import vip.angryant.framework.mybatisplus.annotation.Like;
import vip.angryant.framework.web.entity.BaseEntity;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 通知公告表 sys_notice
 *
 * @author lgx
 * @date 2020-04-30
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_notice")
public class SysNotice extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 公告ID */
    @TableId(type = IdType.ASSIGN_UUID)
    private String noticeId;

    /** 公告标题 */
    @Excel(name = "公告标题")
    @NotBlank(message = "公告标题不能为空")
    @Size(min = 0, max = 200, message = "公告标题不能超过200个字符")
    @Like
    private String noticeTitle;

    /** 公告类型（1通知 2公告） */
    @Excel(name = "公告类型", readConverterExp = "1=通知,2=公告")
    @Eq
    private String noticeType;

    /** 公告内容 */
    private String noticeContent;

    /** 公告状态（0正常 1关闭） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=关闭")
    @Eq
    private String status;

    // ========== 站内消息新增字段 ==========

    /** 发送类型（USER用户/ROLE角色/DEPT部门/ALL全员） */
    @Excel(name = "发送类型", readConverterExp = "USER=指定用户,ROLE=指定角色,DEPT=指定部门,ALL=全员")
    @Eq
    private String sendType;

    /** 发送者ID */
    private String senderId;

    /** 发送者名称 */
    @Excel(name = "发送者")
    private String senderName;

    /** 发送时间 */
    @Excel(name = "发送时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;

    /** 是否已发送（0未发送 1已发送） */
    private String isSent;

    /** 消息优先级（1普通 2重要 3紧急） */
    @Excel(name = "优先级", readConverterExp = "1=普通,2=重要,3=紧急")
    @Eq
    private String priority;

    /** 过期时间 */
    @Excel(name = "过期时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date expireTime;

    /** 接收者数量 */
    private Integer receiverCount;

    /** 已读数量 */
    private Integer readCount;

    /** 附件ID列表（逗号分隔，如：id1,id2,id3） */
    private String attachmentIds;

    /** 接收者ID列表（非数据库字段，用于接收前端数组） */
    @TableField(exist = false)
    private List<String> receiverIds;

    /** 附件ID列表（非数据库字段，用于接收前端数组） */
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

    /** 阅读状态（非数据库字段，用于查询我的消息） */
    @TableField(exist = false)
    private String readStatus;

    /** 接收用户列表（非数据库字段，用于返回前端） */
    @TableField(exist = false)
    private List<SysUser> receiverUsers;

    /** 接收角色列表（非数据库字段，用于返回前端） */
    @TableField(exist = false)
    private List<SysRole> receiverRoles;

    /** 接收部门列表（非数据库字段，用于返回前端） */
    @TableField(exist = false)
    private List<SysDept> receiverDepts;
}
