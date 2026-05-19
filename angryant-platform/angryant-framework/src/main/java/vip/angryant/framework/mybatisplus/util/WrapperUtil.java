package vip.angryant.framework.mybatisplus.util;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;

import java.util.Map;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年08月09日 00:15:00
 */
public class WrapperUtil {

    public static <T> UpdateWrapper<T> toWrapper(Map<String, String> paramMap) {
        UpdateWrapper<T> updateWrapper = new UpdateWrapper();
        updateWrapper.eq("id", paramMap.get("id"));
        paramMap.remove("id");
        for (Map.Entry<String, String> entry : paramMap.entrySet()) {
            updateWrapper.set(entry.getKey(), entry.getValue());
        }
        return updateWrapper;
    }
}
