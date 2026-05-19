package vip.angryant.project.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.service.impl.BaseServiceImpl;
import vip.angryant.project.system.entity.SysIpBlacklist;
import vip.angryant.project.system.mapper.SysIpBlacklistMapper;
import vip.angryant.project.system.service.ISysIpBlacklistService;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

/**
 * IP黑名单Service业务层处理
 *
 * @author lgx
 * @date 2026-04-06
 */
@Service
public class SysIpBlacklistServiceImpl extends BaseServiceImpl<SysIpBlacklistMapper, SysIpBlacklist> implements ISysIpBlacklistService {

    private static final String BLACKLIST_CACHE_KEY = "ip:blacklist:set";

    @Autowired
    private RedisCache redisCache;

    @Override
    public List<String> getAllActiveIpList() {
        QueryWrapper<SysIpBlacklist> wrapper = new QueryWrapper<>();
        wrapper.eq("status", "0");
        wrapper.and(w -> w.isNull("expire_time").or().gt("expire_time", new Date()));
        List<SysIpBlacklist> list = this.list(wrapper);
        return list.stream().map(SysIpBlacklist::getIpAddress).collect(Collectors.toList());
    }

    @Override
    public boolean addBlacklist(SysIpBlacklist blacklist) {
        boolean result = this.save(blacklist);
        if (result) {
            refreshCache();
        }
        return result;
    }

    @Override
    public SysIpBlacklist getByIpAddress(String ipAddress) {
        QueryWrapper<SysIpBlacklist> wrapper = new QueryWrapper<>();
        wrapper.eq("ip_address", ipAddress);
        wrapper.eq("del_flag", "0");
        return this.getOne(wrapper);
    }

    @Override
    public void refreshCache() {
        List<String> activeIps = getAllActiveIpList();
        // 先删除旧缓存
        redisCache.deleteObject(BLACKLIST_CACHE_KEY);
        // 写入新缓存
        if (!activeIps.isEmpty()) {
            redisCache.setCacheSet(BLACKLIST_CACHE_KEY, new HashSet<>(activeIps));
        }
    }
}
