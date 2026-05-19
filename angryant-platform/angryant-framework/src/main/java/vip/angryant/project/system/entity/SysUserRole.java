package vip.angryant.project.system.entity ;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 用户和角色关联 sys_user_role
 * 
  * @author lgx

 * @date 2020-04-30
 */
@Data
@TableName("sys_user_role")
public class SysUserRole
{
    /** 用户ID */
    private String userId;
    
    /** 角色ID */
    private String roleId;


    @TableField(exist = false)
    private String roleName;

}
