package vip.angryant.project.demo.resume.mapper;


import org.springframework.stereotype.Repository;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import vip.angryant.framework.aspectj.lang.annotation.CrudDataScope;
import vip.angryant.project.demo.resume.entity .DemoResume;

/**
 * 个人简历管理Mapper接口
 *
 * @author lgx
 * @date 2025-09-17
 */
@Repository
@CrudDataScope(permTabel="demo_resume")
public interface DemoResumeMapper extends BaseMapper<DemoResume> {


    /**
     * 结合mybatis-plus 做查询，主要用于拼接left join
     */
    IPage<DemoResume> selectDemoResumeListByWrapper(Page<DemoResume> page, @Param(Constants.WRAPPER) QueryWrapper<DemoResume> queryWrapper);

    /**
     * 物理删除个人简历管理
     *
     * @param id 个人简历管理ID
     * @return 结果
     */
    int deletePhysicsDemoResumeById(String id);

    /**
     * 物理批量删除个人简历管理
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deletePhysicsDemoResumeByIds(String[] ids);
}
