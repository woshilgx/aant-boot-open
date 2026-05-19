package vip.angryant.project.system.mapper;


import org.springframework.stereotype.Repository;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import vip.angryant.framework.aspectj.lang.annotation.CrudDataScope;
import vip.angryant.project.system.entity .SysOpenApiResource;

/**
 * 开放API资源权限Mapper接口
 *
 * @author lgx
 * @date 2026-04-02
 */
@Repository
@CrudDataScope(permTabel="sys_open_api_resource")
public interface SysOpenApiResourceMapper extends BaseMapper<SysOpenApiResource> {


    /**
     * 结合mybatis-plus 做查询，主要用于拼接left join
     */
    IPage<SysOpenApiResource> selectSysOpenApiResourceListByWrapper(Page<SysOpenApiResource> page, @Param(Constants.WRAPPER) QueryWrapper<SysOpenApiResource> queryWrapper);

    /**
     * 物理删除开放API资源权限
     *
     * @param id 开放API资源权限ID
     * @return 结果
     */
    int deletePhysicsSysOpenApiResourceById(String id);

    /**
     * 物理批量删除开放API资源权限
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deletePhysicsSysOpenApiResourceByIds(String[] ids);
}
