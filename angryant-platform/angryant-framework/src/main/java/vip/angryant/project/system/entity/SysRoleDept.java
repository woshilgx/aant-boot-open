package vip.angryant.project.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 角色和部门关联 sys_role_dept
 * 
  * @author lgx

 * @date 2020-04-30
 */
@Data
@TableName("sys_role_dept")
public class SysRoleDept
{
    /** 角色ID */
    private String roleId;
    
    /** 部门ID */
    private String deptId;

}
