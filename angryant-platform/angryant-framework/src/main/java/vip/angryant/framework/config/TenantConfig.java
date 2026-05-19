package vip.angryant.framework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import vip.angryant.framework.mybatisplus.annotation.Sort;
import vip.angryant.framework.tenant.TenantInitializationListener;

@Configuration
@Order(Integer.MAX_VALUE)
public class TenantConfig {

    @Bean
    public TenantInitializationListener getTenantInitializationListener(){
        return new TenantInitializationListener();
    }
}
