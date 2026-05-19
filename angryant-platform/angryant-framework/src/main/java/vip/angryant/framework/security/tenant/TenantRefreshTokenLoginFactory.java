package vip.angryant.framework.security.tenant;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import vip.angryant.common.constant.Constants;
import vip.angryant.common.constant.HttpStatus;
import vip.angryant.common.enums.UserStatus;
import vip.angryant.common.utils.*;
import vip.angryant.framework.aspectj.lang.annotation.Log;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;
import vip.angryant.framework.exception.SysUserLockedException;
import vip.angryant.framework.manager.AsyncManager;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.security.AngryantSecurityFactory;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.security.service.SysPermissionService;
import vip.angryant.framework.security.service.TokenService;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.monitor.async.AsyncFactory;
import vip.angryant.project.system.entity.*;
import vip.angryant.project.system.mapper.SysUserRoleMapper;
import vip.angryant.project.system.service.ISysColumnPermissionService;
import vip.angryant.project.system.service.ISysDeptService;
import vip.angryant.project.system.service.ISysTenantService;
import vip.angryant.project.system.service.ISysUserService;
import vip.angryant.project.system.vo.ColumnPermissionVo;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

// 租户登录

/**
 * @author xiehuanqing
 * @Date
 */
@Slf4j
@Component
public class TenantRefreshTokenLoginFactory implements AngryantSecurityFactory {
    @Autowired
    private TokenService tokenService;

    @Autowired
    private ISysTenantService tenantService;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private SysPermissionService permissionService;
    @Autowired
    private ISysDeptService deptService;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysColumnPermissionService columnFilterService;

    @Value("${token.expireTime}")
    private int expireTime;

    @Override
    public AbstractAuthenticationProcessingFilter getProcessFilter(AuthenticationManager authenticationManager) {

        AbstractAuthenticationProcessingFilter filter = new AbstractAuthenticationProcessingFilter(
                "/tenant/refreshToken", authenticationManager) {
            @Override
            public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
                    throws AuthenticationException, IOException, ServletException {

                if (!request.getMethod().equals("POST")) {
                    throw new AuthenticationServiceException(
                            "Authentication method not supported: " + request.getMethod());
                }

                boolean tenantModel = PropertiesUtil.get("angryant.tenant.open", Boolean.class, false);
                if (!tenantModel) {
                    throw new AuthenticationServiceException("非租户模式，请用非租户模式登录");
                }

                String tenant = request.getHeader("tenant");

                TenantRefreshLoginForm data = createParams(request);
                Authentication token = new TenantRefreshTokenLoginToken(data, tenant);
                return this.getAuthenticationManager().authenticate(token);
            }
        };

        // 登陆成功处理器
        filter.setAuthenticationSuccessHandler(new AuthenticationSuccessHandler() {
            @Override
            public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                    Authentication authentication) throws IOException, ServletException {
                // 生成token
                LoginUser loginUser = (LoginUser) authentication.getPrincipal();
                try {
                    DynamicDataSourceContextHolder.setDataSourceType(loginUser.getDatasourceCode());
                    String token = tokenService.createToken(loginUser);
                    AjaxResult ret = AjaxResult.success("登陆成功");
                    ret.put("token", token);
                    ret.put("timeOut", (System.currentTimeMillis() / 1000) + expireTime);
                    AsyncManager.me().execute(AsyncFactory.recordLogininfor(loginUser.getUsername(),
                            Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
                    ServletUtils.renderString(HttpStatus.SUCCESS, response, JSON.toJSONString(ret));
                } finally {
                    DynamicDataSourceContextHolder.clearDataSourceType();
                }

            }
        });

        // 登陆失败处理器
        filter.setAuthenticationFailureHandler(new AuthenticationFailureHandler() {
            @Override
            public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                    AuthenticationException exception) throws IOException, ServletException {
                ServletUtils.renderString(HttpStatus.SUCCESS, response,
                        JSON.toJSONString(AjaxResult.error(exception.getMessage())));
            }
        });
        return filter;
    }

