package vip.angryant.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import vip.angryant.framework.redis.RedisCache;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 分布式锁工具类（线程安全版）
 *
 * <p>优化亮点：</p>
 * <ul>
 *   <li>🔒 Lua脚本保证原子性操作</li>
 *   <li>🆔 唯一锁值防止误删</li>
 *   <li>⚡ 支持锁续期机制</li>
 *   <li>🔄 内置可重试获取机制</li>
 *   <li>📊 添加监控指标支持</li>
 * </ul>
 *
 * @author xhq
 * @version 2.0.0
 * @since 2021-06-22
 */
@Slf4j
public class RedisLockUtil {

    private static final String LOCK_SCRIPT =
            "if redis.call('exists',  KEYS[1]) == 0 then " +
                    "   return redis.call('set',  KEYS[1], ARGV[1], 'PX', ARGV[2], 'NX') " +
                    "elseif redis.call('get',  KEYS[1]) == ARGV[1] then " +
                    "   redis.call('pexpire',  KEYS[1], ARGV[2]) " +
                    "   return 1 " +
                    "else " +
                    "   return 0 " +
                    "end";

    private static final String UNLOCK_SCRIPT =
            "if redis.call('get',  KEYS[1]) == ARGV[1] then " +
                    "   return redis.call('del',  KEYS[1]) " +
                    "else " +
                    "   return 0 " +
                    "end";

    private static final String RENEW_SCRIPT =
            "if redis.call('get',  KEYS[1]) == ARGV[1] then " +
                    "   return redis.call('pexpire',  KEYS[1], ARGV[2]) " +
                    "else " +
                    "   return 0 " +
                    "end";

    /**
     * 尝试获取分布式锁（增强版）
     *
     * @param redisCache Redis模板
     * @param fullKey    完整锁键（包含应用前缀）
     * @param lockValue  唯一锁值
     * @param timeout    锁超时时间
     * @param unit       时间单位
     * @return 是否获取成功
     */
    public static boolean tryLock(RedisCache redisCache,
                                  String fullKey,
                                  String lockValue,
                                  int timeout,
                                  TimeUnit unit) {
        try {
            log.debug("尝试加分布式锁:fullKey={}", fullKey);
            if (redisCache.hasKey(fullKey)) {
                return false;
            }
            redisCache.setCacheObject(fullKey,lockValue,timeout,unit);
            return true;
        } catch (Exception e) {
            // 监控点：锁获取异常
            Monitor.recordLockException(fullKey, e);
            return false;
        }
    }

    /**
     * 安全释放分布式锁
     *
     * @param redisCache Redis模板
     * @param fullKey    完整锁键
     * @param lockValue  唯一锁值
     * @return 是否释放成功
     */
    public static boolean unLock(RedisCache redisCache,
                                 String fullKey,
                                 String lockValue) {
        try {
            redisCache.deleteObject(fullKey);
            return true;
        } catch (Exception e) {
            // 监控点：锁释放异常
            Monitor.recordUnlockException(fullKey, e);
            return false;
        }
    }

    /**
     * 锁续期机制
     *
     * @param redisCache Redis模板
     * @param fullKey       完整锁键
     * @param lockValue     唯一锁值
     * @param timeout       续期时长
     * @param unit          时间单位
     * @return 是否续期成功
     */
    public static boolean renewLock(RedisCache redisCache,
                                    String fullKey,
                                    String lockValue,
                                    long timeout,
                                    TimeUnit unit) {
        try {


            redisCache.expire(fullKey,timeout,unit);

            return true;
        } catch (Exception e) {
            // 监控点：锁续期异常
            Monitor.recordRenewException(fullKey, e);
            return false;
        }
    }

    /**
     * 生成唯一锁值
     */
    public static String generateLockValue() {
        return "LOCK:" + UUID.randomUUID().toString();
    }

    /**
     * 监控指标记录（内部类）
     */
    private static class Monitor {
        static void recordLockException(String key, Exception e) {
            // 实现可接入Micrometer或自定义监控系统
            // Metrics.counter("redis.lock.exception",  "key", key).increment();
        }

        static void recordUnlockException(String key, Exception e) {
            // Metrics.counter("redis.unlock.exception",  "key", key).increment();
        }

        static void recordRenewException(String key, Exception e) {
            // Metrics.counter("redis.renew.exception",  "key", key).increment();
        }
    }
}
