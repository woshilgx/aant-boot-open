# angryant-quartz 定时任务模块

## 模块概述

基于 Quartz 的定时任务调度模块，支持通过 `sys_job` 表配置任务，启动时自动加载并注册到 Quartz 调度器。

## 项目结构

```
src/main/java/vip/angryant/project/quartz/
├── controller/
│   ├── SysJobController.java        # 任务管理接口 (CRUD、启停、立即执行)
│   └── SysJobLogController.java     # 任务日志接口
├── entity/
│   ├── SysJob.java                  # 任务实体 (对应 sys_job 表)
│   └── SysJobLog.java               # 任务日志实体 (对应 sys_job_log 表)
├── mapper/
│   ├── SysJobMapper.java            # 任务 Mapper
│   └── SysJobLogMapper.java         # 任务日志 Mapper
├── service/
│   ├── ISysJobService.java          # 任务 Service 接口
│   ├── ISysJobLogService.java       # 任务日志 Service 接口
│   └── impl/
│       ├── SysJobServiceImpl.java   # 任务 Service 实现 (含启动初始化)
│       └── SysJobLogServiceImpl.java
└── utils/
    ├── AbstractQuartzJob.java       # 抽象任务基类 (模板方法，含日志记录)
    ├── QuartzJobExecution.java      # 允许并发执行
    ├── QuartzDisallowConcurrentExecution.java  # 禁止并发执行
    ├── JobInvokeUtil.java           # 方法反射调用工具
    ├── ScheduleUtils.java           # Quartz 调度工具类
    └── CronUtils.java               # Cron 表达式工具
```

## 执行流程

```
应用启动 → SysJobServiceImpl.init()
         → 从 sys_job 表加载所有任务
         → ScheduleUtils.createScheduleJob() 注册到 Quartz 调度器

Quartz 触发 → QuartzJobExecution.doExecute() (或 QuartzDisallowConcurrentExecution)
            → JobInvokeUtil.invokeMethod(sysJob)
            → 解析 invokeTarget 获取 beanName 和 methodName
            → SpringUtils.getBean(beanName) 获取 Spring Bean
            → 反射调用 methodName
            → AbstractQuartzJob.after() 记录执行日志到 sys_job_log
```

## 如何新建一个定时任务

### 方式一：@Component 方式（推荐）

**第一步：创建 Task 类**

在业务模块中创建一个 `@Component` 类，定义 public 无参方法：

```java
package vip.angryant.project.xxx.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("myTask")  // 显式指定 bean 名称
public class MyTask {

    @Autowired
    private IMyService myService;

    /**
     * 无参 public 方法，Quartz 通过反射调用
     */
    public void execute() {
        myService.doSomething();
    }

    /**
     * 也支持带参数的方法
     * invokeTarget 写法: myTask.run('param1', 100, true)
     */
    public void run(String name, Integer count, Boolean flag) {
        // 业务逻辑
    }
}
```

**第二步：配置 sys_job 表记录**

通过管理界面（系统管理 → 定时任务）新增，或直接执行 SQL：

```sql
INSERT INTO sys_job (
    job_name, job_group, invoke_target,
    cron_expression, misfire_policy, concurrent, status
) VALUES (
    '任务名称',           -- job_name: 显示名称
    'DEFAULT',            -- job_group: 任务组名
    'myTask.execute()',   -- invoke_target: bean名称.方法名()
    '0 0 0 * * ?',       -- cron_expression: 每天0点
    '3',                  -- misfire_policy: 不触发立即执行
    '1',                  -- concurrent: 1=禁止并发, 0=允许并发
    '0'                   -- status: 0=正常启用, 1=暂停
);
```

### 方式二：直接调用 Service Bean

不需要新建 Task 类，直接在 `invoke_target` 中写已有 Service 的 bean 名称和方法：

```sql
-- invoke_target 格式: springBean名称.方法名(参数)
INSERT INTO sys_job (...) VALUES (
    ..., 'myServiceImpl.syncData()', ...
);
```

**注意**：此方式要求 Service 方法是 public 的。

