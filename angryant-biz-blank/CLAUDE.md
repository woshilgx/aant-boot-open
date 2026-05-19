# CLAUDE.md

此文件为 Claude Code (claude.ai/code) 在此代码仓库中工作时提供指导。

## 项目概述

**angryant-biz-blank** 是一个基于 AngryAnt Platform Boot 2.5.0 的业务空白模块，用于快速搭建业务功能。

### 项目信息
- **项目名称**：angryant-biz-blank
- **版本**：2.5.0
- **作者**：lgx
- **描述**：业务空白模块
- **主包路径**：`vip.angryant.project`
- **启动类**：`vip.angryant.BussiApplication`

### 技术栈
- **Spring Boot** (继承自 angryant-platform-boot 2.5.0)
- **MyBatis-Plus** - 数据库操作增强
- **Lombok** - 简化Java代码
- **Spring Security** - 安全框架
- **Quartz** - 定时任务调度
- **Redis** - 缓存支持
- **Druid** - 数据库连接池（默认）

## 开发环境

### 必需工具
- **JDK**：1.8
- **Maven**：3.x
- **IDE**：IntelliJ IDEA 推荐
- **数据库**：MySQL 5.7+
- **Redis**：6.x+

### 环境配置

**Maven私服地址：**
- maven-public: http://1.12.240.129:1188/repository/maven-public/
- proxy-aliyun: http://1.12.240.129:1188/repository/my_proxy_aliyun/
- aliyun: http://maven.aliyun.com/nexus/content/groups/public/

## 项目结构

```
angryant-biz-blank/
├── src/main/
│   ├── java/vip/angryant/
│   │   ├── BussiApplication.java          # 主启动类
│   │   ├── AngryAntServletInitializer.java
│   │   └── project/                       # 业务代码包
│   │       └── demo/                       # 示例模块
│   │           ├── components/             # 组件示例
│   │           │   ├── controller/
│   │           │   └── entity/
│   │           └── resume/                 # 简历示例
│   │               ├── controller/
│   │               ├── entity/
│   │               ├── mapper/
│   │               └── service/
│   └── resources/
│       ├── application.yml                # 主配置文件
│       ├── application-druid.yml           # Druid环境配置
│       ├── application-prod.yml           # 生产环境配置
│       ├── mybatis/                        # MyBatis映射文件
│       ├── i18n/                           # 国际化资源
│       ├── script/                         # 脚本文件
│       ├── assembly.xml                    # 打包配置
│       └── logback.xml                     # 日志配置
└── pom.xml                                 # Maven配置
```

## 核心依赖

### AngryAnt 平台组件
```xml
<!-- 代码生成器 -->
<dependency>
    <groupId>vip.angryant</groupId>
    <artifactId>angryant-generator</artifactId>
    <version>2.5.0</version>
</dependency>

<!-- 定时任务 -->
<dependency>
    <groupId>vip.angryant</groupId>
    <artifactId>angryant-quartz</artifactId>
</dependency>

<!-- 核心框架 -->
<dependency>
    <groupId>vip.angryant</groupId>
    <artifactId>angryant-framework</artifactId>
    <version>2.5.0</version>
</dependency>

<!-- 通知功能 -->
<dependency>
    <groupId>vip.angryant</groupId>
    <artifactId>angryant-notice</artifactId>
    <version>2.5.0</version>
</dependency>

<!-- 对象存储 -->
<dependency>
    <groupId>vip.angryant</groupId>
    <artifactId>angryant-oss</artifactId>
    <version>2.5.0</version>
</dependency>
```

## 开发命令

### 构建项目
```bash
# 默认构建（druid环境）
mvn clean package

# 构建生产版本
mvn clean package -Pprod

# 构建测试版本
mvn clean package -Ptest

# 构建开发版本
mvn clean package -Pdev
```

### 运行项目
```bash
# IDE直接运行
# 运行 BussiApplication.java 的 main 方法

# Maven命令运行
mvn spring-boot:run
```

## 配置说明

### 环境Profile

**druid（默认开发环境）**
- 激活方式：默认激活或 `-Pdruid`
- 配置文件：`application-druid.yml`
- 特点：包含Druid监控配置

**prod（生产环境）**
- 激活方式：`-Pprod`
- 配置文件：`application-prod.yml`
- 特点：排除配置文件和脚本

**test（测试环境）**
- 激活方式：`-Ptest`
- 特点：包含所有配置文件

**dev（开发环境）**
- 激活方式：`-Pdev`
- 特点：包含所有配置和脚本文件

### 核心配置

**MyBatis-Plus配置**
- Mapper扫描：`classpath*:mybatis/**/*Mapper.xml`
- 实体别名包：`vip.angryant.**.mapper`
- 主键策略：`ASSIGN_UUID`（雪花算法）
- 逻辑删除字段：`del_flag`
- 字段策略：非空判断（2）

**Token配置**
- Header: `Authorization`
- Secret: `d2a4c9e17b3f4a8d9c6e1f0b3a8d5c2e`
- 有效期：30分钟
- 单用户登录：关闭

**Redis配置**
- 地址：localhost
- 端口：6379
- 密码：（空）
- 超时时间：10s
- 连接池：最小0，最大8

**文件上传**
- 单文件大小：5120MB
- 总上传大小：10240MB

## 代码生成器配置

