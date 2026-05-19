package vip.angryant.framework.security.logincode;

import lombok.Getter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import vip.angryant.framework.security.LoginUser;

import java.util.ArrayList;

@Getter
public class ValidcodeLoginToken extends AbstractAuthenticationToken {
    private Object credentials;

    private Object principal;



    public ValidcodeLoginToken(ValidcodeLoginForm loginForm) {
        super(new ArrayList<>());
        this.principal = loginForm;
    }

    public ValidcodeLoginToken(LoginUser principal) {
        super(new ArrayList<>());
        this.principal = principal;
    }

    @Override
    public Object getCredentials() {
        return this.credentials;
    }

    @Override
    public Object getPrincipal() {
        return this.principal;
    }
}
