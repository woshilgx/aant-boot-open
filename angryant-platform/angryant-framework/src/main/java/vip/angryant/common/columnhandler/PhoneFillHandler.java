package vip.angryant.common.columnhandler;

import org.springframework.stereotype.Component;
import vip.angryant.common.utils.IColumnPermissionFilllHandler;
import vip.angryant.common.utils.StringUtils;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年09月06日 15:51:00
 */
@Component
public class PhoneFillHandler implements IColumnPermissionFilllHandler<Object, String, String> {
    @Override
    public String doFill(Object entity, String val,boolean permission) {

        if (this.hide()) {
            return null;
        }

        if (StringUtils.isBlank(val)) {
            return val;
        }

        return val.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
    }

    @Override
    public boolean hide() {
        return false;
    }
}
