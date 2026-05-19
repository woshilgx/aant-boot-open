package vip.angryant.project.system.service;

import vip.angryant.framework.service.IBaseService;
import vip.angryant.project.system.entity.SysIpBlacklist;

import java.util.List;

/**
 * IP黑名单Service接口
 *
 * @author lgx
 * @date 2026-04-06
 */
public interface ISysIpBlacklistService extends IBaseService<SysIpBlacklist> {

    /**
     * 获取所有生效的黑名单IP列表
     *
     * @return IP地址列表
     */
    List<String> getAllActiveIpList();

    /**
     * 新增黑名单并刷新缓存
     *
     * @param blacklist 黑名单实体
     * @return 结果
     */
    boolean addBlacklist(SysIpBlacklist blacklist);

    /**
     * 根据IP地址查询黑名单
     *
     * @param ipAddress IP地址
     * @return 黑名单实体
     */
    SysIpBlacklist getByIpAddress(String ipAddress);

    /**
     * 刷新黑名单缓存
     */
    void refreshCache();
}
