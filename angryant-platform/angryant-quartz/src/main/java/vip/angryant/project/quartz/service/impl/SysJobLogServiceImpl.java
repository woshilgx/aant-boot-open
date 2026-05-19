package vip.angryant.project.quartz.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import vip.angryant.common.utils.IdUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.framework.aspectj.lang.annotation.AngryantDataSource;
import vip.angryant.project.quartz.entity.SysJobLog;
import vip.angryant.project.quartz.mapper.SysJobLogMapper;
import vip.angryant.project.quartz.service.ISysJobLogService;

import java.util.List;

/**
 * 定时任务调度日志信息 服务层
 *
 * @author lgx
 * @date 2020-04-30
 */
@Service
public class SysJobLogServiceImpl extends ServiceImpl<SysJobLogMapper, SysJobLog> implements ISysJobLogService {
    @Autowired
    private SysJobLogMapper jobLogMapper;

    @Override
    @AngryantDataSource
    public <E extends IPage<SysJobLog>> E page(E page, Wrapper<SysJobLog> queryWrapper) {
        return super.page(page, queryWrapper);
    }

    /**
     * 获取quartz调度器日志的计划任务
     *
     * @param jobLog 调度日志信息
     * @return 调度任务日志集合
     */
    @Override
    @AngryantDataSource
    public List<SysJobLog> selectJobLogList(SysJobLog jobLog) {
        return jobLogMapper.selectJobLogList(jobLog);
    }

    /**
     * 通过调度任务日志ID查询调度信息
     *
     * @param jobLogId 调度任务日志ID
     * @return 调度任务日志对象信息
     */
    @Override
    @AngryantDataSource
    public SysJobLog selectJobLogById(String jobLogId) {
        return jobLogMapper.selectJobLogById(jobLogId);
    }

    /**
     * 新增任务日志
     *
     * @param jobLog 调度日志信息
     */
    @Override
    @AngryantDataSource
    public void addJobLog(SysJobLog jobLog) {
        //采用mybatis plus 基类进行处理
        //baseMapper.insert(jobLog);
        jobLog.setJobLogId(IdUtils.fastSimpleUUID());
        jobLogMapper.insertJobLog(jobLog);
    }

    /**
     * 批量删除调度日志信息
     *
     * @param logIds 需要删除的数据ID
     * @return 结果
     */
    @Override
    @AngryantDataSource
    public int deleteJobLogByIds(String[] logIds) {
        return jobLogMapper.deleteJobLogByIds(logIds);
    }

    /**
     * 删除任务日志
     *
     * @param jobId 调度日志ID
     */
    @Override
    @AngryantDataSource
    public int deleteJobLogById(String jobId) {
        return jobLogMapper.deleteJobLogById(jobId);
    }

    /**
     * 清空任务日志
     */
    @Override
    @AngryantDataSource
    public void cleanJobLog() {
        jobLogMapper.cleanJobLog();
    }

}
