package vip.angryant.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 *  匿名访问，标记在请求方法上即可实现无需登录可以访问方法
 * <br/>Author: lgx
 * <br/>date: 2022-01-02
 * <br/>Version: 1.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AnonymousAccess {
    boolean tenant() default true;

    String tenantCode() default "";

    // 只限制内网访问
    boolean local() default false;
}
