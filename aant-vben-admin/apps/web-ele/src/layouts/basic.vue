<script lang="ts" setup>
import type { NotificationItem } from '@vben/layouts';

import { computed, ref, watch, onMounted } from 'vue';

import { AuthenticationLoginExpiredModal, useVbenDrawer } from '@vben/common-ui';
import { useWatermark, useAppConfig } from '@vben/hooks';
import { UserRoundCog } from '@vben/icons';
import {
  BasicLayout,
  LockScreen,
  Notification,
  UserDropdown,
} from '@vben/layouts';
import { preferences } from '@vben/preferences';
import { useAccessStore, useUserStore } from '@vben/stores';
import { useAuthStore } from '#/store';
import LoginForm from '#/views/_core/authentication/login.vue';

// 导入消息通知相关API
import {
  getMyMessages,
  markAsRead,
  batchMarkAsRead,
  deleteMyMessages,
  getUnreadCount,
  getNotice,
  getMyMessageByNoticeId
} from '#/api/system/notice';

// 导入时间格式化工具
import { getRelativeTime } from '#/utils/dateUtil';

// 导入WebSocket Hook
import { useNoticeWebSocket } from '#/hooks/useNoticeWebSocket';

// 导入Element Plus图标
import { User, Calendar, Clock, Paperclip, Document, Warning, InfoFilled } from '@element-plus/icons-vue';

import { ElMessage, ElMessageBox, ElTag, ElIcon, ElDivider, ElButton, ElCard, ElSpace } from 'element-plus';

import { useRouter } from 'vue-router';
const router = useRouter();

// 获取API配置
const { apiURL } = useAppConfig(import.meta.env, import.meta.env.PROD);

// 消息通知状态
const notifications = ref<NotificationItem[]>([]);
const unreadCount = ref(0);
const loading = ref(false);

// ========== 消息详情 Drawer 相关 ==========
const [NoticeDetailDrawer, noticeDetailDrawerApi] = useVbenDrawer();
const noticeDetail = ref<any>(null);
const noticeDetailLoading = ref(false);

// 附件数量计算属性
const attachmentCount = computed(() => {
  // ✅ 后端 getter 自动转换 attachmentIds -> attachmentIdList
  if (!noticeDetail.value?.attachmentIdList) return 0;
  return noticeDetail.value.attachmentIdList.length;
});

const userStore = useUserStore();
const authStore = useAuthStore();
const accessStore = useAccessStore();
const { destroyWatermark, updateWatermark } = useWatermark();

// 只显示未读消息
const unreadNotifications = computed(() =>
  notifications.value.filter((item) => !item.isRead)
);

// 显示红点（基于未读列表）
const showDot = computed(() => unreadNotifications.value.length > 0);

const menus = computed(() => [
   {
	  handler: () => {
		router.push({ name: 'personalCenter' });
	  },
	  icon: UserRoundCog,
	  text: '个人中心',
   },
]);

const avatar = computed(() => {
  const this_avatar = userStore.userInfo?.avatar ?? preferences.app.defaultAvatar;
    // 如果头像路径已经是完整URL，直接返回；否则拼接基础URL
    if (this_avatar.startsWith('http') || this_avatar.startsWith('data:')) {
		 return this_avatar
	}
    return import.meta.env.VITE_GLOB_API_URL + this_avatar
});

async function handleLogout() {
  await authStore.logout(false);
}

// ==================== 消息通知功能 ====================

/**
 * 获取我的消息列表
 */
