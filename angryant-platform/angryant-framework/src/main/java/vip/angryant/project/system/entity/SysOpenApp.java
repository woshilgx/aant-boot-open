package vip.angryant.project.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.aspectj.lang.annotation.ExcelImportConfig;
import vip.angryant.framework.mybatisplus.annotation.*;

import com.fasterxml.jackson.annotation.JsonFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

import vip.angryant.framework.web.entity.BaseEntity;

/**
 * 第三方开放应用对象 sys_open_app
 *
 * @author lgx
 * @date 2026-04-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_open_app")
@ExcelImportConfig
public class SysOpenApp extends BaseEntity{
private static final long serialVersionUID = 1L;

    /** ID */
    @Size(max = 64, message = "ID 长度不能超过64")
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /** 应用ID(对外标识) */
    @Excel(name = "应用ID(对外标识)")
    @Size(max = 64, message = "应用ID(对外标识) 长度不能超过64")
    @Eq
    private String appId;

    /** 应用密钥(BCrypt加密存储) */
    @Excel(name = "应用密钥(BCrypt加密存储)")
    @Size(max = 256, message = "应用密钥(BCrypt加密存储) 长度不能超过256")
    private String appSecret;

    /** 应用名称 */
    @Excel(name = "应用名称")
    @Size(max = 100, message = "应用名称 长度不能超过100")
    @NotBlank(message = "应用名称 不能为空")
    @Like
    private String appName;

    /** 企业名称 */
    @Excel(name = "企业名称")
    @Size(max = 200, message = "企业名称 长度不能超过200")
    @Like
    private String companyName;

    /** 联系人 */
    @Excel(name = "联系人")
    @Size(max = 50, message = "联系人 长度不能超过50")
    @Eq
    private String contactPerson;

    /** 联系电话 */
    @Excel(name = "联系电话")
    @Size(max = 20, message = "联系电话 长度不能超过20")
    @Eq
    private String contactPhone;

    /** 联系邮箱 */
    @Excel(name = "联系邮箱")
    @Size(max = 100, message = "联系邮箱 长度不能超过100")
    @Eq
    private String contactEmail;

    /** 状态(0正常 1停用) */
    @Excel(name = "状态(0正常 1停用)")
    @Size(max = 1, message = "状态(0正常 1停用) 长度不能超过1")
    @Eq
    private String appStatus;

    /** IP白名单(逗号分隔) */
    @Excel(name = "IP白名单(逗号分隔)")
    @Size(max = 1000, message = "IP白名单(逗号分隔) 长度不能超过1000")
    private String ipWhitelist;

    /** 限流(每分钟请求数) */
    @Excel(name = "限流(每分钟请求数)")
    private Long rateLimit;

    /** 连续登录失败次数 */
    @Excel(name = "连续登录失败次数")
    private Integer failCount;

    /** 锁定后的解锁时间 */
    @Excel(name = "锁定后的解锁时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date unlockTime;


}
