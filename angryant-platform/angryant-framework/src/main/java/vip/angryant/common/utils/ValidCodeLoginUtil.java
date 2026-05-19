package vip.angryant.common.utils;


import vip.angryant.framework.redis.RedisCache;

import java.util.concurrent.TimeUnit;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年04月30日 12:57:00
 */

public class ValidCodeLoginUtil {
    public static final String SYS_VALID_CODE_LOGIN = "sys_validcode_login_";


    /**
     * 获取用户id的验证码
     *
     * @param redisCache
     * @param phone
     * @return java.lang.String
     * @author xhq
     * @date 2021-04-30 13:02
     **/
    public static String getValidCode(RedisCache redisCache, String phone) {
        String validCode = redisCache.getCacheObject(SYS_VALID_CODE_LOGIN + phone);
        return validCode;
    }


    /**
     * 设置用户的验证码
     *
     * @param redisCache
     * @param phone 用户id
     * @param validCode 验证码
     * @param sec 过期时间 秒
     * @return void
     * @author xhq
     * @date 2021-04-30 13:03
     **/
    public static void setValidCode(RedisCache redisCache, String phone, String validCode, Integer sec) {
        redisCache.setCacheObject(SYS_VALID_CODE_LOGIN + phone, validCode, sec, TimeUnit.SECONDS);
    }
}
