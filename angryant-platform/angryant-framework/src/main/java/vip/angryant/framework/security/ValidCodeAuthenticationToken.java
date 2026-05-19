package vip.angryant.framework.security;

import org.springframework.security.authentication.AbstractAuthenticationToken;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年04月29日 22:03:00
 */
public class ValidCodeAuthenticationToken extends AbstractAuthenticationToken {

    private Object phone;
    private String validCode;

    public ValidCodeAuthenticationToken(Object phone, String validCode) {
        super(null);
        this.phone = phone;
        this.validCode = validCode;
        this.setAuthenticated(false);
    }


    @Override
    public Object getCredentials() {
        return validCode;
    }

    @Override
    public Object getPrincipal() {
        return phone;
    }
}
