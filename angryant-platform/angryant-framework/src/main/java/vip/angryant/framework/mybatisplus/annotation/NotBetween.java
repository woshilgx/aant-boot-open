package vip.angryant.framework.mybatisplus.annotation;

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
public @interface NotBetween {
    String propName() default "";
    String logic() default "and";
}
