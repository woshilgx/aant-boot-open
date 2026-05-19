package vip.angryant.project.system.service;
import vip.angryant.project.system.entity .SysOpenApiLog;
import vip.angryant.framework.service.IBaseService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 开放接口调用日志Service接口
 *
 * @author lgx
 * @date 2026-04-06
 */
public interface ISysOpenApiLogService extends IBaseService<SysOpenApiLog> {


    /**
     * 分页查询，不集成基类，满足自定义复杂的业务查询
     * @return 结果
     */
    IPage<SysOpenApiLog> selectSysOpenApiLogPage(Page<SysOpenApiLog> page, QueryWrapper<SysOpenApiLog> queryWrapper);

    /**
     * 新增开放接口调用日志
     *
     * @param sysOpenApiLog 开放接口调用日志
     * @return 结果
     */
     boolean saveSysOpenApiLog(SysOpenApiLog sysOpenApiLog);

     /**
      * 更新开放接口调用日志
      *
      * @param sysOpenApiLog 开放接口调用日志
      * @return 结果
      */
     boolean updateSysOpenApiLog(SysOpenApiLog sysOpenApiLog);

    /**
     * 物理批量删除开放接口调用日志
     *
     * @param ids 需要删除的开放接口调用日志ID
     * @return 结果
     */
    int deletePhysicsSysOpenApiLogByIds(String[] ids);

    /**
     * 物理删除开放接口调用日志信息
     *
     * @param id 开放接口调用日志ID
     * @return 结果
     */
    int deletePhysicsSysOpenApiLogById(String id);


}
