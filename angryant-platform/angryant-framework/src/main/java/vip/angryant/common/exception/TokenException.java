package vip.angryant.common.exception;

import lombok.Getter;
import org.springframework.security.core.AuthenticationException;

/**
 * token已经被踢出异常
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年11月05日 12:27:00
 */
@Getter
public class TokenException extends AuthenticationException {

    public TokenException(String msg) {
        super(msg);
    }
}
