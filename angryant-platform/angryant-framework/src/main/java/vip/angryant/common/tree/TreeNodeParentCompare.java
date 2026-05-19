package vip.angryant.common.tree;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年09月23日 13:17:00
 */
@FunctionalInterface
public interface TreeNodeParentCompare<T> {
    boolean isParent(T paren,T child);
}
