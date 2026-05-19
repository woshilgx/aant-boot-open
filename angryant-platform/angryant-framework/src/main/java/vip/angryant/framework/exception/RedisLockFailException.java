package vip.angryant.framework.exception;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年08月28日 19:03:00
 */
public class RedisLockFailException extends RuntimeException {

    public RedisLockFailException(String message) {
        super(message);
    }

    public RedisLockFailException() {
    }
}
