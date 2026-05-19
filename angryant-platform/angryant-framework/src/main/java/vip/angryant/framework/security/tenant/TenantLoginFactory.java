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
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.*;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;
import vip.angryant.framework.exception.PasswordErrorException;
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
public class TenantLoginFactory implements AngryantSecurityFactory {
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

        AbstractAuthenticationProcessingFilter filter = new AbstractAuthenticationProcessingFilter("/tenant/login",
                authenticationManager) {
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

                TenantLoginForm data = createParams(request);
                Authentication token = new TenantLoginToken(data);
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
                    String refreshToken = tokenService.createRefreshToken(loginUser);
                    AjaxResult ret = AjaxResult.success("登陆成功");
                    ret.put("token", token);
                    ret.put("refreshToken", refreshToken);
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
                if (authentication instanceof TenantLoginToken) {
                    LoginUser data = login((TenantLoginToken) authentication);
                    Authentication ret = new TenantLoginToken(data);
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
        return TenantLoginToken.class;
    }

    private LoginUser login(TenantLoginToken token) {
        TenantLoginForm loginForm = (TenantLoginForm) token.getPrincipal();
        String code = loginForm.getCode();
        String uuid = loginForm.getUuid();
        String username = loginForm.getUsername();
        Boolean openValidCode = PropertiesUtil.get("angryant.openValidCode", Boolean.class, true);
        if (openValidCode) {
            if (StringUtils.isBlank(code)) {
                throw new UsernameNotFoundException("请输入验证码");
            }
            String verifyKey = Constants.CAPTCHA_CODE_KEY + uuid;

            String captcha = redisCache.getValidCode(verifyKey);
            redisCache.deleteValidCode(verifyKey);
            if (captcha == null) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL,
                        MessageUtils.message("user.jcaptcha.expire")));
                throw new UsernameNotFoundException("验证码失效");
            }
            if (StringUtils.isNotBlank(code) && !code.equalsIgnoreCase(captcha)) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL,
                        MessageUtils.message("user.jcaptcha.error")));
                throw new UsernameNotFoundException("验证码错误");
            }
        }

        try {
            LambdaQueryWrapper<SysTenant> shopLambdaQueryWrapper = new LambdaQueryWrapper<>();

            shopLambdaQueryWrapper.eq(SysTenant::getTenantName, loginForm.getTenantCode());
            shopLambdaQueryWrapper.or().eq(SysTenant::getTenantCode, loginForm.getTenantCode());
            SysTenant tenant = tenantService.getOne(shopLambdaQueryWrapper);

            if (tenant == null) {
                throw new UsernameNotFoundException("租户不存在");
            }

            if (tenant.getTimeEnd() != null) {
                if (tenant.getTimeEnd().getTime() < System.currentTimeMillis()) {
                    throw new UsernameNotFoundException("租户已经过期");
                }
            }

            String tenantCode = "master";
            if (tenant != null) {
                try {
                    tenantService.testDb(tenant);
                } catch (Exception e) {
                    throw new UsernameNotFoundException("租户数据库错误：" + e.getMessage());
                }

                tenantCode = tenant.getTenantCode();
            }

            DynamicDataSourceContextHolder.setDataSourceType(tenantCode);

            // 上面已经设置了数据源 接着在数据源中查看user
            SysUser user = userService.selectUserByUserName(username);

            // if(user != null){
            // if(!SecurityUtils.matchesPassword(loginForm.getPassword(),user.getPassword())){
            // throw new PasswordErrorException("密码错误");
            // }
            // }

            if (StringUtils.isNull(user)) {
                log.info("登录用户：{} 不存在.", username);
                throw new UsernameNotFoundException("登录用户：" + username + " 不存在");
            } else if (UserStatus.DELETED.getCode().equals(user.getStatus())) {
                log.info("登录用户：{} 已被删除.", username);
                throw new UsernameNotFoundException("对不起，您的账号：" + username + " 已被删除");
            } else if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
                log.info("登录用户：{} 已被停用.", username);
                throw new UsernameNotFoundException("对不起，您的账号：" + username + " 已停用");
            }

            // 配置的超过登录失败次数的时长（分钟）
            int lockDuration = PropertiesUtil.get("angryant.userLockDuration", Integer.class, 0);
            // 登录失败最大次数
            int userLoginFailCount = PropertiesUtil.get("angryant.userLoginFailCount", Integer.class, 0);
            if (lockDuration > 0 && userLoginFailCount > 0) {
                // 还没有到解锁时间
                if (user.getUnlockTime() != null) {
                    long last = user.getUnlockTime().getTime() - System.currentTimeMillis();
                    if (last > 0) {

                        // 过期时间戳
                        // 表示没有过了锁定时间 不能登录的
                        long min = last / 60000;
                        throw new SysUserLockedException(
                                "对不起，登录次数超过" + userLoginFailCount + "次，账号：" + username + " 已锁定，请" + min + "分钟后再试",
                                user);
                    }
                }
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

    public TenantLoginForm createParams(HttpServletRequest request) throws IOException {

        JSONObject jsonObject = HttpRequestToJsonUtil.getJson(request);
        if (jsonObject == null) {
            throw new UsernameNotFoundException("参数不能为空");
        }

        Boolean openValidCode = PropertiesUtil.get("angryant.openValidCode", Boolean.class, true);

        String code = jsonObject.getString("code");

        String username = jsonObject.getString("username");
        if (StringUtils.isBlank(username)) {
            throw new UsernameNotFoundException("用户名参数不能为空");
        }

        String password = jsonObject.getString("password");
        if (StringUtils.isBlank(password)) {
            throw new UsernameNotFoundException("密码不能为空");
        }

        String uuid = jsonObject.getString("uuid");

        String tenantCode = jsonObject.getString("tenantCode");
        if (StringUtils.isBlank(tenantCode)) {
            throw new UsernameNotFoundException("租户编码不能为空");
        }

        if (openValidCode) {
            if (StringUtils.isBlank(code)) {
                throw new UsernameNotFoundException("code不能为空");
            }

            if (StringUtils.isBlank(uuid)) {
                throw new UsernameNotFoundException("uuid不能为空");
            }
        }

        TenantLoginForm data = new TenantLoginForm();
        data.setCode(code);
        data.setPassword(password);
        data.setUuid(uuid);
        data.setUsername(username);
        data.setTenantCode(tenantCode == null ? request.getHeader("tenant") : tenantCode);
        return data;
    }

    ;

}
