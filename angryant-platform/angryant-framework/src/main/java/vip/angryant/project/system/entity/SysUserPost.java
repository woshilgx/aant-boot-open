package vip.angryant.project.system.entity ;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 用户和岗位关联 sys_user_post
 * 
  * @author lgx

 * @date 2020-04-30
 */
@Data
@TableName("sys_user_post")
public class SysUserPost
{
    /** 用户ID */
    private String userId;
    
    /** 岗位ID */
    private String postId;

}
