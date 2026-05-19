package vip.angryant.framework.security.filter;

import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.ip.IpUtils;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.security.event.IpAutoBlockEvent;
import vip.angryant.framework.security.event.IpWarnEvent;
import vip.angryant.framework.web.entity.AjaxResult;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * IP黑名单拦截器
 * 拦截所有请求，检查黑名单并进行请求频率统计
 *
 * @author lgx
 * @date 2026-04-06
 */
@Component
public class IpBlacklistInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(IpBlacklistInterceptor.class);

    private static final String BLACKLIST_CACHE_KEY = "ip:blacklist:set";
    private static final String IP_COUNT_PREFIX = "ip:count:";

    /**
     * 用于标记当前IP是否已触发预警，避免同分钟内重复触发
     */
    private static final String IP_WARN_TRIGGERED_PREFIX = "ip:warn:triggered:";

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ApplicationContext applicationContext;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 检查黑名单功能是否启用
        if (!PropertiesUtil.get("ip.blacklist.enabled", Boolean.class, true)) {
            return true;
        }

        String ip = IpUtils.getIpAddr(request);

        // 1. 检查黑名单
        if (isBlacklisted(ip)) {
            renderError(response, 403, "您的IP已被加入黑名单，访问被拒绝");
            return false;
        }

        // 2. 请求频率检测
        if (PropertiesUtil.get("ip.warn.enabled", Boolean.class, true)) {
            checkRequestFrequency(ip);
        }

        return true;
    }

    /**
     * 检查IP是否在黑名单中
     */
    private boolean isBlacklisted(String ip) {
        try {
            Set<String> blacklist = redisCache.getCacheSet(BLACKLIST_CACHE_KEY);
            return blacklist != null && blacklist.contains(ip);
        } catch (Exception e) {
            log.error("检查IP黑名单失败", e);
            return false;
        }
    }

    /**
     * 检查请求频率
     */
    private void checkRequestFrequency(String ip) {
        try {
            int warnThreshold = PropertiesUtil.get("ip.warn.threshold", Integer.class, 100);
            int autoBlockThreshold = PropertiesUtil.get("ip.warn.auto-block-threshold", Integer.class, 500);

            // 按分钟计数
            long currentMinute = System.currentTimeMillis() / 60000;
            String countKey = IP_COUNT_PREFIX + ip + ":" + currentMinute;
            Long count = redisCache.increment(countKey);
            if (count != null && count == 1L) {
                redisCache.expire(countKey, 120, TimeUnit.SECONDS);
            }

            if (count == null) {
                return;
            }

            int requestCount = count.intValue();

            // 检查是否达到自动拉黑阈值
            if (autoBlockThreshold > 0 && requestCount >= autoBlockThreshold) {
                // 防止重复触发
                String triggeredKey = IP_WARN_TRIGGERED_PREFIX + "block:" + ip + ":" + currentMinute;
                if (!redisCache.hasKey(triggeredKey)) {
                    redisCache.setCacheObject(triggeredKey, "1", 120, TimeUnit.SECONDS);
                    applicationContext.publishEvent(
                            new IpAutoBlockEvent(this, ip, requestCount,
                                    "自动拉黑：每分钟请求" + requestCount + "次，超过阈值" + autoBlockThreshold));
                }
                return;
            }

            // 检查是否达到预警阈值
            if (requestCount >= warnThreshold) {
                // 防止重复触发
                String triggeredKey = IP_WARN_TRIGGERED_PREFIX + "warn:" + ip + ":" + currentMinute;
                if (!redisCache.hasKey(triggeredKey)) {
                    redisCache.setCacheObject(triggeredKey, "1", 120, TimeUnit.SECONDS);

                    String warnLevel = requestCount >= autoBlockThreshold * 0.8 ? "high" :
                            requestCount >= warnThreshold * 2 ? "medium" : "low";
                    applicationContext.publishEvent(
                            new IpWarnEvent(this, ip, requestCount, "frequency", warnLevel));
                }
            }
        } catch (Exception e) {
            log.error("检查请求频率失败", e);
        }
    }

    private void renderError(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        AjaxResult result = AjaxResult.error(message);
        result.put("code", code);
        response.getWriter().write(JSON.toJSONString(result));
    }
}
