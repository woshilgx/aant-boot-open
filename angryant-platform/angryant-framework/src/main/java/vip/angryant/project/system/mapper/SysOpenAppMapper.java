package vip.angryant.project.system.mapper;


import org.springframework.stereotype.Repository;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import vip.angryant.framework.aspectj.lang.annotation.CrudDataScope;
import vip.angryant.project.system.entity .SysOpenApp;

/**
 * 第三方开放应用Mapper接口
 *
 * @author lgx
 * @date 2026-04-02
 */
@Repository
@CrudDataScope(permTabel="sys_open_app")
public interface SysOpenAppMapper extends BaseMapper<SysOpenApp> {


    /**
     * 结合mybatis-plus 做查询，主要用于拼接left join
     */
    IPage<SysOpenApp> selectSysOpenAppListByWrapper(Page<SysOpenApp> page, @Param(Constants.WRAPPER) QueryWrapper<SysOpenApp> queryWrapper);

    /**
     * 物理删除第三方开放应用
     *
     * @param id 第三方开放应用ID
     * @return 结果
     */
    int deletePhysicsSysOpenAppById(String id);

    /**
     * 物理批量删除第三方开放应用
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deletePhysicsSysOpenAppByIds(String[] ids);
}
