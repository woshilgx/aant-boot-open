package vip.angryant.framework.interceptor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@Order(1)
public class AngryantTenantApiMvcInterceptor implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(getAngryantTenantApiInterceptor()).addPathPatterns("/**");
    }

    @Bean
    public AngryantTenantApiInterceptor getAngryantTenantApiInterceptor() {
        return new AngryantTenantApiInterceptor();
    }


}
