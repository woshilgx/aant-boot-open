package vip.angryant.framework.exception;

import org.springframework.security.core.AuthenticationException;

/**
 * 接口需要二次验证
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年05月15日 14:08:00
 */
public class SecondValidException extends AuthenticationException {
    public SecondValidException(String msg) {
        super(msg);
    }
}
