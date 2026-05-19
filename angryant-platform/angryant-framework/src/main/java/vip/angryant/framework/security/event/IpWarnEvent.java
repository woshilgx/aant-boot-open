package vip.angryant.framework.security.event;

import org.springframework.context.ApplicationEvent;

/**
 * IP预警事件
 *
 * @author lgx
 * @date 2026-04-06
 */
public class IpWarnEvent extends ApplicationEvent {

    private final String ipAddress;
    private final int requestCount;
    private final String warnType;
    private final String warnLevel;

    public IpWarnEvent(Object source, String ipAddress, int requestCount, String warnType, String warnLevel) {
        super(source);
        this.ipAddress = ipAddress;
        this.requestCount = requestCount;
        this.warnType = warnType;
        this.warnLevel = warnLevel;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public int getRequestCount() {
        return requestCount;
    }

    public String getWarnType() {
        return warnType;
    }

    public String getWarnLevel() {
        return warnLevel;
    }
}
