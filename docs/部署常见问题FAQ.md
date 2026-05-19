# 部署常见问题 (FAQ)

本文档记录了在部署 ANGRY ANT 框架相关服务时遇到的常见问题及解决方案。

---

## 1. Shell 脚本在 Linux 上执行报错：`: No such file or directory`

### 问题描述

在 Windows 环境下编辑的 shell 脚本（如 `run.sh`）上传到 Linux 服务器后，执行时出现如下错误：

```bash
[root@ecs-dvg3 py]# ./run.sh start
: No such file or directory
```

即使文件权限正确（`-rwxr-xr-x`），仍然无法执行。

### 问题原因

**换行符不兼容**：

- **Windows** 使用 `CRLF`（`\r\n`，回车+换行）作为换行符
- **Linux/Unix** 使用 `LF`（`\n`，仅换行）作为换行符

当带有 CRLF 换行符的脚本在 Linux 上执行时，shebang 行 `#!/bin/bash\r` 中的 `\r`（回车符）会导致系统尝试查找 `/bin/bash\r` 这个不存在的解释器，从而报错。

### 解决方案

#### 方法一：使用 PowerShell 转换（推荐，Windows 环境）

在 Windows 上执行以下 PowerShell 命令：

```powershell
$content = Get-Content "run.sh" -Raw
$content = $content -replace "`r`n", "`n"
[System.IO.File]::WriteAllText("run.sh", $content, [System.Text.Encoding]::UTF8)
```

#### 方法二：使用 dos2unix 工具（Linux 环境）

在 Linux 服务器上执行：

```bash
dos2unix run.sh
```

如果未安装 `dos2unix`，可以通过包管理器安装：

```bash
# CentOS/RHEL
yum install dos2unix

# Ubuntu/Debian
apt-get install dos2unix
```

#### 方法三：使用 VS Code 编辑器

1. 用 VS Code 打开 `run.sh` 文件
2. 点击右下角的 `CRLF` 标识
3. 选择 `LF`
4. 保存文件并重新上传到服务器

#### 方法四：使用 Git 自动转换

配置 Git 在提交时自动转换换行符：

```bash
git config --global core.autocrlf input
```

这样在 Windows 上检出时使用 CRLF，提交到仓库时自动转换为 LF。

### 执行步骤

修复换行符后，在 Linux 服务器上执行：

```bash
# 1. 确保文件有执行权限
chmod +x run.sh

# 2. 执行脚本
./run.sh start
```

### 🚨 紧急修复方法（在Linux服务器上直接执行）

如果上传后仍然报错，**直接在Linux服务器上修复**：

```bash
# 方法1：使用sed移除\r字符（最快）
sed -i 's/\r$//' run.sh

# 方法2：使用tr命令
tr -d '\r' < run.sh > run.sh.tmp && mv run.sh.tmp run.sh

# 方法3：使用vi/vim编辑器
vi run.sh
# 在vim中执行：:set ff=unix
# 然后保存：:wq

# 确保权限
chmod +x run.sh
```

**验证修复是否成功：**

```bash
# 检查文件类型
file run.sh
# 正常应显示：ASCII text
# 如果显示：ASCII text, with CRLF line terminators 说明还有问题

