package vip.angryant.project.system.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.framework.websocket.config.WebSocketHandshakeInterceptor;
import vip.angryant.framework.websocket.constants.WebSocketConstants;
import vip.angryant.framework.websocket.handler.WebSocketHandlerRegistrar;
import vip.angryant.project.system.handler.NoticeWebSocketHandler;

/**
 * 站内消息 WebSocket 注册器
 * <p>
 * 负责注册站内消息通知的 WebSocket Handler
 *
 * @author lgx
 */
@Component
public class NoticeWebSocketHandlerRegistrar implements WebSocketHandlerRegistrar {

    private static final Logger log = LoggerFactory.getLogger(NoticeWebSocketHandlerRegistrar.class);

    @Autowired
    private WebSocketHandshakeInterceptor handshakeInterceptor;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 使用 PropertiesUtil 读取端点配置
        String endpoint = PropertiesUtil.get("websocket.endpoint", String.class, "/ws/notice");
        String allowedOrigins = PropertiesUtil.get("websocket.allowed-origins", String.class, "*");

        registry.addHandler(new NoticeWebSocketHandler(), endpoint)
                .addInterceptors(handshakeInterceptor)
                .setAllowedOrigins(allowedOrigins);

        log.info("注册站内消息 WebSocket Handler 成功 - 端点: {}", endpoint);
    }

    @Override
    public int getOrder() {
        return 10; // 较高优先级
    }
}
