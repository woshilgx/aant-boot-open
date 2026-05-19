package vip.angryant.project.ossV2.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * ossV2 模块资源映射配置
 * 配置本地文件系统的静态资源访问
 *
 * @author lgx
 * @date 2025-01-30
 */
@Configuration
public class OssV2ResourceConfig implements WebMvcConfigurer {

    @Autowired
    private OssV2ConfigHelper configHelper;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 从数据库配置获取本地存储配置
        OssV2LocalConfig localConfig = configHelper.getLocalConfig();
        String basePath = localConfig.getBasePath();
        String publicUrlPrefix = localConfig.getPublicUrlPrefix();

        // 确保路径以分隔符结尾
        String filePath = basePath;
        if (!filePath.endsWith(File.separator)) {
            filePath = filePath + File.separator;
        }

        // 提取URL前缀的路径部分（去掉协议和域名）
        String urlPattern = publicUrlPrefix;
        if (urlPattern.startsWith("http://") || urlPattern.startsWith("https://")) {
            // 去掉协议部分，例如 http://localhost:8080 -> /ossV2/public
            urlPattern = urlPattern.substring(urlPattern.indexOf("/", urlPattern.indexOf("://") + 3));
        }

        // 确保URL模式以/**结尾
        if (!urlPattern.endsWith("/")) {
            urlPattern = urlPattern + "/";
        }
        urlPattern = urlPattern + "**";

        // 添加资源映射
        registry.addResourceHandler(urlPattern)
                .addResourceLocations("file:" + filePath);

        System.out.println("ossV2 资源映射已配置: " + urlPattern + " -> " + filePath);
    }
}