```yaml
gen:
  author: lgx                           # 作者
  packageName: vip.angryant.project     # 生成包路径
  projectPath: main/java                # 生成基础路径
  mybatisPath: main/resources/mybatis    # MyBatis XML路径
  pageViewsPathPrefix: src/views        # 页面路径前缀
  pageApiPathPrefix: src/api            # API路径前缀
  genTem: elementPlus                   # 模板类型
  apiName: index                         # API通用名称
  viewName: index                        # 视图通用名称
  autoFillLastPackageName: true         # 自动填充最后包名
  autoRemovePre: false                  # 自动去除表前缀
  tablePrefix: shop_                     # 表前缀
```

---

## 开发规范

**⭐ 重要提示**：本项目有严格的开发规范，包括分层架构约束、前后端API命名规范等。

**📖 完整开发规范请参考：[DEVELOPMENT_GUIDELINES.md](./DEVELOPMENT_GUIDELINES.md)**

### 规范概览

1. **分层架构约束**（⭐ 强制）
   - Controller → Service → Mapper
   - 禁止 Controller 直接注入 Mapper
   - 违规将导致代码审查不通过

2. **前后端 API 命名**（⭐ 强制）
   - 前端 API 方法名必须与后端 Controller 方法名保持一致
   - 推荐格式：`page` / `pageOssV2Folder`
   - 违规将导致代码审查不通过

3. **SecurityUtils 使用**
   - 获取当前用户信息必须使用 `SecurityUtils`
   - 禁止查询数据库获取用户名

4. **包结构规范**
   - `controller/` - 控制器层
   - `entity/` - 实体类
   - `mapper/` - MyBatis Mapper接口
   - `service/` - 服务接口
   - `service/impl/` - 服务实现

5. **常用注解**
   - `@RestController` - RESTful控制器
   - `@RequestMapping` - 请求映射
   - `@Log` - 操作日志记录
   - `@PreAuthorize` - 权限控制
   - `@Valid` - 参数校验

**详细示例和最佳实践请查看：[DEVELOPMENT_GUIDELINES.md](./DEVELOPMENT_GUIDELINES.md)**

## XSS防护

```yaml
xss:
  enabled: true                          # 启用XSS过滤
  excludes: /system/notice/*            # 排除链接
  urlPatterns: /system/*,/monitor/*,/tool/*  # 匹配链接
```



## 打包部署

### 打包命令
```bash
# 打包为可执行jar
mvn clean package

# 使用assembly插件打包（包含依赖）
mvn clean package assembly:single
```

### 输出文件
- `target/angryant-biz-blank.jar` - 可执行jar包
- `target/output/` - assembly打包输出目录

### 运行
```bash
# 直接运行jar
java -jar target/angryant-biz-blank.jar

# 指定配置文件
java -jar target/angryant-biz-blank.jar --spring.profiles.active=prod

# 指定端口
java -jar target/angryant-biz-blank.jar --server.port=8080
```

---

## WebSocket 配置（站内消息实时推送）

### 环境变量配置

**开发环境** (`.env.development`)
```bash
VITE_PORT=5777
VITE_GLOB_API_URL=http://localhost:5777/dev-api

# WebSocket 自动从 API_URL 转换
# http://localhost:5777/dev-api → ws://localhost:8080/websocket/message
```

**生产环境** (`.env.production`)
```bash
VITE_GLOB_API_URL=prod-api

# WebSocket 自动转换
# https://api.example.com/prod-api → wss://api.example.com/websocket/message
```

### WebSocket 连接规则

| 环境 | API URL | WebSocket URL | 协议转换 |
|-----|---------|---------------|---------|
| **开发环境** | `http://localhost:5777/dev-api` | `ws://localhost:8080/websocket/message?token=xxx` | http → ws |
| **生产环境** | `https://api.example.com/prod-api` | `wss://api.example.com/websocket/message?token=xxx` | https → wss |

### URL 转换逻辑

```typescript
// 1. 协议转换
http://  → ws://
https:// → wss://

// 2. 路径替换
/dev-api  → /websocket/message
/prod-api → /websocket/message

// 3. Token 追加
?token=${accessToken}
```

### 前端使用方式

```typescript
// hooks/useNoticeWebSocket.ts
import { useNoticeWebSocket } from '#/hooks/useNoticeWebSocket';

const { connect } = useNoticeWebSocket();

// 组件挂载时连接
onMounted(() => {
  connect();
});
```

### 后端 WebSocket 配置

**WebSocket 端点**: `/websocket/message`

**认证方式**: Token 通过 URL 参数传递

**消息格式**:
```json
{
  "type": "newNotice",
  "payload": {
    "noticeId": "xxx",
    "noticeTitle": "消息标题",
    "noticeContent": "消息内容",
    "senderName": "发送者",
    "sendTime": "2024-01-01 12:00:00"
  }
}
```

### 实时推送事件

| 事件类型 | 说明 | 处理方式 |
|---------|------|---------|
| `newNotice` | 新消息推送 | 添加到通知列表顶部 + 显示红点 + 桌面通知 |
| `noticeRead` | 消息已读 | 刷新未读数量 + 移除红点 |

---

## 项目特色

