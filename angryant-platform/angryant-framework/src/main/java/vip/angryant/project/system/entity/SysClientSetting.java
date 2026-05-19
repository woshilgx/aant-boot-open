package vip.angryant.project.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年08月31日 22:33:00
 */

@Data
@TableName("sys_client_setting")
public class SysClientSetting {
    private String id;
    private String val;
}
