package vip.angryant.project.demo.resume.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.aspectj.lang.annotation.ExcelImportConfig;
import vip.angryant.framework.mybatisplus.annotation.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;

import vip.angryant.framework.web.entity.BaseEntity;
import java.util.Date;

/**
 * 个人简历管理对象 demo_resume
 *
 * @author lgx
 * @date 2025-09-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("demo_resume")
@ExcelImportConfig
public class DemoResume extends BaseEntity{
private static final long serialVersionUID = 1L;

    /** 唯一标识 */
    @Size(max = 36, message = "唯一标识 长度不能超过36")
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /** 头像 */
    @Excel(name = "头像")
    @Size(max = 100, message = "头像 长度不能超过100")
    private String profilePhoto;

    /** 姓名 */
    @Excel(name = "姓名")
    @Size(max = 64, message = "姓名 长度不能超过64")
    @Like
    private String name;

    /** 性别 */
    @Excel(name = "性别")
    @Size(max = 64, message = "性别 长度不能超过64")
    @Eq
    private String sex;

    /** 民族 */
    @Excel(name = "民族")
    @Size(max = 10, message = "民族 长度不能超过10")
    private String nation;

    /** 现在区域 */
    @Excel(name = "现在区域")
    @Size(max = 64, message = "现在区域 长度不能超过64")
    private String addressCode;

    /** 详细地址 */
    @Excel(name = "详细地址")
    @Size(max = 64, message = "详细地址 长度不能超过64")
    private String detailAddress;

    /** 所在位置 */
    @Excel(name = "所在位置")
    @Size(max = 255, message = "所在位置 长度不能超过255")
    private String mapPoint;

    /** 期待薪水 */
    @Excel(name = "期待薪水")
    private Double salary;

    /** 技能 */
    @Excel(name = "技能")
    @Size(max = 200, message = "技能 长度不能超过200")
    private String skill;

    /** 个人简介 */
    @Excel(name = "个人简介")
    private String synopsis;

    /** 作品 */
    @Excel(name = "作品")
    @Size(max = 2000, message = "作品 长度不能超过2000")
    private String production;

    /** 离职时间 */
    @Excel(name = "离职时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date leaveTime;

    @TableField(exist = false)
    @Between(propName = "leave_time")
    private List<String> leaveTimeBetween;


}
