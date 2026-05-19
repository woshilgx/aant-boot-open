package vip.angryant.framework.security.event;

import org.springframework.context.ApplicationEvent;

/**
 * IP自动拉黑事件
 *
 * @author lgx
 * @date 2026-04-06
 */
public class IpAutoBlockEvent extends ApplicationEvent {

    private final String ipAddress;
    private final int requestCount;
    private final String reason;

    public IpAutoBlockEvent(Object source, String ipAddress, int requestCount, String reason) {
        super(source);
        this.ipAddress = ipAddress;
        this.requestCount = requestCount;
        this.reason = reason;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public int getRequestCount() {
        return requestCount;
    }

    public String getReason() {
        return reason;
    }
}
