package vip.angryant.framework.mybatisplus.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import vip.angryant.common.exception.BaseException;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.mybatisplus.annotation.Sort;
import vip.angryant.framework.web.entity.BaseEntity;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 表的排序工具类  字段用@Sort 注解后可以使用该工具类
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月15日 22:07:00
 */
public class MoveUtil {

    /**
     * 移动 升序排序情况
     *
     * @param id         移动的实体id
     * @param step       移动步数  小于0 表示往上移动，大于0表示往下移动
     * @param baseMapper 操作实体的mapper实例
     * @return boolean
     * @author xhq
     * @date 2021-11-15 23:43
     **/
    public static boolean move(String id, int step, BaseMapper baseMapper) throws IllegalAccessException, NoSuchFieldException {

        BaseEntity entity = (BaseEntity) baseMapper.selectById(id);
        if (entity == null){
            return false;
        }
        Class<? extends BaseEntity> entityClass = entity.getClass();

        TableInfo tableInfo = TableInfoHelper.getTableInfo(entityClass);
        List<TableFieldInfo> fieldInfos = tableInfo.getFieldList().stream().filter(i -> i.getField().getAnnotation(Sort.class) != null).collect(Collectors.toList());
        if (fieldInfos.isEmpty()) {
            throw new BaseException("改变顺序失败，请先添加排序字段（自增），并且使用注解@vip.angryant.framework.mybatisplus.annotation.Sort");
        }

        TableFieldInfo tableFieldInfo = fieldInfos.get(0);

        Field sortField = tableFieldInfo.getField();
        Sort sort = sortField.getAnnotation(Sort.class);

        String columns = sort.columns();

        String[] cols = columns.split(",");
        sortField.setAccessible(true);
        QueryWrapper ew = new QueryWrapper();

        for (String col : cols) {
            String fielName = StringUtils.toCamelCase(col);
            Field f = entityClass.getDeclaredField(fielName);
            f.setAccessible(true);
            Object v = f.get(entity);
            ew.eq(col, v);
        }

        ew.last("limit " + Math.abs(step));

        // 往下移
        if (step > 0) {
            ew.orderByAsc(tableFieldInfo.getColumn());
            ew.gt(tableFieldInfo.getColumn(), sortField.get(entity));
            List<BaseEntity> list = baseMapper.selectList(ew);
            if (!list.isEmpty()) {
                sortField.set(entity, sortField.get(list.get(0)));
                baseMapper.updateById(entity);
            } else {
                return false;
            }

            Field finalSortField = sortField;
            list.stream().forEach(i -> {
                try {
                    Object v = finalSortField.get(i);
                    if (v instanceof Integer) {
                        finalSortField.set(i, ((Integer) v) - 1);
                    } else if (v instanceof Long) {
                        finalSortField.set(i, ((Long) v) - 1);
                    }


                    baseMapper.updateById(i);
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            });
        } else {
            ew.orderByDesc(tableFieldInfo.getColumn());
            ew.lt(tableFieldInfo.getColumn(), sortField.get(entity));
            List<BaseEntity> list = baseMapper.selectList(ew);

            if (!list.isEmpty()) {
                sortField.set(entity, sortField.get(list.get(0)));
                baseMapper.updateById(entity);
            } else {
                return false;
            }
            Field finalSortField = sortField;
            list.stream().forEach(i -> {
                try {
                    Object v = finalSortField.get(i);
                    if (v instanceof Integer) {
                        finalSortField.set(i, ((Integer) v) + 1);
                    } else if (v instanceof Long) {
                        finalSortField.set(i, ((Long) v) + 1);
                    }

                    baseMapper.updateById(i);
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            });
        }

        return true;
    }

}
