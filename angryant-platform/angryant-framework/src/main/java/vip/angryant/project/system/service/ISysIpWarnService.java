package vip.angryant.project.system.service;

import vip.angryant.framework.service.IBaseService;
import vip.angryant.project.system.entity.SysIpWarn;

import java.util.List;

/**
 * IP预警记录Service接口
 *
 * @author lgx
 * @date 2026-04-06
 */
public interface ISysIpWarnService extends IBaseService<SysIpWarn> {

    /**
     * 将预警IP加入黑名单
     *
     * @param id     预警记录ID
     * @param reason 拉黑原因
     * @return 结果
     */
    boolean blockById(String id, String reason);

    /**
     * 批量将预警IP加入黑名单
     *
     * @param ids    预警记录ID数组
     * @param reason 拉黑原因
     * @return 结果
     */
    boolean batchBlock(String[] ids, String reason);

    /**
     * 忽略预警
     *
     * @param id      预警记录ID
     * @param remark  处理备注
     * @return 结果
     */
    boolean ignoreById(String id, String remark);
}