# 查看第一行
head -1 run.sh | od -c | head -1
# 应该看到：#!/bin/bash \n
# 不应该看到：\r
```

### 预防措施

1. **使用合适的编辑器**：推荐使用 VS Code、Notepad++ 等支持换行符切换的编辑器
2. **Git 配置**：配置 `core.autocrlf=input` 让 Git 自动处理
3. **项目规范**：在团队协作中统一使用 LF 换行符
4. **CI/CD 检查**：在部署流程中加入换行符检查步骤

---

## 2. JVM 参数配置警告问题

### 问题描述

启动Java应用时出现以下警告：

```
Java HotSpot(TM) 64-Bit Server VM warning: ignoring option PermSize=128M; support was removed in 8.0
Java HotSpot(TM) 64-Bit Server VM warning: ignoring option MaxPermSize=25zh6m; support was removed in 8.0
Please use CMSClassUnloadingEnabled in place of CMSPermGenSweepingEnabled in the future
Java HotSpot(TM) 64-Bit Server VM warning: Cannot open file /logs/xxx-server/GC/xxx-gc.log due to No such file or directory
Java HotSpot(TM) 64-Bit Server VM warning: NewSize (524288k) is greater than the MaxNewSize (131072k). A new max generation size of 524288k will be used.
```

### 问题分析

1. **PermSize/MaxPermSize已废弃**：Java 8已移除永久代（PermGen），改用元空间（Metaspace）
2. **拼写错误**：`MaxPermSize=25zh6m` 存在明显的拼写错误
3. **CMS垃圾收集器已废弃**：Java 9开始废弃CMS，Java 14已完全移除
4. **GC日志路径不存在**：日志目录未创建导致无法写入
5. **参数冲突**：`-Xmn512m`（设置新生代512M）与 `-XX:MaxNewSize=128m`（最大新生代128M）冲突

### 解决方案

#### 修复后的JVM参数配置

```bash
JVM="-server \
  -Xms2g -Xmx2g \
  -Xmn512m \
  -Xss256k \
  -Djava.awt.headless=true \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -Xlog:gc*:file=/logs/angryant-biz-blank/gc.log:time,uptime:filecount=10,filesize=100M"
```

#### 关键修改说明

| 原参数 | 新参数 | 说明 |
|--------|--------|------|
| `-XX:PermSize=128M` | 移除 | Java 8已废弃，使用Metaspace自动管理 |
| `-XX:MaxPermSize=25zh6m` | 移除 | 参数已废弃且有拼写错误 |
| `-XX:MaxNewSize=128m` | 移除 | 与 `-Xmn512m` 冲突 |
| `-XX:+CMSClassUnloadingEnabled` | 移除 | CMS已废弃 |
| `-XX:+CMSPermGenSweepingEnabled` | 移除 | CMS已废弃 |
| `-Xloggc:/logs/xxx-server/GC/xxx-gc.log` | `-Xlog:gc*:file=/logs/angryant-biz-blank/gc.log:time,uptime:filecount=10,filesize=100M` | Java 9+新语法，支持日志轮转 |
| 无 | `-XX:+UseG1GC` | 使用现代化的G1垃圾收集器 |
| 无 | `-XX:MaxGCPauseMillis=200` | 设置GC最大暂停时间为200ms |

#### GC日志格式对比

**Java 8及之前（旧语法）：**
```bash
-Xloggc:/logs/app/gc.log -XX:+PrintGCDetails -XX:+PrintGCDateStamps
```

**Java 9+（新语法）：**
```bash
-Xlog:gc*:file=/logs/app/gc.log:time,uptime:filecount=10,filesize=100M
```

新语法优势：
- 更简洁的配置
- 支持日志自动轮转（`filecount`和`filesize`）
- 支持多种日志级别和标签

### 额外优化建议

在 `start()` 方法中自动创建日志目录：

```bash
start(){ 
    is_exist 
    if [ $? -eq "0" ]; then 
        echo "${APP_NAME} is already running. pid=${pid} ." 
    else 
        # 确保日志目录存在
        mkdir -p /logs/angryant-biz-blank
        nohup java $JVM -jar $APP_NAME --spring.profiles.active=prod > /dev/null 2>&1 &
        echo "${APP_NAME} started successfully"
    fi
}
```

### 完整的修复版脚本

参考项目文档中的修复版本：`docs/run.sh`

---

## 3. 日志文件路径问题

### 问题描述

脚本中配置的日志路径不存在，导致应用无法启动。

### 解决方案

确保日志目录存在并有正确的权限：

```bash
# 创建日志目录
mkdir -p /logs/app

# 设置权限
chmod 755 /logs/app
chown www:www /logs/app
```

---

## 附录：常用部署命令

```bash
# 启动应用
./run.sh start

# 停止应用
./run.sh stop

# 重启应用
./run.sh restart

# 查看状态
./run.sh status

# 查看日志
./run.sh log

# 备份当前版本
./run.sh backup
```

---

## 更新记录

- **2026-05-15**: 初始版本，添加 CRLF 换行符问题解决方案
