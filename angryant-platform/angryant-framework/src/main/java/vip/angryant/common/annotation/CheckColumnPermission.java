package vip.angryant.common.annotation;

import vip.angryant.common.columnhandler.DefaultColumnFillHandler;
import vip.angryant.common.utils.IColumnPermissionFilllHandler;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/***
 * 用于检查数据读权限 字段过滤注解
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface CheckColumnPermission {

    String tableName();

    String columnName();

    int sort() default 0;

    Class<? extends IColumnPermissionFilllHandler> fillHandler() default DefaultColumnFillHandler.class;

    // 有读取权限的时候也必须验证 有时候开启了全局验证可能不管是否有读取权限都需要脱敏的情况，如果是true 就会调用doFill
    boolean mustDoFill() default false;

}