1. **代码生成器集成** - 快速生成CRUD代码
2. **多环境支持** - druid/prod/test/dev环境隔离
3. **权限控制** - Spring Security集成
4. **操作日志** - 注解式日志记录
5. **XSS防护** - 内置XSS过滤器
6. **文件上传** - 大文件上传支持
7. **对象存储** - OSS集成
8. **定时任务** - Quartz调度器
9. **通知功能** - 系统通知集成
10. **MyBatis-Plus** - 增强的ORM框架
11. **WebSocket实时推送** - 站内消息实时通知（新增）

---

**📖 站内消息功能详解请参考：[NOTICE_WEBSOCKET.md](./NOTICE_WEBSOCKET.md)**

---

# 技术上下文参考

## 项目关系图

```
┌─────────────────────────────────────────────────────────────────┐
│                        完整技术栈架构                              │
└─────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────┐
│                          前端层                                    │
├──────────────────────────────────────────────────────────────────┤
│  aant-vben-admin (Vue Vben Admin 5.5.6 - Monorepo)               │
│  ├── apps/web-antd   (Ant Design Vue 版本)                        │
│  ├── apps/web-ele    (Element Plus 版本) ★ 重点开发               │
│  └── apps/web-naive  (Naive UI 版本)                              │
│                                                                    │
│  技术栈: Vue 3 + Vite + TypeScript + Pinia + VueRouter           │
│  要求: Node.js >= 20.10.0, pnpm >= 9.12.0                        │
└──────────────────────────────────────────────────────────────────┘
                              ↓ API (HTTP/WebSocket)
┌──────────────────────────────────────────────────────────────────┐
│                       后端业务层                                   │
├──────────────────────────────────────────────────────────────────┤
│  angryant-biz-blank (业务模块) ★ 当前项目                          │
│  - 启动类: vip.angryant.BussiApplication                         │
│  - 端口: 8080                                                      │
│  - API前缀: /dev-api (前端代理)                                    │
└──────────────────────────────────────────────────────────────────┘
                              ↓ 依赖继承
┌──────────────────────────────────────────────────────────────────┐
│                      功能模块层                                    │
├──────────────────────────────────────────────────────────────────┤
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  │
│  │ angryant-oss    │  │ angryant-quartz │  │ angryant-notice │  │
│  │ (对象存储)       │  │ (定时任务)       │  │ (通知功能)       │  │
│  │ v2.5.0          │  │                 │  │                 │  │
│  │ V2新功能 ★      │  │                 │  │                 │  │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘  │
│  ┌─────────────────┐  ┌─────────────────┐  │
│  │ angryant-push  │  │                 │  │
│  │ (推送模块)       │  │                 │  │
│  │                 │  │                 │  │
│  └─────────────────┘  └─────────────────┘  │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  │
│  │ angryant-generator│ │ angryant-push  │  │                 │  │
│  │ (代码生成器)      │  │ (推送模块)       │  │                 │  │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘  │
└──────────────────────────────────────────────────────────────────┘
                              ↓ 依赖
┌──────────────────────────────────────────────────────────────────┐
│                      基础框架层                                    │
├──────────────────────────────────────────────────────────────────┤
│  angryant-platform-boot (v2.5.0)                                 │
│  ├── angryant-framework   (核心框架)                              │
│  ├── angryant-generator   (代码生成器)                            │
│  └── angryant-quartz      (定时任务)                              │
│                                                                    │
│  基础技术栈:                                                       │
│  - Spring Boot 2.7.18                                            │
│  - Spring Security 5.7.11                                        │
│  - MyBatis-Plus 3.5.3                                            │
│  - Redis (缓存)                                                   │
│  - Druid (连接池)                                                 │
└──────────────────────────────────────────────────────────────────┘
                              ↓
┌──────────────────────────────────────────────────────────────────┐
│                       数据存储层                                   │
├──────────────────────────────────────────────────────────────────┤
│  MySQL 5.7+  |  Redis 6.x+  |  OSS存储 (七牛/阿里/腾讯/AWS/MinIO) │
└──────────────────────────────────────────────────────────────────┘
```

## 相关项目路径

| 项目名称 | 路径 | 说明 |
|---------|------|------|
| angryant-biz-blank | `D:\Java\git_repository\angryant-biz-blank` | **当前项目 - 业务后端模块** |
| angryant-platform | `D:\Java\git_repository\angryant-platform` | 基础框架 (父项目) |
| angryant-oss | `D:\Java\git_repository\angryant-oss` | OSS上传模块 (包含V2新功能) |
| aant-vben-admin | `D:\Java\git_repository\aant-vben-admin` | 前端项目 (Monorepo) |
| web-ele | `D:\Java\git_repository\aant-vben-admin\apps\web-ele` | **前端子应用 (Element Plus)** |

---

# angryant-platform 基础框架详解

## 版本信息
- **版本**: 2.5.0
- **Spring Boot**: 2.7.18
- **Spring Security**: 5.7.11
- **Java**: 1.8
- **Maven私服**: http://1.12.240.129:1188

## 核心模块

### 1. angryant-framework (核心框架)
提供以下核心功能：

**注解支持**
- `@Log` - 操作日志记录
- `@DataScope` - 数据权限过滤
- `@DataSource` - 多数据源切换
- `@Excel` / `@Excels` - Excel导出注解

**核心工具类**
- `JwtUtil` - JWT令牌工具
- `TokenUtil` - Token管理
- `ServletUtils` - HTTP请求工具
- `SpringUtils` - Spring上下文工具
- `TreeUtil` - 树形结构构建
- `FileUtils` - 文件操作工具

