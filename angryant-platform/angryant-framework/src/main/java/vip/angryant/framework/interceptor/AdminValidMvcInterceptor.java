package vip.angryant.framework.interceptor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@Order(1)
public class AdminValidMvcInterceptor implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(getAdminValidCodeInterceptor()).addPathPatterns("/**");
    }

    @Bean
    public AdminValidInterceptor getAdminValidCodeInterceptor() {
        return new AdminValidInterceptor();
    }


}
