package vip.angryant.project.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import vip.angryant.framework.service.impl.BaseServiceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;


import vip.angryant.project.system.mapper.SysOpenAppMapper;
import vip.angryant.project.system.entity .SysOpenApp;
import vip.angryant.project.system.service.ISysOpenAppService;


/**
 * 第三方开放应用Service业务层处理
 *
 * @author lgx
 * @date 2026-04-02
 */
@Service
public class SysOpenAppServiceImpl extends BaseServiceImpl<SysOpenAppMapper, SysOpenApp> implements ISysOpenAppService {


    /**
     * 分页查询，不集成基类，满足自定义复杂的业务多表组合查询
     * @param page     分页数据
     * @param queryWrapper  查询条件
     * @return com.baomidou.mybatisplus.core.metadata.IPage<vip.angryant.project.system.entity .SysUser>
     */
    @Override
    public IPage<SysOpenApp> selectSysOpenAppPage(Page<SysOpenApp> page, QueryWrapper<SysOpenApp> queryWrapper) {
        queryWrapper.eq("a.del_flag","0");
        return baseMapper.selectSysOpenAppListByWrapper(page,queryWrapper);
    }

    /**
     * 新增第三方开放应用
     *
     * @param sysOpenApp 第三方开放应用
     * @return 结果
     */
    @Override
    public boolean saveSysOpenApp(SysOpenApp sysOpenApp) {
        boolean  ret = SqlHelper.retBool(baseMapper.insert(sysOpenApp));
        return ret;
    }

    /**
     * 修改第三方开放应用
     *
     * @param sysOpenApp 第三方开放应用
     * @return 结果
     */
    @Override
    public boolean updateSysOpenApp(SysOpenApp sysOpenApp) {
        boolean ret = SqlHelper.retBool(baseMapper.updateById(sysOpenApp));
        return ret;
    }


    /**
     * 物理批量删除第三方开放应用
     *
     * @param ids 需要删除的第三方开放应用ID
     * @return 结果
     */
    @Override
    public int deletePhysicsSysOpenAppByIds(String[] ids) {
        return baseMapper.deletePhysicsSysOpenAppByIds(ids);
    }

    /**
     * 物理删除第三方开放应用信息
     *
     * @param id 第三方开放应用ID
     * @return 结果
     */
    @Override
    public int deletePhysicsSysOpenAppById(String id) {
        return baseMapper.deletePhysicsSysOpenAppById(id);
    }

}
