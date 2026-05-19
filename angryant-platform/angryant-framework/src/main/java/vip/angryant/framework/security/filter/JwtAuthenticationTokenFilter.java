package vip.angryant.framework.security.filter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import vip.angryant.common.annotation.AnonymousAccess;
import vip.angryant.common.annotation.IgnoreSecondValidApi;
import vip.angryant.common.annotation.TenantAdminApi;
import vip.angryant.common.constant.Constants;
import vip.angryant.common.exception.TokenException;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;
import vip.angryant.framework.exception.SecondValidException;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.security.handle.AuthenticationEntryPointImpl;
import vip.angryant.framework.security.service.TokenService;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {

    @Autowired
    private TokenService tokenService;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private AuthenticationEntryPointImpl unauthorizedHandler;

    private Set<String> anonymousUrls;
    private Set<String> tenantAdminUrls;
    // 双认证开启的时候忽略第二个验证的接口，用于发送短信的接口
    private Set<String> ignoreSecondValidApiUrls;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        // 是否是不需要鉴权的请求
        if (isAnonymousAccess(request)) {
            handleAnonymousRequest(request, response, chain);
            return;
        }

        LoginUser loginUser = tokenService.getLoginUser(request);

        if (loginUser != null) {
            handleLoginUser(request, response, chain, loginUser);

        } else {
            chain.doFilter(request, response);
        }


    }

    private boolean isAnonymousAccess(HttpServletRequest request) {
        if (anonymousUrls == null) {
            anonymousUrls = applicationContext.getBean(RequestMappingHandlerMapping.class)
                    .getHandlerMethods().entrySet().stream()
                    .filter(entry -> entry.getValue().getMethodAnnotation(AnonymousAccess.class) != null)
                    .flatMap(entry -> entry.getKey().getPathPatternsCondition().getPatterns().stream()
                            .map(pattern -> pattern.getPatternString()))
                    .collect(Collectors.toSet());
        }
        return anonymousUrls.contains(request.getRequestURI());
    }

    private boolean isIgnoreSecondValidApiUrls(HttpServletRequest request) {
        if (ignoreSecondValidApiUrls == null) {
            ignoreSecondValidApiUrls = applicationContext.getBean(RequestMappingHandlerMapping.class)
                    .getHandlerMethods().entrySet().stream()
                    .filter(entry -> entry.getValue().getMethodAnnotation(IgnoreSecondValidApi.class) != null)
                    .flatMap(entry -> entry.getKey().getPathPatternsCondition().getPatterns().stream()
                            .map(pattern -> pattern.getPatternString()))
                    .collect(Collectors.toSet());
        }
        return ignoreSecondValidApiUrls.contains(request.getRequestURI());
    }

    private boolean isTenantAdminUrl(HttpServletRequest request) {
        if (tenantAdminUrls == null) {
            tenantAdminUrls = applicationContext.getBean(RequestMappingHandlerMapping.class)
                    .getHandlerMethods().entrySet().stream()
                    .filter(entry -> entry.getValue().getMethodAnnotation(TenantAdminApi.class) != null)
                    .flatMap(entry -> entry.getKey().getPathPatternsCondition().getPatterns().stream()
                            .map(pattern -> pattern.getPatternString()))
                    .collect(Collectors.toSet());
        }
        return tenantAdminUrls.contains(request.getRequestURI());
    }

    private void handleAnonymousRequest(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request = new HttpServletRequestWrapper(request) {
            private Set<String> headerNameSet;

            @Override
            public Enumeration<String> getHeaderNames() {
                if (headerNameSet == null) {
                    headerNameSet = new HashSet<>();
                    Enumeration<String> wrappedHeaderNames = super.getHeaderNames();
                    while (wrappedHeaderNames.hasMoreElements()) {
                        String headerName = wrappedHeaderNames.nextElement();
                        if (!"Authorization".equalsIgnoreCase(headerName)) {
                            headerNameSet.add(headerName);
                        }
                    }
                }
                return Collections.enumeration(headerNameSet);
            }

            @Override
            public Enumeration<String> getHeaders(String name) {
                if ("Authorization".equalsIgnoreCase(name)) {
                    return Collections.emptyEnumeration();
                }
                return super.getHeaders(name);
            }

            @Override
            public String getHeader(String name) {
                if ("Authorization".equalsIgnoreCase(name)) {
                    return null;
                }
                return super.getHeader(name);
            }
        };
        chain.doFilter(request, response);
    }

    private void handleLoginUser(HttpServletRequest request, HttpServletResponse response, FilterChain chain, LoginUser loginUser)
            throws IOException, ServletException {
        Integer flag = redisCache.getCacheObject(Constants.LOGIN_USER_SINGLE_LOGIN_OUT_FLAG_KEY + loginUser.getToken());
        if (flag != null && flag == 1) {
            unauthorizedHandler.commence(request, response, new TokenException("当前用户在其他地方登录，您已被强制退出"));
            return;
        }

        Boolean tenantFlag = PropertiesUtil.get("angryant.tenant.open", Boolean.class, false);
        try {
            if (tenantFlag && StringUtils.isNotBlank(loginUser.getDatasourceCode())) {
                String tenant = request.getHeader("Tenant");
                tenant = StringUtils.isBlank(tenant)?request.getHeader("tenant"):tenant;
                if(!loginUser.getDatasourceCode().equalsIgnoreCase(tenant)){
                    unauthorizedHandler.commence(request, response, new TokenException("当前租户和登录租户不匹配，请重新登录"));
                    return;
                }
                DynamicDataSourceContextHolder.setDataSourceType(loginUser.getDatasourceCode());
            }

            /// 如果是租户管理员接口
            if (!loginUser.getUser().getIsTenantAdmin() && isTenantAdminUrl(request)) {
                unauthorizedHandler.commence(request, response, new TokenException("无权操作"));
                return;
            }

            // 如果登录用户需要短信验证码
            if(loginUser.getNeedSmsValid() && !isIgnoreSecondValidApiUrls(request)){
                unauthorizedHandler.commence(request, response, new SecondValidException("需要二次验证"));
                return;
            }

            if (StringUtils.isNull(SecurityUtils.getAuthentication())) {
                redisCache.setCacheObject(Constants.ONLING_KEY + loginUser.getUser().getUserId(), loginUser.getToken(), 5, TimeUnit.MINUTES);
                tokenService.verifyToken(loginUser);
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                request.setAttribute("customerId", loginUser.getCustomerId());
                request.setAttribute("customerType", loginUser.getCustomerType());
            }

            chain.doFilter(request, response);
        } finally {
            if (tenantFlag && StringUtils.isNotBlank(loginUser.getDatasourceCode())) {
                DynamicDataSourceContextHolder.clearDataSourceType();
            }
        }


    }
}
