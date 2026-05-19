package vip.angryant.common.utils;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * 获取配置工具类，不用@Value 注解的请款，避免启动报错
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年12月05日 16:48:00
 */
@Component
public class PropertiesUtil implements ApplicationContextAware {
    private static Environment env;

    /**
     * 获取配置
     *
     * @param key 配置参数 比如 angryant.appName
     * @param clazz 参数的类型
     * @param defaultVal 默认值
     * @return T
     * @author hqingx@qq.com
     * @date 2021-12-10 11:51
     **/
    public static <T> T get(String key, Class<T> clazz, T defaultVal) {
        if(env== null){
            return defaultVal;
        }
        return env.getProperty(key, clazz, defaultVal);
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        PropertiesUtil.env = applicationContext.getEnvironment();
    }

}
