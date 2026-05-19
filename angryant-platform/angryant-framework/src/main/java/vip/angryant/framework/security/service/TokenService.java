package vip.angryant.framework.security.service;

import eu.bitwalker.useragentutils.UserAgent;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;
import vip.angryant.common.constant.Constants;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.ServletUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.ip.AddressUtils;
import vip.angryant.common.utils.ip.IpUtils;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.web.entity.server.Sys;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * token验证处理
 *
 * @author lgx
 * @date 2020-04-30
 */
@Component
@Slf4j
public class TokenService {
    protected static final long MILLIS_SECOND = 1000;
    protected static final long MILLIS_MINUTE = 60 * MILLIS_SECOND;
    private static final Long MILLIS_MINUTE_TEN = 20 * 60 * 1000L;
    // 令牌自定义标识
    @Value("${token.header}")
    private String header;
    // 令牌秘钥
    @Value("${token.secret}")
    private String secret;
    // 令牌有效期（默认30分钟）
    @Value("${token.expireTime}")
    private int expireTime;
    @Autowired
    private RedisCache redisCache;

    /**
     * 获取用户身份信息
     *
     * @return 用户信息
     */
    public LoginUser getLoginUser(HttpServletRequest request) {
            // 获取请求携带的令牌
            String token = getToken(request);
            return this.getLoginUser(token);
        }



        public LoginUser getLoginUser(String token) {
            if (StringUtils.isNotEmpty(token)) {
                Claims claims = parseToken(token);
                // 解析对应的权限以及用户信息
                String uuid = (String) claims.get(Constants.LOGIN_USER_KEY);
                String tenant = (String) claims.get(Constants.TENANT_DATASOURCE_KEY);
                String userKey = getTokenKey(uuid);
                LoginUser user = StringUtils.isBlank(tenant) ? redisCache.getCacheObject(userKey) : redisCache.getCacheObject(userKey, tenant);
                return user;
            }
        return null;
    }

    /**
     * 设置用户身份信息
     */
    public void setLoginUser(LoginUser loginUser) {
        if (StringUtils.isNotNull(loginUser) && StringUtils.isNotEmpty(loginUser.getToken())) {
            refreshToken(loginUser);
        }
    }

    /**
     * 刷新令牌有效期
     *
     * @param loginUser 登录信息
     */
    public void refreshToken(LoginUser loginUser) {

        int expireTimeLocal = expireTime;
        // 考虑租户过期的情况
        Date tenantTimeOut = loginUser.getTenantTimeOut();
        if(tenantTimeOut != null){
            if (tenantTimeOut.getTime() < System.currentTimeMillis()){
                expireTimeLocal = 0;
            }else{
                long ms = tenantTimeOut.getTime() - System.currentTimeMillis();
                Long min = ms / 60000;
                expireTimeLocal = Math.min(min.intValue(),expireTime);
            }
        }

        loginUser.setExpireTime(System.currentTimeMillis() + expireTimeLocal * MILLIS_MINUTE);
        // 根据uuid将loginUser缓存
        String userKey = getTokenKey(loginUser.getToken());
        log.debug("userKey={}", userKey);
        log.debug("loginUser.getCustomerType() = {}", loginUser.getCustomerType());
        redisCache.setCacheObject(userKey, loginUser, expireTimeLocal, TimeUnit.MINUTES);
    }

    /**
     * 删除用户身份信息
     */
    public void delLoginUser(String token) {
        if (StringUtils.isNotEmpty(token)) {
            String userKey = getTokenKey(token);
            redisCache.deleteObject(userKey);
        }
    }

