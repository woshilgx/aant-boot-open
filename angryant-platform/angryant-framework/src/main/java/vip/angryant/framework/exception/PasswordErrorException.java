package vip.angryant.framework.exception;

import org.springframework.security.core.AuthenticationException;

public class PasswordErrorException extends AuthenticationException {
    public PasswordErrorException(String msg) {
        super(msg);
    }
}
