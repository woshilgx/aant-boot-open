package vip.angryant.framework.mybatisplus.exception;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年09月21日 18:50:00
 */
public class OptimisticLockgException extends RuntimeException {
    public OptimisticLockgException(String message) {
        super(message);
    }
}
