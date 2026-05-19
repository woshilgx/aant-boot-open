# 站内消息功能详解

## 功能概述

基于WebSocket的站内消息实时推送系统，支持多种消息发送类型（全员/指定用户/指定角色/指定部门），实现消息的实时推送、已读管理和桌面通知。

## 核心特性

| 特性 | 说明 |
|-----|------|
| **实时推送** | 基于WebSocket，消息发送后立即推送给在线用户 |
| **多种发送类型** | 支持全员、指定用户、指定角色、指定部门 |
| **消息优先级** | 支持普通、重要、紧急三个优先级 |
| **已读管理** | 支持单条标记已读、批量标记已读、全部标记已读 |
| **附件支持** | 支持为消息添加附件（OSS对象存储） |
| **桌面通知** | 支持浏览器桌面通知（需用户授权） |
| **消息过期** | 支持设置消息过期时间 |

## 前端实现

### 1. 通知组件位置

**文件路径**: `apps/web-ele/src/layouts/basic.vue`

### 2. 核心功能函数

```typescript
// 获取我的消息列表
async function fetchNotifications()

// 获取未读消息数量
async function fetchUnreadCount()

// 点击消息（标记已读）
async function handleRead(item: NotificationItem)

// 清空消息
async function handleNoticeClear()

// 全部标记已读
async function handleMakeAll()

// 查看全部消息
function handleViewAll()

// 处理WebSocket新消息
function handleNewNotice(notice: any)
```

### 3. WebSocket Hook

**文件路径**: `apps/web-ele/src/hooks/useNoticeWebSocket.ts`

**功能**：
- 自动构建WebSocket URL（根据环境自动转换）
- 自动连接和重连机制
- Token自动追加
- 消息接收和事件分发

**使用方式**:
```typescript
import { useNoticeWebSocket } from '#/hooks/useNoticeWebSocket';

const { connect } = useNoticeWebSocket();

onMounted(() => {
  connect(); // 连接WebSocket
});
```

### 4. 时间格式化

**使用现有的**: `apps/web-ele/src/utils/dateUtil.ts`

```typescript
import { getRelativeTime } from '#/utils/dateUtil';

// 返回相对时间：刚刚、5分钟前、3小时前、1天前、2024-01-01
const dateStr = getRelativeTime(item.sendTime);
```

### 5. API对接

**API文件**: `apps/web-ele/src/api/system/notice/index.ts`

| API方法 | 功能 | 使用场景 |
|---------|------|---------|
| `getMyMessages()` | 获取我的消息列表 | 初始化和刷新 |
| `getMyUnreadMessages()` | 获取未读消息 | 过滤未读消息 |
| `markAsRead()` | 标记单条已读 | 点击消息时 |
| `batchMarkAsRead()` | 批量标记已读 | 全部已读按钮 |
| `markAllAsRead()` | 标记全部已读 | 备选方案 |
| `deleteMyMessage()` | 删除单条消息 | 删除功能 |
| `deleteMyMessages()` | 批量删除消息 | 清空按钮 |
| `getUnreadCount()` | 获取未读数量 | 显示红点数量 |

## 后端实现

### 1. Controller

**文件路径**: `angryant-framework/src/main/java/vip/angryant/project/system/controller/SysNoticeController.java`

**关键接口**:
- `/system/notice/list` - 查询消息列表
- `/system/notice/myMessages` - 获取我的消息
- `/system/notice/unreadCount` - 获取未读数量
- `/system/notice/send` - 发送消息
- `/system/notice/markRead/{receiverId}` - 标记已读
- `/system/notice/batchMarkRead` - 批量标记已读

### 2. Service

**文件路径**: `angryant-framework/src/main/java/vip/angryant/project/system/service/impl/SysNoticeServiceImpl.java`

**核心方法**:
- `sendNotice()` - 发送站内消息，支持4种发送类型
- `selectUserIdsByRoleIds()` - 根据角色ID查询用户（在SysUserServiceImpl中实现）
- `selectUsersByDeptIds()` - 根据部门ID查询用户（包含子部门）

### 3. WebSocket推送

**推送时机**: 发送消息成功后，自动通过WebSocket推送给在线用户

**推送逻辑**（SysNoticeServiceImpl.java 第189-190行）:
```java
webSocketPushService.pushNewNotice(userIds, pushData);
```