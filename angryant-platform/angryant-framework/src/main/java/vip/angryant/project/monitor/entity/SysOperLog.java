package vip.angryant.project.monitor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.aspectj.lang.annotation.Excel.ColumnType;
import vip.angryant.framework.mybatisplus.annotation.Between;
import vip.angryant.framework.mybatisplus.annotation.Eq;
import vip.angryant.framework.mybatisplus.annotation.In;
import vip.angryant.framework.mybatisplus.annotation.Like;
import vip.angryant.framework.web.entity.BaseEntity;

import java.util.Date;
import java.util.List;

/**
 * 操作日志记录表 oper_log
 *
 * @author lgx
 * @date 2020-04-30
 */
@Data
@TableName("sys_oper_log")
public class SysOperLog  {

    private static final long serialVersionUID = 1L;

    /**
     * 日志主键
     */
    @TableId(type = IdType.ASSIGN_UUID)
    private String operId;

    /**
     * 操作模块
     */
    @Excel(name = "操作模块")
    @Like
    private String title;

    @Eq
    private String operGroup;

    @Eq
    private String businessId;


    /**
     * 业务类型（0其它 1新增 2修改 3删除）
     */
    @Excel(name = "业务类型", readConverterExp = "0=其它,1=新增,2=修改,3=删除,4=授权,5=导出,6=导入,7=强退,8=生成代码,9=清空数据")
    @Eq
    private Integer businessType;

    /**
     * 业务类型数组（非数据库字段）
     */
    @TableField(exist = false)
    @In(propName = "business_type")
    private Integer[] businessTypes;

    /**
     * 请求方法
     */
    @Excel(name = "请求方法")
    @Eq
    private String method;

    /**
     * 请求方式
     */
    @Excel(name = "请求方式")
    @Eq
    private String requestMethod;

    /**
     * 操作类别（0其它 1后台用户 2手机端用户）
     */
    @Excel(name = "操作类别", readConverterExp = "0=其它,1=后台用户,2=手机端用户")
    @Eq
    private Integer operatorType;

    /**
     * 操作人员
     */
    @Excel(name = "操作人员")
    @Like
    private String operName;

    /**
     * 部门名称
     */
    @Excel(name = "部门名称")
    @Like
    private String deptName;

    /**
     * 请求url
     */
    @Excel(name = "请求地址")
    private String operUrl;

    /**
     * 操作地址
     */
    @Excel(name = "操作地址")
    @Like
    private String operIp;

    /**
     * 操作地点
     */
    @Excel(name = "操作地点")
    private String operLocation;

    /**
     * 请求参数
     */
    @Excel(name = "请求参数")
    @Like
    private String operParam;

    /**
     * 返回参数
     */
    @Excel(name = "返回参数")
    @Like
    private String jsonResult;

    /**
     * 操作状态（0正常 1异常）
     */
    @Excel(name = "状态", readConverterExp = "0=正常,1=异常")
    @Eq
    private Integer status;

    /**
     * 错误消息
     */
    @Excel(name = "错误消息")
    @Like
    private String errorMsg;

    /**
     * 操作时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "操作时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date operTime;

    /**
     * 客户端类型: pc=PC端,mobile=移动端
     */
    @Excel(name = "客户端类型", readConverterExp = "pc=PC端,mobile=移动端")
    private String clientType;

    @TableField(exist = false)
    @Between(propName = "oper_time")
    private List<String> operTimeBetween;

    /**
     * 搜索值
     */
    @TableField(exist = false)
    private String searchValue;
    @TableField(exist = false)
    private String beginTime;
    @TableField(exist = false)
    private String endTime;

}
