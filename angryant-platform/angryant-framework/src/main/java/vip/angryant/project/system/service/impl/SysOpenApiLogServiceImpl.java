package vip.angryant.project.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import vip.angryant.framework.service.impl.BaseServiceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;


import vip.angryant.project.system.mapper.SysOpenApiLogMapper;
import vip.angryant.project.system.entity .SysOpenApiLog;
import vip.angryant.project.system.service.ISysOpenApiLogService;


/**
 * 开放接口调用日志Service业务层处理
 *
 * @author lgx
 * @date 2026-04-06
 */
@Service
public class SysOpenApiLogServiceImpl extends BaseServiceImpl<SysOpenApiLogMapper, SysOpenApiLog> implements ISysOpenApiLogService {


    /**
     * 分页查询，不集成基类，满足自定义复杂的业务多表组合查询
     * @param page     分页数据
     * @param queryWrapper  查询条件
     * @return com.baomidou.mybatisplus.core.metadata.IPage<vip.angryant.project.system.entity .SysUser>
     */
    @Override
    public IPage<SysOpenApiLog> selectSysOpenApiLogPage(Page<SysOpenApiLog> page, QueryWrapper<SysOpenApiLog> queryWrapper) {
        queryWrapper.eq("a.del_flag","0");
        return baseMapper.selectSysOpenApiLogListByWrapper(page,queryWrapper);
    }

    /**
     * 新增开放接口调用日志
     *
     * @param sysOpenApiLog 开放接口调用日志
     * @return 结果
     */
    @Override
    public boolean saveSysOpenApiLog(SysOpenApiLog sysOpenApiLog) {
        boolean  ret = SqlHelper.retBool(baseMapper.insert(sysOpenApiLog));
        return ret;
    }

    /**
     * 修改开放接口调用日志
     *
     * @param sysOpenApiLog 开放接口调用日志
     * @return 结果
     */
    @Override
    public boolean updateSysOpenApiLog(SysOpenApiLog sysOpenApiLog) {
        boolean ret = SqlHelper.retBool(baseMapper.updateById(sysOpenApiLog));
        return ret;
    }


    /**
     * 物理批量删除开放接口调用日志
     *
     * @param ids 需要删除的开放接口调用日志ID
     * @return 结果
     */
    @Override
    public int deletePhysicsSysOpenApiLogByIds(String[] ids) {
        return baseMapper.deletePhysicsSysOpenApiLogByIds(ids);
    }

    /**
     * 物理删除开放接口调用日志信息
     *
     * @param id 开放接口调用日志ID
     * @return 结果
     */
    @Override
    public int deletePhysicsSysOpenApiLogById(String id) {
        return baseMapper.deletePhysicsSysOpenApiLogById(id);
    }

}
