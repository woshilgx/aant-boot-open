package vip.angryant.framework.mybatisplus.injector;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;

import java.io.Serializable;
import java.util.Collection;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年09月26日 17:37:00
 */
public interface PhysicalDeleteMapper <T> extends BaseMapper<T> {
    /**
     * 唯一主键情况下：根据id进行逻辑删除
     *
     * @param id
     * @return
     */
    int physicalDeleteById(Serializable id);

    /**
     * 唯一主键情况下：根据ids进行逻辑删除
     *
     * @param idList
     * @return
     */
    int physicalDeleteByIds(@Param(Constants.COLLECTION) Collection<? extends Serializable> idList);
}
