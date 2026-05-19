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

import javax.validation.constraints.Size;
import java.util.Date;

/**
 * IP预警记录对象 sys_ip_warn
 *
 * @author lgx
 * @date 2026-04-06
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_ip_warn")
public class SysIpWarn extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /** IP地址 */
    @Excel(name = "IP地址")
    @Size(max = 50, message = "IP地址长度不能超过50")
    @Eq
    private String ipAddress;

    /** 触发时的请求次数 */
    @Excel(name = "请求次数")
    private Integer requestCount;

    /** 预警类型：frequency/login_fail */
    @Excel(name = "预警类型", readConverterExp = "frequency=高频请求,login_fail=登录失败")
    @Size(max = 20, message = "预警类型长度不能超过20")
    @Eq
    private String warnType;

    /** 预警级别：low/medium/high */
    @Excel(name = "预警级别", readConverterExp = "low=低,medium=中,high=高")
    @Size(max = 20, message = "预警级别长度不能超过20")
    @Eq
    private String warnLevel;

    /** 预警时间 */
    @Excel(name = "预警时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date warnTime;

    /** 处理状态：0未处理 1已拉黑 2已忽略 3已过期 */
    @Excel(name = "处理状态", readConverterExp = "0=未处理,1=已拉黑,2=已忽略,3=已过期")
    @Size(max = 1, message = "处理状态长度不能超过1")
    @Eq
    private String handleStatus;

    /** 处理人 */
    @Excel(name = "处理人")
    @Size(max = 64, message = "处理人长度不能超过64")
    private String handleBy;

    /** 处理时间 */
    @Excel(name = "处理时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date handleTime;

    /** 处理备注 */
    @Excel(name = "处理备注")
    @Size(max = 500, message = "处理备注长度不能超过500")
    @Like
    private String handleRemark;
}
