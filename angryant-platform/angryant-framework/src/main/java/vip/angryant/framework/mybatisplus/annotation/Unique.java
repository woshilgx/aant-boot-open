package vip.angryant.framework.mybatisplus.annotation;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 实体类备注唯一字段
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月09日 20:42:00
 */

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface Unique {
    // 唯一的字段
    String[] columns() default {};
    // 不唯一的时候提示信息
    String[] messages() default {};

    // 条件
    String condition() default "";

    Class<? extends BaseMapper> mapperClass();

    boolean showSql() default true;

    // 新增的时候判断
    boolean insert() default true;
    // 更新的时候判断
    boolean update() default true;
}
