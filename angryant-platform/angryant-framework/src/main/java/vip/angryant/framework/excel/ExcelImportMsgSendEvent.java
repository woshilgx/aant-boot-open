package vip.angryant.framework.excel;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 导入结果事件，在notice 模块处理
 * @author hqingx@qq.com
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月18日 11:39:00
 */
@Getter
public class ExcelImportMsgSendEvent extends ApplicationEvent {
    //导入事件分类
    private String eventCat;

    // 事件标题
    private String eventTitle;

    private String userId;
    private String msg;

    //是sysuser 还是customer
    private String userType;

    public ExcelImportMsgSendEvent(Object source, String userId, String eventTitle, String eventCat, String msg) {
        super(source);
        this.userId = userId;
        this.eventTitle = eventTitle;
        this.eventCat = eventCat;
        this.msg = msg;
    }

    /**
     * @param source
     * @param userType   是sysuser 还是customer
     * @param userId
     * @param eventTitle
     * @param eventCat
     * @param msg
     * @return
     * @author hqingx@qq.com
     * @date 2022-02-22 22:13
     **/
    public ExcelImportMsgSendEvent(Object source, String userType, String userId, String eventTitle, String eventCat, String msg) {
        this(source, userId, eventTitle, eventCat, msg);
        this.userType = userType;
    }
}
