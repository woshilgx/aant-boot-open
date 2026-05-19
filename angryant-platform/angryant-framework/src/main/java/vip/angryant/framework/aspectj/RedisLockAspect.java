package vip.angryant.framework.aspectj;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import vip.angryant.common.utils.RedisLockUtil;
import vip.angryant.framework.aspectj.lang.annotation.RedisLock;
import vip.angryant.framework.exception.RedisLockFailException;
import vip.angryant.framework.redis.RedisCache;

import java.lang.reflect.Method;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 分布式锁切面处理器
 *
 * <p>优化点：
 * 1. 支持SpEL动态锁键
 * 2. 添加锁标识防止误删
 * 3. 实现锁续期机制
 * 4. 增强异常处理
 * 5. 添加重试机制
 *
 * @author xhq
 * @version 2.0.0
 * @since 2021-08-28
 */
@Aspect
@Component
@Slf4j
@Order(4)
public class RedisLockAspect {

    private static final String LOCK_VALUE_PREFIX = "LOCK:";
    private static final ExpressionParser SPEL_PARSER = new SpelExpressionParser();

    @Autowired
    private RedisCache redisCache;

    @Value("${angryant.name}")
    private String appName;

    @Value("${redis.lock.retry.count:3}")
    private int lockRetryCount;

    @Value("${redis.lock.retry.interval:100}")
    private long lockRetryInterval;

    @Pointcut("@annotation(vip.angryant.framework.aspectj.lang.annotation.RedisLock)")
    public void lockPointCut() {
        // 切点定义
    }

    @Around("lockPointCut()")
    public Object doConcurrentOperation(ProceedingJoinPoint pjp) throws Throwable {
        if (!(pjp.getSignature()  instanceof MethodSignature)) {
            return pjp.proceed();
        }

        MethodSignature signature = (MethodSignature) pjp.getSignature();
        Method method = signature.getMethod();
        RedisLock redisLock = AnnotationUtils.getAnnotation(method,  RedisLock.class);

        if (redisLock == null) {
            return pjp.proceed();
        }

        // 生成唯一锁标识
        String lockValue = generateLockValue();
        // 解析动态锁键
        String lockKey = resolveLockKey(redisLock.value(),  pjp);

        try {
            if (!acquireLock(lockKey, lockValue, redisLock.timeOut()))  {
                throw new RedisLockFailException("获取分布式锁失败，锁键: " + lockKey);
            }
            return pjp.proceed();
        } finally {
            releaseLock(lockKey, lockValue);
        }
    }

    /**
     * 获取分布式锁（带重试机制）
     */
    private boolean acquireLock(String lockKey, String lockValue, int timeout) {
        int retry = 0;
        boolean acquired = false;

        while (retry < lockRetryCount && !acquired) {
            acquired = RedisLockUtil.tryLock(
                    redisCache,
                    buildFullLockKey(lockKey),
                    lockValue,
                    timeout,
                    TimeUnit.MILLISECONDS
            );

            if (!acquired) {
                try {
                    Thread.sleep(lockRetryInterval);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn(" 锁获取重试被中断", e);
                    break;
                }
                retry++;
            }
        }

        if (acquired && timeout > 1000) {
            startLockRenewal(lockKey, lockValue, timeout);
        }

        return acquired;
    }

    /**
     * 释放分布式锁（安全校验）
     */
    private void releaseLock(String lockKey, String lockValue) {
        RedisLockUtil.unLock(
                redisCache,
                buildFullLockKey(lockKey),
                lockValue
        );
    }

    /**
     * 构建完整锁键（应用隔离）
     */
    private String buildFullLockKey(String lockKey) {
        return appName + ":" + lockKey;
    }

    /**
     * 生成唯一锁值（防误删）
     */
    private String generateLockValue() {
        return LOCK_VALUE_PREFIX + UUID.randomUUID().toString();
    }

    /**
     * 解析SpEL动态锁键
     */
    private String resolveLockKey(String keyTemplate, ProceedingJoinPoint pjp) {
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        Method method = signature.getMethod();

        // 使用专用上下文（核心修复）
        EvaluationContext context = new MethodBasedEvaluationContext(
                null,
                method,
                pjp.getArgs(),
                new DefaultParameterNameDiscoverer() // 参数名解析器
        );

        return SPEL_PARSER.parseExpression(keyTemplate)
                .getValue(context, String.class);
    }

    /**
     * 锁续期机制（看门狗）
     */
    private void startLockRenewal(String lockKey, String lockValue, long timeout) {
        Thread renewalThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted())  {
                try {
                    TimeUnit.MILLISECONDS.sleep(timeout  / 2);
                    if (!RedisLockUtil.renewLock(
                            redisCache,
                            buildFullLockKey(lockKey),
                            lockValue,
                            timeout,TimeUnit.MILLISECONDS
                    )) {
                        log.warn(" 锁续期失败，提前释放: {}", lockKey);
                        break;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.info(" 锁续期线程被中断: {}", lockKey);
                    break;
                }
            }
        }, "LockRenewal-" + lockKey);

        renewalThread.setDaemon(true);
        renewalThread.start();
    }
}
