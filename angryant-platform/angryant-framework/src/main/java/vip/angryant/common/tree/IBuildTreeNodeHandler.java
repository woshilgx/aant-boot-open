package vip.angryant.common.tree;

import java.util.List;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年09月23日 13:03:00
 */
@FunctionalInterface
public interface IBuildTreeNodeHandler<T> {
    ITreeNode createTreeNode(T t);


}
