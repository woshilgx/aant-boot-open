package vip.angryant.framework.aspectj.lang.annotation;

import java.lang.annotation.*;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO 用于mapper  比如 sys:user
 * @createTime 2021年07月05日 09:50:00
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CrudDataScope {
    /**
     * 已过时
     * 模块名称 比如 sys:user，<br>
     * 举例：系统用户模块 module 为 sys:user
     * 只能删除自己创建数据配置权限：sys:user:delete:5
     * 只能更新自己创建数据配置权限：sys:user:update:5
     * 只能查询自己创建数据配置权限：sys:user:view:5
     *
     * @author xhq
     * @date 2021-07-05 9:51
     **/
    @Deprecated
    String module() default "";

    /**
     * 已过时，请推荐使用methodName
     * <br/>author: lgx
     * <br/>date: 2022-02-07
     */
    @Deprecated
    String moduleName() default "";

    /**
     * 数据过滤的主表名称
     * <br/>author: lgx
     * <br/>date: 2022-02-07
     */
    String permTabel() default "";
    /**
     * 数据过滤方法名称
     * <br/>author: lgx
     * <br/>date: 2022-02-07
     */
//    String methodName() default "selectPage";

    boolean isFilter() default true;

    /**
     * 查询主表别名
     * <br/>author: lgx
     * <br/>date: 2022-02-07
     */
    @Deprecated
    String tableAlias() default "";
}