async function fetchNotifications() {
  loading.value = true;
  try {
    const response = await getMyMessages({
      pageNum: 1,
      pageSize: 10
    });

    // 转换后端数据为前端格式
    notifications.value = response.rows.map((item: any) => {
      // 处理头像URL
      let avatarUrl = item.senderAvatar || `${import.meta.env.VITE_GLOB_API_URL}/avatar/default.png`;
      if (item.senderAvatar && !item.senderAvatar.startsWith('http')) {
        avatarUrl = import.meta.env.VITE_GLOB_API_URL + item.senderAvatar;
      }

      return {
        avatar: avatarUrl,
        date: getRelativeTime(item.sendTime),
        isRead: item.readStatus === '1',
        message: item.noticeContent || '',
        title: item.noticeTitle,
        senderName: item.senderName,
        // 保存原始数据用于后续操作
        _raw: item
      };
    });
  } catch (error) {
    console.error('获取消息列表失败:', error);
  } finally {
    loading.value = false;
  }
}

/**
 * 获取未读消息数量
 */
async function fetchUnreadCount() {
  try {
    const response = await getUnreadCount();
    unreadCount.value = response.data || 0;
  } catch (error) {
    console.error('获取未读数量失败:', error);
  }
}

/**
 * 点击消息（打开详情抽屉 + 标记已读）
 */
async function handleRead(item: NotificationItem) {
  try {
    // 打开 Drawer
    noticeDetailDrawerApi.open();

    // 加载消息详情
    await loadNoticeDetail(item._raw.noticeId);

    // 获取 receiverId（如果不存在则重新查询）
    let receiverId = item._raw.receiverId;
    if (!receiverId) {
      // WebSocket 推送的消息没有 receiverId，需要重新查询
      const receiverRes = await getMyMessageByNoticeId(item._raw.noticeId);
      if (receiverRes.data) {
        // ✅ 后端通过 XML 关联查询返回完整数据（包含附件）
        receiverId = receiverRes.data.receiverId;
        // 更新本地数据
        item._raw.receiverId = receiverId;
      }
    }

    // 调用API标记已读
    if (receiverId) {
      await markAsRead(receiverId);
      // 更新本地状态
      item.isRead = true;
      // 刷新未读数量
      await fetchUnreadCount();
    }
  } catch (error) {
    console.error('加载消息详情失败:', error);
    ElMessage.error('加载消息详情失败');
  }
}

/**
 * 加载消息详情
 */
async function loadNoticeDetail(noticeId: string) {
  noticeDetailLoading.value = true;
  try {
    // 调用 API 获取详情
    const response = await getNotice(noticeId);
    noticeDetail.value = response.data;

    // ✅ 附件加载由 aa-oss-object-select-drawer 组件自动处理
    // 无需手动加载
  } catch (error) {
    console.error('获取消息详情失败:', error);
    ElMessage.error('获取消息详情失败');
  } finally {
    noticeDetailLoading.value = false;
  }
}

/**
 * 获取优先级标签类型
 */
function getPriorityTagType(priority?: string) {
  switch (priority) {
    case '3': return 'danger';  // 紧急 - 红色
    case '2': return 'warning'; // 重要 - 橙色
    default: return 'info';     // 普通 - 灰色
  }
}

/**
 * 获取优先级文本
 */
function getPriorityText(priority?: string) {
  switch (priority) {
    case '3': return '紧急';
    case '2': return '重要';
    default: return '普通';
  }
}

/**
 * 清空消息
 */
async function handleNoticeClear() {
  try {
    // 获取所有消息的receiverId
    const receiverIds = notifications.value
      .filter(item => !item.isRead)
      .map(item => item._raw.receiverId);

    if (receiverIds.length > 0) {
      await deleteMyMessages(receiverIds);
    }

    // 清空本地数据
    notifications.value = [];

    // 刷新未读数量
    await fetchUnreadCount();

    ElMessage.success('消息已清空');
  } catch (error) {
    console.error('清空消息失败:', error);
    ElMessage.error('清空消息失败');
  }
}

/**
 * 全部标记已读
 * ✅ 添加确认对话框，防止误操作
 */
