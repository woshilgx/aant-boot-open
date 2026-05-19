package vip.angryant.project.quartz.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.angryant.common.constant.ScheduleConstants;
import vip.angryant.common.exception.job.TaskException;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.aspectj.lang.annotation.AngryantDataSource;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;
import vip.angryant.framework.tenant.InitData;
import vip.angryant.project.quartz.entity.SysJob;
import vip.angryant.project.quartz.mapper.SysJobMapper;
import vip.angryant.project.quartz.service.ISysJobService;
import vip.angryant.project.quartz.utils.CronUtils;
import vip.angryant.project.quartz.utils.ScheduleUtils;

import javax.annotation.PostConstruct;
import java.util.List;

/**
 * 定时任务调度信息 服务层
 *
 * @author lgx
 * @date 2020-04-30
 */
@Service
@Slf4j
public class SysJobServiceImpl extends ServiceImpl<SysJobMapper, SysJob> implements ISysJobService {

    @Autowired
    private Scheduler scheduler;

    @Autowired
    private SysJobMapper jobMapper;


    /**
     * 项目启动时，初始化定时器 主要是防止手动修改数据库导致未同步到定时任务处理（注：不能手动修改数据库ID和任务组名，否则会导致脏数据）
     */
    @InitData(tenant = false)
    public void init() throws SchedulerException, TaskException {
        scheduler.clear();

        Boolean flag = PropertiesUtil.get("angryant.tenant.open", Boolean.class, false);
        if (flag) {
            DynamicDataSourceContextHolder.setDataSourceType("master");
            try {
                List<SysJob> jobList = jobMapper.selectJobAllTenant();
                for (SysJob job : jobList) {
                    ScheduleUtils.createScheduleJob(scheduler, job);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }finally {
                DynamicDataSourceContextHolder.clearDataSourceType();
            }

        } else {
            List<SysJob> jobList = jobMapper.selectJobAll();
            for (SysJob job : jobList) {
                job.setTenant("");
                ScheduleUtils.createScheduleJob(scheduler, job);
            }
        }
    }

    /**
     * 获取quartz调度器的计划任务列表
     *
     * @param job 调度信息
     * @return
     */
    @Override
    @AngryantDataSource
    public List<SysJob> selectJobList(SysJob job) {
        Boolean tenant = PropertiesUtil.get("angryant.tenant.open", Boolean.class, false);
        if (tenant) {
            return jobMapper.selectJobListTenant(job);
        } else {
            return jobMapper.selectJobList(job);
        }
    }

    /**
     * 通过调度任务ID查询调度信息
     *
     * @param jobId 调度任务ID
     * @return 调度任务对象信息
     */
    @Override
    @AngryantDataSource
    public SysJob selectJobById(String jobId) {
        Boolean tenant = PropertiesUtil.get("angryant.tenant.open", Boolean.class, false);
        if (tenant) {
            return jobMapper.selectJobByIdTenant(jobId);
        } else {
            return jobMapper.selectJobById(jobId);
        }
    }

    /**
     * 暂停任务
     *
     * @param job 调度信息
     */
    @Override
    @Transactional
    @AngryantDataSource
    public int pauseJob(SysJob job) throws SchedulerException {
        String jobId = job.getJobId();

        String jobGroup = job.getJobGroup();
        job.setStatus(ScheduleConstants.Status.PAUSE.getValue());
        int rows = jobMapper.updateJob(job);
        if (rows > 0) {

            scheduler.pauseJob(ScheduleUtils.getJobKey(jobId, jobGroup));
        }
        return rows;
    }


    /**
     * 恢复任务
     *
     * @param job 调度信息
     */
    @Override
    @Transactional
    @AngryantDataSource
    public int resumeJob(SysJob job) throws SchedulerException {
        String jobId = job.getJobId();
        String jobGroup = job.getJobGroup();
        job.setStatus(ScheduleConstants.Status.NORMAL.getValue());
        int rows = jobMapper.updateJob(job);
        if (rows > 0) {

            scheduler.resumeJob(ScheduleUtils.getJobKey(jobId, jobGroup));
        }
        return rows;
    }

    /**
     * 删除任务后，所对应的trigger也将被删除
     *
     * @param job 调度信息
     */
    @Override
    @Transactional
    @AngryantDataSource
    public int deleteJob(SysJob job) throws SchedulerException {
        String jobId = job.getJobId();
        String jobGroup = job.getJobGroup();
        int rows = jobMapper.deleteJobById(jobId);
        if (rows > 0) {
            scheduler.deleteJob(ScheduleUtils.getJobKey(jobId, jobGroup));
        }
        return rows;
    }

    /**
     * 批量删除调度信息
     *
     * @param jobIds 需要删除的任务ID
     * @return 结果
     */
    @Override
    @Transactional
    @AngryantDataSource
    public void deleteJobByIds(String[] jobIds) throws SchedulerException {
        for (String jobId : jobIds) {
            SysJob job = jobMapper.selectJobById(jobId);
            deleteJob(job);
        }
    }

    /**
     * 任务调度状态修改
     *
     * @param job 调度信息
     */
    @Override
    @Transactional
    @AngryantDataSource
    public int changeStatus(SysJob job) throws SchedulerException {
        int rows = 0;
        String status = job.getStatus();
        if (ScheduleConstants.Status.NORMAL.getValue().equals(status)) {
            rows = resumeJob(job);
        } else if (ScheduleConstants.Status.PAUSE.getValue().equals(status)) {
            rows = pauseJob(job);
        }
        return rows;
    }

    /**
     * 立即运行任务
     *
     * @param job 调度信息
     */
    @Override
    @Transactional
    @AngryantDataSource
    public void run(SysJob job) throws SchedulerException {
        String jobId = job.getJobId();

        String jobGroup = job.getJobGroup();
        SysJob properties = selectJobById(job.getJobId());
        // 参数
        JobDataMap dataMap = new JobDataMap();
        dataMap.put(ScheduleConstants.TASK_PROPERTIES, properties);
        if (scheduler.checkExists(ScheduleUtils.getJobKey(jobId, jobGroup))) {
            System.out.println("存在任务");
        }


        scheduler.triggerJob(ScheduleUtils.getJobKey(jobId, jobGroup), dataMap);
    }

    /**
     * 新增任务
     *
     * @param job 调度信息 调度信息
     */
    @Override
    @Transactional
    @AngryantDataSource
    public int insertJob(SysJob job) throws SchedulerException, TaskException {
        Boolean tenant = PropertiesUtil.get("angryant.tenant.open", Boolean.class, false);
        job.setStatus(ScheduleConstants.Status.PAUSE.getValue());
        if (StringUtils.isBlank(job.getJobId())) {
            job.setJobId(IdUtils.fastSimpleUUID());
        }

        if (tenant) {
            int rows = jobMapper.insertJobTenant(job);
            if (rows > 0) {

                ScheduleUtils.createScheduleJob(scheduler, job);
            }
            return rows;
        } else {
            int rows = jobMapper.insertJob(job);
            if (rows > 0) {

                ScheduleUtils.createScheduleJob(scheduler, job);
            }
            return rows;
        }
    }

    @Override
    @Transactional
    @AngryantDataSource
    public int saveJob(SysJob job) throws SchedulerException, TaskException {
        int rows = this.updateJob(job);
        if (rows <= 0) {
            rows = this.insertJob(job);
        }
        return rows;
    }

    /**
     * 更新任务的时间表达式
     *
     * @param job 调度信息
     */
    @Override
    @Transactional
    @AngryantDataSource
    public int updateJob(SysJob job) throws SchedulerException, TaskException {
        SysJob properties = selectJobById(job.getJobId());
        int rows = jobMapper.updateJob(job);
        if (rows > 0) {
            updateSchedulerJob(job, properties.getJobGroup());
        }
        return rows;
    }

    /**
     * 更新任务
     *
     * @param job      任务对象
     * @param jobGroup 任务组名
     */
    @AngryantDataSource
    public void updateSchedulerJob(SysJob job, String jobGroup) throws SchedulerException, TaskException {
        String jobId = job.getJobId();

        // 判断是否存在
        JobKey jobKey = ScheduleUtils.getJobKey(jobId, jobGroup);
        if (scheduler.checkExists(jobKey)) {
            // 防止创建时存在数据问题 先移除，然后在执行创建操作
            scheduler.deleteJob(jobKey);
        }
        ScheduleUtils.createScheduleJob(scheduler, job);
    }

    /**
     * 校验cron表达式是否有效
     *
     * @param cronExpression 表达式
     * @return 结果
     */
    @Override
    @AngryantDataSource
    public boolean checkCronExpressionIsValid(String cronExpression) {
        return CronUtils.isValid(cronExpression);
    }
}
