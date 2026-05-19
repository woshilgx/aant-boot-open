package vip.angryant.framework.mybatisplus.util;

import com.baomidou.mybatisplus.core.metadata.OrderItem;
import lombok.Builder;
import lombok.Data;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年09月06日 23:18:00
 */
@Data
@Builder
public class OrderItemUtil {
    private int order;
    private OrderItem orderItem;
}
