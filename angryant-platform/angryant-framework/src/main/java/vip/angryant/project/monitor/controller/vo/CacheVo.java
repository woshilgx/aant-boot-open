package vip.angryant.project.monitor.controller.vo;

import lombok.Data;
import vip.angryant.common.utils.StringUtils;

/**
 * 缓存 vo
 *
 * @author: lgx
 * @create: 2025-10-02 01:48
 */
@Data
public class CacheVo {

    /**
     * 缓存名称
     */
    private String cacheName = "";

    /**
     * 缓存键名
     */
    private String cacheKey = "";

    /**
     * 缓存内容
     */
    private String cacheValue = "";

    /**
     * 数据类型
     */
    private String dataType = "STRING";

    /**
     * 备注
     */
    private String remark = "";


    public CacheVo(String cacheName, String remark) {
        this.cacheName = cacheName;
        this.remark = remark;
    }

    public CacheVo(String cacheName, String cacheKey, String cacheValue) {
        this.cacheName = StringUtils.replace(cacheName, ":", "");
        this.cacheKey = StringUtils.replace(cacheKey, cacheName, "");
        this.cacheValue = cacheValue;
    }
}
