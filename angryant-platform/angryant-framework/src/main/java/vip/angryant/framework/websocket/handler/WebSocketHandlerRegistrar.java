package vip.angryant.framework.websocket.handler;

import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket 处理器注册接口
 * <p>
 * 业务模块实现此接口来注册自己的 WebSocket Handler
 * <p>
 * 使用示例：
 * <pre>
 * &#64;Component
 * public class NoticeWebSocketHandlerRegistrar implements WebSocketHandlerRegistrar {
 *     &#64;Override
 *     public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
 *         registry.addHandler(new NoticeWebSocketHandler(), "/ws/notice")
 *                 .addInterceptors(new WebSocketHandshakeInterceptor())
 *                 .setAllowedOrigins("*");
 *     }
 * }
 * </pre>
 *
 * @author lgx
 */
public interface WebSocketHandlerRegistrar {

    /**
     * 注册 WebSocket Handler
     *
     * @param registry WebSocket 处理器注册表
     */
    void registerWebSocketHandlers(WebSocketHandlerRegistry registry);

    /**
     * 获取注册顺序（数字越小越优先）
     * <p>
     * 默认值：100
     *
     * @return 顺序
     */
    default int getOrder() {
        return 100;
    }
}
