package vip.angryant.framework.websocket.manager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.socket.WebSocketSession;
import vip.angryant.framework.websocket.constants.WebSocketConstants;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * WebSocket Session 管理器
 * <p>
 * 负责：
 * 1. 管理 WebSocket 连接会话
 * 2. 提供用户ID到Session的映射
 * 3. 发送消息到指定用户或广播
 * 4. 统计在线连接数
 *
 * @author lgx
 */
public class WebSocketSessionManager {

    private static final Logger log = LoggerFactory.getLogger(WebSocketSessionManager.class);

    /**
     * 用户ID -> WebSocketSession 映射
     */
    private static final ConcurrentHashMap<String, WebSocketSession> USER_SESSIONS = new ConcurrentHashMap<>();

    /**
     * SessionId -> 用户ID 映射（用于断开时反向查找）
     */
    private static final ConcurrentHashMap<String, String> SESSION_USER_MAP = new ConcurrentHashMap<>();

    /**
     * 在线连接数计数器
     */
    private static final AtomicInteger ONLINE_COUNT = new AtomicInteger(0);

    /**
     * 添加会话
     *
     * @param userId  用户ID
     * @param session WebSocket会话
     */
    public static void addSession(String userId, WebSocketSession session) {
        if (userId == null || session == null) {
            return;
        }

        // 如果该用户已有连接，先关闭旧连接
        WebSocketSession oldSession = USER_SESSIONS.get(userId);
        if (oldSession != null && oldSession.isOpen()) {
            try {
                oldSession.close();
            } catch (IOException e) {
                log.warn("关闭旧连接失败: {}", e.getMessage());
            }
        }

        USER_SESSIONS.put(userId, session);
        SESSION_USER_MAP.put(session.getId(), userId);
        int count = ONLINE_COUNT.incrementAndGet();

        log.info("WebSocket连接建立 - 用户ID: {}, SessionID: {}, 当前在线数: {}",
                userId, session.getId(), count);
    }

    /**
     * 移除会话
     *
     * @param session WebSocket会话
     */
    public static void removeSession(WebSocketSession session) {
        if (session == null) {
            return;
        }

        String userId = SESSION_USER_MAP.remove(session.getId());
        if (userId != null) {
            WebSocketSession removedSession = USER_SESSIONS.remove(userId);
            if (removedSession != null) {
                int count = ONLINE_COUNT.decrementAndGet();
                log.info("WebSocket连接断开 - 用户ID: {}, SessionID: {}, 当前在线数: {}",
                        userId, session.getId(), count);
            }
        }
    }

    /**
     * 移除会话（根据用户ID）
     *
     * @param userId 用户ID
     */
    public static void removeSessionByUserId(String userId) {
        if (userId == null) {
            return;
        }

        WebSocketSession session = USER_SESSIONS.remove(userId);
        if (session != null) {
            SESSION_USER_MAP.remove(session.getId());
            int count = ONLINE_COUNT.decrementAndGet();
            log.info("WebSocket连接断开 - 用户ID: {}, SessionID: {}, 当前在线数: {}",
                    userId, session.getId(), count);
        }
    }

    /**
     * 获取用户会话
     *
     * @param userId 用户ID
     * @return WebSocket会话
     */
    public static WebSocketSession getSession(String userId) {
        return USER_SESSIONS.get(userId);
    }

    /**
     * 判断用户是否在线
     *
     * @param userId 用户ID
     * @return 是否在线
     */
    public static boolean isOnline(String userId) {
        WebSocketSession session = USER_SESSIONS.get(userId);
        return session != null && session.isOpen();
    }

    /**
     * 发送消息给指定用户
     *
     * @param userId  用户ID
     * @param message 消息内容
     * @return 是否发送成功
     */
    public static boolean sendMessage(String userId, String message) {
        WebSocketSession session = getSession(userId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new org.springframework.web.socket.TextMessage(message));
                return true;
            } catch (IOException e) {
                log.error("发送WebSocket消息失败 - 用户ID: {}, 错误: {}", userId, e.getMessage());
                return false;
            }
        }
        log.warn("用户不在线或会话已关闭 - 用户ID: {}", userId);
        return false;
    }

    /**
     * 广播消息给所有在线用户
     *
     * @param message 消息内容
     * @return 成功发送的数量
     */
    public static int broadcast(String message) {
        int successCount = 0;
        for (WebSocketSession session : USER_SESSIONS.values()) {
            if (session != null && session.isOpen()) {
                try {
                    session.sendMessage(new org.springframework.web.socket.TextMessage(message));
                    successCount++;
                } catch (IOException e) {
                    log.error("广播消息失败 - SessionID: {}, 错误: {}", session.getId(), e.getMessage());
                }
            }
        }
        return successCount;
    }

    /**
     * 获取在线用户列表
     *
     * @return 用户ID列表
     */
    public static java.util.Set<String> getOnlineUsers() {
        return USER_SESSIONS.keySet();
    }

    /**
     * 获取在线连接数
     *
     * @return 在线数量
     */
    public static int getOnlineCount() {
        return ONLINE_COUNT.get();
    }

    /**
     * 获取所有会话
     *
     * @return 会话列表
     */
    public static java.util.Collection<WebSocketSession> getAllSessions() {
        return USER_SESSIONS.values();
    }

    /**
     * 清空所有会话（慎用）
     */
    public static void clearAll() {
        for (WebSocketSession session : USER_SESSIONS.values()) {
            if (session != null && session.isOpen()) {
                try {
                    session.close();
                } catch (IOException e) {
                    log.error("关闭会话失败 - SessionID: {}", session.getId(), e);
                }
            }
        }
        USER_SESSIONS.clear();
        SESSION_USER_MAP.clear();
        ONLINE_COUNT.set(0);
        log.info("已清空所有WebSocket会话");
    }
}
