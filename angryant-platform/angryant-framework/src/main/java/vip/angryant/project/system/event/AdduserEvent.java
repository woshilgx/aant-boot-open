package vip.angryant.project.system.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import org.springframework.web.bind.annotation.GetMapping;
import vip.angryant.project.system.entity.SysUser;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年05月27日 07:26:00
 */
@Getter
public class AdduserEvent extends ApplicationEvent {
    private SysUser user;
    public AdduserEvent(Object source,SysUser user) {
        super(source);
        this.user = user;
    }
}
