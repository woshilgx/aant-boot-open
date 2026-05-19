package vip.angryant.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;

import java.io.Serializable;
import java.util.List;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年05月11日 15:23:00
 */
public interface IBaseTreeService<T> extends IService<T> {

    /**
     * @param draggingNodeId 当前被拓展的节点id
     * @param dropNodeId     移入的节点id
     * @param type           before、after、inner
     * @author xhq
     * @date 2021-10-12 23:43
     **/
    int move(String draggingNodeId, String dropNodeId, String type);

    List<T> getChildren(Serializable parentId, boolean incldeSelf);

    /**
     * 获取所有父节点
     *
     * @param id      自己的id
     * @param include 是否包括自己
     * @return java.util.List<T>
     * @author hqingx@qq.com
     * @date 2022-02-02 13:15
     **/
    List<T> getParents(String id, boolean include);

    /**
     * 获取所有父节点
     *
     * @param ids     id
     * @param include 是否包括自己
     * @return java.util.List<T>
     * @author hqingx@qq.com
     * @date 2022-02-02 13:15
     **/
    List<T> getParents(List<String> ids, boolean include);

}