**异常处理**
- `BaseException` - 基础异常
- `CustomException` - 自定义异常
- `DemoModeException` - 演示模式异常
- `ServiceException` - 业务异常

**过滤器**
- `XssFilter` - XSS攻击防护
- `RepeatableFilter` - 重复请求过滤

### 2. angryant-generator (代码生成器)
**支持的生成类型**
- Element Plus (模板类型: `elementPlus`)
- 可生成: Controller, Entity, Mapper, Service, Vue页面, API接口

**配置参数**
```yaml
gen:
  author: lgx
  packageName: vip.angryant.project
  tablePrefix: shop_  # 需要根据实际表前缀修改
```

### 3. angryant-quartz (定时任务)
基于Quartz框架的定时任务调度模块。

## 平台依赖管理

### 核心依赖版本
```xml
<spring.boot.version>2.7.18</spring.boot.version>
<spring.security.version>5.7.11</spring.security.version>
<mybatis.plus.version>3.5.3</mybatis.plus.version>
<druid.version>1.2.6</druid.version>
<fastjson.version>1.2.83</fastjson.version>
<hutool.version>5.8.25</hutool.version>
<weixin-java.version>4.5.0</weixin-java.version>
<elasticsearch.version>7.14.1</elasticsearch.version>
```

### 扩展模块版本
```xml
<angryant.oss.version>2.5.0</angryant.oss.version>
<angryant.notice.version>2.5.0</angryant.notice.version>
<angryant.wjv2.version>1.0.0</angryant.wjv2.version>  # V2新功能
```

---

# angryant-oss 对象存储模块详解

## 版本信息
- **版本**: 2.5.0
- **启动类**: `vip.angryant.OssApplication`
- **端口**: (依赖业务模块，不独立启动)
- **项目路径**: `D:\Java\git_repository\angryant-oss`

---

## V2功能 (新开发) ★

### 核心特性
1. **文件夹管理** - 支持层级文件夹结构
2. **访问控制** - AccessToken + AccessLog
3. **对象引用** - 文件引用关系管理
4. **多存储支持** - 统一存储接口（S3兼容）
5. **权限管理** - 细粒度访问权限
6. **分片上传** - 大文件上传和断点续传
7. **数据库配置** - 动态配置管理

---

### 四、存储配置管理（数据库配置）

#### 配置架构

OSS V2 采用**数据库配置**方式，所有配置存储在 `sys_config` 表中，以 JSON 格式管理。

```
┌─────────────────────────────────────────────────────────────┐
│                    sys_config 表结构                         │
├─────────────────────────────────────────────────────────────┤
│ config_key      | config_value (JSON)                       │
├─────────────────────────────────────────────────────────────┤
│ oss_v2_base     | {"storage.type":"local",...}              │
│ oss_v2_local    | {"base.path":"D:/...",...}                │
│ oss_v2_minio    | {"endpoint":"http://...",...}              │
│ oss_v2_aliyun   | {"endpoint":"oss://...",...}               │
│ oss_v2_tencent  | {"region":"ap-gz",...}                     │
│ oss_v2_awss3    | {"region":"us-east-1",...}                 │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│              OssV2ConfigHelper（配置助手）                   │
│  - 读取数据库配置（通过 ISysConfigService）                  │
│  - Key 转换（驼峰 ↔ 点分格式）                              │
│  - 提供默认值                                                │
│  - 缓存管理                                                  │
└─────────────────────────────────────────────────────────────┘
```

#### 配置键定义

```java
// OssV2ConfigConstants.ConfigKeys

public static class ConfigKeys {
    public static final String BASE = "oss_v2_base";       // 基础配置
    public static final String LOCAL = "oss_v2_local";     // 本地存储
    public static final String MINIO = "oss_v2_minio";     // MinIO
    public static final String ALIYUN = "oss_v2_aliyun";   // 阿里云
    public static final String TENCENT = "oss_v2_tencent"; // 腾讯云
    public static final String AWSS3 = "oss_v2_awss3";     // AWS S3
}
```

#### 基础配置（oss_v2_base）

```json
{
  "storage.type": "local",                    // 存储类型
  "bucket.name": "angryant-oss-v2",           // 默认存储桶
  "default.access.level": "PRIVATE",          // 默认访问级别
  "upload.max.file.size": "100",              // 单文件最大大小(MB)
  "upload.max.count": "5",                    // 批量上传最大数量
  "upload.allowed.types": "[\"jpg\",\"png\"]",// 允许的文件类型(JSON数组)
  "token.expire.minutes": "30",               // Token过期时间(分钟)
  "token.max.access.count": "1"               // Token最大访问次数
}
```

#### 本地存储配置（oss_v2_local）

```json
{
  "base.path": "D:/angryant/uploadPath/ossV2",           // 基础路径
  "public.url.prefix": "http://localhost:8080/ossV2/public", // 公开URL前缀
  "temp.path": "D:/angryant/uploadPath/temp/oss_v2_uploads" // 分片临时路径
}
```

#### MinIO 配置（oss_v2_minio）

```json
{
  "endpoint": "http://localhost:9000",          // 服务端点
  "access.key": "minioadmin",                   // 访问密钥ID
  "secret.key": "minioadmin123",                // 访问密钥Secret
  "path.style.access": "true",                  // 路径风格访问
  "bucket.name": "angryant-oss-v2"             // 存储桶（可选，默认使用全局）
}
```

#### OssV2ConfigHelper 核心方法

