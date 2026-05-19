package vip.angryant.framework.mybatisplus.util;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月11日 17:04:00
 */
public class EntityAntutoUpdateUtil {

    //  用哪个表t1的哪个字段c1去更新哪个表t2的哪个字段c2,外键r=t1.id
    // update t2 set c2='c1' where r=t1.id
    public static Map<Class<?>, List<EntityAutoUpdateConfig>> config = new HashMap<>();

    public static Map<Class<?>, List<EntityAutoDeleteConfig>> delConfig = new HashMap<>();


}
