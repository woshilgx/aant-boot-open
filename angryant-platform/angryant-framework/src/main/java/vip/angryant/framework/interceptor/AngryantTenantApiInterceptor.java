package vip.angryant.framework.interceptor;

import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.AsyncHandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.util.ContentCachingResponseWrapper;
import vip.angryant.common.filter.DecryptHttpServletRequestWrapper;
import vip.angryant.common.utils.*;
import vip.angryant.common.utils.security.Md5Utils;
import vip.angryant.framework.aspectj.lang.annotation.AngryantApi;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.entity.SysTenant;
import vip.angryant.project.system.service.ISysSiteSettingService;
import vip.angryant.project.system.service.ISysTenantService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * 系统接口拦截器 包括签名验证和数据的解密加密等
 *
 * @Author xhq
 */
@Component
@Order(100)
public class AngryantTenantApiInterceptor implements AsyncHandlerInterceptor {

    @Autowired
    private ISysSiteSettingService sysSiteSettingService;

    @Autowired
    private ISysTenantService sysTenantService;

    @Autowired
    private RedisCache redisCache;

    // 新增响应包装器（支持内存缓存）
    private static class EncryptResponseWrapper extends ContentCachingResponseWrapper {
        public EncryptResponseWrapper(HttpServletResponse response) {
            super(response);
        }
    }


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws
            Exception {

        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            Method method = handlerMethod.getMethod();
            AngryantApi annotation = method.getAnnotation(AngryantApi.class);
            if (annotation != null) {

                String tenant = request.getHeader("tenant");
                boolean flag = PropertiesUtil.get("angryant.tenant.open", Boolean.class, false);

                if (flag) {
                    if (StringUtils.isBlank(tenant)) {
                        AjaxResult ajaxResult = AjaxResult.error("请传请求头tenant");
                        ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
                        return false;
                    }
                    SysTenant sysTenant = sysTenantService.getByCode(tenant);

                    if (sysTenant == null) {
                        AjaxResult ajaxResult = AjaxResult.error("租户不存在");
                        ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
                        return false;
                    }
                    DynamicDataSourceContextHolder.setDataSourceType(tenant);

                }
                try {


                    if (annotation.sign()) {
                        String apiSecret = sysSiteSettingService.getApiSecret();
                        // 用于解密
                        request.setAttribute("tenant-api-secret", apiSecret);

                        // 需要验证签名
                        String timestamp = request.getHeader("timestamp");
                        if(timestamp == null){
                            AjaxResult ajaxResult = AjaxResult.error("签名错误");
                            ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
                            return false;
                        }

                        String sign = request.getHeader("sign");

                        if(redisCache.hasKey(sign)){
                            AjaxResult ajaxResult = AjaxResult.error("重复请求");
                            ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
                            return false;
                        }

                        long t = Long.valueOf(timestamp) + 3000000;
                        if (t < System.currentTimeMillis()){
                            AjaxResult ajaxResult = AjaxResult.error("无效的timestamp");
                            ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
                            return false;
                        }

                        redisCache.setCacheObject(sign,1,5, TimeUnit.MINUTES);

                        JSONObject data = HttpRequestToJsonUtil.getJson(request);
                        String str = data.getString("data");

                        String newStr = str + timestamp + apiSecret;

                        String currSign = Md5Utils.hash(newStr);
                        if (!currSign.equalsIgnoreCase(sign)) {
                            AjaxResult ajaxResult = AjaxResult.error("签名错误");
                            ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
                            return false;
                        }


                        if (annotation.decrypted()) {
                            String decryptedData = AESUtil.aesDecrypt(str, apiSecret);
                            if (StringUtils.isBlank(decryptedData)) {
                                AjaxResult ajaxResult = AjaxResult.error("解密异常");
                                ServletUtils.renderString(response, JSONObject.toJSONString(ajaxResult));
                            }
                            // 创建解密请求包装器
                            new DecryptHttpServletRequestWrapper(request, decryptedData);
                            request.setAttribute("decryptedBody", decryptedData);
                        }

                        return true;
                    }
                } finally {
                    if (flag) {
                        DynamicDataSourceContextHolder.clearDataSourceType();
                    }
                }

            }
            return true;
        } else {
            return false;
        }


    }


}