    /**
     * 创建令牌
     *
     * @param loginUser 用户信息
     * @return 令牌
     */
    public String createToken(LoginUser loginUser) {
        String token = IdUtils.fastUUID();
        loginUser.setToken(token);
        setUserAgent(loginUser);
        loginUser.setLoginTime(System.currentTimeMillis());
        refreshToken(loginUser);

        Map<String, Object> claims = new HashMap<>();
        claims.put(Constants.LOGIN_USER_KEY, token);
        claims.put(Constants.TENANT_DATASOURCE_KEY, loginUser.getDatasourceCode() == null ? "" : loginUser.getDatasourceCode());

        // 是否单用户登录 上一个登录的token ，如果存在就要踢出(设置标记) 20221105 xhq
        boolean singleLogin = PropertiesUtil.get("token.singleLogin", Boolean.class, false);
        if (singleLogin) {
            String tokenKey = Constants.LOGIN_USER_SINGLE_LOGIN_KEY + loginUser.getUsername();
            String oldToken = redisCache.getCacheObject(tokenKey);
            if (StringUtils.isNotBlank(oldToken)) {
                // 设置接的token为被踢标记
                redisCache.setCacheObject(Constants.LOGIN_USER_SINGLE_LOGIN_OUT_FLAG_KEY + oldToken, 1, expireTime, TimeUnit.MINUTES);
            }
            redisCache.setCacheObject(tokenKey, token, expireTime, TimeUnit.MINUTES);
        }
        // 是否单用户登录 上一个登录的token ，如果存在就要踢出(设置标记) 20221105 xhq


        redisCache.setCacheObject(Constants.TOKEN_KEY_USER_ID + loginUser.getUser().getUserId(), token, expireTime, TimeUnit.MINUTES);

        return createToken(claims);
    }

    /**
     * 刷新令牌
     *
     * @param loginUser 用户信息
     * @return 令牌
     */
    public String createRefreshToken(LoginUser loginUser) {

        String refreshToken = IdUtils.fastSimpleUUID();

        /// 30天的过期时间
        redisCache.setCacheObject(Constants.REFRESH_TOKEN + refreshToken, loginUser, 30, TimeUnit.DAYS);
        return refreshToken;
    }

    public LoginUser getByRefreshToken(String refreshToken) {
        LoginUser loginUser = redisCache.getCacheObject(Constants.REFRESH_TOKEN + refreshToken);
        return loginUser;
    }

    /**
     * 验证令牌有效期，相差不足20分钟，自动刷新缓存
     *
     * @param loginUser 令牌
     * @return 令牌
     */
    public void verifyToken(LoginUser loginUser) {

        long expireTime = loginUser.getExpireTime();
        long currentTime = System.currentTimeMillis();
        if (expireTime - currentTime <= MILLIS_MINUTE_TEN) {
            refreshToken(loginUser);
        }
    }


    /**
     * 验证令牌是否有效
     *
     * @param loginUser 登录用户
     * @return true 有效  false 失效
     */
    public boolean checkToken(LoginUser loginUser) {

        long expireTime = loginUser.getExpireTime();
        long currentTime = System.currentTimeMillis();
        if (expireTime - currentTime <= 0 ) {
            return false;
        }
        return true;
    }

    /**
     * 设置用户代理信息
     *
     * @param loginUser 登录信息
     */
    public void setUserAgent(LoginUser loginUser) {
        UserAgent userAgent = UserAgent.parseUserAgentString(ServletUtils.getRequest().getHeader("User-Agent"));
        String ip = IpUtils.getIpAddr(ServletUtils.getRequest());
        loginUser.setIpaddr(ip);
        loginUser.setLoginLocation(AddressUtils.getRealAddressByIP(ip));
        loginUser.setBrowser(userAgent.getBrowser().getName());
        loginUser.setOs(userAgent.getOperatingSystem().getName());
    }

    /**
     * 从数据声明生成令牌
     *
     * @param claims 数据声明
     * @return 令牌
     */
    private String createToken(Map<String, Object> claims) {
        String token = Jwts.builder()
                .setClaims(claims)
                .signWith(SignatureAlgorithm.HS512, secret).compact();
        return token;
    }

    /**
     * 从令牌中获取数据声明
     *
     * @param token 令牌
     * @return 数据声明
     */
    private Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 从令牌中获取用户名
     *
     * @param token 令牌
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.getSubject();
    }

    /**
     * 获取请求token
     *
     * @param request
     * @return token
     */
    private String getToken(HttpServletRequest request) {
        String token = request.getHeader(header);
        if (StringUtils.isNotEmpty(token) && token.startsWith(Constants.TOKEN_PREFIX)) {
            token = token.replace(Constants.TOKEN_PREFIX, "");
        }
        return token;
    }

    private String getTokenKey(String uuid) {
        return Constants.LOGIN_TOKEN_KEY + uuid;
    }


    /**
     * 20231227 强制下线客户
     */
    public void offline(String userId) {
        String key = Constants.TOKEN_KEY_USER_ID + userId;
        if (redisCache.hasKey(key)) {
            String tokenKey = redisCache.getCacheObject(key);
            redisCache.deleteObject(Constants.LOGIN_TOKEN_KEY + tokenKey);
        }
    }
}
