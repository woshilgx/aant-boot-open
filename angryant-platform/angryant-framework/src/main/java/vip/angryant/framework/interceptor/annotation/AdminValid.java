package vip.angryant.framework.interceptor.annotation;

import java.lang.annotation.*;

/**
 * 超级管理员验证码
 *
  * @author xhq

 * @date 2024-01-30
 *
 */
@Inherited
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AdminValid
{
    // 业务编号
    String busCode();

    String msgTem();
}
