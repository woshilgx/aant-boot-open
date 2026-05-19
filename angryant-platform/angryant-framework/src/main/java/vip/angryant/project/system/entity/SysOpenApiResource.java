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

/**
 * 开放API资源权限对象 sys_open_api_resource
 *
 * @author lgx
 * @date 2026-04-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_open_api_resource")
@ExcelImportConfig
public class SysOpenApiResource extends BaseEntity{
private static final long serialVersionUID = 1L;

    /** ID */
    @Size(max = 64, message = "ID 长度不能超过64")
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /** 父资源ID(0为根节点) */
    @Excel(name = "父资源ID(0为根节点)")
    @Size(max = 64, message = "父资源ID(0为根节点) 长度不能超过64")
    @Eq
    private String parentId;

    /** 资源名称 */
    @Excel(name = "资源名称")
    @Size(max = 100, message = "资源名称 长度不能超过100")
    @NotBlank(message = "资源名称 不能为空")
    @Like
    private String resourceName;

    /** 资源编码(唯一标识) */
    @Excel(name = "资源编码(唯一标识)")
    @Size(max = 100, message = "资源编码(唯一标识) 长度不能超过100")
    @NotBlank(message = "资源编码(唯一标识) 不能为空")
    @Eq
    private String resourceCode;

    /** 资源类型(0目录 1接口) */
    @Excel(name = "资源类型(0目录 1接口)")
    @Size(max = 1, message = "资源类型(0目录 1接口) 长度不能超过1")
    @Eq
    private String resourceType;

    /** 接口路径 */
    @Excel(name = "接口路径")
    @Size(max = 200, message = "接口路径 长度不能超过200")
    @Like
    private String apiPath;

    /** 请求方式(GET/POST/PUT/DELETE) */
    @Excel(name = "请求方式(GET/POST/PUT/DELETE)")
    @Size(max = 20, message = "请求方式(GET/POST/PUT/DELETE) 长度不能超过20")
    @Eq
    private String requestMethod;

    /** 接口描述 */
    @Excel(name = "接口描述")
    @Size(max = 500, message = "接口描述 长度不能超过500")
    @Like
    private String apiDesc;

    /** 是否启用(0正常 1停用) */
    @Excel(name = "是否启用(0正常 1停用)")
    @Size(max = 1, message = "是否启用(0正常 1停用) 长度不能超过1")
    @Eq
    private String isEnabled;

    /** 是否需要认证(0是 1否) */
    @Excel(name = "是否需要认证(0是 1否)")
    @Size(max = 1, message = "是否需要认证(0是 1否) 长度不能超过1")
    @Eq
    private String requireAuth;

    /** 显示顺序 */
    @Excel(name = "显示顺序")
    private Long orderNum;

    /** 子资源 */
    @TableField(exist = false)
    private List<SysOpenApiResource> children;

}
