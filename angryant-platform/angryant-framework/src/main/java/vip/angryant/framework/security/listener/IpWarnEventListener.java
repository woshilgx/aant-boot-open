package vip.angryant.framework.security.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import vip.angryant.framework.security.event.IpAutoBlockEvent;
import vip.angryant.framework.security.event.IpWarnEvent;
import vip.angryant.project.system.entity.SysIpBlacklist;
import vip.angryant.project.system.entity.SysIpWarn;
import vip.angryant.project.system.service.ISysIpBlacklistService;
import vip.angryant.project.system.service.ISysIpWarnService;

import java.util.Date;

/**
 * IP预警事件监听器
 * 异步处理预警和自动拉黑事件，不阻塞请求
 *
 * @author lgx
 * @date 2026-04-06
 */
@Component
public class IpWarnEventListener {

    private static final Logger log = LoggerFactory.getLogger(IpWarnEventListener.class);

    @Autowired
    private ISysIpWarnService ipWarnService;

    @Autowired
    private ISysIpBlacklistService blacklistService;

    /**
     * 异步处理预警事件：写入预警记录
     */
    @Async
    @EventListener
    public void handleIpWarnEvent(IpWarnEvent event) {
        try {
            SysIpWarn warn = new SysIpWarn();
            warn.setIpAddress(event.getIpAddress());
            warn.setRequestCount(event.getRequestCount());
            warn.setWarnType(event.getWarnType());
            warn.setWarnLevel(event.getWarnLevel());
            warn.setWarnTime(new Date());
            warn.setHandleStatus("0");
            ipWarnService.save(warn);
            log.warn("IP预警记录已生成: IP={}, 请求次数={}, 类型={}, 级别={}",
                    event.getIpAddress(), event.getRequestCount(), event.getWarnType(), event.getWarnLevel());
        } catch (Exception e) {
            log.error("处理IP预警事件失败", e);
        }
    }

    /**
     * 异步处理自动拉黑事件：写入黑名单并刷新缓存
     */
    @Async
    @EventListener
    public void handleIpAutoBlockEvent(IpAutoBlockEvent event) {
        try {
            // 检查是否已在黑名单中
            SysIpBlacklist existing = blacklistService.getByIpAddress(event.getIpAddress());
            if (existing != null) {
                log.info("IP已在黑名单中，跳过自动拉黑: {}", event.getIpAddress());
                return;
            }

            SysIpBlacklist blacklist = new SysIpBlacklist();
            blacklist.setIpAddress(event.getIpAddress());
            blacklist.setSource("auto");
            blacklist.setReason(event.getReason());
            blacklist.setStatus("0");
            blacklistService.addBlacklist(blacklist);
            log.warn("IP已自动拉黑: IP={}, 请求次数={}", event.getIpAddress(), event.getRequestCount());
        } catch (Exception e) {
            log.error("处理IP自动拉黑事件失败", e);
        }
    }
}
