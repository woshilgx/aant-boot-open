package vip.angryant.framework.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import vip.angryant.common.constant.Constants;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.framework.interceptor.RepeatSubmitInterceptor;
import vip.angryant.framework.security.filter.IpBlacklistInterceptor;
import vip.angryant.framework.security.filter.OpenApiInterceptor;

/**
 * 通用配置
 *
 * @author lgx
 * @date 2020-04-30
 */
@Configuration
public class ResourcesConfig implements WebMvcConfigurer {

    @Autowired
    private RepeatSubmitInterceptor repeatSubmitInterceptor;

    @Autowired
    private OpenApiInterceptor openApiInterceptor;

    @Autowired
    private IpBlacklistInterceptor ipBlacklistInterceptor;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        /** 本地文件上传路径 */
        registry.addResourceHandler(Constants.RESOURCE_PREFIX + "/**").addResourceLocations("file:" + AngryAntConfig.getProfile() + "/");

        /** swagger配置 */
        registry.addResourceHandler("swagger-ui.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
    }

    /**
     * 自定义拦截规则
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // IP黑名单拦截器（优先级最高）
        registry.addInterceptor(ipBlacklistInterceptor).addPathPatterns("/**");
        registry.addInterceptor(repeatSubmitInterceptor).addPathPatterns("/**");
        // 开放API安全拦截器
        String pathPatterns = PropertiesUtil.get("openapi.path-patterns", String.class, "/openApi/v1/**");
        registry.addInterceptor(openApiInterceptor)
                .addPathPatterns(pathPatterns.split(","));
    }
}
