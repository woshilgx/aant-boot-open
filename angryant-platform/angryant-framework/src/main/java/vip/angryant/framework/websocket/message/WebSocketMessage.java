package vip.angryant.framework.websocket.message;

import vip.angryant.framework.websocket.constants.WebSocketConstants;

import java.io.Serializable;
import java.util.Date;

/**
 * WebSocket 消息实体
 *
 * @author lgx
 */
public class WebSocketMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 消息类型 */
    private String type;

    /** 消息内容 */
    private Object content;

    /** 发送者ID */
    private String senderId;

    /** 发送者名称 */
    private String senderName;

    /** 发送时间 */
    private Date sendTime;

    /** 额外数据 */
    private Object data;

    public WebSocketMessage() {
    }

    public WebSocketMessage(String type, Object content) {
        this.type = type;
        this.content = content;
        this.sendTime = new Date();
    }

    public static WebSocketMessage create(String type, Object content) {
        return new WebSocketMessage(type, content);
    }

    public static WebSocketMessage newNotice(Object content) {
        return new WebSocketMessage(WebSocketConstants.MessageType.NEW_NOTICE, content);
    }

    public static WebSocketMessage systemNotification(Object content) {
        return new WebSocketMessage(WebSocketConstants.MessageType.SYSTEM_NOTIFICATION, content);
    }

    // Getter and Setter
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Object getContent() {
        return content;
    }

    public void setContent(Object content) {
        this.content = content;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public Date getSendTime() {
        return sendTime;
    }

    public void setSendTime(Date sendTime) {
        this.sendTime = sendTime;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
