package vip.angryant.project.quartz.utils;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import vip.angryant.project.quartz.entity.SysJob;

/**
 * 定时任务处理（禁止并发执行）
 * 
 * @author lgx
 * @date 2020-04-30
 *
 */
@DisallowConcurrentExecution
public class QuartzDisallowConcurrentExecution extends AbstractQuartzJob
{
    @Override
    protected void doExecute(JobExecutionContext context, SysJob sysJob) throws Exception
    {
        JobInvokeUtil.invokeMethod(sysJob);
    }
}
