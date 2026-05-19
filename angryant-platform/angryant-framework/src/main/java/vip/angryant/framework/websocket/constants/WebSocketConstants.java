package vip.angryant.framework.websocket.constants;

/**
 * WebSocket 常量定义
 *
 * @author lgx
 */
public class WebSocketConstants {

    /**
     * WebSocket 端点路径
     */
    public static final String NOTICE_ENDPOINT = "/ws/notice";

    /**
     * 允许的源（生产环境建议配置具体域名）
     */
    public static final String ALLOWED_ORIGINS = "*";

    /**
     * 消息类型
     */
    public static final class MessageType {
        /** 新消息 */
        public static final String NEW_NOTICE = "NEW_NOTICE";

        /** 心跳 */
        public static final String HEARTBEAT = "HEARTBEAT";

        /** 系统通知 */
        public static final String SYSTEM_NOTIFICATION = "SYSTEM_NOTIFICATION";

        /** 在线状态更新 */
        public static final String ONLINE_STATUS = "ONLINE_STATUS";
    }

    /**
     * Session 属性键
     */
    public static final class SessionKey {
        /** 用户ID */
        public static final String USER_ID = "userId";

        /** 用户名 */
        public static final String USERNAME = "username";

        /** Token */
        public static final String TOKEN = "token";

        /** 连接时间 */
        public static final String CONNECT_TIME = "connectTime";
    }

    /**
     * 心跳间隔（毫秒）
     */
    public static final long HEARTBEAT_INTERVAL = 30000; // 30秒

    /**
     * 连接超时时间（毫秒）
     */
    public static final long SESSION_TIMEOUT = 30 * 60 * 1000; // 30分钟
}
