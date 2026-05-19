package vip.angryant.project.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.mybatisplus.annotation.Eq;
import vip.angryant.framework.mybatisplus.annotation.Like;
import vip.angryant.framework.web.entity.BaseEntity;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.Date;

/**
 * IP黑名单对象 sys_ip_blacklist
 *
 * @author lgx
 * @date 2026-04-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_ip_blacklist")
public class SysIpBlacklist extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /** IP地址 */
    @Excel(name = "IP地址")
    @NotBlank(message = "IP地址不能为空")
    @Size(max = 50, message = "IP地址长度不能超过50")
    @Eq
    private String ipAddress;

    /** 来源：manual/warn/auto 手动添加/预警转入/自动拉黑 */
    @Excel(name = "来源")
    @Size(max = 20, message = "来源长度不能超过20")
    @Eq
    private String source;

    /** 拉黑原因 */
    @Excel(name = "拉黑原因")
    @Size(max = 500, message = "拉黑原因长度不能超过500")
    @Like
    private String reason;

    /** 状态(0启用 1停用) */
    @Excel(name = "状态", readConverterExp = "0=启用,1=停用")
    @Size(max = 1, message = "状态长度不能超过1")
    @Eq
    private String status;

    /** 过期时间（NULL=永久） */
    @Excel(name = "过期时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireTime;
}
