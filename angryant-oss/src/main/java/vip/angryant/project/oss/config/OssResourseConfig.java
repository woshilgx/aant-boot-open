package vip.angryant.project.oss.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import vip.angryant.framework.config.AngryAntConfig;
import vip.angryant.project.oss.util.ImgUrlPrefixUtil;

import java.io.File;

@Configuration
public class OssResourseConfig implements WebMvcConfigurer {


    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String filePath = AngryAntConfig.getUploadPath();
        String str = filePath.substring(filePath.length()-1);
        if(!("/".equalsIgnoreCase(str) || "\\".equalsIgnoreCase(str))){
            filePath =  filePath + File.separator;
        }
        registry.addResourceHandler(ImgUrlPrefixUtil.FILEURLPREFIX + "**").addResourceLocations(
                "file:" + filePath);
    }
}