async function handleMakeAll() {
  try {
    // 获取所有未读消息
    const unreadNotices = notifications.value.filter(item => !item.isRead);

    // 如果没有未读消息，直接返回
    if (unreadNotices.length === 0) {
      ElMessage.info('暂无未读消息');
      return;
    }

    // ✅ 添加确认对话框
    await ElMessageBox.confirm(
      `确认要标记 ${unreadNotices.length} 条消息为已读吗？`,
      '全部标记已读',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info',
      }
    );

    // 用户确认后，执行标记操作
    const noticeIds = unreadNotices.map(item => item._raw.noticeId);
    await batchMarkAsRead(noticeIds);

    // 更新本地状态
    notifications.value.forEach((item) => (item.isRead = true));

    // 刷新未读数量
    await fetchUnreadCount();

    ElMessage.success('已全部标记为已读');
  } catch (error) {
    // 用户取消操作或发生错误
    if (error !== 'cancel') {
      console.error('标记全部已读失败:', error);
      ElMessage.error('标记全部已读失败');
    }
  }
}

/**
 * 查看全部消息
 * ✅ 跳转到"我的通知"页面
 */
function handleViewAll() {
  router.push({ name: 'Mynotice' });
}

/**
 * 处理WebSocket新消息
 */
function handleNewNotice(notice: any) {
  // 在消息列表顶部添加新消息
  let avatarUrl = notice.senderAvatar || `${import.meta.env.VITE_GLOB_API_URL}/avatar/default.png`;
  if (notice.senderAvatar && !notice.senderAvatar.startsWith('http')) {
    avatarUrl = import.meta.env.VITE_GLOB_API_URL + notice.senderAvatar;
  }

  // 格式化发送时间
  const sendTime = notice.sendTime ? new Date(notice.sendTime) : new Date();
  const formattedTime = getRelativeTime(sendTime);

  const newNotification: NotificationItem = {
    avatar: avatarUrl,
    date: formattedTime,
    isRead: false,
    message: notice.noticeContent || '',
    title: notice.noticeTitle,
    senderName: notice.senderName,  // 发送者名称
    _raw: notice
  };

  notifications.value.unshift(newNotification);

  // 限制最多显示10条
  if (notifications.value.length > 10) {
    notifications.value = notifications.value.slice(0, 10);
  }

  // 更新未读数量
  unreadCount.value++;

  // 显示桌面通知（可选）
  if ('Notification' in window && Notification.permission === 'granted') {
    new Notification(notice.noticeTitle, {
      body: notice.noticeContent,
      icon: avatarUrl,
      tag: notice.noticeId
    });
  }
}
watch(
  () => preferences.app.watermark,
  async (enable) => {
    if (enable) {
      await updateWatermark({
        content: `${userStore.userInfo?.userName} - ${userStore.userInfo?.nickName}`,
      });
    } else {
      destroyWatermark();
    }
  },
  {
    immediate: true,
  },
);

// ==================== 初始化 ====================

// 创建WebSocket实例并监听新消息
const { connect: connectWebSocket } = useNoticeWebSocket();

// 组件挂载时初始化
onMounted(async () => {
  // 初始化消息列表和未读数量
  await fetchNotifications();
  await fetchUnreadCount();

  // 连接WebSocket监听新消息
  connectWebSocket();

  // 监听WebSocket推送的新消息事件
  window.addEventListener('newNotice', ((event: CustomEvent) => {
    handleNewNotice(event.detail);
  }) as EventListener);

  // 请求桌面通知权限
  if ('Notification' in window && Notification.permission === 'default') {
    Notification.requestPermission();
  }
});
</script>

