package vip.angryant.framework.aspectj.lang.annotation;


import java.lang.annotation.*;

/**
 * @author  xhq
 * @date 2024-04-12
 */
@Inherited
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AngryantApi {

    boolean sign()  default true;

    /**
     * 是否对请求数据解密
     * @return
     */
    boolean decrypted() default true;

    /**
     * 返回数据是否要加密
     * @return
     */
    boolean encrypt() default false;
}