```java
// vip.angryant.project.ossV2.config.OssV2ConfigHelper

@Component
public class OssV2ConfigHelper {
    @Autowired
    private ISysConfigService configService;

    // ========== 读取配置 ==========

    /** 获取存储类型 */
    public String getStorageType()

    /** 获取全局存储桶名称 */
    public String getBucketName()

    /** 获取默认访问级别 */
    public String getDefaultAccessLevel()

    /** 获取单文件最大大小(MB) */
    public Integer getMaxFileSize()

    /** 获取批量上传最大数量 */
    public Integer getMaxUploadCount()

    /** 获取允许的文件类型列表 */
    public List<String> getAllowedTypes()

    /** 获取本地存储配置 */
    public OssV2LocalConfig getLocalConfig()

    /** 获取MinIO配置 */
    public OssV2MinioConfig getMinioConfig()

    /** 获取阿里云配置 */
    public OssV2AliyunConfig getAliyunConfig()

    /** 获取腾讯云配置 */
    public OssV2TencentConfig getTencentConfig()

    /** 获取AWS S3配置 */
    public OssV2AwsConfig getAwsConfig()

    // ========== 更新配置 ==========

    /** 更新基础配置 */
    public void updateBaseConfig(Map<String, String> updates)

    /** 更新本地存储配置 */
    public void updateLocalConfig(Map<String, String> updates)

    /** 更新MinIO配置 */
    public void updateMinioConfig(Map<String, String> updates)

    // ========== 缓存管理 ==========

    /** 清除所有OSS V2配置缓存 */
    public void clearAllCache()
}
```

#### 配置管理API

```java
// vip.angryant.project.ossV2.controller.OssV2ConfigController

@RestController
@RequestMapping("/system/ossV2/config")
public class OssV2ConfigController {
    /** 获取所有配置 */
    @GetMapping("/getAll")
    public AjaxResult getAllConfig()

    /** 更新基础配置 */
    @PutMapping("/update/base")
    public AjaxResult updateBaseConfig(@RequestBody Map<String, String> params)

    /** 更新MinIO配置 */
    @PutMapping("/update/minio")
    public AjaxResult updateMinioConfig(@RequestBody Map<String, String> params)

    /** 测试存储连接 */
    @PostMapping("/testConnection")
    public AjaxResult testConnection()

    /** 刷新缓存 */
    @PostMapping("/refreshCache")
    public AjaxResult refreshCache()
}
```

#### Key 转换规则

OssV2ConfigHelper 自动进行 Key 转换：

| 前端/后端使用（驼峰） | 数据库存储（点分格式） |
|---------------------|---------------------|
| `storageType` | `storage.type` |
| `bucketName` | `bucket.name` |
| `defaultAccessLevel` | `default.access.level` |
| `maxFileSize` | `upload.max.file.size` |
| `basePath` | `base.path` |
| `publicUrlPrefix` | `public.url.prefix` |
| `accessKey` | `access.key` |
| `secretKey` | `secret.key` |

---

### 五、API 接口规范

#### 文件夹接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/ossV2/folder/create` | POST | 创建文件夹 |
| `/ossV2/folder/tree` | GET | 获取文件夹树 |
| `/ossV2/folder/page` | GET | 分页查询 |
| `/ossV2/folder/{folderId}` | GET | 获取详情 |
| `/ossV2/folder/{folderId}` | PUT | 修改文件夹 |
| `/ossV2/folder/delete` | POST | 删除文件夹 |
| `/ossV2/folder/getOssV2FolderTreeWithUsers` | GET | 获取混合树 |
| `/ossV2/folder/{folderId}/checkDeletable` | GET | 检查是否可删除 |

#### 文件对象接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/ossV2/object/page` | GET | 分页查询 |
| `/ossV2/object/{objectId}` | GET | 获取详情 |
| `/ossV2/object/{objectId}` | PUT | 修改文件 |
| `/ossV2/object/upload/default-folder` | POST | 上传到默认文件夹 |
| `/ossV2/object/upload/{folderId}` | POST | 上传到指定文件夹 |
| `/ossV2/object/upload/with-reference` | POST | 上传并建立引用 |
| `/ossV2/object/get-access-url/{objectId}` | GET | 获取访问URL |
| `/ossV2/object/batch/get-access-url` | POST | 批量获取URL |
| `/ossV2/object/download/{objectId}` | GET | 下载文件 |
| `/ossV2/object/owner/delete/{objectId}` | DELETE | 删除文件 |
| `/ossV2/object/owner/delete` | DELETE | 批量删除 |

#### 引用接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/ossV2/reference/create` | POST | 创建引用 |
| `/ossV2/reference/batch` | POST | 批量创建引用 |
| `/ossV2/reference/remove` | POST | 删除引用 |
| `/ossV2/reference/list/{objectId}` | GET | 获取引用列表 |
| `/ossV2/reference/can-delete/{objectId}` | GET | 检查是否可删除 |
| `/ossV2/reference/query-by-biz` | GET | 查询业务引用 |

#### 分片上传接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/ossV2/upload/init` | POST | 初始化上传任务 |
| `/ossV2/upload/chunk/{taskId}` | POST | 上传分片 |
| `/ossV2/upload/complete/{taskId}` | POST | 完成上传 |
| `/ossV2/upload/cancel/{taskId}` | POST | 取消上传 |
| `/ossV2/upload/status/{taskId}` | GET | 查询任务状态 |