## invokeTarget 参数格式

| 格式 | 示例 | 说明 |
|------|------|------|
| 无参 | `myTask.execute()` | 调用无参方法 |
| 字符串参数 | `myTask.run('hello')` | 用单引号包裹 |
| 整数参数 | `myTask.run(100)` | 整数类型 |
| 长整型参数 | `myTask.run(100L)` | 带 L 后缀 |
| 浮点参数 | `myTask.run(3.14D)` | 带 D 后缀 |
| 布尔参数 | `myTask.run(true)` | true/false |
| 多参数 | `myTask.run('name', 100, true)` | 逗号分隔 |

参数解析逻辑见 `JobInvokeUtil.getMethodParams()`。

## sys_job 表字段说明

| 字段 | 类型 | 说明 |
|------|------|------|
| job_id | varchar | 任务ID（ASSIGN_UUID 自动生成） |
| job_name | varchar(64) | 任务名称 |
| job_group | varchar | 任务组名，默认 DEFAULT |
| invoke_target | varchar(1000) | 调用目标字符串，格式：`beanName.methodName(params)` |
| cron_expression | varchar(255) | Cron 执行表达式 |
| misfire_policy | char(1) | 计划策略：0=默认, 1=立即触发执行, 2=触发一次执行, 3=不触发立即执行 |
| concurrent | char(1) | 是否并发：0=允许, 1=禁止 |
| status | char(1) | 任务状态：0=正常, 1=暂停 |
| tenant | varchar | 租户编码（多租户模式下使用） |

## 常用 Cron 表达式

| 表达式 | 说明 |
|--------|------|
| `0 0 0 * * ?` | 每天凌晨0点 |
| `0 0/5 * * * ?` | 每5分钟 |
| `0 0 */1 * * ?` | 每1小时 |
| `0 0 2 * * ?` | 每天凌晨2点 |
| `0 0 0 1 * ?` | 每月1号0点 |
| `0 0 10,14,16 * * ?` | 每天10点、14点、16点 |

## 管理接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 任务列表 | GET | `/monitor/job/list` | 权限: monitor:job:list |
| 任务详情 | GET | `/monitor/job/{jobId}` | 权限: monitor:job:query |
| 新增任务 | POST/PUT | `/monitor/job` | 权限: monitor:job:add |
| 修改任务 | POST/PUT | `/monitor/job` | 权限: monitor:job:edit |
| 删除任务 | POST/DELETE | `/monitor/job/{jobIds}` | 权限: monitor:job:remove |
| 修改状态 | POST/PUT | `/monitor/job/changeStatus` | 权限: monitor:job:changeStatus |
| 立即执行 | POST/PUT | `/monitor/job/run` | 权限: monitor:job:changeStatus |
| 导出 | GET | `/monitor/job/export` | 权限: monitor:job:export |

## 并发控制

- `concurrent = 0`：使用 `QuartzJobExecution`，允许同一任务并发执行
- `concurrent = 1`：使用 `QuartzDisallowConcurrentExecution`（带 `@DisallowConcurrentExecution`），禁止同一任务并发执行

**建议**：数据同步类任务应设为 `concurrent = 1`（禁止并发），避免重复执行。

## 多租户支持

当配置 `angryant.tenant.open = true` 时：
- `SysJobServiceImpl.init()` 会从主库加载所有租户的任务
- 任务执行时会根据 `tenant` 字段切换数据源（`DynamicDataSourceContextHolder`）
- 查询和操作会走租户专用的 Mapper 方法（如 `selectJobListTenant`）

## 注意事项

1. **不要在定时任务方法上添加 `@Async`**：多租户模式下会抛出异常（`JobInvokeUtil.java:70`）
2. **不要手动修改数据库的 job_id 和 job_group**：会导致脏数据
3. **新增任务默认是暂停状态**：`SysJobServiceImpl.insertJob()` 会将 status 设为 PAUSE，需通过管理界面手动启用
4. **应用重启时自动加载**：`@PostConstruct` 标注的 `init()` 方法会在启动时清空并重新注册所有任务
