package vip.angryant.common.utils;

import org.springframework.cglib.beans.BeanMap;
import vip.angryant.framework.web.entity.BaseEntity;

import java.util.Map;

public class EntityToVoUtil {
    public static <T extends BaseEntity> Map<String, Object> toVo(T entity) {



        return BeanMap.create(entity);
    }
}
