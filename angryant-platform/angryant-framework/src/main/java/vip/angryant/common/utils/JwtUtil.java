package vip.angryant.common.utils;

import cn.hutool.core.lang.UUID;
import io.jsonwebtoken.*;
import org.apache.commons.codec.binary.Base64;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Date;
import java.util.Map;


public class JwtUtil {

    /**
     * 加密类型 三个值可取 HS256  HS384  HS512
     */
    private static final SignatureAlgorithm JWT_ALG = SignatureAlgorithm.HS256;

    /**
     * @param secret 秘钥
     * @param sec    过期时间
     * @param map    数据
     * @param sub    jwt所面向的用户
     * @param aud    接收jwt的一方
     * @param jti    jwt的唯一身份标识，主要用来作为一次性token,从而回避重放攻击
     * @param iss    jwt签发者
     * @return
     */
    public static String build(String secret, Long sec, Map map, String sub, String aud, String jti, String iss) {
        final JwtBuilder builder = Jwts.builder();
        if (map != null && !map.isEmpty()) {
            builder.setClaims(map);
        }
        String token = builder
                .signWith(JWT_ALG, generateKey(secret))
                .setSubject(sub)
                .setAudience(aud)
                .setId(jti)
                .setIssuer(iss)
                .setNotBefore(new Date(System.currentTimeMillis()))
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + (sec * 1000)))
                .compact();
        return token;
    }

    /**
     *
     * @author hqingx@qq.com
     * @date 2022-02-11 15:25
     * @param secret
     * @param sec
     * @param map
     * @param sub
     * @param aud
     * @param version 版本
     * @param jti
     * @param iss

     * @return java.lang.String
     **/
    public static String build(String secret, Long sec, Map map, String sub, String aud, Integer version,String jti, String iss) {
        final JwtBuilder builder = Jwts.builder();
        if (map != null && !map.isEmpty()) {
            builder.setClaims(map);
        }
        String token = builder
                .signWith(JWT_ALG, generateKey(secret))
                .setSubject(sub)
                .setAudience(aud)
                .setId(jti)
                .setIssuer(iss)
                .setNotBefore(new Date(System.currentTimeMillis()))
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + (sec * 1000)))
                .claim("version",version)
                .compact();
        return token;
    }

    public static String build(String secret, Long sec, Map map, String sub, String customerId) {
        return build(secret, sec, map, sub, customerId, UUID.fastUUID().toString(), "angryant");
    }

    /**
     * * 解析token
     * * 可根据Jws<Claims>   获取  header|body|getSignature三部分数据
     * * @param token token字符串
     * * @return Jws
     */
    public static Jws<Claims> parseToken(String token, String secret) {
        if(StringUtils.isBlank(token)) {
            return null;
        }
        // 移除 token 前的"Bearer#"字符串
        // 解析 token 字符串
        return Jwts.parser().setSigningKey(generateKey(secret)).parseClaimsJws(token);
    }

    private static Key generateKey(String secret) {
        // 将将密码转换为字节数组
        byte[] bytes = Base64.decodeBase64(secret);
        // 根据指定的加密方式，生成密钥
        return new SecretKeySpec(bytes, JWT_ALG.getJcaName());
    }

    /**
     * 校验token,校验是否是本服务器的token
     *
     * @param token token字符串
     * @return boolean
     */
    public static Boolean checkToken(String token,String secret) {
        Jws<Claims> ret = parseToken(token,secret);
        if(ret == null){
            return false;
        }
        return parseToken(token,secret).getBody() != null;
    }

    public static void main(String[] args) {
        String jwt = build("dsffghgjfdsazdsfghg", 11111L, null, "teacher", "customerid", "uuid", "angruant");
        System.out.println(jwt);
        Jws<Claims> ret = parseToken(jwt, "dsffghgjfdsazdsfghg");
        System.out.println(ret.getBody().getIssuer());
        System.out.println(ret.getBody().getSubject());
        System.out.println(ret.getBody().getAudience());

    }

}
