package vip.angryant.project.demo.resume.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import vip.angryant.framework.service.impl.BaseServiceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;


import vip.angryant.project.demo.resume.mapper.DemoResumeMapper;
import vip.angryant.project.demo.resume.entity .DemoResume;
import vip.angryant.project.demo.resume.service.IDemoResumeService;


/**
 * 个人简历管理Service业务层处理
 *
 * @author lgx
 * @date 2025-09-17
 */
@Service
public class DemoResumeServiceImpl extends BaseServiceImpl<DemoResumeMapper, DemoResume> implements IDemoResumeService {


    /**
     * 分页查询，不集成基类，满足自定义复杂的业务多表组合查询
     * @param page     分页数据
     * @param queryWrapper  查询条件
     * @return com.baomidou.mybatisplus.core.metadata.IPage<vip.angryant.project.system.entity .SysUser>
     */
    @Override
    public IPage<DemoResume> selectDemoResumePage(Page<DemoResume> page, QueryWrapper<DemoResume> queryWrapper) {
        queryWrapper.eq("a.del_flag","0");
        return baseMapper.selectDemoResumeListByWrapper(page,queryWrapper);
    }

    /**
     * 新增个人简历管理
     *
     * @param demoResume 个人简历管理
     * @return 结果
     */
    @Override
    public boolean saveDemoResume(DemoResume demoResume) {
        boolean  ret = SqlHelper.retBool(baseMapper.insert(demoResume));
        return ret;
    }

    /**
     * 修改个人简历管理
     *
     * @param demoResume 个人简历管理
     * @return 结果
     */
    @Override
    public boolean updateDemoResume(DemoResume demoResume) {
        boolean ret = SqlHelper.retBool(baseMapper.updateById(demoResume));
        return ret;
    }


    /**
     * 物理批量删除个人简历管理
     *
     * @param ids 需要删除的个人简历管理ID
     * @return 结果
     */
    @Override
    public int deletePhysicsDemoResumeByIds(String[] ids) {
        return baseMapper.deletePhysicsDemoResumeByIds(ids);
    }

    /**
     * 物理删除个人简历管理信息
     *
     * @param id 个人简历管理ID
     * @return 结果
     */
    @Override
    public int deletePhysicsDemoResumeById(String id) {
        return baseMapper.deletePhysicsDemoResumeById(id);
    }

}
