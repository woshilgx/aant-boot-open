package vip.angryant.framework.aspectj;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vip.angryant.common.annotation.SecurityApi;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.ServletUtils;
import vip.angryant.framework.web.entity.AjaxResult;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

@Aspect
@Component
@Slf4j
@Order(1)
public class SecurityApiAspect {

    @Pointcut("@annotation(vip.angryant.common.annotation.SecurityApi)|| @within(vip.angryant.common.annotation.SecurityApi)")
    public void dsPointCut() {
        log.info("Entering dsPointCut method");
    }


    @Around("dsPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {

        SecurityApi securityApi = getAnnotation(point);
        if (securityApi != null) {
            Class t = securityApi.value();
            Object userInfo = SecurityUtils.getLoginUser().getCustomerInfo();
            if (userInfo == null || !t.isInstance(userInfo)) {
                HttpServletResponse response = ServletUtils.getResponse();
                AjaxResult ajaxResult = AjaxResult.error("该用户不能操作");
                ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
                return null;
            }
            HttpServletRequest request = ServletUtils.getRequest();
            request.setAttribute("userInfo", userInfo);
        }
        return point.proceed();

    }

    /**
     * 是否存在注解，如果存在就获取
     */
    private SecurityApi getAnnotation(JoinPoint joinPoint) {
        Signature signature = joinPoint.getSignature();
        MethodSignature methodSignature = (MethodSignature) signature;
        Method method = methodSignature.getMethod();

        if (method != null) {
            return method.getAnnotation(SecurityApi.class);
        }
        return null;
    }
}
