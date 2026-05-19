package vip.angryant.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import vip.angryant.common.exception.BaseException;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.service.IBaseTreeService;
import vip.angryant.framework.web.entity.BaseTreeEntity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年10月12日 23:47:00
 */
public class BaseTreeServiceImpl<M extends BaseMapper<T>, T extends BaseTreeEntity> extends ServiceImpl<M, T> implements IBaseTreeService<T> {


    @Override
    public boolean save(T entity) {

        if (StringUtils.isBlank(entity.getParentId()) || "0".equalsIgnoreCase(entity.getParentId())) {
            entity.setParentId("0");
            entity.setParentIds("0");
            entity.setDeep(0);
        } else {
            T parent = this.baseMapper.selectById(entity.getParentId());
            if(parent == null){
                throw new CustomException("上一级不存在");
            }
            entity.setDeep(parent.getDeep() + 1);
            String parentIds = parent.getParentIds() + "," + parent.getId();
            parentIds = parentIds.replace(",,",",");
            entity.setParentIds(parentIds);

        }
        return super.save(entity);
    }

    @Override
    @Transactional
    public boolean updateById(T entity) {
        if (StringUtils.isBlank(entity.getParentId()) || "0".equalsIgnoreCase(entity.getParentId())) {
            entity.setParentId("0");
            entity.setParentIds("0");
            entity.setDeep(0);
        } else {
            if (entity.getParentId().equalsIgnoreCase(entity.getId())) {
                throw new BaseException("父节点不能是自己");
            }

            T parent = this.baseMapper.selectById(entity.getParentId());

            if(parent == null){
                throw new CustomException("上一级不存在");
            }

            // 如果移动到自己的孩子下面是不允许的
            if (Arrays.stream(parent.getParentIds().split(",")).filter(i -> i.equalsIgnoreCase(entity.getId())).count() > 0) {
                throw new BaseException("不能移动到自己的孩子下面");
            }

            String oldParentIds = entity.getParentIds();
            entity.setDeep(parent.getDeep() + 1);
            String parentIds = parent.getParentIds() + "," + parent.getId();
            parentIds = parentIds.replace(",,",",");
            entity.setParentIds(parentIds);

            // 找到当前entity的所有子孙节点，并把所有节点的parentIds加上parent的id
            List<T> children = this.getChildren(entity.getId(), false);
            for (T t : children) {
                // 替换新的parentid
                if(oldParentIds.endsWith(",")){
                    oldParentIds = oldParentIds.substring(0,oldParentIds.length()-1);
                }
                t.setParentIds(t.getParentIds().replace(oldParentIds,entity.getParentIds()));
                if(t.getParentIds().endsWith(",")){
                    t.setDeep(t.getParentIds().split(",").length-2);
                }else{
                    t.setDeep(t.getParentIds().split(",").length-1);
                }

            }

            this.updateBatchById(children);

        }
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        List<T> list = this.getChildren(id, true);
        List<Serializable> ids = list.stream().map(i -> i.getId()).collect(Collectors.toList());
        int ret = this.baseMapper.deleteBatchIds(ids);
        return ret > 0;
    }


    @Override
    @Transactional
    public boolean removeByIds(Collection<?> idList) {
        idList.stream().forEach(i -> {
            this.removeById((Serializable) i);
        });
        return true;
    }

    /**
     * 移动节点
     *
     * @param draggingNodeId
     * @param dropNodeId
     * @param type
     * @return int
     * @author xhq
     * @date 2021-10-13 0:49
     **/
    @Override
    public int move(String draggingNodeId, String dropNodeId, String type) {

        T draggingNode = this.baseMapper.selectById(draggingNodeId);
        T dropNode = this.baseMapper.selectById(dropNodeId);
        T updateChildren = null;
        try {
            updateChildren = (T) Class.forName(draggingNode.getClass().getName()).newInstance();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (InstantiationException e) {
            e.printStackTrace();
        }

        if ("inner".equalsIgnoreCase(type)) {
            String parentIds = dropNode.getParentIds() + "," + dropNodeId;
            String oldParentIds = draggingNode.getParentIds();
            draggingNode.setDeep(dropNode.getDeep() + 1);
            draggingNode.setParentId(dropNode.getId());
            draggingNode.setParentIds(parentIds);
            this.updateById(draggingNode);
            updateChildren.setParentIds(parentIds);
            UpdateWrapper ew = new UpdateWrapper();
            ew.eq("parent_ids", oldParentIds);
            this.update(updateChildren, ew);

        } else if ("before".equalsIgnoreCase(type)) {
            // 同级移动
            if (draggingNode.getParentId().equalsIgnoreCase(dropNode.getParentId()) && draggingNode.getDeep().equals(dropNode.getDeep())) {
                int dropNodeSort = dropNode.getSort();

                draggingNode.setSort(dropNodeSort);

                this.baseMapper.updateById(draggingNode);

                QueryWrapper ew = new QueryWrapper();
                ew.ge("sort", dropNodeSort);
                ew.eq("parent_id", draggingNode.getParentId());
                List<T> list = this.baseMapper.selectList(ew);

                list.stream().forEach(i -> {
                    i.setSort(i.getSort() + 1);
                });

                this.updateBatchById(list);
            } else {
                throw new RuntimeException("不能移动节点");
            }
        } else if ("after".equalsIgnoreCase(type)) {
            // 同级移动
            if (draggingNode.getParentId().equalsIgnoreCase(dropNode.getParentId()) && draggingNode.getDeep().equals(dropNode.getDeep())) {
                int dropNodeSort = dropNode.getSort();

                draggingNode.setSort(dropNodeSort);

                this.baseMapper.updateById(draggingNode);

                QueryWrapper ew = new QueryWrapper();
                ew.le("sort", dropNodeSort);
                ew.eq("parent_id", draggingNode.getParentId());
                List<T> list = this.baseMapper.selectList(ew);

                list.stream().forEach(i -> {
                    i.setSort(i.getSort() - 1);
                });

                this.updateBatchById(list);
            } else {
                throw new RuntimeException("不能移动节点");
            }
        }

        return 1;
    }

    /**
     * @param parentId
     * @param incldeSelf 是否包括自己
     * @return java.util.List<T>
     * @author xhq
     * @date 2021-10-13 0:56
     **/
    @Override
    public List<T> getChildren(Serializable parentId, boolean incldeSelf) {

        QueryWrapper<T> ew = new QueryWrapper();
        ew.apply("find_in_set({0},parent_ids)", parentId);
        if (incldeSelf) {
            ew.or().eq("id", parentId);
        }

        ew.orderByAsc("deep", "sort");
        return this.baseMapper.selectList(ew);
    }

    @Override
    public List<T> getParents(String id, boolean incldeSelf) {

        T entity = this.baseMapper.selectById(id);
        QueryWrapper<T> ew = new QueryWrapper();
        ew.orderByAsc("deep", "sort");
        ew.apply("find_in_set(id,{0})", entity.getParentIds());
        if (incldeSelf) {
            ew.or().eq("id", id);
        }
        return this.baseMapper.selectList(ew);
    }

    @Override
    public List<T> getParents(List<String> ids, boolean include) {

        List<T> list = new ArrayList<>();
        for (String id : ids) {
            list.addAll(this.getParents(id, include));
        }

        return list.stream().distinct().collect(Collectors.toList());
    }

}
