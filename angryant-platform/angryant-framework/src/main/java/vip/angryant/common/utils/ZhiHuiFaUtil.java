package vip.angryant.common.utils;

import org.apache.commons.codec.binary.Base64;
import vip.angryant.common.exception.CustomException;

import java.security.MessageDigest;

public class ZhiHuiFaUtil {

    /**
     * 智慧发获取访问令牌(模式一) 请求头
     * @return
     */
    public static String getHeader(String clientId, String clientSecret) {
        String basic = clientId + ":" + encode(clientSecret);
        return "Basic " + cn.hutool.core.codec.Base64.encode(basic);
    }

    /**
     * 智慧发客户端密钥加密
     *
     * @param clientSecret
     * @return
     */
    public static String encode(String clientSecret) {
        try {
            MessageDigest instance = MessageDigest.getInstance("SHA-256");
            byte[] digest = instance.digest(clientSecret.getBytes());
            return new String(Base64.encodeBase64(digest));
        } catch (Exception e) {
            throw new CustomException("智慧发客户密钥加密异常！");
        }
    }
}
