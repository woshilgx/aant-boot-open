package vip.angryant.project.system.mapper;


import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import vip.angryant.framework.aspectj.lang.annotation.CrudDataScope;
import vip.angryant.project.system.entity .SysTenant;

/**
 * 租户Mapper接口
 *
 * @author xhq
 * @date 2023-08-11
 */
@Repository
@CrudDataScope(permTabel="sys_tenant")
public interface SysTenantMapper extends BaseMapper<SysTenant> {


    /**
     * 结合mybatis-plus 做查询，主要用于拼接left join
     */
    IPage<SysTenant> selectSysTenantListByWrapper(Page<SysTenant> page, @Param(Constants.WRAPPER) QueryWrapper<SysTenant> queryWrapper);

    /**
     * 物理删除租户
     *
     * @param id 租户ID
     * @return 结果
     */
    int deletePhysicsSysTenantById(String id);

    /**
     * 物理批量删除租户
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deletePhysicsSysTenantByIds(String[] ids);

    @Select("select count(*) from sys_tenant where tenant_code=#{tenantCode}")
    long existsByCode(@Param("tenantCode") String tenantCode);
}
