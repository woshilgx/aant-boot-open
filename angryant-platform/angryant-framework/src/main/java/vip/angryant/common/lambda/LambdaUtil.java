package vip.angryant.common.lambda;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * lamdba 表达式包装类，抛出异常，因为在stream处理中，出现异常不会抛出，需要手动抛出RuntimeException
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年04月05日 18:58:00
 */
public class LambdaUtil<T, R> {

    public static <T,R> Function<T,R> throwException(CheckedFunction<T, R> checkedFunction) {
        return t -> {
            try {
                return checkedFunction.apply(t);
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        };
    }

    public static <T> Consumer<T> throwException(ConsumerUtil<T> consumerUtil) {
        return t -> {
            try {
                consumerUtil.apply(t);
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        };
    }

}
