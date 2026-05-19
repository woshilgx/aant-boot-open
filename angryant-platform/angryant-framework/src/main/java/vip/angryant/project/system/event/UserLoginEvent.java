package vip.angryant.project.system.event;

import org.springframework.context.ApplicationEvent;
import vip.angryant.project.system.entity.SysUser;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月27日 22:32:00
 */
public class UserLoginEvent extends ApplicationEvent {
    private SysUser user;

    public UserLoginEvent(Object source, SysUser user) {
        super(source);
        this.user = user;
    }
}
