package vip.angryant;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * web容器中进行部署 ：
 * <br/>构建war文件使用
 * <br/>jar运行嵌入式容器则可以不需要该类，不支持jsp
 * @author lgx
 * @date 20200419
 */
public class AngryAntServletInitializer extends SpringBootServletInitializer {
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(BussiApplication.class);
    }
}
