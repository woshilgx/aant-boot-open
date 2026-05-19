package vip.angryant.framework.security.tenant;

import lombok.Getter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import vip.angryant.framework.security.LoginUser;

import java.util.ArrayList;

@Getter
public class TenantValidcodeLoginToken extends AbstractAuthenticationToken {
    private Object credentials;

    private Object principal;



    public TenantValidcodeLoginToken(TenantValidcodeLoginForm loginForm) {
        super(new ArrayList<>());
        this.principal = loginForm;
    }

    public TenantValidcodeLoginToken(LoginUser principal) {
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
