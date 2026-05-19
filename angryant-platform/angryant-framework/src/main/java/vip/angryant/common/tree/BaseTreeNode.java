package vip.angryant.common.tree;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年09月22日 19:33:00
 */
public class BaseTreeNode<T> implements ITreeNode<T> {

    private T context;
    private ITreeNode parent;
    private List<ITreeNode> children;

    public BaseTreeNode() {
    }

    public BaseTreeNode(T context) {
        this.context = context;
    }

    public static ITreeNode create(Object context) {
        ITreeNode node = new BaseTreeNode();
        node.setContext(context);
        return node;
    }

    @Override
    public T getContext() {
        return context;
    }

    @Override
    public void setContext(T context) {
        this.context = context;
    }

    @Override
    public ITreeNode addChild(ITreeNode node) {
        if (node == this) {
            throw new RuntimeException("自己不能设置为自己的孩子");
        }

        if (children == null) {
            children = new ArrayList<>();
        }

        node.setParent(this);
        children.add(node);
        return this;
    }

    @Override
    public ITreeNode addChildLeft(ITreeNode node) {
        if (node == this) {
            throw new RuntimeException("自己不能设置为自己的孩子");
        }
        if (children == null) {
            children = new ArrayList<>();
        }
        node.setParent(this);
        this.children.add(0, node);
        return this;
    }

    @Override
    public List<ITreeNode> getChildren() {
        return children;
    }

    @Override
    public ITreeNode getParent() {
        return this.parent;
    }

    @Override
    public void setParent(ITreeNode parent) {
        this.parent = parent;
    }

    /**
     * 到根节点的深度
     *
     * @param
     * @return int
     * @author hqingx@qq.com
     * @date 2022-04-06 13:12
     **/
    @Override
    public int getDeep() {
        int deep = 0;
        ITreeNode parent = this.parent;
        while (parent != null) {
            deep++;
            parent = parent.getParent();
        }
        return deep;
    }

    @Override
    public boolean isLeaf() {
        return this.children == null || this.children.isEmpty();
    }

    @Override
    public int getLeafCount() {
        return TreeUtil.getLeafCount(this.children);
    }

    @Override
    public List<ITreeNode> getAllLeaf() {
        return TreeUtil.getLeaf(this.children);
    }

    @Override
    public ITreeNode getRoot() {
        ITreeNode parent = this.parent;
        while (parent != null) {
            ITreeNode p = parent.getParent();

            if (p == null) {
                break;
            }

            parent = p;
        }

        return parent;
    }

    //
    @Override
    public int getMaxDeep() {
        return this.getMaxDeep(this.children) - this.getDeep();
    }

    private int getMaxDeep(List<ITreeNode> nodeList) {
        if (nodeList == null || nodeList.isEmpty()) {
            return this.getDeep();
        }
        int max = 0;
        for (ITreeNode n : nodeList) {
            int d = n.getDeep();
            max = max < d ? d : max;
            if (!n.isLeaf()) {
                max = this.getMaxDeep(n.getChildren());
            }
        }

        return max;
    }

    @Override
    public List<ITreeNode> getByDeep(int deep) {
        if (this.children == null || this.children.isEmpty()) {
            return Collections.emptyList();
        }
        return getByDeep(this.getChildren(), deep);
    }


    //
    private List<ITreeNode> getByDeep(List<ITreeNode> list, int deep) {
        List<ITreeNode> ret = new ArrayList<>();
        for (ITreeNode n : list) {
            if (n.getDeep() == deep) {
                ret.add(n);
            }

            if (!n.isLeaf()) {
                ret.addAll(getByDeep(n.getChildren(), deep));
            }

        }

        return ret;
    }

    // 找到节点
    @Override
    public ITreeNode findChild(T context) {

        if (this.context != null && this.context.equals(context)) {
            return this;
        }
        return this.findChild(context, this.children);
    }

    @Override
    public <T>ITreeNode findChild(ITreeFilterHandler<T> handler) {
        if (handler.filter((T) context)) {
            return this;
        }
        return this.findChild(handler, this.children);
    }

    private ITreeNode findChild(T context, List<ITreeNode> children) {
        if (children == null) {
            return null;
        }
        for (ITreeNode treeNode : children) {
            if (treeNode.getContext().equals(context)) {
                return treeNode;
            } else {
                ITreeNode target = this.findChild(context, treeNode.getChildren());
                if (target != null) {
                    return target;
                }
            }
        }

        return null;
    }

    private ITreeNode findChild(ITreeFilterHandler handler, List<ITreeNode> children) {
        if (children == null) {
            return null;
        }
        for (ITreeNode treeNode : children) {
            if (handler.filter(treeNode)) {
                return treeNode;
            } else {
                ITreeNode target = this.findChild(handler, treeNode.getChildren());
                if (target != null) {
                    return target;
                }
            }
        }

        return null;
    }

}