<template>
  <BasicLayout @clear-preferences-and-logout="handleLogout">
    <template #user-dropdown>
      <UserDropdown
        :avatar
        :menus
        :text="userStore.userInfo?.nickName"
        :description="userStore.userInfo?.phonenumber"
        @logout="handleLogout"
      />
    </template>
    <template #notification>
      <Notification
        :dot="showDot"
        :notifications="unreadNotifications"
        @clear="handleNoticeClear"
        @make-all="handleMakeAll"
        @read="handleRead"
        @view-all="handleViewAll"
      />
    </template>
    <template #extra>
      <AuthenticationLoginExpiredModal
        v-model:open="accessStore.loginExpired"
        :avatar
      >
        <LoginForm />
      </AuthenticationLoginExpiredModal>
    </template>
    <template #lock-screen>
      <LockScreen :avatar @to-login="handleLogout" />
    </template>
  </BasicLayout>

  <!-- ========== 消息详情 Drawer ========== -->
  <NoticeDetailDrawer
    class="notice-detail-drawer-simple w-[900px]"
    :title="''"
    :z-index="800"
    @cancel="noticeDetailDrawerApi.close"
  >
    <template #default>
      <!-- 加载状态 -->
      <div v-if="noticeDetailLoading" class="loading-container">
        <el-skeleton :rows="6" animated />
      </div>

      <!-- 详情内容 -->
      <div v-else-if="noticeDetail" class="notice-detail-wrapper-simple">

        <!-- ========== 标题栏 ========== -->
        <div class="notice-header-simple">
          <div class="header-left">
            <h1 class="notice-title-simple">
              {{ noticeDetail.noticeTitle }}
            </h1>
          </div>
          <div class="header-right">
            <el-tag
              v-if="noticeDetail.priority"
              :type="getPriorityTagType(noticeDetail.priority)"
              size="large"
            >
              {{ getPriorityText(noticeDetail.priority) }}
            </el-tag>
            <el-tag
              v-if="noticeDetail.readStatus === '0'"
              type="danger"
              size="large"
            >
              未读
            </el-tag>
            <el-tag v-else type="success" size="large">
              已读
            </el-tag>
          </div>
        </div>

        <el-divider style="margin: 20px 0;" />

        <!-- ========== 元信息栏 ========== -->
        <div class="meta-info-bar">
          <div class="meta-item-simple">
            <el-icon class="meta-icon-simple"><User /></el-icon>
            <span class="meta-text-simple">
              <span class="meta-label-simple">发送者：</span>
              <span class="meta-value-simple">{{ noticeDetail.senderName || '系统' }}</span>
            </span>
          </div>

          <el-divider direction="vertical" />

          <div class="meta-item-simple">
            <el-icon class="meta-icon-simple"><Calendar /></el-icon>
            <span class="meta-text-simple">
              <span class="meta-label-simple">发送时间：</span>
              <span class="meta-value-simple">{{ noticeDetail.sendTime || '-' }}</span>
            </span>
          </div>

          <el-divider direction="vertical" v-if="noticeDetail.expireTime" />

          <div class="meta-item-simple" v-if="noticeDetail.expireTime">
            <el-icon class="meta-icon-simple"><Clock /></el-icon>
            <span class="meta-text-simple">
              <span class="meta-label-simple">过期时间：</span>
              <span class="meta-value-simple">{{ noticeDetail.expireTime }}</span>
            </span>
          </div>
        </div>

        <!-- ========== 内容区域 ========== -->
        <div class="content-card-simple">
          <div
            class="notice-content-simple"
            v-html="noticeDetail.noticeContent"
          ></div>
        </div>

        <!-- ========== 附件区域 ========== -->
        <div class="attachment-section-simple" v-if="noticeDetail?.attachmentIdList && noticeDetail.attachmentIdList.length > 0">
          <el-divider />

          <div class="attachment-header-simple">
            <el-icon class="mr-2"><Paperclip /></el-icon>
            <span class="attachment-title-simple">附件（{{ attachmentCount }}）</span>
          </div>

          <!-- ✅ 后端 getter 自动转换 attachmentIds -> attachmentIdList -->
          <!-- 组件会自动查询附件详情并显示 -->
          <aa-oss-object-select-drawer
            v-model="noticeDetail.attachmentIdList"
            :readonly="true"
            :multiple="true"
            readonly-display-type="auto"
          />
        </div>
      </div>

      <!-- 空状态 -->
      <div v-else class="empty-state-simple">
        <el-empty description="暂无数据" />
      </div>
    </template>

    <!-- 底部按钮 -->
    <template #footer>
      <div class="drawer-footer-simple">
        <el-button @click="noticeDetailDrawerApi.close()">
          关闭
        </el-button>
      </div>
    </template>
  </NoticeDetailDrawer>