---

### 六、关键业务流程

#### 1. 文件上传流程

```
用户选择文件
    ↓
前端检查文件类型和大小
    ↓
调用 uploadToFolder API
    ↓
后端处理：
  1. 获取当前用户ID（通过 SecurityUtils）
  2. 检查文件夹权限
  3. 计算MD5（去重）
  4. 生成 objectKey (userId/folderId/uuid.ext)
  5. 调用 StorageService 上传
  6. 保存元数据到数据库
  7. 返回文件信息
    ↓
前端显示上传结果
```

#### 2. 文件访问流程（私有文件）

```
用户点击文件
    ↓
前端调用 getAccessUrl API
    ↓
后端处理：
  1. 检查文件是否存在
  2. 检查用户权限
  3. 判断 accessLevel
     - PUBLIC: 返回永久URL
     - PRIVATE: 生成预签名URL（带过期时间）
  4. 记录访问日志
  5. 返回URL
    ↓
前端使用URL展示/下载
```

#### 3. 引用管理流程

```
业务数据需要关联文件
    ↓
调用 uploadWithReference 或 createReference
    ↓
后端处理：
  1. 保存引用关系到数据库
  2. 更新文件的 refCount
    ↓
业务数据删除时：
  1. 调用 removeReferences(bizTable, bizId)
  2. 返回 refCount=0 的文件ID列表
  3. 物理删除这些文件
```

#### 4. 分片上传流程

```
用户选择大文件
    ↓
前端：计算文件MD5、分片
    ↓
后端：初始化上传任务
  1. 创建 OssV2UploadTask
  2. 生成 taskId
  3. 返回分片信息
    ↓
前端：并发上传所有分片
  1. 调用 uploadChunk API
  2. 支持断点续传
    ↓
前端：上传完成，调用 completeTask
  1. 后端合并分片
  2. 生成最终文件
  3. 创建 OssV2Object 记录
  4. 删除临时分片
    ↓
返回文件信息
```

---

### 七、开发目录结构

```
angryant-oss/
├── src/main/java/vip/angryant/project/ossV2/
│   ├── entity/                      # 实体类
│   │   ├── OssV2Folder.java
│   │   ├── OssV2Object.java
│   │   ├── OssV2ObjectReference.java
│   │   ├── OssV2AccessToken.java
│   │   ├── OssV2AccessLog.java
│   │   ├── OssV2UploadTask.java
│   │   └── OssV2UploadChunk.java
│   ├── mapper/                      # MyBatis Mapper
│   ├── service/                     # 服务接口
│   │   ├── IOssV2FolderService.java
│   │   ├── IOssV2ObjectService.java
│   │   ├── IOssV2StorageService.java      # 统一存储抽象
│   │   ├── IOssV2ObjectReferenceService.java
│   │   ├── IOssV2AccessControlService.java
│   │   └── IOssV2ChunkUploadService.java
│   ├── service/impl/                # 服务实现
│   │   ├── OssV2FolderServiceImpl.java
│   │   ├── OssV2ObjectServiceImpl.java
│   │   ├── LocalStorageServiceImpl.java
│   │   ├── MinioStorageServiceImpl.java
│   │   └── ...
│   ├── controller/                  # 控制器
│   │   ├── OssV2FolderController.java
│   │   ├── OssV2ObjectController.java
│   │   ├── OssV2ReferenceController.java
│   │   ├── OssV2FileAccessController.java
│   │   ├── OssV2ChunkUploadController.java
│   │   └── OssV2ConfigController.java
│   ├── config/                      # 配置类
│   │   ├── OssV2ConfigHelper.java        # 配置助手
│   │   ├── OssV2Properties.java
│   │   ├── OssV2Config.java
│   │   ├── OssV2LocalConfig.java
│   │   ├── OssV2MinioConfig.java
│   │   └── ...
│   ├── constants/                   # 常量定义
│   │   └── OssV2ConfigConstants.java
│   ├── dto/                         # 数据传输对象
│   │   ├── OssV2UploadDTO.java
│   │   └── OssV2ReferenceDTO.java
│   └── vo/                          # 视图对象
│       ├── OssV2FolderVO.java
│       └── OssV2ObjectVO.java
└── src/main/resources/
    └── mybatis/ossV2/               # MyBatis XML映射

aant-vben-admin/apps/web-ele/src/
├── api/ossV2/                       # API接口
│   ├── folder/index.ts              # 文件夹API
│   ├── object/index.ts              # 文件对象API
│   └── reference/index.ts           # 引用API
└── views/ossV2/                     # 页面组件
    ├── folder/                      # 文件夹管理页面
    ├── object/                      # 文件对象管理页面
    └── reference/                   # 引用管理页面
```

---

### 八、前端 API 示例

