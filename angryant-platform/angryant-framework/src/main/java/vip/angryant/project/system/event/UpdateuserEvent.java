package vip.angryant.project.system.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import vip.angryant.project.system.entity.SysUser;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年05月27日 07:26:00
 */
@Getter
public class UpdateuserEvent extends ApplicationEvent {
    private SysUser user;
    private SysUser oldUser;
    public UpdateuserEvent(Object source, SysUser user, SysUser oldUser) {
        super(source);
        this.user = user;
        this.oldUser = oldUser;
    }
}
