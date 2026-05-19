package vip.angryant.project.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.angryant.common.utils.ServletUtils;
import vip.angryant.common.annotation.AnonymousAccess;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.ip.IpUtils;
import vip.angryant.framework.manager.AsyncManager;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.security.event.IpAutoBlockEvent;
import vip.angryant.framework.security.event.IpWarnEvent;
import vip.angryant.framework.security.service.TokenService;
import vip.angryant.framework.web.controller.BaseController;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.monitor.async.AsyncFactory;
import vip.angryant.project.system.entity.SysOpenApiLog;
import vip.angryant.project.system.entity.SysOpenApp;
import vip.angryant.project.system.entity.SysOpenAppApi;
import vip.angryant.project.system.entity.SysOpenApiResource;
import vip.angryant.project.system.entity.SysUser;
import vip.angryant.project.system.service.ISysOpenAppApiService;
import vip.angryant.project.system.service.ISysOpenAppService;
import vip.angryant.project.system.service.ISysOpenApiResourceService;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 开放API认证控制器
 *
 * @author lgx
 * @date 2026-04-03
 */
@RestController
@RequestMapping("/openApi/auth")
public class OpenApiLoginController extends BaseController {

    @Autowired
    private ISysOpenAppService sysOpenAppService;

    @Autowired
    private ISysOpenAppApiService sysOpenAppApiService;

    @Autowired
    private ISysOpenApiResourceService sysOpenApiResourceService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ApplicationContext applicationContext;

    /**
     * 获取访问令牌
     */
    @AnonymousAccess
    @PostMapping("/token")
    public AjaxResult getToken(@RequestBody Map<String, String> params) {
        long startTime = System.currentTimeMillis();
        String appId = params.get("appId");
        String appSecret = params.get("appSecret");
        String ip = IpUtils.getIpAddr(ServletUtils.getRequest());

        if (StringUtils.isBlank(appId) || StringUtils.isBlank(appSecret)) {
            recordAuthLog(null, "/openApi/auth/token", "POST", appId, ip, "1", "param_error", "appId和appSecret不能为空", null);
            return AjaxResult.error("appId和appSecret不能为空");
        }

        // 查询应用
        QueryWrapper<SysOpenApp> wrapper = new QueryWrapper<>();
        wrapper.eq("app_id", appId);
        wrapper.eq("del_flag", "0");
        SysOpenApp app = sysOpenAppService.getOne(wrapper);

        if (app == null) {
            recordAuthLog(null, "/openApi/auth/token", "POST", appId, ip, "1", "app_not_found", "应用不存在", null);
            return AjaxResult.error("应用不存在");
        }

        // 检查应用是否被锁定
        try {
            checkAppLocked(app);
        } catch (RuntimeException e) {
            recordAuthLog(app.getAppId(), "/openApi/auth/token", "POST", appId, ip, "1", "app_locked", e.getMessage(), null);
            return AjaxResult.error(e.getMessage());
        }

        if (!"0".equals(app.getAppStatus())) {
            recordAuthLog(app.getAppId(), "/openApi/auth/token", "POST", appId, ip, "1", "app_disabled", "应用已停用", null);
            return AjaxResult.error("应用已停用");
        }
        // 校验secret
        if (!appSecret.equals(app.getAppSecret())) {
            handleLoginFail(app, ip, "appSecret错误");
            return AjaxResult.error("appSecret错误");
        }

        // 登录成功：重置 failCount 和 unlockTime
        app.setFailCount(0);
        app.setUnlockTime(null);
        sysOpenAppService.updateById(app);

        // 构造LoginUser
        LoginUser loginUser = buildOpenAppLoginUser(app);

        // 生成JWT Token
        String jwtToken = tokenService.createToken(loginUser);
        // 生成RefreshToken
        String refreshToken = tokenService.createRefreshToken(loginUser);
        // 获取scope
        String scope = getAppScope(appId);

        long responseTime = System.currentTimeMillis() - startTime;
        recordAuthLog(app.getAppId(), "/openApi/auth/token", "POST", appId, ip, "0", null, "认证成功", responseTime);

        AjaxResult result = AjaxResult.success("操作成功");
        result.put("token", jwtToken);
        result.put("token_type", "Bearer");
        result.put("expires_in", PropertiesUtil.get("openapi.token-expire-time", Integer.class, 7200));
        result.put("refresh_token", refreshToken);
        result.put("scope", scope);
        return result;
    }

