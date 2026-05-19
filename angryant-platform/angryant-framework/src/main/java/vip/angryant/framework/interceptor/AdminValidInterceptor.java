package vip.angryant.framework.interceptor;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.AsyncHandlerInterceptor;
import vip.angryant.common.utils.*;
import vip.angryant.framework.interceptor.annotation.AdminValid;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.service.ISysUserService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 超级管理员验证码拦截器
 *
 * @Author xhq
 */
@Component
public class AdminValidInterceptor implements AsyncHandlerInterceptor, ApplicationContextAware {

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysUserService sysUserService;

    private static ApplicationContext applicationContext;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        Boolean open = PropertiesUtil.get("angryant.valid-supper", Boolean.class, false);
        if (!open) {
            return true;
        }


        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            Method method = handlerMethod.getMethod();
            AdminValid annotation = method.getAnnotation(AdminValid.class);
            if (annotation != null) {

                String redisCode = annotation.busCode() + SecurityUtils.getUserId();
                String adminValidCode = request.getParameter("adminValidCode");
                if (StringUtils.isNotBlank(adminValidCode) && adminValidCode.equals("1")) {
                    String code = RegistCodeUtil.genRegistCode(6);
                    LambdaQueryWrapper<SysUser> ew = new LambdaQueryWrapper<>();
                    ew.eq(SysUser::getUserName, "admin");
                    SysUser user = sysUserService.getOne(ew);

                    String nickName = SecurityUtils.getLoginUser().getUser().getNickName();
                    try {
                        Map<String, ISmsSender> smsSender = applicationContext.getBeansOfType(ISmsSender.class);
                        if (smsSender.isEmpty()) {
                            AjaxResult ajaxResult = AjaxResult.error("服务器配置错误，没有实现ISmsSender 接口的bean，该接口用来发送短信");
                            ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
                            return false;
                        }

                        smsSender.entrySet().forEach(entry -> {
                            JSONObject data = new JSONObject();
                            data.put("userName",nickName);
                            data.put("code",code);
                            entry.getValue().sendValidCode(user.getPhonenumber(),annotation.busCode(), data);
                        });
                    } catch (Exception e) {
                        AjaxResult ajaxResult = AjaxResult.error("发送失败" + e.getMessage());
                        ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
                        return false;
                    }
                    redisCache.setCacheObject(redisCode, code, 10, TimeUnit.MINUTES);
                    AjaxResult ajaxResult = AjaxResult.success("发送成功");
                    ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
                    return false;
                }

                String validCode = request.getParameter("validCode");

                if (StringUtils.isBlank(validCode)) {
                    AjaxResult ajaxResult = AjaxResult.error("请输入操作码");
                    ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
                    return false;
                }



                String code = redisCache.getCacheObject(redisCode);
                if (StringUtils.isBlank(code)) {
                    AjaxResult ajaxResult = AjaxResult.error("操作验证码错误");
                    ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
                    return false;
                }


                if (!validCode.equals(code)) {
                    AjaxResult ajaxResult = AjaxResult.error("操作验证码错误");
                    ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
                    return false;
                }
            }
            return true;
        } else {
            return false;
        }


    }

    public static void main(String[] args) {
        System.out.println("sadfsdf/1238".endsWith("123"));

    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        AdminValidInterceptor.applicationContext = applicationContext;
    }
}
