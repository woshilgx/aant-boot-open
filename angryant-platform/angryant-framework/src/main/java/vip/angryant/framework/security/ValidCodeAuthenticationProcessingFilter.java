package vip.angryant.framework.security;

import org.springframework.lang.Nullable;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 验证码登录 发送验证码不验证处理
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年04月29日 22:37:00
 */
public class ValidCodeAuthenticationProcessingFilter extends AbstractAuthenticationProcessingFilter {
    public ValidCodeAuthenticationProcessingFilter() {
        super(new AntPathRequestMatcher("/valid/send", "POST"));
    }

    protected ValidCodeAuthenticationProcessingFilter(RequestMatcher requiresAuthenticationRequestMatcher) {
        super(requiresAuthenticationRequestMatcher);
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse httpServletResponse) throws AuthenticationException, IOException, ServletException {
        if (!request.getMethod().equals("POST")) {
            throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
        } else {
            String phone = this.obtainPhone(request);
            String validCode = this.obtainCode(request);
            if (phone == null) {
                phone = "";
            }

            if (validCode == null) {
                validCode = "";
            }

            phone = phone.trim();
            ValidCodeAuthenticationToken authRequest = new ValidCodeAuthenticationToken(phone, validCode);
            this.setDetails(request, authRequest);
            return this.getAuthenticationManager().authenticate(authRequest);
        }
    }

    protected void setDetails(HttpServletRequest request, ValidCodeAuthenticationToken authRequest) {
        authRequest.setDetails(this.authenticationDetailsSource.buildDetails(request));
    }

    @Nullable
    protected String obtainPhone(HttpServletRequest request) {
        return request.getParameter("phone");
    }

    @Nullable
    protected String obtainCode(HttpServletRequest request) {
        return request.getParameter("validCode");
    }
}