    /**
     * 刷新令牌
     */
    @AnonymousAccess
    @PostMapping("/refresh")
    public AjaxResult refreshToken(@RequestBody Map<String, String> params) {
        long startTime = System.currentTimeMillis();
        String refreshToken = params.get("refresh_token");
        String ip = IpUtils.getIpAddr(ServletUtils.getRequest());

        if (StringUtils.isEmpty(refreshToken)) {
            recordAuthLog(null, "/openApi/auth/refresh", "POST", null, ip, "1", "param_error", "refresh_token不能为空", null);
            return AjaxResult.error("refresh_token不能为空");
        }

        LoginUser loginUser = tokenService.getByRefreshToken(refreshToken);
        if (loginUser == null) {
            recordAuthLog(null, "/openApi/auth/refresh", "POST", null, ip, "1", "token_invalid", "refresh_token无效或已过期", null);
            return AjaxResult.error("refresh_token无效或已过期");
        }

        // 生成新的JWT Token
        String newToken = tokenService.createToken(loginUser);

        long responseTime = System.currentTimeMillis() - startTime;
        recordAuthLog(loginUser.getOpenAppId(), "/openApi/auth/refresh", "POST", loginUser.getOpenAppId(), ip, "0", null, "刷新令牌成功", responseTime);

        AjaxResult result = AjaxResult.success("操作成功");
        result.put("token", newToken);
        result.put("token_type", "Bearer");
        result.put("expires_in", PropertiesUtil.get("openapi.token-expire-time", Integer.class, 7200));
        return result;
    }

    /**
     * 检查应用是否被锁定
     */
    private void checkAppLocked(SysOpenApp app) {
        if (app.getUnlockTime() != null && app.getUnlockTime().after(new Date())) {
            throw new RuntimeException("应用已被锁定，请于 " + app.getUnlockTime() + " 后重试");
        }
        // 如果锁定时间已过，自动解锁
        if (app.getUnlockTime() != null && !app.getUnlockTime().after(new Date())) {
            app.setFailCount(0);
            app.setUnlockTime(null);
            sysOpenAppService.updateById(app);
        }
    }