```typescript
// api/ossV2/folder/index.ts

export namespace OssV2FolderApiModel {
  export type OssV2Folder = {
    id?: string;
    folderName?: string;
    parentId?: string;
    userId?: string;
    folderType?: string;
    path?: string;
    fileCount?: number;
    children?: OssV2Folder[];
  };
}

// 创建文件夹
export const createOssV2Folder = (params: {
  folderName: string;
  parentId?: string;
  remark?: string;
}) => {
  return requestClient.post('/ossV2/folder/create', null, { params });
};

// 获取文件夹树
export const getOssV2FolderTree = () => {
  return requestClient.get<OssV2FolderApiModel.OssV2Folder[]>('/ossV2/folder/tree');
};

// 上传文件
export const uploadToFolder = (
  params: { file: File; folderId: string; accessLevel?: string },
  onProgress?: (percent: number) => void
) => {
  const formData = new FormData();
  formData.append('file', params.file);
  formData.append('accessLevel', params.accessLevel || 'PRIVATE');

  return requestClient.post('/ossV2/object/upload/${params.folderId}', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress: (progressEvent) => {
      if (progressEvent.total && onProgress) {
        onProgress(Math.floor((progressEvent.loaded / progressEvent.total) * 100));
      }
    }
  });
};
```

---

### 九、Nginx配置（本地存储）

```nginx
# 公开文件访问
location /ossV2/public/ {
    alias D:/angryant/uploadPath/ossV2/;
    expires 30d;
    add_header Cache-Control "public, immutable";
}

# 私有文件访问（通过预签名URL代理）
location /ossV2/file/ {
    alias D:/angryant/uploadPath/ossV2/;
    internal;  # 仅允许内部调用
}
```

---

# aant-vben-admin 前端项目详解

## 项目信息
- **名称**: vben-admin-monorepo
- **版本**: 5.5.6
- **类型**: Monorepo (pnpm workspace)
- **官网**: https://vben.pro
- **文档**: https://doc.vben.pro

## 环境要求
- **Node.js**: >= 20.10.0
- **pnpm**: >= 9.12.0 (使用 pnpm@10.10.0)
- **包管理器**: 必须使用 pnpm (强制检查)

## 项目结构

```
aant-vben-admin/
├── apps/                          # 应用目录
│   ├── web-antd/                  # Ant Design Vue版本
│   ├── web-ele/                   # Element Plus版本 ★ 重点开发
│   └── web-naive/                 # Naive UI版本
├── packages/                      # 共享包
│   ├── @vben/access/              # 权限访问
│   ├── @vben/common-ui/           # 公共UI组件
│   ├── @vben/constants/           # 常量定义
│   ├── @vben/hooks/               # Vue Hooks
│   ├── @vben/icons/               # 图标库
│   ├── @vben/layouts/             # 布局组件
│   ├── @vben/locales/             # 国际化
│   ├── @vben/plugins/             # 插件
│   ├── @vben/preferences/         # 偏好配置
│   ├── @vben/request/             # HTTP请求
│   ├── @vben/stores/              # 状态管理
│   ├── @vben/styles/              # 样式
│   ├── @vben/types/               # TypeScript类型
│   ├── @vben/utils/               # 工具函数
│   ├── @vben/vite-config/         # Vite配置
│   └── ...
├── package.json                   # 根package.json
├── pnpm-workspace.yaml            # pnpm工作区配置
└── turbo.json                     # Turbo构建配置
```

## web-ele 子应用详解

### 技术栈
- **Vue**: 3.x (Composition API)
- **UI框架**: Element Plus
- **构建工具**: Vite
- **状态管理**: Pinia
- **路由**: Vue Router
- **HTTP**: Axios (@vben/request)
- **工具**: VueUse, dayjs, jsencrypt
- **富文本**: TinyMCE (@tinymce/tinymce-vue)
- **图片裁剪**: vue-advanced-cropper
- **拖拽**: sortablejs
- **地图**: 高德地图 (@amap/amap-jsapi-loader)

### 项目配置

**vite.config.mts**
```typescript
export default defineConfig({
  application: {},
  vite: {
    plugins: [ElementPlus({ format: 'esm' })],
    server: {
      host: '0.0.0.0',
      proxy: {
        '/dev-api': {
          target: 'http://localhost:8080',  // 后端地址
          changeOrigin: true,
          rewrite: (path) => path.replace(/^\/dev-api/, ''),
          ws: true
        }
      }
    }
  }
});
```

**preferences.ts** - 应用配置
```typescript
export const overridesPreferences = defineOverridesPreferences({
  app: {
    accessMode: 'backend',  // 后端获取路由
    name: import.meta.env.VITE_APP_TITLE
  },
  theme: {
    mode: "light"  // 主题模式
  }
});
```

### 目录结构

```
web-ele/
├── src/
│   ├── adapter/                 # 适配器
│   │   ├── component/           # 组件适配
│   │   ├── form.ts              # 表单适配
│   │   └── vxe-table.ts         # 表格适配
│   ├── api/                     # API接口
│   │   ├── core/                # 核心API
│   │   │   ├── auth.ts          # 认证
│   │   │   ├── menu.ts          # 菜单
│   │   │   └── user.ts          # 用户
│   │   ├── system/              # 系统管理
│   │   │   ├── user/            # 用户管理
│   │   │   ├── role/            # 角色管理
│   │   │   ├── dept/            # 部门管理
│   │   │   └── dict/            # 字典管理
│   │   ├── monitor/             # 系统监控
│   │   │   ├── online/          # 在线用户
│   │   │   ├── job/             # 定时任务
│   │   │   └── operlog/         # 操作日志
│   │   ├── oss/                 # OSS V1
│   │   │   ├── ossObject/       # 对象管理
│   │   │   └── setting/         # OSS设置
│   │   ├── ossV2/               # OSS V2 ★
│   │   │   ├── folder/          # 文件夹管理
│   │   │   ├── object/          # 对象管理
│   │   │   └── reference/       # 引用管理
│   │   └── request.ts           # 请求配置
│   ├── assets/                  # 静态资源
│   ├── bootstrap.ts             # 启动文件
│   ├── main.ts                  # 入口文件
│   ├── layouts/                 # 布局
│   ├── locales/                 # 国际化
│   ├── router/                  # 路由配置
│   │   ├── access.ts            # 权限控制
│   │   ├── guard.ts             # 路由守卫
│   │   └── routes/              # 路由定义
│   ├── store/                   # Pinia状态
│   │   ├── auth.ts              # 认证状态
│   │   ├── dict.ts              # 字典状态
│   │   └── area.ts              # 地区状态
│   └── utils/                   # 工具函数
│       ├── dateUtil.ts          # 日期工具
│       ├── dictUtil.ts          # 字典工具
│       ├── downloadUtil.ts      # 下载工具
│       ├── treeUtil.ts          # 树工具
│       ├── validateUtil.ts      # 验证工具
│       ├── jsencrypt.ts         # 加密工具
│       └── uploadUtil.ts        # 上传工具
├── vite.config.mts              # Vite配置
├── package.json
└── tsconfig.json
```