</template>

<style scoped>
/* ========== 容器 ========== */
.notice-detail-wrapper-simple {
  padding: 20px;
}

/* ========== 标题栏 ========== */
.notice-header-simple {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 8px;
}

.notice-title-simple {
  font-size: 24px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0;
  line-height: 1.4;
  flex: 1;
}

.header-right {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

/* ========== 元信息栏 ========== */
.meta-info-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  padding: 16px 0;
}

.meta-item-simple {
  display: flex;
  align-items: center;
  gap: 6px;
}

.meta-icon-simple {
  color: #909399;
  font-size: 18px;
}

.meta-text-simple {
  font-size: 14px;
  line-height: 1.5;
}

.meta-label-simple {
  color: #909399;
}

.meta-value-simple {
  color: #1a1a1a;
  font-weight: 500;
}

/* ========== 内容卡片 ========== */
.content-card-simple {
  background: #fafafa;
  border-radius: 8px;
  padding: 24px;
  margin-top: 20px;
}

.notice-content-simple {
  line-height: 1.8;
  color: #333;
  font-size: 15px;
  min-height: 200px;
}

/* 富文本样式 */
.notice-content-simple h1,
.notice-content-simple h2,
.notice-content-simple h3 {
  margin-top: 1.5em;
  margin-bottom: 0.8em;
  font-weight: 600;
  color: #1a1a1a;
}

.notice-content-simple h1 {
  font-size: 22px;
}

.notice-content-simple h2 {
  font-size: 19px;
}

.notice-content-simple h3 {
  font-size: 17px;
}

.notice-content-simple p {
  margin-bottom: 1em;
}

.notice-content-simple ul,
.notice-content-simple ol {
  margin-left: 1.5em;
  margin-bottom: 1em;
  padding-left: 1em;
}

.notice-content-simple li {
  margin-bottom: 0.5em;
}

.notice-content-simple img {
  max-width: 100%;
  height: auto;
  border-radius: 4px;
  margin: 12px 0;
}

.notice-content-simple table {
  width: 100%;
  border-collapse: collapse;
  margin: 16px 0;
}

.notice-content-simple table td,
.notice-content-simple table th {
  border: 1px solid #e0e0e0;
  padding: 10px;
  text-align: left;
}

.notice-content-simple table th {
  background: #f5f5f5;
  font-weight: 600;
}

.notice-content-simple pre {
  background: #f5f5f5;
  padding: 12px;
  border-radius: 4px;
  overflow-x: auto;
  font-family: 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.6;
}

.notice-content-simple code {
  background: #f5f5f5;
  padding: 3px 6px;
  border-radius: 3px;
  font-family: 'Courier New', monospace;
  font-size: 13px;
  color: #e74c3c;
}

/* ========== 附件区域 ========== */
.attachment-section-simple {
  margin-top: 20px;
}

.attachment-header-simple {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.attachment-title-simple {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

/* ========== 空状态 ========== */
.empty-state-simple {
  padding: 60px 20px;
  text-align: center;
}

.loading-container {
  padding: 40px 20px;
}

/* ========== 底部按钮 ========== */
.drawer-footer-simple {
  display: flex;
  justify-content: center;
  gap: 12px;
  padding: 16px 20px;
   /** border-top: 1px solid #e0e0e0; */
}

/* ========== Drawer 自定义样式 ========== */
:deep(.notice-detail-drawer-simple .vxe-drawer--body) {
  padding: 0;
}
</style>
