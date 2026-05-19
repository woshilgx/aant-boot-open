package vip.angryant.project.system.service;
import vip.angryant.project.system.entity .SysOpenAppApi;
import vip.angryant.framework.service.IBaseService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * 开放应用API权限关联Service接口
 *
 * @author lgx
 * @date 2026-04-02
 */
public interface ISysOpenAppApiService extends IBaseService<SysOpenAppApi> {


    /**
     * 分页查询，不集成基类，满足自定义复杂的业务查询
     * @return 结果
     */
    IPage<SysOpenAppApi> selectSysOpenAppApiPage(Page<SysOpenAppApi> page, QueryWrapper<SysOpenAppApi> queryWrapper);

    /**
     * 新增开放应用API权限关联
     *
     * @param sysOpenAppApi 开放应用API权限关联
     * @return 结果
     */
     boolean saveSysOpenAppApi(SysOpenAppApi sysOpenAppApi);

     /**
      * 更新开放应用API权限关联
      *
      * @param sysOpenAppApi 开放应用API权限关联
      * @return 结果
      */
     boolean updateSysOpenAppApi(SysOpenAppApi sysOpenAppApi);

    /**
     * 物理批量删除开放应用API权限关联
     *
     * @param ids 需要删除的开放应用API权限关联ID
     * @return 结果
     */
    int deletePhysicsSysOpenAppApiByIds(String[] ids);

    /**
     * 物理删除开放应用API权限关联信息
     *
     * @param id 开放应用API权限关联ID
     * @return 结果
     */
    int deletePhysicsSysOpenAppApiById(String id);

    /**
     * 根据应用ID查询已授权的资源ID列表
     *
     * @param appId 应用ID
     * @return 资源ID列表
     */
    List<String> listResourceIdsByAppId(String appId);

    /**
     * 批量分配API资源权限给应用
     *
     * @param appId 应用ID
     * @param resourceIds 资源ID列表
     */
    void assignResources(String appId, List<String> resourceIds);

}
