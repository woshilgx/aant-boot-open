package vip.angryant.framework.tenant;

import java.lang.annotation.*;

@Target({ ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface InitData {

    int sort() default 0;
    boolean tenant() default true;
}
