package vip.angryant.project.system.service;
import vip.angryant.project.system.entity .SysOpenApiResource;
import vip.angryant.framework.service.IBaseService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 开放API资源权限Service接口
 *
 * @author lgx
 * @date 2026-04-02
 */
public interface ISysOpenApiResourceService extends IBaseService<SysOpenApiResource> {


    /**
     * 分页查询，不集成基类，满足自定义复杂的业务查询
     * @return 结果
     */
    IPage<SysOpenApiResource> selectSysOpenApiResourcePage(Page<SysOpenApiResource> page, QueryWrapper<SysOpenApiResource> queryWrapper);

    /**
     * 新增开放API资源权限
     *
     * @param sysOpenApiResource 开放API资源权限
     * @return 结果
     */
     boolean saveSysOpenApiResource(SysOpenApiResource sysOpenApiResource);

     /**
      * 更新开放API资源权限
      *
      * @param sysOpenApiResource 开放API资源权限
      * @return 结果
      */
     boolean updateSysOpenApiResource(SysOpenApiResource sysOpenApiResource);

    /**
     * 物理批量删除开放API资源权限
     *
     * @param ids 需要删除的开放API资源权限ID
     * @return 结果
     */
    int deletePhysicsSysOpenApiResourceByIds(String[] ids);

    /**
     * 物理删除开放API资源权限信息
     *
     * @param id 开放API资源权限ID
     * @return 结果
     */
    int deletePhysicsSysOpenApiResourceById(String id);


}
