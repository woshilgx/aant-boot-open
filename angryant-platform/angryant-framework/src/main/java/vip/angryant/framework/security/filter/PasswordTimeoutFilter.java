package vip.angryant.framework.security.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import vip.angryant.common.annotation.AnonymousAccess;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.framework.exception.PasswordTimeoutException;
import vip.angryant.framework.security.handle.AuthenticationEntryPointImpl;
import vip.angryant.project.system.entity.SysUser;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户密码登录过期过滤器
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年05月15日 14:00:00
 */
@Component
@Slf4j
public class PasswordTimeoutFilter extends OncePerRequestFilter {


    @Autowired
    private ApplicationContext applicationContext;

    /**
     * 认证失败处理类
     */
    @Autowired
    private AuthenticationEntryPointImpl unauthorizedHandler;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // 修改密码相关接口放行
        if ("/system/user/profile/updatePwd".equalsIgnoreCase(request.getRequestURI()) ||
            "/system/user/profile/password/expired".equalsIgnoreCase(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        // ========== 放行 /getInfo 接口（方案 C：返回 passwordExpired 标记） ==========
        // 不在 Filter 中拦截，而是在 SysLoginController.getInfo() 中检查密码过期
        // 并返回 passwordExpired 标记，前端根据标记显示弹窗
        if ("/getInfo".equalsIgnoreCase(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        if (!SecurityUtils.isLogin()) {
            filterChain.doFilter(request, response);
            return;
        }

        // 放行
        Map<RequestMappingInfo, HandlerMethod> handlerMethodMap = applicationContext.getBean(RequestMappingHandlerMapping.class).getHandlerMethods();
        for (Map.Entry<RequestMappingInfo, HandlerMethod> infoEntry : handlerMethodMap.entrySet()) {
            HandlerMethod handlerMethod = infoEntry.getValue();
            AnonymousAccess anonymousAccess = handlerMethod.getMethodAnnotation(AnonymousAccess.class);
            if (anonymousAccess != null) {
                for (String anonymousurl : infoEntry.getKey().getPathPatternsCondition().getPatterns().stream().map(i->i.getPatternString()).collect(Collectors.toList())) {
                    if (anonymousurl.equals(request.getRequestURI())) {
                        filterChain.doFilter(request, response);
                        return;
                    }
                }
            }
        }

        SysUser user = SecurityUtils.getLoginUser().getUser();

        // 是否开启了密码过期时间验证
        int passwordExpirationTime = PropertiesUtil.get("angryant.passwordExpirationTime", Integer.class, 0);

        if (passwordExpirationTime > 0) {
            // ========== 密码过期检查（向后兼容方案） ==========
            // 1. 优先使用数据库中的 password_timeout 字段（支持不同用户不同有效期）
            // 2. 如果数据库为空，使用配置文件的 passwordExpirationTime 计算（兼容老用户）
            // 3. 这样修改配置不会影响现有用户，保证向后兼容性
            Date passwordTimeout = user.getPasswordTimeout();

            // 如果数据库为空，使用配置文件计算（向后兼容）
            if (passwordTimeout == null) {
                Calendar c = Calendar.getInstance();
                c.add(Calendar.DATE, passwordExpirationTime);
                passwordTimeout = c.getTime();
                log.debug("登录用户：{} 数据库 password_timeout 为空，使用配置文件计算（{}天后过期）",
                    user.getUserName(), passwordExpirationTime);
            }

            // 判断密码是否过期
            if (new Date().after(passwordTimeout)) {
                log.error("登录用户：{} 密码已经过期.", user.getUserName());
                unauthorizedHandler.commence(request, response,
                    new PasswordTimeoutException("您的账号：" + user.getNickName() + " 密码已经过期，请修改密码"));
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
