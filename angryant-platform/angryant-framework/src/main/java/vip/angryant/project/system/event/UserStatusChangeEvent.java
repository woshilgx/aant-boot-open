package vip.angryant.project.system.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import vip.angryant.project.system.entity.SysUser;

/**
 * 设置用户的状态后派发事件
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年12月02日 21:31:00
 */
@Getter
public class UserStatusChangeEvent extends ApplicationEvent {

    private SysUser user;

    private SysUser old;

    public UserStatusChangeEvent(Object source, SysUser user,SysUser old) {
        super(source);
        this.user = user;
        this.old = old;
    }
}
