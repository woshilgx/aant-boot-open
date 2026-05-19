package vip.angryant.project.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 角色和菜单关联 sys_role_menu
 * 
  * @author lgx

 * @date 2020-04-30
 */
@Data
@TableName("sys_role_menu")
public class SysRoleMenu
{
    /** 角色ID */
    private String roleId;
    
    /** 菜单ID */
    private String menuId;

}
