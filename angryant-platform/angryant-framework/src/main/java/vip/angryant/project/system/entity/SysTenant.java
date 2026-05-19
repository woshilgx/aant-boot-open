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
import vip.angryant.project.system.mapper.SysTenantMapper;

import java.util.Date;

/**
 * 租户对象 sys_tenant
 *
 * @author xhq
 * @date 2023-08-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_tenant")
@ExcelImportConfig
@Unique(columns = {"tenant_name","tenant_code"},messages = {"租户名称已经存在","租户编码已经存在"},mapperClass = SysTenantMapper.class)
public class SysTenant extends BaseEntity{
private static final long serialVersionUID = 1L;

    /**  */
    @Size(max = 20, message = " 长度不能超过20")
    private String id;

    /** 租户名称 */
    @Excel(name = "租户名称")
    @Size(max = 30, message = "租户名称 长度不能超过30")
    @Like
    private String tenantName;


    // 小程序appid
    private String wxAppid;


    // 租户编码
    @Eq
    private String tenantCode;

    /** 有效期开始日期 */
    @Excel(name = "有效期开始日期", width = 30, dateFormat = "yyyy-MM-dd")
    @Eq
    private Date timeStart;

    /** 有效结束日期 */
    @Excel(name = "有效结束日期", width = 30, dateFormat = "yyyy-MM-dd")
    @Eq
    private Date timeEnd;

    /** 数据源url */
    @Excel(name = "数据源url")
    @Size(max = 300, message = "数据源url 长度不能超过300")
    @Eq
    private String dbUrl;

    /** 用户名 */
    @Excel(name = "用户名")
    @Size(max = 100, message = "用户名 长度不能超过100")
    @Like
    private String dbUsername;

    /** 密码 */
    @Excel(name = "密码")
    @Size(max = 100, message = "密码 长度不能超过100")
    @Eq
    private String dbPassword;

    /** 标题 */
    @Excel(name = "标题")
    @Size(max = 100, message = "标题 长度不能超过100")
    @Eq
    private String title;

    private String validationQuery;


    //初始连接数
    private int initialSize = 2;

    // 最小连接池数量
    private int minIdle = 2;
    // 最大连接池数量
    private int maxActive = 5;
    //配置获取连接等待超时的时间
    private int maxWait = 50000;
    // 配置间隔多久才进行一次检测，检测需要关闭的空闲连接，单位是毫秒
    private int timeBetweenEvictionRunsMillis = 50000;
    // 配置一个连接在池中最小生存的时间，单位是毫秒
    private int minEvictableIdleTimeMillis = 50000;
    //配置一个连接在池中最大生存的时间，单位是毫秒
    private int maxEvictableIdleTimeMillis = 600000;

    private boolean testWhileIdle;
    private boolean testOnBorrow;
    private boolean testOnReturn;

    // API接口密钥
    private String apiSecret;


}
