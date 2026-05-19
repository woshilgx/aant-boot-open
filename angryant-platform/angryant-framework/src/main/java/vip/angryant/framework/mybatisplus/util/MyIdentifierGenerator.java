package vip.angryant.framework.mybatisplus.util;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import org.springframework.stereotype.Component;
import vip.angryant.common.utils.IdUtils;

/**
 * @author xhq
 * @version 1.0.0
 * @Description 短ID生成器（基于nanoTime）
 * @createTime 2022年02月15日 16:01:00
 */
@Component("customId20")
public class MyIdentifierGenerator implements IdentifierGenerator {
    @Override
    public Number nextId(Object entity) {
        return null;
    }


    @Override
    public String nextUUID(Object entity) {
        return IdUtils.nanoId();
    }
}
