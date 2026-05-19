package vip.angryant.framework.aspectj.lang.annotation;

import java.lang.annotation.*;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年08月28日 18:10:00
 */
@Target({ ElementType.PARAMETER, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RedisLock {

    public String value();
    public int timeOut() default 3000;

}
