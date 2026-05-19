package vip.angryant.common.tree;

import java.util.List;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年09月22日 19:11:00
 */
public interface ITreeNode <T>{

    T getContext();
    void setContext(T context);

    ITreeNode addChild(ITreeNode node);
    ITreeNode addChildLeft(ITreeNode node);
    List<ITreeNode> getChildren();

    ITreeNode getParent();
    void setParent(ITreeNode parent);
    // 获取当前节点的深度
    int getDeep();

    // 是否叶子节点
    boolean isLeaf();

    int getLeafCount();

    List<ITreeNode> getAllLeaf();

    ITreeNode getRoot();

    // 获取子节点的最大深度
    int getMaxDeep();


    List<ITreeNode> getByDeep(int deep);

    ITreeNode findChild(T context);

    <T>ITreeNode findChild(ITreeFilterHandler<T> handler);
}
