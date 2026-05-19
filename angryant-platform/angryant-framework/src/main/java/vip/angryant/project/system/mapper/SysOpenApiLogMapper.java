package vip.angryant.project.system.mapper;


import org.springframework.stereotype.Repository;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import vip.angryant.framework.aspectj.lang.annotation.CrudDataScope;
import vip.angryant.project.system.entity .SysOpenApiLog;

/**
 * 开放接口调用日志Mapper接口
 *
 * @author lgx
 * @date 2026-04-06
 */
@Repository
@CrudDataScope(permTabel="sys_open_api_log")
public interface SysOpenApiLogMapper extends BaseMapper<SysOpenApiLog> {


    /**
     * 结合mybatis-plus 做查询，主要用于拼接left join
     */
    IPage<SysOpenApiLog> selectSysOpenApiLogListByWrapper(Page<SysOpenApiLog> page, @Param(Constants.WRAPPER) QueryWrapper<SysOpenApiLog> queryWrapper);

    /**
     * 物理删除开放接口调用日志
     *
     * @param id 开放接口调用日志ID
     * @return 结果
     */
    int deletePhysicsSysOpenApiLogById(String id);

    /**
     * 物理批量删除开放接口调用日志
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deletePhysicsSysOpenApiLogByIds(String[] ids);
}
