package vip.angryant.framework.mybatisplus.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 排序，排序字段必须自增长，升序
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月15日 21:56:00
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Sort {

    /**字段列表逗号隔开，表示相同字段间排序*/
    String columns() default "";
}
