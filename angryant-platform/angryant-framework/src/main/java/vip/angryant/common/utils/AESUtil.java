package vip.angryant.common.utils;


import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Base64Utils;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年05月17日 21:15:00
 */

@Slf4j
public class AESUtil {

    /**
     * AES解密
     *
     * @param encryptStr 密文
     * @param decryptKey 秘钥，必须为16个字符组成
     * @return 明文
     * @throws Exception
     */
    public static String aesDecrypt(String encryptStr, String decryptKey) {

        try {
            if (StringUtils.isEmpty(encryptStr) || StringUtils.isEmpty(decryptKey)) {
                return null;
            }

            byte[] encryptByte = Base64Utils.decode(encryptStr.getBytes());
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(decryptKey.getBytes(), "AES"));
            byte[] decryptBytes = cipher.doFinal(encryptByte);
            return new String(decryptBytes);
        } catch (Exception e) {
            log.error("解密失败");
            e.printStackTrace();
        }
        return "";
    }

    /**
     * AES加密
     *
     * @param content    明文
     * @param encryptKey 秘钥，必须为16个字符组成
     * @return 密文
     * @throws Exception
     */
    public static String aesEncrypt(String content, String encryptKey) {

        try {
            if (StringUtils.isEmpty(content) || StringUtils.isEmpty(encryptKey)) {
                return null;
            }

            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(encryptKey.getBytes(), "AES"));

            byte[] encryptStr = cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));
            return Base64Utils.encodeToString(encryptStr);
        } catch (Exception e) {
            log.error("加密失败");
            e.printStackTrace();
        }
        return "";
    }

    public static void main(String[] args) throws Exception {

        // b8b3b0baf2c84fc18761f39ac0bcc680,83cb8acd16427a18
        String code = "9rf5vM3IxqpnVDbI6DZlHg==";
//        String e = AESUtil.decrypt(code, "b8b3b0baf2c84fc18761f39ac0bcc680", "83cb8acd16427a18");
//        System.out.println("密文 : " + e);
//        String content = "7mv2MJPHj1o/rdar1I4i0Q==";
//        String key = "sN1DEJAVZNf3OdM3";
//        String vi = "GDHgt7hbKpsIR4b4";
//
//        System.out.println("原文 : root");
//
        String f = AESUtil.aesEncrypt("abcABC123", "b8b3b0baf2c84fc18761f39ac0bcc680");
        System.out.println("解密 : " + f);
    }

}
