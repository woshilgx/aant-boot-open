package vip.angryant.project.quartz.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.mybatisplus.annotation.Between;
import vip.angryant.framework.mybatisplus.annotation.Eq;
import vip.angryant.framework.mybatisplus.annotation.Like;
import vip.angryant.framework.web.entity .BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 定时任务调度日志表 sys_job_log
 *
  * @author lgx

 * @date 2020-04-30
 */
@Data
public class SysJobLog implements Serializable {
    private static final long serialVersionUID = 1L;

    /** ID */
    @Excel(name = "日志序号")
    @TableId(type = IdType.ASSIGN_UUID)
    private String jobLogId;

    /** 任务名称 */
    @Excel(name = "任务名称")
    @Like
    private String jobName;

    /** 任务组名 */
    @Excel(name = "任务组名")
    @Eq
    private String jobGroup;

    /** 调用目标字符串 */
    @Excel(name = "调用目标字符串")
    private String invokeTarget;

    /** 日志信息 */
    @Excel(name = "日志信息")
    private String jobMessage;

    /** 执行状态（0正常 1失败） */
    @Excel(name = "执行状态", readConverterExp = "0=正常,1=失败")
    @Eq
    private String status;

    /** 异常信息 */
    @Excel(name = "异常信息")
    private String exceptionInfo;

    /** 创建时间 */
    @Excel(name = "创建时间")
    private Date createTime;

    /** 开始时间 */
    @TableField(exist = false)
    private Date startTime;

    /** 停止时间 */
    @TableField(exist = false)
    private Date stopTime;

    @TableField(exist = false)
    @Between(propName = "create_time")
    private List<String> createBetween;

    /// xhq 租户 20240325如果是多租户模式 那么这个值设置为租户编码，启动的时候遍历所有租户表，然后初始化这个值，租户变化（添加或者删除的时候相应修改）
    private String tenant;

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("jobLogId", getJobLogId())
            .append("jobName", getJobName())
            .append("jobGroup", getJobGroup())
            .append("jobMessage", getJobMessage())
            .append("status", getStatus())
            .append("exceptionInfo", getExceptionInfo())
            .append("startTime", getStartTime())
            .append("stopTime", getStopTime())
            .toString();
    }
}
