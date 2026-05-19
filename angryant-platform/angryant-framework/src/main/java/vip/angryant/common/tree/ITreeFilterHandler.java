package vip.angryant.common.tree;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年04月17日 12:40:00
 */
@FunctionalInterface
public interface ITreeFilterHandler<T> {
    boolean filter(T t);
}