### 开发命令

```bash
# 安装依赖
pnpm install

# 开发模式 (web-ele)
pnpm dev:ele
# 或
pnpm -F @vben/web-ele run dev

# 构建 (web-ele)
pnpm build:ele
# 或
pnpm -F @vben/web-ele run build

# 类型检查
pnpm -F @vben/web-ele run typecheck

# 代码检查
pnpm lint

# 代码格式化
pnpm format
```

### API请求规范

**request.ts** - 统一请求配置
```typescript
// 基础配置
baseURL: '/dev-api'
timeout: 10000

// 拦截器
// 请求: 添加Token
// 响应: 统一错误处理
```

**API接口定义规范**
```typescript
// api/xxx/yyy/index.ts
import { requestClient } from '#/api/request';

export namespace Api {
  // 定义类型
  export interface XxxItem {
    id: string;
    name: string;
  }

  // 列表查询
  export function getList(params: XxxQuery) {
    return requestClient.get<XxxItem[]>('/xxx/list', { params });
  }

  // 详情查询
  export function getInfo(id: string) {
    return requestClient.get<XxxItem>(`/xxx/info/${id}`);
  }

  // 新增
  export function add(data: XxxItem) {
    return requestClient.post<void>('/xxx/add', data);
  }

  // 修改
  export function update(data: XxxItem) {
    return requestClient.put<void>('/xxx/update', data);
  }

  // 删除
  export function remove(ids: string[]) {
    return requestClient.delete<void>(`/xxx/${ids}`);
  }
}
```

### 前后端交互规范

**认证方式**
- Header: `Authorization: Bearer {token}`
- Token存储: localStorage + Pinia

**响应格式**
```typescript
{
  "code": 200,           // 状态码
  "msg": "操作成功",      // 消息
  "data": {}             // 数据
}
```

**分页参数**
```typescript
{
  "pageNum": 1,          // 页码
  "pageSize": 10,        // 每页数量
  // ...其他查询条件
}
```

**分页响应**
```typescript
{
  "code": 200,
  "msg": "查询成功",
  "rows": [],            // 数据列表
  "total": 100           // 总记录数
}
```

### 权限控制

**后端权限**
- 注解: `@PreAuthorize('@ss.hasPermi("system:user:add")')`
- 格式: `模块:功能:操作`

**前端权限**
- 路由权限: 后端动态返回路由
- 按钮权限: `v-auth="'system:user:add'"` (自定义指令)
- 通过 `@vben/access` 模块管理

### OSS集成

**V1 API**
```typescript
import { Api } from '#/api/oss/ossObject';

// 上传
Api.upload(file)

// 列表
Api.getList(params)

// 删除
Api.remove(ids)
```

**V2 API** (新功能)
```typescript
import { Api } from '#/api/ossV2/folder';
import { Api as ObjectApi } from '#/api/ossV2/object';

// 文件夹操作
Api.createFolder(data)
Api.getFolderTree(folderId)

// 对象操作
ObjectApi.upload(file, folderId)
ObjectApi.getObjects(folderId, params)

// 访问控制
import { Api as AccessApi } from '#/api/ossV2/access';
AccessApi.generateToken(targetId, accessType)
```

### 常用工具函数

**uploadUtil.ts** - 上传工具
```typescript
// 统一上传方法
uploadFile(file: File, folderId?: string)

// 批量上传
uploadFiles(files: File[], folderId?: string)
```

**dictUtil.ts** - 字典工具
```typescript
// 获取字典数据
getDictData(dictType: string)

// 字典翻译
getDictLabel(dictType: string, dictValue: string)
```

**treeUtil.ts** - 树工具
```typescript
// 构建树
buildTree(data: any[], options?)

// 查找节点
findNode(tree: any[], id: string)
```

---

# 扩展阅读

# 扩展阅读

- [AngryAnt Platform 内部文档](../../../angryant-platform/README.md)
- [Vue Vben Admin 官方文档](https://doc.vben.pro)
- [Spring Boot 官方文档](https://spring.io/projects/spring-boot)
- [MyBatis-Plus 官方文档](https://baomidou.com)
- [Element Plus 官方文档](https://element-plus.org)
- [Vite 官方文档](https://vitejs.dev)
