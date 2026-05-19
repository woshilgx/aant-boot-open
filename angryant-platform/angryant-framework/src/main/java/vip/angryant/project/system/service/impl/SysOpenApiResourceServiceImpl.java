package vip.angryant.project.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import vip.angryant.framework.service.impl.BaseServiceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;


import vip.angryant.project.system.mapper.SysOpenApiResourceMapper;
import vip.angryant.project.system.entity .SysOpenApiResource;
import vip.angryant.project.system.service.ISysOpenApiResourceService;


/**
 * 开放API资源权限Service业务层处理
 *
 * @author lgx
 * @date 2026-04-02
 */
@Service
public class SysOpenApiResourceServiceImpl extends BaseServiceImpl<SysOpenApiResourceMapper, SysOpenApiResource> implements ISysOpenApiResourceService {


    /**
     * 分页查询，不集成基类，满足自定义复杂的业务多表组合查询
     * @param page     分页数据
     * @param queryWrapper  查询条件
     * @return com.baomidou.mybatisplus.core.metadata.IPage<vip.angryant.project.system.entity .SysUser>
     */
    @Override
    public IPage<SysOpenApiResource> selectSysOpenApiResourcePage(Page<SysOpenApiResource> page, QueryWrapper<SysOpenApiResource> queryWrapper) {
        queryWrapper.eq("a.del_flag","0");
        return baseMapper.selectSysOpenApiResourceListByWrapper(page,queryWrapper);
    }

    /**
     * 新增开放API资源权限
     *
     * @param sysOpenApiResource 开放API资源权限
     * @return 结果
     */
    @Override
    public boolean saveSysOpenApiResource(SysOpenApiResource sysOpenApiResource) {
        boolean  ret = SqlHelper.retBool(baseMapper.insert(sysOpenApiResource));
        return ret;
    }

    /**
     * 修改开放API资源权限
     *
     * @param sysOpenApiResource 开放API资源权限
     * @return 结果
     */
    @Override
    public boolean updateSysOpenApiResource(SysOpenApiResource sysOpenApiResource) {
        boolean ret = SqlHelper.retBool(baseMapper.updateById(sysOpenApiResource));
        return ret;
    }


    /**
     * 物理批量删除开放API资源权限
     *
     * @param ids 需要删除的开放API资源权限ID
     * @return 结果
     */
    @Override
    public int deletePhysicsSysOpenApiResourceByIds(String[] ids) {
        return baseMapper.deletePhysicsSysOpenApiResourceByIds(ids);
    }

    /**
     * 物理删除开放API资源权限信息
     *
     * @param id 开放API资源权限ID
     * @return 结果
     */
    @Override
    public int deletePhysicsSysOpenApiResourceById(String id) {
        return baseMapper.deletePhysicsSysOpenApiResourceById(id);
    }

}
