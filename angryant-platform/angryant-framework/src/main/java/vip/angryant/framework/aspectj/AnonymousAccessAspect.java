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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vip.angryant.common.annotation.AnonymousAccess;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.ServletUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.aspectj.lang.annotation.DataScope;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.entity.SysTenant;
import vip.angryant.project.system.service.ISysTenantService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

@Aspect
@Order(1)
@Component
@Slf4j
public class AnonymousAccessAspect {

    @Pointcut("@annotation(vip.angryant.common.annotation.AnonymousAccess)"
            + "|| @within(vip.angryant.common.annotation.AnonymousAccess)")
    public void dsPointCut()
    {
        log.info("Entering dsPointCut method");
    }

    @Autowired
    private ISysTenantService sysTenantService;


    @Around("dsPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable
    {
        boolean flag = PropertiesUtil.get("angryant.tenant.open", Boolean.class, false);
        if (!flag) {
            return  point.proceed();
        }
        if(SecurityUtils.isLogin()){
            return point.proceed();
        }

        AnonymousAccess anonymousAccess = getAnnotation(point);
        if (!anonymousAccess.tenant()){
            return point.proceed();
        }

        HttpServletResponse response = ServletUtils.getResponse();
        HttpServletRequest request = ServletUtils.getRequest();
        String tenant = request.getHeader("tenant");
        tenant = StringUtils.isBlank(tenant)?request.getHeader("Tenant"):tenant;


        if(StringUtils.isBlank(tenant)){
            tenant = (String) request.getAttribute("tenant");
            tenant = StringUtils.isBlank(tenant)?(String)request.getAttribute("Tenant"):tenant;
        }


        if(StringUtils.isBlank(tenant)){
            tenant =request.getParameter("tenant");
            tenant = StringUtils.isBlank(tenant)?request.getParameter("Tenant"):tenant;
        }


        if(StringUtils.isBlank(tenant)){
            tenant = anonymousAccess.tenantCode();
        }


        if (StringUtils.isBlank(tenant)) {
            log.error("缺少参数：tenant");
            AjaxResult ajaxResult = AjaxResult.error("请传请求头tenant");
            ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
            return null;
        }

        SysTenant sysTenant = sysTenantService.getByCode(tenant);

        if (sysTenant == null) {
            log.error("租户不存在：tenant={}",tenant);
            AjaxResult ajaxResult = AjaxResult.error("租户不存在");
            ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
            return null;
        }

        DynamicDataSourceContextHolder.setDataSourceType(tenant);
        try {
            Object ret = point.proceed();
            return ret;

        } finally {
            DynamicDataSourceContextHolder.clearDataSourceType();
        }
    }

    /**
     * 是否存在注解，如果存在就获取
     */
    private AnonymousAccess getAnnotation(JoinPoint joinPoint) {
        Signature signature = joinPoint.getSignature();
        MethodSignature methodSignature = (MethodSignature) signature;
        Method method = methodSignature.getMethod();

        if (method != null) {
            return method.getAnnotation(AnonymousAccess.class);
        }
        return null;
    }
}
