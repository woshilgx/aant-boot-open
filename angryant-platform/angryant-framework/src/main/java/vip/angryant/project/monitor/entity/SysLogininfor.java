package vip.angryant.project.monitor.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.aspectj.lang.annotation.Excel.ColumnType;
import vip.angryant.framework.mybatisplus.annotation.Between;
import vip.angryant.framework.mybatisplus.annotation.Eq;
import vip.angryant.framework.mybatisplus.annotation.Like;

import java.util.Date;
import java.util.List;

/**
 * 系统访问记录表 sys_logininfor
 * 
  * @author lgx

 * @date 2020-04-30
 */
@Data
@TableName("sys_logininfor")
public class SysLogininfor
{
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.ASSIGN_UUID)
    private String infoId;

    /** 用户账号 */
    @Excel(name = "用户账号")
    @Like
    private String userName;

    /** 登录状态 0成功 1失败 */
    @Excel(name = "登录状态", readConverterExp = "0=成功,1=失败")
    @Eq
    private String status;

    /** 登录IP地址 */
    @Excel(name = "登录地址")
    @Like
    private String ipaddr;

    /** 登录地点 */
    @Excel(name = "登录地点")
    private String loginLocation;

    /** 浏览器类型 */
    @Excel(name = "浏览器")
    private String browser;

    /** 操作系统 */
    @Excel(name = "操作系统")
    private String os;

    /** 提示消息 */
    @Excel(name = "提示消息")
    private String msg;

    /** 访问时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "访问时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date loginTime;

    /** 客户端类型: pc=PC端,mobile=移动端H5,miniapp=微信小程序,h5=嵌入式H5 */
    @Excel(name = "客户端类型", readConverterExp = "pc=PC端,mobile=移动端H5,miniapp=微信小程序,h5=嵌入式H5")
    private String clientType;

    /** 登录方式: password=密码登录,wechat=微信登录,sms=短信验证码登录,validcode=验证码登录 */
    @Excel(name = "登录方式", readConverterExp = "password=密码登录,wechat=微信登录,sms=短信验证码登录,validcode=验证码登录")
    private String loginType;

    /** 删除标志（0代表存在 1代表删除） */
    @TableLogic
    private String delFlag;

    /**
     * 开始时间
     */
    @JsonIgnore
    @TableField(exist = false)
    private String beginTime;

    /**
     * 结束时间
     */
    @JsonIgnore
    @TableField(exist = false)
    private String endTime;

    @TableField(exist = false)
    @Between(propName = "login_time")
    private List<String> loginTimeBetween;

    /**
     * 是否开启默认字段填充
     */
    @TableField(exist = false)
    private boolean openFill = true;

    public SysLogininfor() {
    }

}