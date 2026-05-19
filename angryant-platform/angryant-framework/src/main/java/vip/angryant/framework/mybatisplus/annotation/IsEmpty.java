package vip.angryant.framework.mybatisplus.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年09月27日 16:05:00
 */

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Query
public @interface IsEmpty {
    String propName() default "";
    String logic() default "and";
}
