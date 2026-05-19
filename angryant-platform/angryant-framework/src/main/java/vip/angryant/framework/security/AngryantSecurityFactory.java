package vip.angryant.framework.security;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;

/**
 * 登陆验证工厂
 * @param <D>
 * @param <T>
 */
public interface AngryantSecurityFactory<D extends UserDetails, T extends AbstractAuthenticationToken> {
    AbstractAuthenticationProcessingFilter getProcessFilter(AuthenticationManager authenticationManager);
    AuthenticationProvider getAuthenticationProvider();

    Class<? extends Authentication> tokenCLass();
}
