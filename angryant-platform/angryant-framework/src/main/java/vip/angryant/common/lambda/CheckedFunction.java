package vip.angryant.common.lambda;

/**
 *
 * lambda 包装
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年04月05日 18:57:00
 */
@FunctionalInterface
public interface CheckedFunction<T,R>{
    R apply(Object t) throws Exception;
}
