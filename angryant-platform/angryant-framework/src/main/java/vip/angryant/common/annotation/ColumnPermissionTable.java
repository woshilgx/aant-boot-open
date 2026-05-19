package vip.angryant.common.annotation;

import com.alibaba.fastjson.annotation.JSONType;
import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@JSONType
@Inherited
public @interface ColumnPermissionTable {
    int sort() default 0;

    @AliasFor(
            annotation = JSONType.class
    )
    Class<?> serializer() default Void.class;
}
