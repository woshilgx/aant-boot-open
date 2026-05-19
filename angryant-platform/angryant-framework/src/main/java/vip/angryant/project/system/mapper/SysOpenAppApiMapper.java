package vip.angryant.project.system.mapper;


import org.springframework.stereotype.Repository;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import vip.angryant.framework.aspectj.lang.annotation.CrudDataScope;
import vip.angryant.project.system.entity .SysOpenAppApi;

/**
 * 开放应用API权限关联Mapper接口
 *
 * @author lgx
 * @date 2026-04-02
 */
@Repository
@CrudDataScope(permTabel="sys_open_app_api")
public interface SysOpenAppApiMapper extends BaseMapper<SysOpenAppApi> {


    /**
     * 结合mybatis-plus 做查询，主要用于拼接left join
     */
    IPage<SysOpenAppApi> selectSysOpenAppApiListByWrapper(Page<SysOpenAppApi> page, @Param(Constants.WRAPPER) QueryWrapper<SysOpenAppApi> queryWrapper);

    /**
     * 物理删除开放应用API权限关联
     *
     * @param id 开放应用API权限关联ID
     * @return 结果
     */
    int deletePhysicsSysOpenAppApiById(String id);

    /**
     * 物理批量删除开放应用API权限关联
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deletePhysicsSysOpenAppApiByIds(String[] ids);
}
