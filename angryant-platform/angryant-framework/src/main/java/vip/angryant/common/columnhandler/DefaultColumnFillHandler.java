package vip.angryant.common.columnhandler;

import org.springframework.stereotype.Component;
import vip.angryant.common.utils.IColumnPermissionFilllHandler;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年09月06日 15:40:00
 */
@Component
public class DefaultColumnFillHandler implements IColumnPermissionFilllHandler<Object,Object, Object> {
    @Override
    public Object doFill(Object entity,Object val,boolean permission) {
        return null;
    }
}
