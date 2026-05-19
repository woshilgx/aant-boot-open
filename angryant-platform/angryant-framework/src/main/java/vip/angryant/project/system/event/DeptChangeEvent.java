package vip.angryant.project.system.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年05月27日 07:26:00
 */
@Getter
public class DeptChangeEvent extends ApplicationEvent {
    private String deptId;
    public DeptChangeEvent(Object source, String deptId) {
        super(source);
        this.deptId = deptId;
    }
}