    /**
     * 处理登录失败
     */
    private void handleLoginFail(SysOpenApp app, String ip, String errorMessage) {
        int maxFailCount = PropertiesUtil.get("openapi.lock.max-fail-count", Integer.class, 5);
        int lockDuration = PropertiesUtil.get("openapi.lock.lock-duration", Integer.class, 30);

        int failCount = (app.getFailCount() == null ? 0 : app.getFailCount()) + 1;
        app.setFailCount(failCount);

        if (failCount >= maxFailCount) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MINUTE, lockDuration);
            app.setUnlockTime(cal.getTime());
            app.setFailCount(0);
        }

        sysOpenAppService.updateById(app);
        checkIpLoginFail(ip);
        recordAuthLog(app.getAppId(), "/openApi/auth/token", "POST", app.getAppId(), ip, "1", "auth_fail", errorMessage, null);
    }

    /**
     * 检查IP登录失败次数，触发预警和自动拉黑
     */
    private void checkIpLoginFail(String ip) {
        boolean enabled = PropertiesUtil.get("openapi.ip-monitor.enabled", Boolean.class, true);
        if (!enabled) {
            return;
        }

        int warnThreshold = PropertiesUtil.get("openapi.ip-monitor.fail-warn-threshold", Integer.class, 10);
        int blockThreshold = PropertiesUtil.get("openapi.ip-monitor.fail-block-threshold", Integer.class, 30);

        // 按当前分钟统计
        String minute = String.valueOf(System.currentTimeMillis() / 60000);
        String failKey = "openapi:ip:fail:" + ip + ":" + minute;
        Integer count = redisCache.getCacheObject(failKey);
        int failIpCount = (count == null ? 0 : count) + 1;
        redisCache.setCacheObject(failKey, failIpCount, 120, TimeUnit.SECONDS);

        // 检查自动拉黑阈值
        if (failIpCount >= blockThreshold) {
            String blockTriggerKey = "openapi:ip:block:triggered:" + ip + ":" + minute;
            if (redisCache.getCacheObject(blockTriggerKey) == null) {
                applicationContext.publishEvent(new IpAutoBlockEvent(this, ip, failIpCount, "OpenAPI认证连续失败" + failIpCount + "次"));
                redisCache.setCacheObject(blockTriggerKey, true, 120, TimeUnit.SECONDS);
            }
        }
        // 检查预警阈值
        else if (failIpCount >= warnThreshold) {
            String warnTriggerKey = "openapi:ip:warn:triggered:" + ip + ":" + minute;
            if (redisCache.getCacheObject(warnTriggerKey) == null) {
                applicationContext.publishEvent(new IpWarnEvent(this, ip, failIpCount, "login_fail", "warn"));
                redisCache.setCacheObject(warnTriggerKey, true, 120, TimeUnit.SECONDS);
            }
        }
    }

    /**
     * 记录认证日志
     */
    private void recordAuthLog(String appId, String apiPath, String requestMethod, String requestParams,
                               String requestIp, String responseStatus, String errorCode, String errorMessage,
                               Long responseTime) {
        SysOpenApiLog openApiLog = new SysOpenApiLog();
        openApiLog.setAppId(appId);
        openApiLog.setApiPath(apiPath);
        openApiLog.setRequestMethod(requestMethod);
        openApiLog.setRequestParams(requestParams);
        openApiLog.setRequestIp(requestIp);
        openApiLog.setRequestTime(new Date());
        openApiLog.setResponseStatus(responseStatus);
        openApiLog.setErrorCode(errorCode);
        openApiLog.setErrorMessage(errorMessage);
        openApiLog.setResponseTime(responseTime);
        openApiLog.setOpenFill(false);
        AsyncManager.me().execute(AsyncFactory.recordOpenApiLog(openApiLog));
    }

    /**
     * 构造开放应用LoginUser
     */
    private LoginUser buildOpenAppLoginUser(SysOpenApp app) {
        LoginUser loginUser = new LoginUser();
        SysUser virtualUser = new SysUser();
        virtualUser.setUserId(app.getAppId());
        virtualUser.setUserName("OPEN_APP_" + app.getAppId());
        virtualUser.setNickName(app.getAppName());
        loginUser.setUser(virtualUser);
        loginUser.setOpenApp(true);
        loginUser.setOpenAppId(app.getAppId());
        loginUser.setPermissions(new HashSet<>());
        return loginUser;
    }

    /**
     * 获取应用已授权的API scope
     */
    private String getAppScope(String appId) {
        QueryWrapper<SysOpenAppApi> appApiWrapper = new QueryWrapper<>();
        appApiWrapper.eq("app_id", appId);
        appApiWrapper.eq("del_flag", "0");
        List<SysOpenAppApi> appApis = sysOpenAppApiService.list(appApiWrapper);

        if (appApis.isEmpty()) {
            return "";
        }

        List<String> resourceIds = appApis.stream()
                .map(SysOpenAppApi::getResourceId)
                .collect(Collectors.toList());

        QueryWrapper<SysOpenApiResource> resourceWrapper = new QueryWrapper<>();
        resourceWrapper.in("id", resourceIds);
        resourceWrapper.eq("del_flag", "0");
        resourceWrapper.eq("resource_type", "1");
        List<SysOpenApiResource> resources = sysOpenApiResourceService.list(resourceWrapper);

        return resources.stream()
                .map(SysOpenApiResource::getResourceCode)
                .collect(Collectors.joining(","));
    }
}
