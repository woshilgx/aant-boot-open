package vip.angryant.framework.redis;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年08月30日 14:25:00
 */
@FunctionalInterface
public interface RedisListComparable<T,V> {
    boolean compare(T t1, V t2);
}
