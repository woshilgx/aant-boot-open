package vip.angryant.project.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.common.utils.UpdateUserPassword;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.aspectj.lang.annotation.Excel.ColumnType;
import vip.angryant.framework.aspectj.lang.annotation.Excel.Type;
import vip.angryant.framework.aspectj.lang.annotation.Excels;
import vip.angryant.framework.mybatisplus.annotation.Eq;
import vip.angryant.framework.mybatisplus.annotation.Like;
import vip.angryant.framework.mybatisplus.annotation.Unique;
import vip.angryant.framework.web.entity.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import vip.angryant.framework.web.entity.IUser;
import vip.angryant.project.system.mapper.SysUserMapper;
import vip.angryant.project.system.vo.ColumnPermissionVo;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

/**
 * 用户对象 sys_user
 *
 * @author lgx
 * 
 * @date 2020-04-30
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
@Unique(columns = { "user_name", "phonenumber,user_type", "email,user_type" }, messages = { "用户名称已经存在", "手机号码已经存在",
        "邮箱已经存在" }, mapperClass = SysUserMapper.class)
public class SysUser extends BaseEntity implements IUser {
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @TableId(type = IdType.ASSIGN_UUID)
    private String userId;

    /** 部门ID */
    @Excel(name = "部门编号", type = Type.IMPORT)
    private String deptId;

    /** 用户账号 */
    @Excel(name = "登录名称")
    @NotBlank(message = "用户账号不能为空")
    @Size(min = 0, max = 30, message = "用户账号长度不能超过30个字符")
    @Like(propName = "u.user_name")
    private String userName;

    /** 用户昵称 */
    @Excel(name = "用户名称")
    @Size(min = 0, max = 30, message = "用户昵称长度不能超过30个字符")
    @Like(propName = "u.nick_name")
    private String nickName;

    /** 用户邮箱 */
    @Excel(name = "用户邮箱")
    @Email(message = "邮箱格式不正确")
    @Size(min = 0, max = 50, message = "邮箱长度不能超过50个字符")
    private String email;

    /** 手机号码 */
    @Excel(name = "手机号码")
    @Size(min = 0, max = 11, message = "手机号码长度不能超过11个字符")
    @Like
    private String phonenumber;

    /** 用户性别 */
    @Excel(name = "用户性别", readConverterExp = "0=男,1=女,2=未知")
    private String sex;

    /** 用户头像 */
    private String avatar;
    /** 是否为短信验证码登录 */
    private String codeLogin;

    // 所属主管
    private String masterId;

    // 密码过期时间
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date passwordTimeout;

    // 登录失败次数
    private Integer failCount;

    // 登录失败n次后的解锁时间
    private Date unlockTime;

    /** 用户类型 00 系统用户 或者 01：customer关联用户 */
    @Eq
    private String userType;

    /** 密码 */
    @JsonIgnore
    @NotBlank(groups = UpdateUserPassword.class, message = "密码不能为空")
    private String password;

    /** 盐加密 */
    @TableField(exist = false)
    private String salt;

    /** 帐号状态（0正常 1停用） */
    @Excel(name = "帐号状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 最后登陆IP */
    @Excel(name = "最后登陆IP", type = Type.EXPORT)
    private String loginIp;

    /** 最后登陆时间 */
    @Excel(name = "最后登陆时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss", type = Type.EXPORT)
    private Date loginDate;

    /** 部门对象 */
    @Excels({
            @Excel(name = "部门名称", targetAttr = "deptName", type = Type.EXPORT),
            @Excel(name = "部门负责人", targetAttr = "leader", type = Type.EXPORT)
    })
    @TableField(exist = false)
    private SysDept dept;

    /** 角色对象 */
    @TableField(exist = false)
    private List<SysRole> roles;

    /** 角色组 */
    @TableField(exist = false)
    private String[] roleIds;

    /** 角色名称，用逗号隔开，用于列表显示 */
    @TableField(exist = false)
    private String roleNames;

    @TableField(exist = false)
    private String isBusy;

    /** 岗位组 */
    @TableField(exist = false)
    private String[] postIds;

    @TableField(exist = false)
    private List<ColumnPermissionVo> columnFilterConfig;

    @TableField(exist = false)
    private Boolean isTenantAdmin = false;

    /**
     * 是否查看所有部门，默认false
     */
    @TableField(exist = false)
    private Boolean searchAll = false;

    public SysUser() {
    }

    public SysUser(String userId) {
        this.userId = userId;
    }

    public boolean isAdmin() {
        return isAdmin(this.userId);
    }

    public static boolean isAdmin(String userId) {
        return userId != null && "1".equals(userId);
    }
}
