package vip.angryant.framework.security;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.stereotype.Component;
import vip.angryant.common.constant.Constants;
import vip.angryant.common.constant.HttpStatus;
import vip.angryant.common.exception.user.CaptchaExpireException;
import vip.angryant.common.utils.*;
import vip.angryant.common.utils.http.HttpHelper;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;
import vip.angryant.framework.exception.PasswordErrorException;
import vip.angryant.framework.manager.AsyncManager;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.security.service.TokenService;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.monitor.async.AsyncFactory;
import vip.angryant.project.system.entity.SysRole;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.service.ISysRoleService;
import vip.angryant.project.system.service.ISysUserService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collection;
import java.util.List;

/**
 * 教师后台登录处理器
 */
@Component
@Slf4j
public class TenantManagerSecurityFactory implements AngryantSecurityFactory {
    @Autowired
    private TokenService tokenService;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private AngryantRSAUtil rsaUtil;


    @Override
    public AbstractAuthenticationProcessingFilter getProcessFilter(AuthenticationManager authenticationManager) {

        AbstractAuthenticationProcessingFilter filter = new AbstractAuthenticationProcessingFilter("/tenant/admin/login", authenticationManager) {
            @Override
            public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException, IOException, ServletException {

                if (!request.getMethod().equals("POST")) {
                    throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
                }

                String json = HttpHelper.getBodyString(request);
                JSONObject jsonObject = JSON.parseObject(json);
                String uuid = jsonObject.getString("uuid");
                String code = jsonObject.getString("code");
                String username = jsonObject.getString("username");
                String password = jsonObject.getString("password");


                Authentication token = new TenantAdminToken(null, uuid, code, username, password);
                return this.getAuthenticationManager().authenticate(token);

            }
        };

        // 登陆成功处理器
        filter.setAuthenticationSuccessHandler((request, response, authentication) -> {
            // 生成token
            TenantAdminToken managetToSchoolToken = (TenantAdminToken) authentication;
            LoginUser loginUser = (LoginUser) managetToSchoolToken.getDetails();
            String token = tokenService.createToken(loginUser);
            AjaxResult ret = AjaxResult.success("登陆成功");
            ret.put("token", token);
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(loginUser.getUsername(), Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
            ServletUtils.renderString(HttpStatus.SUCCESS, response, JSON.toJSONString(ret));
        });

        // 登陆失败处理器
        filter.setAuthenticationFailureHandler((request, response, exception) -> ServletUtils.renderString(HttpStatus.SUCCESS, response, JSON.toJSONString(AjaxResult.error(exception.getMessage()))));
        return filter;
    }

    @Override
    public AuthenticationProvider getAuthenticationProvider() {
        return new AuthenticationProvider() {

            // 授权逻辑，返回授权信息
            @Override
            public Authentication authenticate(Authentication authentication) throws AuthenticationException {
                TenantAdminToken token = (TenantAdminToken) authentication;

                String code = token.getCode();
                String uuid = token.getUuid();
                String username = token.getUsername();
                String password = token.getPassword();

                // 是否开启验证码
                Boolean openValidCode = PropertiesUtil.get("angryant.openValidCode", Boolean.class, true);
                if (openValidCode) {
                    if (StringUtils.isBlank(code)) {
                        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, "请输入验证码"));
                        throw new PasswordErrorException("请输入验证码");
                    }
                    String verifyKey = Constants.CAPTCHA_CODE_KEY + uuid;
                    String captcha = (String) redisCache.redisTemplate.opsForValue().get(verifyKey);
                    redisCache.deleteObject(verifyKey);
                    if (captcha == null) {
                        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.expire")));
                        throw new CaptchaExpireException();
                    }
                    if (StringUtils.isNotBlank(code) && !code.equalsIgnoreCase(captcha)) {
                        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.error")));
                        throw new PasswordErrorException("验证码错误");
                    }
                }

                String psw = PropertiesUtil.get("angryant.tenant.adminPassword",String.class,"123");

                // 是否密码加密
                Boolean openEncrytion = PropertiesUtil.get("angryant.openEncrytion", Boolean.class, false);
                if (openEncrytion) {
                    password = rsaUtil.decryptFromBase64(password);
                }

                try{
                    DynamicDataSourceContextHolder.setDataSourceType("master");
                    SysUser user = userService.getById("1");

                    if (!psw.equalsIgnoreCase(password)){
                        throw new PasswordErrorException("密码错误");
                    }
                    List<SysRole> roleList = roleService.getByUserId(user.getUserId());
                    user.setRoles(roleList);
                    LoginUser loginUser = new LoginUser();
                    loginUser.setDatasourceCode("master");
                    user.setIsTenantAdmin(true);
                    loginUser.setUser(user);
                    token.setDetails(loginUser);
                }catch (Exception e){
                    throw new PasswordErrorException(e.getMessage());
                }finally {
                    DynamicDataSourceContextHolder.clearDataSourceType();
                }
                return token;
            }

            @Override
            public boolean supports(Class<?> authentication) {
                return tokenCLass().isAssignableFrom(authentication);
            }
        };
    }

    @Override
    public Class<? extends Authentication> tokenCLass() {
        return TenantAdminToken.class;
    }

    @Getter
    public static class TenantAdminToken extends AbstractAuthenticationToken {
        private String uuid;

        private String code;

        private String username;

        private String password;

        public TenantAdminToken(Collection<? extends GrantedAuthority> authorities, String uuid, String code, String username, String password) {
            super(authorities);
            this.uuid = uuid;
            this.code = code;
            this.username = username;
            this.password = password;
        }

        @Override
        public Object getCredentials() {
            return password;
        }

        @Override
        public Object getPrincipal() {
            return username;
        }
    }
}
