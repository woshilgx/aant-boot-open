package vip.angryant.framework.mybatisplus.annotation;

import vip.angryant.framework.mybatisplus.fillhandler.DefaultFillHandler;
import vip.angryant.framework.mybatisplus.fillhandler.IFillHandler;
import vip.angryant.framework.web.entity.BaseEntity;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 新增数据的时候关联填充数据 比如 学生表有个字段parentName(家长名称)，当更新家长的时候 希望也更新学生的parentName字段
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月11日 15:53:00
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface FillBy {
    /**
     * 主表的entity class
     */
    Class<? extends BaseEntity> table();

    /**
     * 主表的字段名称
     */
    String columnName();

    /**
     * 子表的外键
     */
    String foreignKey();

    /**
     * 新增插入的时候填充
     */
    boolean insert() default true;

    /**
     * 更新的时候填充
     **/
    boolean update() default true;

    /**
     * debug日志等级的时候输出sql语句
     **/
    boolean showSql() default true;

    /**
     * 填充参数字段
     */
    String fillParams() default "";

    /**
     * 填充处理器
     */
    Class<? extends IFillHandler> fillHandler() default DefaultFillHandler.class;
}
