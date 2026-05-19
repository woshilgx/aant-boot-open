package vip.angryant.framework.security.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import vip.angryant.common.constant.Constants;
import vip.angryant.common.exception.BaseException;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.exception.user.CaptchaException;
import vip.angryant.common.exception.user.CaptchaExpireException;
import vip.angryant.common.exception.user.UserPasswordNotMatchException;
import vip.angryant.common.utils.*;
import vip.angryant.framework.exception.SysUserLockedException;
import vip.angryant.framework.manager.AsyncManager;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.security.ValidCodeAuthenticationToken;
import vip.angryant.project.monitor.async.AsyncFactory;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.mapper.SysUserMapper;
import vip.angryant.project.system.service.ISysColumnPermissionService;
import vip.angryant.project.system.vo.ColumnPermissionVo;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.List;

/**
 * 登录校验方法
 *
 * @author lgx
 * @date 2020-04-30
 */
@Component
@Slf4j
public class SysLoginService {
    @Autowired
    private TokenService tokenService;

    @Resource
    private AuthenticationManager authenticationManager;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysColumnPermissionService columnFilterService;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private AngryantRSAUtil rsaUtil;

    @Value("${token.expireTime}")
    private int expireTime;

    /**
     * 登录验证
     *
     * @param username 用户名
     * @param password 密码
     * @param code     验证码
     * @param uuid     唯一标识
     * @return 结果
     */
    public String login(String username, String password, String code, String uuid) {
        // 是否开启验证码
        Boolean openValidCode = PropertiesUtil.get("angryant.openValidCode", Boolean.class, true);
        if (openValidCode) {
            if (StringUtils.isBlank(code)) {
                throw new BaseException("请输入验证码");
            }
            String verifyKey = Constants.CAPTCHA_CODE_KEY + uuid;
            String captcha = redisCache.getValidCode(verifyKey);
            redisCache.deleteValidCode(verifyKey);
            if (captcha == null) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.expire")));
                throw new CaptchaExpireException();
            }
            if (StringUtils.isNotBlank(code) && !code.equalsIgnoreCase(captcha)) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.error")));
                throw new CaptchaException();
            }
        }

        // 是否密码加密
        Boolean openEncrytion = PropertiesUtil.get("angryant.openEncrytion", Boolean.class, false);
        if (openEncrytion) {
            password = rsaUtil.decryptFromBase64(password);
        }

        // 用户验证
        Authentication authentication = null;
        // 配置的超过登录失败次数的时长（分钟）
        int lockDuration = PropertiesUtil.get("angryant.userLockDuration", Integer.class, 0);
        int userLoginFailCount = PropertiesUtil.get("angryant.userLoginFailCount", Integer.class, 0);
        try {
            // 该方法会去调用UserDetailsServiceImpl.loadUserByUsername
            // security 验证逻辑
            // 1 调用authenticationManager.authenticate
            // 2 AuthenticationProvider （在SecurityConfig中配置一个bean来处理，具体用哪个验证类 ，由authenticationManager.authenticate的参数token决定）
            authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(username, password));
        } catch (Exception e) {
            if (!(e.getCause() instanceof SysUserLockedException)) {
                if (lockDuration > 0 && userLoginFailCount > 0) {
                    //  登录失败最大次数

                    SysUser user = this.userMapper.selectUserByUserName(username);
                    if (user != null) {
                        Integer c = user.getFailCount();
                        c = c == null ? 0 : c;
                        c++;
                        user.setFailCount(c);

                        // 剩余登录失败次数
                        long lastCount = userLoginFailCount - c;
                        if (lastCount <= 0) {

                            Calendar calendar = Calendar.getInstance();
                            calendar.add(Calendar.MINUTE, lockDuration);
                            user.setFailCount(0);
                            user.setUnlockTime(calendar.getTime());
                            this.userMapper.updateById(user);
                            throw new CustomException("对不起，登录次数超过" + userLoginFailCount + "次，账号：" + username + " 已锁定，请" + lockDuration + "分钟后再试");
                        }

                        this.userMapper.updateById(user);

                        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, e.getMessage()));
                        if (userLoginFailCount > 0) {
                            throw new CustomException("密码不正确，剩余次数：" + lastCount);
                        } else {
                            throw new CustomException("密码不正确");
                        }
                    }
                }
            }

            if (e instanceof BadCredentialsException) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
                throw new UserPasswordNotMatchException();
            } else {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, e.getMessage()));
                throw new CustomException(e.getMessage());
            }
        }


        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        // 获取字段权限
        List<ColumnPermissionVo> list = columnFilterService.getByUserId(loginUser.getUser().getUserId());
        loginUser.getUser().setColumnFilterConfig(list);



        //如果用户太多，会出现登录卡顿问题
        //SysUser user = loginUser.getUser();

        //String ip = IpUtils.getIpAddr(ServletUtils.getRequest());
        //user.setLoginIp(ip);
        //.setLoginDate(new Date());
        //.setFailCount(0);
        //userMapper.updateById(user);

        //做异步更新
        AsyncManager.me().execute(AsyncFactory.updateUser(loginUser));

       /** if (lockDuration > 0 && user.getFailCount() != null && user.getFailCount() != 0) {
            user.setFailCount(0);
            userMapper.updateById(user);
        }*/


        // 生成token
        String token = tokenService.createToken(loginUser);



        return token;
    }

    /**
     * 短信验证码登录
     *
     * @param phone     手机号码
     * @param validCode 验证码
     * @return java.lang.String
     * @author xhq
     * @date 2021-04-29 22:01
     **/
    public String login(String phone, String validCode) {


        if (StringUtils.isBlank(phone)) {
            throw new RuntimeException("手机号码不能为空");
        }

        if (StringUtils.isBlank(validCode)) {
            throw new RuntimeException("验证码不能为空");
        }

        // 用户验证
        Authentication authentication = null;
        try {
            // 该方法会去调用 UserDetailsServiceImpl.loadUserByUsername
            authentication = authenticationManager
                    .authenticate(new ValidCodeAuthenticationToken(phone, validCode));
        } catch (Exception e) {
            if (e instanceof BadCredentialsException) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(phone, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
                throw new UserPasswordNotMatchException();
            } else if (e instanceof NullPointerException) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(phone, Constants.LOGIN_FAIL, "系统错误：NullPointerException"));
                throw new CustomException("系统错误：NullPointerException");
            } else {
                String message = StringUtils.isBlank(e.getMessage()) ? "未知错误" : e.getMessage();
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(phone, Constants.LOGIN_FAIL, message));
                throw new CustomException(message);
            }
        }
        AsyncManager.me().execute(AsyncFactory.recordLogininfor(phone, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        // 获取字段权限
        List<ColumnPermissionVo> list = columnFilterService.getByUserId(loginUser.getUser().getUserId());
        loginUser.getUser().setColumnFilterConfig(list);

        // 生成token
        return tokenService.createToken(loginUser);
    }
}
