package vip.angryant.framework.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.autoconfigure.ConfigurationCustomizer;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import vip.angryant.framework.mybatisplus.intercepor.*;


/**
 * mybatis-plus配置
 *
 * @author lgx
 * @date 2020-04-30
 */
@Configuration
public class MybatisPlusConfig {

    static final String DEFAULT_RESOURCE_PATTERN = "**/*.class";
    @Autowired
    private Environment env;

    /*
     * 分页插件，自动识别数据库类型 多租户，请参考官网【插件扩展】3.4以前版本
     */
    //@Bean
    //public PaginationInterceptor paginationInterceptor() {
    //    return new PaginationInterceptor();
    //}
    /**
     * 新的分页插件,一缓和二缓遵循mybatis的规则,需要设置 MybatisConfiguration#useDeprecatedExecutor = false 避免缓存出现问题(该属性会在旧插件移除后一同移除)
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }


    // 乐观锁插件
    @Bean
    public AngryantOptimisticLockerInterceptor optimisticLockerInterceptor() {
        return new AngryantOptimisticLockerInterceptor();
    }

    // 唯一插件
    @Bean
    public AngryantUniqueInterceptor uniqueInterceptor() {
        return new AngryantUniqueInterceptor();
    }


    // 自动更新字段
//    @Bean
//    public AngryantEntityAutoUpdateInterceptor antoUpdateInterceptor() {
//        return new AngryantEntityAutoUpdateInterceptor();
//    }

    // 自动填充子表字段，从主表的某字段值
    @Bean
    public AngryantEntityAutoFillInterceptor antoFillInterceptor() {
        return new AngryantEntityAutoFillInterceptor();
    }

    // 自动删除子表字段，
    @Bean
    public AngryantEntityAutoDeleteInterceptor antoDelInterceptor() {
        return new AngryantEntityAutoDeleteInterceptor();
    }

    // 演示模式拦截器
    @Bean
    public DemoInterceptor demoInterceptor() {
        return new DemoInterceptor();
    }
}
