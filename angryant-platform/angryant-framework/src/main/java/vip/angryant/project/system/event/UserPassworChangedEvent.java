package vip.angryant.project.system.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年06月29日 09:08:00
 */
@Getter
public class UserPassworChangedEvent extends ApplicationEvent {
    private String oldPass;

    private String newPass;

    private String encryptPassword;

    private String userId;

    public UserPassworChangedEvent(Object source, String userId,String oldPass, String newPass ,String encryptPassword) {
        super(source);
        this.userId = userId;
        this.oldPass = oldPass;
        this.newPass = newPass;
        this.encryptPassword = encryptPassword;

    }
}
