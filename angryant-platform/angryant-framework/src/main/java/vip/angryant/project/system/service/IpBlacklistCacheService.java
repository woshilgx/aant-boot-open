package vip.angryant.project.system.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import vip.angryant.common.utils.PropertiesUtil;

/**
 * IP黑名单缓存服务
 * 应用启动时全量加载黑名单到Redis
 *
 * @author lgx
 * @date 2026-04-06
 */
@Service
public class IpBlacklistCacheService implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(IpBlacklistCacheService.class);

    @Autowired
    private ISysIpBlacklistService blacklistService;

    @Override
    public void run(String... args) {
        if (!PropertiesUtil.get("ip.blacklist.enabled", Boolean.class, true)) {
            log.info("IP黑名单功能已禁用，跳过缓存加载");
            return;
        }
        try {
            blacklistService.refreshCache();
            log.info("IP黑名单缓存加载完成");
        } catch (Exception e) {
            log.error("IP黑名单缓存加载失败", e);
        }
    }
}
