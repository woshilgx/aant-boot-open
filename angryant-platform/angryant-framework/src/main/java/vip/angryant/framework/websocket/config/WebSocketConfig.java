package vip.angryant.framework.websocket.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import vip.angryant.framework.websocket.handler.WebSocketHandlerRegistrar;
import vip.angryant.common.utils.PropertiesUtil;

import java.util.Comparator;
import java.util.List;

/**
 * WebSocket 配置类
 * <p>
 * 功能：
 * 1. 启用WebSocket支持
 * 2. 自动扫描并注册所有业务模块的 WebSocket Handler
 * 3. 业务模块通过实现 WebSocketHandlerRegistrar 接口来注册自己的 Handler
 * <p>
 * 架构优势：
 * - 框架层不依赖业务层，完全解耦
 * - 支持多业务模块扩展
 * - 符合开闭原则
 *
 * @author lgx
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private static final Logger log = LoggerFactory.getLogger(WebSocketConfig.class);

    /**
     * 自动注入所有实现了 WebSocketHandlerRegistrar 接口的 Bean
     * <p>
     * Spring 会自动收集所有业务模块的注册器实现
     */
    @Autowired(required = false)
    private List<WebSocketHandlerRegistrar> registrars;

    /**
     * 注册所有 WebSocket 处理器
     * <p>
     * 遍历所有业务模块的注册器，按顺序注册 WebSocket Handler
     *
     * @param registry WebSocket处理器注册表
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 使用 PropertiesUtil 读取 WebSocket 开关
        Boolean enabled = PropertiesUtil.get("websocket.enabled", Boolean.class, true);

        if (!enabled) {
            log.info("WebSocket 功能已关闭（配置: websocket.enabled=false），跳过 Handler 注册");
            return;
        }

        if (registrars == null || registrars.isEmpty()) {
            log.warn("未找到任何 WebSocket Handler 注册器");
            return;
        }

        // 按 order 排序（数字越小越优先）
        registrars.sort(Comparator.comparingInt(WebSocketHandlerRegistrar::getOrder));

        // 注册所有业务模块的 Handler
        for (WebSocketHandlerRegistrar registrar : registrars) {
            try {
                registrar.registerWebSocketHandlers(registry);
                log.info("注册 WebSocket Handler 成功: {}", registrar.getClass().getSimpleName());
            } catch (Exception e) {
                log.error("注册 WebSocket Handler 失败: {}", registrar.getClass().getSimpleName(), e);
            }
        }

        log.info("WebSocket 配置完成，共注册 {} 个 Handler", registrars.size());
    }
}
