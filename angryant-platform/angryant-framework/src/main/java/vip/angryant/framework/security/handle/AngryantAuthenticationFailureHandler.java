package vip.angryant.framework.security.handle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.framework.exception.SysUserLockedException;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.service.ISysUserService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年05月16日 18:08:00
 */

@Component
public class AngryantAuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private RedisCache redisCache;

    @Value("${angryant.name}")
    private String appName;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception)
            throws IOException, ServletException {

        //从request或request.getSession中获取登录用户名
        String userId = request.getParameter("uname");

        //默认提示信息
        if (exception instanceof SysUserLockedException) { //账户被锁定了

            // 配置的超过登录失败次数的时长（分钟）
            int lockDuration = PropertiesUtil.get("angryant.userLockDuration", Integer.class, 0);

            if (lockDuration > 0) {

                //  登录失败最大次数（分钟）
                int userLoginFailCount = PropertiesUtil.get("angryant.userLoginFailCount", Integer.class, 0);
                SysUserLockedException e = (SysUserLockedException) exception;
                SysUser user = e.getUser();
                Integer c = user.getFailCount();
                c = c == null ? 0 : c;
                user.setFailCount(c++);
                sysUserService.updateById(user);

                // 大于锁定次数
                if (c >= userLoginFailCount) {
                    String key = appName + "_login_lock_" + user.getUserId();
                    redisCache.setCacheObject(key, System.currentTimeMillis() + userLoginFailCount * 600000);     // 设置解锁时间
                }
            }


        }
        super.onAuthenticationFailure(request, response, exception);
    }
}
