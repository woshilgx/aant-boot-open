package vip.angryant.project.demo.components.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import vip.angryant.framework.mybatisplus.annotation.Between;
import vip.angryant.framework.web.entity.BaseEntity;

import java.util.List;

/**
 * 个人简历管理对象 demo_resume
 *
 * @author lgx
 * @date 2025-09-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DemoComponents extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * propName属性对应数据库表字段名称
     * propName = "date_time_range" 假设A表中有date_time_range字段
     */
    @Between(propName = "date_time_range")
    private List<String> dateTimeRangeBetween;
}
