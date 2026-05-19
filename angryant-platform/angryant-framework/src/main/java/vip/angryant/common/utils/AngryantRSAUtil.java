package vip.angryant.common.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import vip.angryant.framework.redis.RedisCache;

import javax.annotation.PostConstruct;
import javax.crypto.Cipher;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

/**
 * RSA 加解密工具类，支持密钥对缓存及自动刷新
 */
@Component
public class AngryantRSAUtil {
    private static final String PUBLIC_KEY_CACHE = "RSA_PUBLIC_KEY";
    private static final String PRIVATE_KEY_CACHE = "RSA_PRIVATE_KEY";
    private static final String RSA_ALGORITHM = "RSA";
    private static final String TRANSFORMATION = "RSA/ECB/PKCS1Padding";
    private static final int KEY_SIZE = 2048;
    private static final int KEY_EXPIRE_DAYS = 30;

    @Autowired
    private RedisCache redisCache;

    private PublicKey publicKey;
    private PrivateKey privateKey;

    @PostConstruct
    public void init() {
        try {
            String publicKeyBase64 = redisCache.getCacheObject(PUBLIC_KEY_CACHE);
            String privateKeyBase64 = redisCache.getCacheObject(PRIVATE_KEY_CACHE);

            if (StringUtils.isBlank(publicKeyBase64) || StringUtils.isBlank(privateKeyBase64)) {
                generateAndStoreKeyPair();
            } else {
                loadKeysFromCache(publicKeyBase64, privateKeyBase64);
            }
        } catch (GeneralSecurityException e) {
            throw new SecurityException("Failed to initialize RSA keys", e);
        }
    }

    private void generateAndStoreKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(RSA_ALGORITHM);
        keyPairGenerator.initialize(KEY_SIZE);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();

        byte[] publicKeyBytes = keyPair.getPublic().getEncoded();
        byte[] privateKeyBytes = keyPair.getPrivate().getEncoded();

        String publicKeyBase64 = Base64.getEncoder().encodeToString(publicKeyBytes);
        String privateKeyBase64 = Base64.getEncoder().encodeToString(privateKeyBytes);

        redisCache.setCacheObject(PUBLIC_KEY_CACHE, publicKeyBase64, KEY_EXPIRE_DAYS, TimeUnit.DAYS);
        redisCache.setCacheObject(PRIVATE_KEY_CACHE, privateKeyBase64, KEY_EXPIRE_DAYS, TimeUnit.DAYS);

        this.publicKey = keyPair.getPublic();
        this.privateKey = keyPair.getPrivate();
    }

    private void loadKeysFromCache(String publicKeyBase64, String privateKeyBase64)
            throws GeneralSecurityException {
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);

        X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec(
                Base64.getDecoder().decode(publicKeyBase64)
        );
        this.publicKey = keyFactory.generatePublic(publicKeySpec);

        PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(
                Base64.getDecoder().decode(privateKeyBase64)
        );
        this.privateKey = keyFactory.generatePrivate(privateKeySpec);
    }

    public String getPublicKey() {
        return Base64.getEncoder().encodeToString(publicKey.getEncoded());
    }

    public String encrypt(String plainText) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes());
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (GeneralSecurityException e) {
            throw new SecurityException("Encryption failed", e);
        }
    }

    public String decryptFromBase64(String base64CipherText) {
        try {
            byte[] encryptedBytes = Base64.getDecoder().decode(base64CipherText);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            return new String(cipher.doFinal(encryptedBytes));
        } catch (GeneralSecurityException e) {
            throw new SecurityException("Decryption failed", e);
        }
    }
}
