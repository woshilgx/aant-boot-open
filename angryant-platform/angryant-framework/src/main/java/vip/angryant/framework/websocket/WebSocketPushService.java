package vip.angryant.framework.websocket;

import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import vip.angryant.framework.websocket.manager.WebSocketSessionManager;
import vip.angryant.framework.websocket.message.WebSocketMessage;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * WebSocket 消息推送服务
 * <p>
 * 提供统一的消息推送接口，简化业务层调用
 *
 * @author lgx
 */
@Service
public class WebSocketPushService {

    private static final Logger log = LoggerFactory.getLogger(WebSocketPushService.class);

    /**
     * 发送消息给指定用户
     *
     * @param userId   用户ID
     * @param message  消息对象
     * @return 是否发送成功
     */
    public boolean pushMessage(String userId, WebSocketMessage message) {
        if (userId == null || message == null) {
            log.warn("推送消息失败：参数为空");
            return false;
        }

        try {
            String jsonMessage = JSON.toJSONString(message);
            boolean success = WebSocketSessionManager.sendMessage(userId, jsonMessage);

            if (success) {
                log.debug("推送消息成功 - 用户ID: {}, 消息类型: {}", userId, message.getType());
            } else {
                log.warn("推送消息失败 - 用户不在线 - 用户ID: {}", userId);
            }

            return success;
        } catch (Exception e) {
            log.error("推送消息异常 - 用户ID: {}", userId, e);
            return false;
        }
    }

    /**
     * 发送文本消息给指定用户
     *
     * @param userId  用户ID
     * @param content 消息内容
     * @return 是否发送成功
     */
    public boolean pushMessage(String userId, Object content) {
        WebSocketMessage message = WebSocketMessage.newNotice(content);
        return pushMessage(userId, message);
    }

    /**
     * 推送新消息通知给多个用户
     *
     * @param userIds 用户ID列表
     * @param notice 消息内容
     * @return 推送成功的用户数
     */
    public int pushNewNotice(List<String> userIds, Map<String, Object> notice) {
        if (userIds == null || userIds.isEmpty() || notice == null) {
            log.warn("推送新消息失败：参数为空");
            return 0;
        }

        try {
            int successCount = 0;
            for (String userId : userIds) {
                WebSocketMessage message = WebSocketMessage.newNotice(notice);
                // 将消息对象转换为JSON字符串
                String jsonMessage = JSON.toJSONString(message);
                if (WebSocketSessionManager.sendMessage(userId, jsonMessage)) {
                    successCount++;
                }
            }

            log.info("推送新消息通知完成 - 目标用户数: {}, 成功数: {}", userIds.size(), successCount);
            return successCount;
        } catch (Exception e) {
            log.error("推送新消息异常", e);
            return 0;
        }
    }

    /**
     * 发送自定义类型消息给指定用户
     *
     * @param userId  用户ID
     * @param type    消息类型
     * @param content 消息内容
     * @return 是否发送成功
     */
    public boolean pushMessage(String userId, String type, Object content) {
        WebSocketMessage message = WebSocketMessage.create(type, content);
        return pushMessage(userId, message);
    }

    /**
     * 广播消息给所有在线用户
     *
     * @param message 消息对象
     * @return 成功发送的数量
     */
    public int broadcast(WebSocketMessage message) {
        if (message == null) {
            log.warn("广播消息失败：参数为空");
            return 0;
        }

        try {
            String jsonMessage = JSON.toJSONString(message);
            int count = WebSocketSessionManager.broadcast(jsonMessage);
            log.info("广播消息成功 - 在线人数: {}, 消息类型: {}", count, message.getType());
            return count;
        } catch (Exception e) {
            log.error("广播消息异常", e);
            return 0;
        }
    }

    /**
     * 广播文本消息给所有在线用户
     *
     * @param content 消息内容
     * @return 成功发送的数量
     */
    public int broadcast(Object content) {
        WebSocketMessage message = WebSocketMessage.newNotice(content);
        return broadcast(message);
    }

    /**
     * 广播自定义类型消息给所有在线用户
     *
     * @param type    消息类型
     * @param content 消息内容
     * @return 成功发送的数量
     */
    public int broadcast(String type, Object content) {
        WebSocketMessage message = WebSocketMessage.create(type, content);
        return broadcast(message);
    }

    /**
     * 发送消息给多个用户
     *
     * @param userIds 用户ID列表
     * @param message 消息对象
     * @return 成功发送的数量
     */
    public int pushToUsers(Collection<String> userIds, WebSocketMessage message) {
        if (userIds == null || userIds.isEmpty() || message == null) {
            log.warn("批量推送消息失败：参数为空");
            return 0;
        }

        try {
            String jsonMessage = JSON.toJSONString(message);
            int successCount = 0;

            for (String userId : userIds) {
                boolean success = WebSocketSessionManager.sendMessage(userId, jsonMessage);
                if (success) {
                    successCount++;
                }
            }

            log.info("批量推送消息完成 - 目标用户数: {}, 成功数: {}", userIds.size(), successCount);
            return successCount;
        } catch (Exception e) {
            log.error("批量推送消息异常", e);
            return 0;
        }
    }

    /**
     * 发送消息给多个用户
     *
     * @param userIds 用户ID列表
     * @param content 消息内容
     * @return 成功发送的数量
     */
    public int pushToUsers(Collection<String> userIds, Object content) {
        WebSocketMessage message = WebSocketMessage.newNotice(content);
        return pushToUsers(userIds, message);
    }

    /**
     * 判断用户是否在线
     *
     * @param userId 用户ID
     * @return 是否在线
     */
    public boolean isOnline(String userId) {
        return WebSocketSessionManager.isOnline(userId);
    }

    /**
     * 获取所有在线用户
     *
     * @return 在线用户ID集合
     */
    public Set<String> getOnlineUsers() {
        return WebSocketSessionManager.getOnlineUsers();
    }

    /**
     * 获取在线用户数量
     *
     * @return 在线用户数
     */
    public int getOnlineCount() {
        return WebSocketSessionManager.getOnlineCount();
    }

    /**
     * 发送系统通知
     *
     * @param content 通知内容
     * @return 成功发送的数量
     */
    public int sendSystemNotification(Object content) {
        WebSocketMessage message = WebSocketMessage.systemNotification(content);
        message.setSenderId("system");
        message.setSenderName("系统");
        return broadcast(message);
    }
}
