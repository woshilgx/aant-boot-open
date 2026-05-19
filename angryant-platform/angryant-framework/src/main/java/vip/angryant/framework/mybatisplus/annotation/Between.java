package vip.angryant.framework.mybatisplus.annotation;

import vip.angryant.framework.mybatisplus.BetweenType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年08月08日 22:37:00
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Query
public @interface Between {
    String propName() default "";
    String logic() default "and";

    BetweenType type() default BetweenType.DATE;


    // 是否后面的日期加一天，覆盖这样一个场景 比如选中的时间范围是1号-2号 ，那么可能是实际上用户实际需求是到1号 到 2号的23时59分59秒，所以这里加一天 xhq 20240124
    boolean add1Date() default false;
}
