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
 * 开放应用API权限关联对象 sys_open_app_api
 *
 * @author lgx
 * @date 2026-04-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_open_app_api")
@ExcelImportConfig
public class SysOpenAppApi extends BaseEntity{
private static final long serialVersionUID = 1L;

    /** ID */
    @Size(max = 64, message = "ID 长度不能超过64")
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /** 应用ID */
    @Excel(name = "应用ID")
    @Size(max = 64, message = "应用ID 长度不能超过64")
    @NotBlank(message = "应用ID 不能为空")
    @Eq
    private String appId;

    /** 资源ID */
    @Excel(name = "资源ID")
    @Size(max = 64, message = "资源ID 长度不能超过64")
    @NotBlank(message = "资源ID 不能为空")
    @Eq
    private String resourceId;


}
