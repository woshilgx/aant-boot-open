package vip.angryant.common.tree;

import com.alibaba.fastjson.JSON;

import java.util.*;

/**
 * 树结构工具类
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年09月22日 21:31:00
 */
public class TreeUtil {
    public static int getLeafCount(List<ITreeNode> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }

        int count = 0;
        for (ITreeNode node : list) {
            if (node.isLeaf()) {
                count++;
            } else {
                count += getLeafCount(node.getChildren());
            }
        }

        return count;
    }

    /**
     * 获取所有叶子节点
     *
     * @param list
     * @return java.util.List<vip.angryant.common.tree.ITreeNode>
     * @author hqingx@qq.com
     * @date 2022-03-05 23:05
     **/
    public static List<ITreeNode> getLeaf(List<ITreeNode> list) {
        if (list == null || list.isEmpty()) {
            return Collections.EMPTY_LIST;
        }

        List<ITreeNode> leafList = new ArrayList<>();

        for (ITreeNode node : list) {
            if (node.isLeaf()) {
                leafList.add(node);
            } else {
                leafList.addAll(getLeaf(node.getChildren()));
            }
        }

        return leafList;
    }

    /**
     * 创建一颗树结构
     *
     * @param nodes
     * @param c       父子节点比较器
     * @param handler
     * @return vip.angryant.common.tree.ITreeNode
     * @author hqingx@qq.com
     * @date 2022-03-05 23:05
     **/
    public static <T> ITreeNode build(List<T> nodes, TreeNodeParentCompare<T> c, IBuildTreeNodeHandler<T> handler) {
        T p = nodes.remove(0);
        ITreeNode root = handler.createTreeNode(p);
        ITreeNode parent = root;

        Map<Object, ITreeNode> cache = new HashMap<>();
        for (int i = 0; i < nodes.size(); i++) {
            ITreeNode finalParent = parent;
            T finalP = p;
            nodes.forEach(n -> {
                if (c.isParent(finalP, n)) {
                    ITreeNode node = null;
                    if (!cache.containsKey(n)) {
                        node = handler.createTreeNode(n);
                        cache.put(n, node);
                    } else {
                        node = cache.get(n);
                    }
                    finalParent.addChild(node);
                }
            });

            p = nodes.get(i);
            ITreeNode node = null;
            if (!cache.containsKey(p)) {
                node = handler.createTreeNode(p);
                cache.put(p, handler.createTreeNode(p));
            } else {
                node = cache.get(p);
            }

            parent = node;
        }

        return root;
    }

    // 构建一棵树，用于导出表格的表头
    public static ITreeNode buildTree4ExportExcel(List<String> titles) {
        try {
            ITreeNode root = new BaseTreeNode();

            for (String str : titles) {
                ITreeNode subTree = root;
                String[] strs = str.split("->");
                for (String s : strs) {
                    ITreeNode target = subTree.findChild(s);
                    if (target == null) {
                        target = BaseTreeNode.create(s);
                        subTree.addChild(target);
                    }

                    subTree = target;
                }
            }

            return root;
        }catch (Exception e){
            e.printStackTrace();
            throw new RuntimeException("@AngryantExcel 配置树结构表头有误，请检查");
        }
    }

    public static void main(String[] args) {
        List<String> list = new ArrayList<>();

        list.add("11.22.33.44");
        list.add("11.222.333.444");
        list.add("11.222.aaa.bbb");
        list.add("11.2222.3333.4444");
        list.add("11.2222.3333.ccc");

        ITreeNode root = buildTree4ExportExcel(list);

        System.out.println(JSON.toJSONString(root));
    }


}
