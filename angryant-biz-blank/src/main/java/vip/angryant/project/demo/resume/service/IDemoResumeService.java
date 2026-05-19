package vip.angryant.project.demo.resume.service;
import vip.angryant.project.demo.resume.entity .DemoResume;
import vip.angryant.framework.service.IBaseService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 个人简历管理Service接口
 *
 * @author lgx
 * @date 2025-09-17
 */
public interface IDemoResumeService extends IBaseService<DemoResume> {


    /**
     * 分页查询，不集成基类，满足自定义复杂的业务查询
     * @return 结果
     */
    IPage<DemoResume> selectDemoResumePage(Page<DemoResume> page, QueryWrapper<DemoResume> queryWrapper);

    /**
     * 新增个人简历管理
     *
     * @param demoResume 个人简历管理
     * @return 结果
     */
     boolean saveDemoResume(DemoResume demoResume);

     /**
      * 更新个人简历管理
      *
      * @param demoResume 个人简历管理
      * @return 结果
      */
     boolean updateDemoResume(DemoResume demoResume);

    /**
     * 物理批量删除个人简历管理
     *
     * @param ids 需要删除的个人简历管理ID
     * @return 结果
     */
    int deletePhysicsDemoResumeByIds(String[] ids);

    /**
     * 物理删除个人简历管理信息
     *
     * @param id 个人简历管理ID
     * @return 结果
     */
    int deletePhysicsDemoResumeById(String id);


}
