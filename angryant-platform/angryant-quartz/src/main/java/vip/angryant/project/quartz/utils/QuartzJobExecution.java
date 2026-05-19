package vip.angryant.project.quartz.utils;

import org.quartz.JobExecutionContext;
import vip.angryant.project.quartz.entity.SysJob;

/**
 * 定时任务处理（允许并发执行）
 * 
 * @author lgx
 * @date 2020-04-30
 *
 */
public class QuartzJobExecution extends AbstractQuartzJob
{
    @Override
    protected void doExecute(JobExecutionContext context, SysJob sysJob) throws Exception
    {
        JobInvokeUtil.invokeMethod(sysJob);
    }
}
