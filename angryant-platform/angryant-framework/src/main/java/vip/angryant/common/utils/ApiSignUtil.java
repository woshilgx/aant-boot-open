package vip.angryant.common.utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 开放API签名工具类（HMAC-SHA256）
 *
 * @author lgx
 * @date 2026-04-03
 */
public class ApiSignUtil {

    private static final String HMAC_SHA256 = "HmacSHA256";

    /**
     * 生成签名
     *
     * @param params 请求参数（不包含sign）
     * @param secret 应用密钥
     * @return 签名字符串（十六进制）
     */
    public static String generateSign(Map<String, String> params, String secret) {
        String signString = buildSignString(params);
        return hmacSha256(signString, secret);
    }

    /**
     * 验证签名
     *
     * @param params 请求参数（不包含sign）
     * @param secret 应用密钥
     * @param sign   待验证的签名
     * @return 是否一致
     */
    public static boolean verifySign(Map<String, String> params, String secret, String sign) {
        if (StringUtils.isEmpty(sign)) {
            return false;
        }
        String calculated = generateSign(params, secret);
        return calculated.equals(sign);
    }

    /**
     * 构建待签名字符串
     * 参数按字典序排序，排除sign和file，拼接为 key1=value1&key2=value2&...
     *
     * @param params 请求参数
     * @return 待签名字符串
     */
    public static String buildSignString(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return "";
        }
        List<String> keys = new ArrayList<>(params.keySet());
        keys.removeIf(key -> "sign".equalsIgnoreCase(key) || "file".equalsIgnoreCase(key));
        Collections.sort(keys);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < keys.size(); i++) {
            String key = keys.get(i);
            String value = params.get(key);
            if (value == null) {
                value = "";
            }
            if (i > 0) {
                sb.append("&");
            }
            sb.append(key).append("=").append(value);
        }
        return sb.toString();
    }

    /**
     * HMAC-SHA256签名
     */
    private static String hmacSha256(String data, String key) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("HMAC-SHA256签名失败", e);
        }
    }

    /**
     * 字节数组转十六进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
