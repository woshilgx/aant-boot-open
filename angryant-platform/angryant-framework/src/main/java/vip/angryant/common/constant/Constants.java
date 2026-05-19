package vip.angryant.common.constant;

import io.jsonwebtoken.Claims;

/**
 * 通用常量信息
 *
 * @author lgx
 * @date 2020-04-30
 */
public class Constants
{
    /**
     * UTF-8 字符集
     */
    public static final String UTF8 = "UTF-8";

    /**
     * 通用成功标识
     */
    public static final String SUCCESS = "0";

    /**
     * 通用失败标识
     */
    public static final String FAIL = "1";

    /**
     * 登录成功
     */
    public static final String LOGIN_SUCCESS = "Success";

    /**
     * 注销
     */
    public static final String LOGOUT = "Logout";

    /**
     * 登录失败
     */
    public static final String LOGIN_FAIL = "Error";

    /**
     * 验证码 redis key
     */
    public static final String CAPTCHA_CODE_KEY = "captcha_codes:";


    /**
     * 验证码登录
     */
    public static final String CAPTCHA_CODE_KEY_LOGIN = "captcha_codes_login:";



    /**
     * 登录用户 redis key
     */
    public static final String LOGIN_TOKEN_KEY = "login_tokens:";

    public static final String ONLING_KEY = "ONLING_KEY:";

    /**
     * 验证码有效期（分钟）
     */
    public static final Integer CAPTCHA_EXPIRATION = 2;

    /**
     * 令牌
     */
    public static final String TOKEN = "token";
    public static final String REFRESH_TOKEN = "refresh_token";

    /**
     * 令牌前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * 令牌前缀
     */
    public static final String LOGIN_USER_KEY = "login_user_key";

    /**
     * 当用户登录key 20221105 xhq
     */
    public static final String LOGIN_USER_SINGLE_LOGIN_KEY = "LOGIN_USER_SINGLE_LOGIN_KEY";

    /**
     * 当用户是否被踢出标记 20221105 xhq
     */
    public static final String LOGIN_USER_SINGLE_LOGIN_OUT_FLAG_KEY = "LOGIN_USER_SINGLE_LOGIN_OUT_FLAG_KEY";
    /**
     * userId 快速找到对应的tokenKey 20231227 xhq
     */
    public static final String TOKEN_KEY_USER_ID = "TOKEN_KEY_USER_ID:";

    /**
     * 用户ID
     */
    public static final String JWT_USERID = "userid";

    /**
     * 用户名称
     */
    public static final String JWT_USERNAME = Claims.SUBJECT;

    /**
     * 用户头像
     */
    public static final String JWT_AVATAR = "avatar";

    /**
     * 创建时间
     */
    public static final String JWT_CREATED = "created";

    /**
     * 用户权限
     */
    public static final String JWT_AUTHORITIES = "authorities";

    /**
     * 资源映射路径 前缀
     */
    public static final String RESOURCE_PREFIX = "/profile";

    /**
     * 注册
     */
    public static final String REGISTER = "Register";


    /**
     * 租户模式下的token 数据源
     */
    public static final String TENANT_DATASOURCE_KEY = "datasource";
}
