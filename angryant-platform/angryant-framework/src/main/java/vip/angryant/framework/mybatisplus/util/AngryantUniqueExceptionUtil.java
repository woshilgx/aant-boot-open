package vip.angryant.framework.mybatisplus.util;

import org.apache.ibatis.exceptions.PersistenceException;
import vip.angryant.framework.exception.AngryantUniqueException;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月16日 16:26:00
 */
public class AngryantUniqueExceptionUtil {

    public static AngryantUniqueException isUniqueException(Exception e) {
        if (e.getCause() != null && e.getCause() instanceof PersistenceException) {
            if (e.getCause().getCause() != null && e.getCause().getCause() instanceof AngryantUniqueException) {
                return (AngryantUniqueException) e.getCause().getCause();
            }
        }
        return null;
    }
}
