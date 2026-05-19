package vip.angryant.framework.websocket.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.security.service.TokenService;
import vip.angryant.framework.websocket.constants.WebSocketConstants;

import java.util.Map;

/**
 * WebSocket 握手拦截器
 * <p>
 * 功能：
 * 1. 验证 Token 有效性
 * 2. 提取用户信息并存入 Session
 *
 * @author lgx
 */
@Component
public class WebSocketHandshakeInterceptor implements HandshakeInterceptor {

    private static final Logger log = LoggerFactory.getLogger(WebSocketHandshakeInterceptor.class);

    @Autowired
    private TokenService tokenService;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {

        if (request instanceof ServletServerHttpRequest) {
            ServletServerHttpRequest servletRequest = (ServletServerHttpRequest) request;

            // 1. 从 URI 参数获取 token
            String token = servletRequest.getServletRequest().getParameter("token");

            if (token == null || token.isEmpty()) {
                log.warn("WebSocket握手失败：缺少token参数");
                return false;
            }

            // 2. 使用 TokenService 解析并获取用户信息
            LoginUser loginUser = tokenService.getLoginUser(token);

            if (loginUser == null) {
                log.warn("WebSocket握手失败：token无效或已过期");
                return false;
            }

            // 3. 验证 token 有效性（检查是否过期）
            if (!tokenService.checkToken(loginUser)) {
                log.warn("WebSocket握手失败：token已过期");
                return false;
            }

            // 4. 提取用户信息
            String userId = loginUser.getUser().getUserId();
            String username = loginUser.getUser().getUserName();

            // 5. 将用户信息存入 WebSocket Session 属性
            attributes.put(WebSocketConstants.SessionKey.USER_ID, userId);
            attributes.put(WebSocketConstants.SessionKey.USERNAME, username);
            attributes.put(WebSocketConstants.SessionKey.TOKEN, token);
            attributes.put(WebSocketConstants.SessionKey.CONNECT_TIME, System.currentTimeMillis());

            log.info("WebSocket握手成功 - 用户：{} ({})", username, userId);
            return true;
        }

        log.warn("WebSocket握手失败：无效的请求类型");
        return false;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        if (exception != null) {
            log.error("WebSocket握手后处理异常", exception);
        }
    }
}
