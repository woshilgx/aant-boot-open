import { ref, onUnmounted, readonly } from 'vue';
import { useAppConfig } from '@vben/hooks';
import { useAccessStore } from '@vben/stores';

/**
 * WebSocket 连接管理 Hook
 * 用于站内消息的实时推送
 */
export function useNoticeWebSocket() {
  const ws = ref<WebSocket | null>(null);
  const isConnected = ref(false);
  const isDisabled = ref(false); // 标记WebSocket是否已禁用

  const accessStore = useAccessStore();
  const { apiURL } = useAppConfig(import.meta.env, import.meta.env.PROD);

  /**
   * 构建 WebSocket URL
   * 从 API URL 自动转换，支持不同环境
   */
  function getWebSocketUrl() {
    // 1. 转换协议：http → ws, https → wss
    let wsUrl = apiURL.replace(/^https?/, 'ws');

    // 2. 替换路径和端口：去掉 /dev-api 或 /prod-api 后缀
    // 开发环境：http://localhost:5777/dev-api → ws://localhost:8080/ws/notice
    // 生产环境：https://api.example.com/prod-api → wss://api.example.com/ws/notice
    wsUrl = wsUrl.replace(/\/(dev-api|prod-api)/, '/ws/notice');

    // 3. 开发环境端口替换：5777（前端）→ 8080（后端）
    if (wsUrl.includes(':5777')) {
      wsUrl = wsUrl.replace(':5777', ':8080');
    }

    // 4. 添加 token 认证
    const token = accessStore.accessToken;
    if (!token) {
      console.error('Token不存在，无法连接WebSocket');
      return null;
    }

    return `${wsUrl}?token=${token}`;
  }

  /**
   * 连接 WebSocket
   */
  function connect() {
    // 如果已检测到WebSocket禁用，不再尝试连接
    if (isDisabled.value) {
      return;
    }

    const wsUrl = getWebSocketUrl();
    if (!wsUrl) {
      console.error('WebSocket URL构建失败');
      return;
    }

    console.log('🔌 正在连接WebSocket...', wsUrl);

    try {
      ws.value = new WebSocket(wsUrl);

      ws.value.onopen = () => {
        console.log('✅ WebSocket连接成功');
        isConnected.value = true;
      };

      ws.value.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data);
          console.log('📨 收到WebSocket消息:', data);

          // 兼容后端发送的格式
          // 后端: {type: "NEW_NOTICE", content: {...}}
          // 前端期望: {type: "newNotice", payload: {...}}
          const messageType = data.type;
          const payload = data.content || data.payload;  // 兼容 content 和 payload 字段

          // 判断消息类型（支持大小写）
          if ((messageType === 'NEW_NOTICE' || messageType === 'newNotice') && payload) {
            console.log('✅ 触发 newNotice 事件');
            // 触发新消息事件，通知 basic.vue
            window.dispatchEvent(new CustomEvent('newNotice', {
              detail: payload
            }));
          } else if ((messageType === 'SYSTEM_NOTIFICATION' || messageType === 'systemNotification') && payload) {
            // 系统通知
            console.log('📢 系统通知:', payload);
          } else if ((messageType === 'NOTICE_READ' || messageType === 'noticeRead') && payload) {
            // 消息已读通知，可以刷新未读数量
            console.log('📖 消息已读通知:', payload);
          }
        } catch (error) {
          console.error('解析WebSocket消息失败:', error);
        }
      };

      ws.value.onerror = (error) => {
        console.error('❌ WebSocket错误:', error);
      };

      ws.value.onclose = (event) => {
        console.log('🔌 WebSocket连接关闭:', event.code, event.reason);
        isConnected.value = false;

        // 如果是异常关闭（非正常关闭），则重连
        // 1006: 异常关闭（可能是后端未注册Handler）
        // 1005: 无状态码
        if (event.code === 1006 || event.code === 1005) {
          console.warn('⚠️ WebSocket连接失败，可能后端未启用或网络问题，5秒后重试...');

          setTimeout(() => {
            if (!isConnected.value && !isDisabled.value) {
              // 最多重试5次，如果仍失败则标记为禁用
              if (!window._wsConnectRetryCount) {
                window._wsConnectRetryCount = 1;
              } else {
                window._wsConnectRetryCount++;
              }

              if (window._wsConnectRetryCount >= 5) {
                console.warn('🚫 WebSocket连接多次失败，已停止重连（可能是后端已禁用）');
                isDisabled.value = true;
                return;
              }

              console.log(`🔄 WebSocket重试连接 (${window._wsConnectRetryCount}/5)...`);
              connect();
            }
          }, 5000);
        }
      };
    } catch (error) {
      console.error('WebSocket连接失败:', error);
    }
  }

  /**
   * 断开连接
   */
  function disconnect() {
    if (ws.value) {
      ws.value.close();
      ws.value = null;
      isConnected.value = false;
      console.log('🔌 WebSocket已断开');
    }
  }

  /**
   * 发送消息
   */
  function send(data: any) {
    if (ws.value && isConnected.value) {
      ws.value.send(JSON.stringify(data));
      console.log('📤 WebSocket发送消息:', data);
    } else {
      console.warn('⚠️ WebSocket未连接，无法发送消息');
    }
  }

  // 组件卸载时自动断开连接
  onUnmounted(() => {
    disconnect();
  });

  return {
    connect,
    disconnect,
    send,
    isConnected: readonly(isConnected),
    isDisabled: readonly(isDisabled)
  };
}
