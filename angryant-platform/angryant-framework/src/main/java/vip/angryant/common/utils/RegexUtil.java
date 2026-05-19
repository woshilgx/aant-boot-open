package vip.angryant.common.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年10月16日 11:17:00
 */
public class RegexUtil {
    /**
     * 中国手机号码
     **/
    public static final String CHINA_PHONE = "^((13[0-9])|(14[0,1,4-9])|(15[0-3,5-9])|(16[2,5,6,7])|(17[0-8])|(18[0-9])|(19[0-3,5-9]))\\d{8}$";

    /**
     * 中国身份证
     */
    public static final String ID_CARD = "^[1-9]\\d{5}[1-9]\\d{3}((0\\d)|(1[0-2]))(([0|1|2]\\d)|3[0-1])\\d{3}([\\d|x|X]{1})$";

    /**
     * 等保二级密码 密码至少8位，包含数字、大写字母、小写字母、特殊字符中的3种及以上
     */
    public static final String PASSWORD = "^(?![a-zA-Z]+$)(?![A-Z0-9]+$)(?![A-Z\\\\W_!@#$%^&*`~()-+=]+$)(?![a-z0-9]+$)(?![a-z\\\\W_!@#$%^&*`~()-+=]+$)(?![0-9\\\\W_!@#$%^&*`~()-+=]+$)[a-zA-Z0-9\\\\W_!@#$%^&*`~()-+=]{8,16}$";

    public static boolean match(String reg, String val) {
        return Pattern.matches(reg,val);
    }

    public static void main(String[] args) {
        System.out.println(Pattern.matches(RegexUtil.CHINA_PHONE, "131489552831"));

        System.out.println(Pattern.matches(ID_CARD, "4414271987101611180"));

        System.out.println(match("123123",ID_CARD));


    }
}