    @Override
    public AuthenticationProvider getAuthenticationProvider() {
        return new AuthenticationProvider() {

            // 授权逻辑，返回授权信息
            @Override
            public Authentication authenticate(Authentication authentication) throws AuthenticationException {
                if (authentication instanceof TenantRefreshTokenLoginToken) {
                    LoginUser data = login((TenantRefreshTokenLoginToken) authentication);
                    Authentication ret = new TenantRefreshTokenLoginToken(data);
                    return ret;
                }
                return null;

            }

            @Override
            public boolean supports(Class<?> authentication) {
                return tokenCLass().isAssignableFrom(authentication);
            }
        };
    }

    @Override
    public Class<? extends Authentication> tokenCLass() {
        return TenantRefreshTokenLoginToken.class;
    }

    private LoginUser login(TenantRefreshTokenLoginToken token) {
        TenantRefreshLoginForm loginForm = (TenantRefreshLoginForm) token.getPrincipal();
        String refreshToken = loginForm.getRefreshToken();

        String tenantCode = token.getTenant();
        DynamicDataSourceContextHolder.setDataSourceType(tenantCode);

        LoginUser loginUserRefresh = tokenService.getByRefreshToken(refreshToken);

        if (loginUserRefresh == null) {
            throw new AuthenticationServiceException("请重新登录");
        }

        SysUser user = loginUserRefresh.getUser();

        try {

            SysTenant tenant = tenantService.getByCode(tenantCode);

            if (tenant == null) {
                throw new UsernameNotFoundException("租户不存在");
            }

            if (tenant.getTimeEnd().getTime() < System.currentTimeMillis()) {
                throw new UsernameNotFoundException("租户已经过期");
            }

            if (tenant != null) {
                try {
                    tenantService.testDb(tenant);
                } catch (Exception e) {
                    throw new UsernameNotFoundException("租户数据库错误：" + e.getMessage());
                }

                tenantCode = tenant.getTenantCode();
            }

            String codeLogin = user.getCodeLogin();
            if (StringUtils.isNotBlank(codeLogin) && "1".equalsIgnoreCase(codeLogin)) {
                throw new UsernameNotFoundException("该用户只允许短信验证码登录");
            }

            QueryWrapper ew = new QueryWrapper();
            ew.eq("user_id", user.getUserId());
            List<SysUserRole> list = userRoleMapper.selectList(ew);
            List<String> roleIds = list.stream().map(i -> i.getRoleId()).collect(Collectors.toList());
            user.setRoleIds(roleIds.toArray(new String[roleIds.size()]));

            SysDept dept = deptService.getById(user.getDeptId());
            user.setDept(dept);

            LoginUser loginUser = new LoginUser(user, permissionService.getMenuPermission(user));
            if (tenant != null) {
                loginUser.setTenantTimeOut(tenant.getTimeEnd());
            }
            loginUser.setDatasourceCode(tenantCode);

            // 获取字段权限
            List<ColumnPermissionVo> columnPermissionVos = columnFilterService
                    .getByUserId(loginUser.getUser().getUserId());
            loginUser.getUser().setColumnFilterConfig(columnPermissionVos);
            return loginUser;
        } finally {
            DynamicDataSourceContextHolder.clearDataSourceType();
        }

    }

    public TenantRefreshLoginForm createParams(HttpServletRequest request) throws IOException {

        JSONObject jsonObject = HttpRequestToJsonUtil.getJson(request);
        if (jsonObject == null) {
            throw new UsernameNotFoundException("参数不能为空");
        }

        String refreshToken = jsonObject.getString("refreshToken");

        TenantRefreshLoginForm data = new TenantRefreshLoginForm();
        data.setRefreshToken(refreshToken);
        return data;
    }

    ;

}
