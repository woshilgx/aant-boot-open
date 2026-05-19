package vip.angryant.framework.aspectj.lang.annotation;

import java.lang.annotation.*;

/**
 * 自定义多数据源切换注解
 * 
  * @author xhq

 * @date 2023-7-7
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface AngryantDataSource
{
    /**
     * 切换数据源名称
     */
    String value() default "master";
}
