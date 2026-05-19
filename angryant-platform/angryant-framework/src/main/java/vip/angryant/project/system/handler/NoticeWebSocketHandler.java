package vip.angryant.project.system.handler;

import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import vip.angryant.framework.websocket.constants.WebSocketConstants;
import vip.angryant.framework.websocket.manager.WebSocketSessionManager;
import vip.angryant.framework.websocket.message.WebSocketMessage;

/**
 * 通知 WebSocket 处理器
 * <p>
 * 功能：
 * 1. 处理WebSocket连接建立
 * 2. 处理WebSocket消息接收
 * 3. 处理WebSocket连接关闭
 * 4. 处理连接异常
 *
 * @author lgx
 */
public class NoticeWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(NoticeWebSocketHandler.class);

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 从Session属性中获取用户信息
        String userId = (String) session.getAttributes().get(WebSocketConstants.SessionKey.USER_ID);
        String username = (String) session.getAttributes().get(WebSocketConstants.SessionKey.USERNAME);

        log.info("WebSocket连接建立 - 用户ID: {}, 用户名: {}, SessionID: {}",
                userId, username, session.getId());

        // 添加会话到管理器
        WebSocketSessionManager.addSession(userId, session);

        // 发送连接成功消息
        WebSocketMessage welcomeMsg = WebSocketMessage.systemNotification("连接成功");
        welcomeMsg.setSenderId("system");
        welcomeMsg.setSenderName("系统");
        try {
            session.sendMessage(new TextMessage(JSON.toJSONString(welcomeMsg)));
        } catch (Exception e) {
            log.error("发送欢迎消息失败", e);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // 从Session属性中获取用户信息
        String userId = (String) session.getAttributes().get(WebSocketConstants.SessionKey.USER_ID);
        String username = (String) session.getAttributes().get(WebSocketConstants.SessionKey.USERNAME);

        String payload = message.getPayload();
        log.debug("收到WebSocket消息 - 用户ID: {}, 消息内容: {}", userId, payload);

        try {
            // 解析消息
            WebSocketMessage wsMessage = JSON.parseObject(payload, WebSocketMessage.class);

            // 处理不同类型的消息
            String messageType = wsMessage.getType();
            switch (messageType) {
                case WebSocketConstants.MessageType.HEARTBEAT:
                    // 心跳消息，回复pong
                    WebSocketMessage pongMsg = WebSocketMessage.create("PONG", "pong");
                    session.sendMessage(new TextMessage(JSON.toJSONString(pongMsg)));
                    break;

                case WebSocketConstants.MessageType.NEW_NOTICE:
                    // 新消息（示例：可以转发给其他用户）
                    log.info("用户 {} 发送新消息: {}", userId, wsMessage.getContent());
                    break;

                default:
                    log.warn("未知消息类型: {}", messageType);
                    break;
            }
        } catch (Exception e) {
            log.error("处理WebSocket消息失败 - 用户ID: {}, 错误: {}", userId, e.getMessage(), e);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        String userId = (String) session.getAttributes().get(WebSocketConstants.SessionKey.USER_ID);
        log.error("WebSocket传输错误 - 用户ID: {}, SessionID: {}, 错误: {}",
                userId, session.getId(), exception.getMessage(), exception);

        // 如果是致命错误，移除会话
        if (exception instanceof java.io.IOException || !session.isOpen()) {
            WebSocketSessionManager.removeSession(session);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String userId = (String) session.getAttributes().get(WebSocketConstants.SessionKey.USER_ID);
        log.info("WebSocket连接关闭 - 用户ID: {}, SessionID: {}, 状态: {}",
                userId, session.getId(), status);

        // 从管理器中移除会话
        WebSocketSessionManager.removeSession(session);
    }

    @Override
    public boolean supportsPartialMessages() {
        // 不支持部分消息
        return false;
    }
}
