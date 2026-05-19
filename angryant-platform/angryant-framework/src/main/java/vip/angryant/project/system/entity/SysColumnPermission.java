package vip.angryant.project.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.framework.web.entity.BaseEntity;

import javax.validation.constraints.Size;

/**
 * 角色过滤字段对象 sys_column_filter
 *
 * @author xhq
 * @date 2021-03-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_column_permission")
public class SysColumnPermission extends BaseEntity{
    private static final long serialVersionUID = 1L;

    /**  */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    /** 列名 */
    @Size(max = 64, message = "列名 长度不能超过64")
    private String columnName;
    /** 表名 */
    @Size(max = 32, message = "表名 长度不能超过32")
    private String tableName;
    /** 角色名称 */
    @Size(max = 32, message = "角色名称 长度不能超过32")
    private String roleId;

    // 是否可读
    @TableField
    private Boolean readable;
    // 是否可编辑
    private Boolean edit;

    // 不可读时前端是否显示
    private Boolean hide;

}
