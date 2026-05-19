package vip.angryant.framework.security.tenant;

import lombok.Getter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import vip.angryant.framework.security.LoginUser;

import java.util.ArrayList;

@Getter
public class TenantRefreshTokenLoginToken extends AbstractAuthenticationToken {
    private Object credentials;

    private Object principal;

    private String tenant;



    public TenantRefreshTokenLoginToken(TenantRefreshLoginForm loginForm,String tenant) {
        super(new ArrayList<>());
        this.principal = loginForm;
        this.tenant = tenant;
    }

    public TenantRefreshTokenLoginToken(LoginUser principal) {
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
