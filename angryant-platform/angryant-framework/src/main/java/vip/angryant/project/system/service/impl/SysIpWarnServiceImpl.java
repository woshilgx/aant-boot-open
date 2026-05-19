package vip.angryant.project.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.framework.service.impl.BaseServiceImpl;
import vip.angryant.project.system.entity.SysIpBlacklist;
import vip.angryant.project.system.entity.SysIpWarn;
import vip.angryant.project.system.mapper.SysIpWarnMapper;
import vip.angryant.project.system.service.ISysIpBlacklistService;
import vip.angryant.project.system.service.ISysIpWarnService;

import java.util.Arrays;
import java.util.Date;

/**
 * IP预警记录Service业务层处理
 *
 * @author lgx
 * @date 2026-04-06
 */
@Service
public class SysIpWarnServiceImpl extends BaseServiceImpl<SysIpWarnMapper, SysIpWarn> implements ISysIpWarnService {

    @Autowired
    private ISysIpBlacklistService blacklistService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean blockById(String id, String reason) {
        SysIpWarn warn = this.getById(id);
        if (warn == null) {
            return false;
        }

        // 创建黑名单记录
        SysIpBlacklist blacklist = new SysIpBlacklist();
        blacklist.setIpAddress(warn.getIpAddress());
        blacklist.setSource("warn");
        blacklist.setReason(reason != null ? reason : "由预警记录自动转黑名单");
        blacklist.setStatus("0");
        blacklistService.addBlacklist(blacklist);

        // 更新预警状态
        warn.setHandleStatus("1");
        warn.setHandleBy(SecurityUtils.getUserId());
        warn.setHandleTime(new Date());
        warn.setHandleRemark(reason);
        return this.updateById(warn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchBlock(String[] ids, String reason) {
        for (String id : ids) {
            blockById(id, reason);
        }
        return true;
    }

    @Override
    public boolean ignoreById(String id, String remark) {
        SysIpWarn warn = this.getById(id);
        if (warn == null) {
            return false;
        }
        warn.setHandleStatus("2");
        warn.setHandleBy(SecurityUtils.getUserId());
        warn.setHandleTime(new Date());
        warn.setHandleRemark(remark);
        return this.updateById(warn);
    }
}
