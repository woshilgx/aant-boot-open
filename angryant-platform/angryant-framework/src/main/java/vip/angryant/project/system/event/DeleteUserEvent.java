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
public class DeleteUserEvent extends ApplicationEvent {
    private String userId;
    public DeleteUserEvent(Object source, String userId) {
        super(source);
        this.userId = userId;
    }
}
