package vip.angryant.framework.security.filter;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import vip.angryant.common.utils.ApiSignUtil;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.ip.IpUtils;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.security.service.TokenService;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.entity.SysOpenApp;
import vip.angryant.project.system.entity.SysOpenAppApi;
import vip.angryant.project.system.entity.SysOpenApiLog;
import vip.angryant.project.system.entity.SysOpenApiResource;
import vip.angryant.project.system.service.ISysOpenAppApiService;
import vip.angryant.project.system.service.ISysOpenAppService;
import vip.angryant.project.system.service.ISysOpenApiLogService;
import vip.angryant.project.system.service.ISysOpenApiResourceService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 开放API安全拦截器
 *
 * @author lgx
 * @date 2026-04-03
 */
@Component
public class OpenApiInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(OpenApiInterceptor.class);
    private static final String NONCE_CACHE_PREFIX = "openapi:nonce:";
    private static final String RATE_LIMIT_PREFIX = "openapi:rate:";

    private static final ThreadLocal<Long> startTimeHolder = new ThreadLocal<>();

    @Autowired
    private RedisCache redisCache;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private ISysOpenAppService sysOpenAppService;
    @Autowired
    private ISysOpenAppApiService sysOpenAppApiService;
    @Autowired
    private ISysOpenApiResourceService sysOpenApiResourceService;
    @Autowired
    private ISysOpenApiLogService sysOpenApiLogService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        startTimeHolder.set(System.currentTimeMillis());

        if (!PropertiesUtil.get("openapi.enabled", Boolean.class, true)) {
            return true;
        }

        LoginUser loginUser = tokenService.getLoginUser(request);
        if (loginUser == null || !loginUser.isOpenApp()) {
            renderError(response, 401, "无效的访问令牌");
            return false;
        }

        String appId = loginUser.getOpenAppId();

        // 查询应用信息
        QueryWrapper<SysOpenApp> appWrapper = new QueryWrapper<>();
        appWrapper.eq("app_id", appId);
        appWrapper.eq("del_flag", "0");
        SysOpenApp app = sysOpenAppService.getOne(appWrapper);
        if (app == null) {
            renderError(response, 401, "应用不存在");
            return false;
        }

        // 1. 获取签名参数
        String timestamp = request.getParameter("timestamp");
        String nonce = request.getParameter("nonce");
        String sign = request.getParameter("sign");
        String requestAppId = request.getParameter("appId");

        if (StringUtils.isEmpty(timestamp) || StringUtils.isEmpty(nonce) || StringUtils.isEmpty(sign) || StringUtils.isEmpty(requestAppId)) {
            renderError(response, 4001, "缺少签名参数(appId/timestamp/nonce/sign)");
            return false;
        }

        // 2. 时间戳验证
        long timestampExpire = PropertiesUtil.get("openapi.sign-timestamp-expire", Long.class, 300000L);
        try {
            long requestTime = Long.parseLong(timestamp);
            long currentTime = System.currentTimeMillis();
            if (Math.abs(currentTime - requestTime) > timestampExpire) {
                renderError(response, 4003, "请求已过期");
                return false;
            }
        } catch (NumberFormatException e) {
            renderError(response, 4001, "时间戳格式错误");
            return false;
        }

        // 3. Nonce防重放
        String nonceKey = NONCE_CACHE_PREFIX + nonce;
        if (redisCache.hasKey(nonceKey)) {
            renderError(response, 4004, "请求重复");
            return false;
        }
        int nonceExpire = PropertiesUtil.get("openapi.sign-nonce-expire", Integer.class, 300);
        redisCache.setCacheObject(nonceKey, "1", nonceExpire, TimeUnit.SECONDS);

        // 4. 签名验证
        Map<String, String> signParams = getRequestParams(request);
        String appSecret = app.getAppSecret();
        if (!ApiSignUtil.verifySign(signParams, appSecret, sign)) {
            renderError(response, 4002, "签名验证失败");
            return false;
        }

        // 5. IP白名单校验
        String requestIp = IpUtils.getIpAddr(request);
        if (StringUtils.isNotEmpty(app.getIpWhitelist())) {
            List<String> allowedIps = Arrays.asList(app.getIpWhitelist().split(","));
            boolean ipAllowed = false;
            for (String allowedIp : allowedIps) {
                if (allowedIp.trim().equals(requestIp)) {
                    ipAllowed = true;
                    break;
                }
            }
            if (!ipAllowed) {
                renderError(response, 4005, "IP不在白名单");
                return false;
            }
        }
        // 6. API权限校验
        String requestPath = request.getRequestURI();
        String requestMethod = request.getMethod();
        QueryWrapper<SysOpenApiResource> resourceWrapper = new QueryWrapper<>();
        resourceWrapper.eq("api_path", requestPath);
        resourceWrapper.eq("request_method", requestMethod);
        resourceWrapper.eq("del_flag", "0");
        resourceWrapper.eq("is_enabled", "0");
        SysOpenApiResource resource = sysOpenApiResourceService.getOne(resourceWrapper);
        if (resource == null) {
            renderError(response, 403, "API资源不存在或已停用");
            return false;
        }
        QueryWrapper<SysOpenAppApi> appApiWrapper = new QueryWrapper<>();
        appApiWrapper.eq("app_id", appId);
        appApiWrapper.eq("resource_id", resource.getId());
        appApiWrapper.eq("del_flag", "0");
        long count = sysOpenAppApiService.count(appApiWrapper);
        if (count == 0) {
            renderError(response, 403, "无权限访问该接口");
            return false;
        }
        // 7. 限流控制
        if (app.getRateLimit() != null && app.getRateLimit() > 0) {
            String rateLimitKey = RATE_LIMIT_PREFIX + appId + ":" + (System.currentTimeMillis() / 60000);
            Long currentCount = redisCache.increment(rateLimitKey);
            if (currentCount != null && currentCount == 1L) {
                redisCache.expire(rateLimitKey, 60, TimeUnit.SECONDS);
            }
            if (currentCount != null && currentCount > app.getRateLimit()) {
                renderError(response, 429, "请求过于频繁");
                return false;
            }
        }

        // 将appId放入request属性供后续使用
        request.setAttribute("openAppId", appId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        try {
            LoginUser loginUser = tokenService.getLoginUser(request);
            if (loginUser == null || !loginUser.isOpenApp()) {
                return;
            }

            SysOpenApiLog apiLog = new SysOpenApiLog();
            apiLog.setAppId(loginUser.getOpenAppId());
            apiLog.setApiPath(request.getRequestURI());
            apiLog.setRequestMethod(request.getMethod());
            apiLog.setRequestParams(getRequestBody(request));
            apiLog.setSignature(request.getParameter("sign"));
            apiLog.setNonce(request.getParameter("nonce"));
            String timestamp = request.getParameter("timestamp");
            if (StringUtils.isNotEmpty(timestamp)) {
                apiLog.setTimestamp(Long.parseLong(timestamp));
            }
            apiLog.setRequestIp(IpUtils.getIpAddr(request));
            apiLog.setRequestTime(new Date());
            Long start = startTimeHolder.get();
            long responseTime = (start != null) ? System.currentTimeMillis() - start : 0;
            apiLog.setResponseTime(responseTime);
            if (ex != null) {
                apiLog.setResponseStatus("1");
                apiLog.setErrorMessage(ex.getMessage());
            } else {
                apiLog.setResponseStatus("0");
            }
            sysOpenApiLogService.save(apiLog);
        } catch (Exception e) {
            log.error("记录开放API日志失败", e);
        } finally {
            startTimeHolder.remove();
        }
    }

    private Map<String, String> getRequestParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        Enumeration<String> paramNames = request.getParameterNames();
        while (paramNames.hasMoreElements()) {
            String name = paramNames.nextElement();
            String value = request.getParameter(name);
            params.put(name, value);
        }
        return params;
    }

    private String getRequestBody(HttpServletRequest request) {
        try {
            BufferedReader reader = request.getReader();
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        } catch (IOException e) {
            return "";
        }
    }

    private void renderError(HttpServletResponse response, int code, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        AjaxResult result = AjaxResult.error(message);
        result.put("code", code);
        response.getWriter().write(JSON.toJSONString(result));
    }
}
