package vip.angryant.common.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordUtil {


    @Autowired
    private final static BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public static String encryptPassword(String password) {
        // BCryptPasswordEncoder 加密
        return passwordEncoder.encode(password);
    }

    public static boolean matches(String password,String passwordInDb) {
        // BCryptPasswordEncoder 加密
        return passwordEncoder.matches(password,passwordInDb);
    }
}
