package vip.angryant.framework.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 智慧发配置属性
 *
 * @author fengxuwang
 * @date 2023/04/23
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "oauth.zhihuifa")
public class ZhiHuiFaProperties {

    /**
     * 授权url
     */
    private String authorizeUrl;

    /**
     * clientId
     */
    private String clientId;

    /**
     * clientSecret
     */
    private String clientSecret;

    private String responseType;

    private String scope;

    /**
     * 回调url
     */
    private String redirectUri;

    /**
     * 获取令牌模式一url
     */
    private String tokenUrl;

    /**
     * 获取令牌模式二url
     */
    private String ssoUrl;

    private String grantType;

    /**
     * 用户信息地址
     */
    private String userInfoUrl;

    /**
     * username
     */
    private String username;

    /**
     * 登出url
     */
    private String logoutUrl;

    /**
     * 登出回调url
     */
    private String logoutRedirectUri;

    /**
     * 获取用户账号
     */
    private String checkToken;
}
