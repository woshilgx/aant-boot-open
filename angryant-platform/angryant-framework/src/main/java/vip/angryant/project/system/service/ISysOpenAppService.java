package vip.angryant.project.system.service;
import vip.angryant.project.system.entity .SysOpenApp;
import vip.angryant.framework.service.IBaseService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 第三方开放应用Service接口
 *
 * @author lgx
 * @date 2026-04-02
 */
public interface ISysOpenAppService extends IBaseService<SysOpenApp> {


    /**
     * 分页查询，不集成基类，满足自定义复杂的业务查询
     * @return 结果
     */
    IPage<SysOpenApp> selectSysOpenAppPage(Page<SysOpenApp> page, QueryWrapper<SysOpenApp> queryWrapper);

    /**
     * 新增第三方开放应用
     *
     * @param sysOpenApp 第三方开放应用
     * @return 结果
     */
     boolean saveSysOpenApp(SysOpenApp sysOpenApp);

     /**
      * 更新第三方开放应用
      *
      * @param sysOpenApp 第三方开放应用
      * @return 结果
      */
     boolean updateSysOpenApp(SysOpenApp sysOpenApp);

    /**
     * 物理批量删除第三方开放应用
     *
     * @param ids 需要删除的第三方开放应用ID
     * @return 结果
     */
    int deletePhysicsSysOpenAppByIds(String[] ids);

    /**
     * 物理删除第三方开放应用信息
     *
     * @param id 第三方开放应用ID
     * @return 结果
     */
    int deletePhysicsSysOpenAppById(String id);


}
