package vip.angryant.framework.exception;

import org.springframework.security.core.AuthenticationException;

/**
 * 密码过期异常
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年05月15日 14:08:00
 */
public class PasswordTimeoutException extends AuthenticationException {
    public PasswordTimeoutException(String msg) {
        super(msg);
    }
}
