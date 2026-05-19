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

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;

import vip.angryant.framework.web.entity.BaseEntity;
import java.util.Date;

/**
 * 开放接口调用日志对象 sys_open_api_log
 *
 * @author lgx
 * @date 2026-04-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_open_api_log")
@ExcelImportConfig
public class SysOpenApiLog extends BaseEntity{
private static final long serialVersionUID = 1L;

    /** ID */
    @Size(max = 64, message = "ID 长度不能超过64")
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /** 应用ID */
    @Excel(name = "应用ID")
    @Size(max = 64, message = "应用ID 长度不能超过64")
    @Eq
    private String appId;

    /** 接口路径 */
    @Excel(name = "接口路径")
    @Size(max = 200, message = "接口路径 长度不能超过200")
    @NotBlank(message = "接口路径 不能为空")
    @Eq
    private String apiPath;

    /** 请求方式 */
    @Excel(name = "请求方式")
    @Size(max = 10, message = "请求方式 长度不能超过10")
    @Eq
    private String requestMethod;

    /** 请求参数 */
    @Excel(name = "请求参数")
    private String requestParams;

    /** 请求签名 */
    @Excel(name = "请求签名")
    @Size(max = 128, message = "请求签名 长度不能超过128")
    private String signature;

    /** 随机数 */
    @Excel(name = "随机数")
    @Size(max = 64, message = "随机数 长度不能超过64")
    private String nonce;

    /** 请求时间戳 */
    @Excel(name = "请求时间戳")
    private Long timestamp;

    /** 响应时长(ms) */
    @Excel(name = "响应时长(ms)")
    @Eq
    private Long responseTime;

    /** 响应状态(0成功 1失败) */
    @Excel(name = "响应状态(0成功 1失败)")
    @Size(max = 1, message = "响应状态(0成功 1失败) 长度不能超过1")
    @Eq
    private String responseStatus;

    /** 错误码 */
    @Excel(name = "错误码")
    @Size(max = 50, message = "错误码 长度不能超过50")
    @Eq
    private String errorCode;

    /** 错误信息 */
    @Excel(name = "错误信息")
    @Size(max = 500, message = "错误信息 长度不能超过500")
    @Like
    private String errorMessage;

    /** 请求IP */
    @Excel(name = "请求IP")
    @Size(max = 50, message = "请求IP 长度不能超过50")
    @Eq
    private String requestIp;

    /** 请求时间 */
    @Excel(name = "请求时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date requestTime;


}
