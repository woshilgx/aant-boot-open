package vip.angryant.framework.mybatisplus.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 比较  结合前端组件 <aa-search-number v-model="queryParams.jiesuanTotal" @keyup.enter.native="handleQuery" ></aa-search-number>
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年12月27日 22:29:00
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Query
public @interface Compare {
    String propName() default "";
    String logic() default "and";
}
