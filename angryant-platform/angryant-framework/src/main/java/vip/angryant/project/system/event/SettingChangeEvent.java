package vip.angryant.project.system.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年08月22日 16:45:00
 */
@Getter
public class SettingChangeEvent extends ApplicationEvent {
    private String settingType;

    public SettingChangeEvent(Object source, String settingType) {
        super(source);

        this.settingType = settingType;
    }
}
