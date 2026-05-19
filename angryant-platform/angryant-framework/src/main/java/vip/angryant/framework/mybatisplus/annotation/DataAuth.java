package vip.angryant.framework.mybatisplus.annotation;

import java.lang.annotation.*;

@Documented
@Target(value = {ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface DataAuth {
    /**
     * 追加sql的方法名
     *
     * @return
     */

    public String method() default "whereSql" ;

    /**
     * 表别名
     *
     * @return
     */

    public String tableAlias() default "";

}
