package vip.angryant.project.ossV2.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * ossV2 模块配置类
 *
 * @author system
 * @date 2025-01-25
 * @version 2.0 - 添加异步支持
 * @version 2.1 - 迁移到数据库配置，删除 OssV2Properties
 */
@Configuration
@EnableAsync
public class OssV2Config {

    // 配置类（所有配置已迁移到数据库）

    /**
     * 异步任务执行器（用于清理临时文件等后台任务）
     *
     * @return 异步执行器
     */
    public Executor asyncExecutor() {

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 核心线程数
        executor.setCorePoolSize(2);
        // 最大线程数
        executor.setMaxPoolSize(5);
        // 队列容量
        executor.setQueueCapacity(100);
        // 线程名前缀
        executor.setThreadNamePrefix("oss-v2-async-");
        // 拒绝策略：由调用线程执行
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 等待所有任务完成后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        // 等待时间（秒）
        executor.setAwaitTerminationSeconds(60);

        executor.initialize();

        return executor;
    }
}
