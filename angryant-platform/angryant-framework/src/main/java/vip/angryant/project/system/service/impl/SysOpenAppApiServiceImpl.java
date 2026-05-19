package vip.angryant.project.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import vip.angryant.framework.service.impl.BaseServiceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;


import vip.angryant.project.system.mapper.SysOpenAppApiMapper;
import vip.angryant.project.system.entity .SysOpenAppApi;
import vip.angryant.project.system.service.ISysOpenAppApiService;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 开放应用API权限关联Service业务层处理
 *
 * @author lgx
 * @date 2026-04-02
 */
@Service
public class SysOpenAppApiServiceImpl extends BaseServiceImpl<SysOpenAppApiMapper, SysOpenAppApi> implements ISysOpenAppApiService {


    /**
     * 分页查询，不集成基类，满足自定义复杂的业务多表组合查询
     * @param page     分页数据
     * @param queryWrapper  查询条件
     * @return com.baomidou.mybatisplus.core.metadata.IPacdge<vip.angryant.project.system.entity .SysUser>
     */
    @Override
    public IPage<SysOpenAppApi> selectSysOpenAppApiPage(Page<SysOpenAppApi> page, QueryWrapper<SysOpenAppApi> queryWrapper) {
        queryWrapper.eq("a.del_flag","0");
        return baseMapper.selectSysOpenAppApiListByWrapper(page,queryWrapper);
    }

    /**
     * 新增开放应用API权限关联
     *
     * @param sysOpenAppApi 开放应用API权限关联
     * @return 结果
     */
    @Override
    public boolean saveSysOpenAppApi(SysOpenAppApi sysOpenAppApi) {
        boolean  ret = SqlHelper.retBool(baseMapper.insert(sysOpenAppApi));
        return ret;
    }

    /**
     * 修改开放应用API权限关联
     *
     * @param sysOpenAppApi 开放应用API权限关联
     * @return 结果
     */
    @Override
    public boolean updateSysOpenAppApi(SysOpenAppApi sysOpenAppApi) {
        boolean ret = SqlHelper.retBool(baseMapper.updateById(sysOpenAppApi));
        return ret;
    }


    /**
     * 物理批量删除开放应用API权限关联
     *
     * @param ids 需要删除的开放应用API权限关联ID
     * @return 结果
     */
    @Override
    public int deletePhysicsSysOpenAppApiByIds(String[] ids) {
        return baseMapper.deletePhysicsSysOpenAppApiByIds(ids);
    }

    /**
     * 物理删除开放应用API权限关联信息
     *
     * @param id 开放应用API权限关联ID
     * @return 结果
     */
    @Override
    public int deletePhysicsSysOpenAppApiById(String id) {
        return baseMapper.deletePhysicsSysOpenAppApiById(id);
    }

    /**
     * 根据应用ID查询已授权的资源ID列表
     *
     * @param appId 应用ID
     * @return 资源ID列表
     */
    @Override
    public List<String> listResourceIdsByAppId(String appId) {
        List<SysOpenAppApi> list = this.list(
                new QueryWrapper<SysOpenAppApi>().eq("app_id", appId)
        );
        return list.stream().map(SysOpenAppApi::getResourceId).collect(Collectors.toList());
    }

    /**
     * 批量分配API资源权限给应用
     * 先删除该应用旧的授权，再批量新增
     *
     * @param appId 应用ID
     * @param resourceIds 资源ID列表
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignResources(String appId, List<String> resourceIds) {
        // 删除该应用旧的授权
        this.remove(new QueryWrapper<SysOpenAppApi>().eq("app_id", appId));

        // 批量新增授权
        if (resourceIds != null && !resourceIds.isEmpty()) {
            List<SysOpenAppApi> appApiList = new ArrayList<>();
            for (String resourceId : resourceIds) {
                SysOpenAppApi appApi = new SysOpenAppApi();
                appApi.setAppId(appId);
                appApi.setResourceId(resourceId);
                appApiList.add(appApi);
            }
            this.saveBatch(appApiList);
        }
    }

}
