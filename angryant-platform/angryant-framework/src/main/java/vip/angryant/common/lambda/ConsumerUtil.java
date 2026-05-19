package vip.angryant.common.lambda;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年04月05日 19:34:00
 */
@FunctionalInterface
public interface ConsumerUtil<T> {
    void apply(T t) throws Exception;
}
