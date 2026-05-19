package vip.angryant.common.utils;

import vip.angryant.framework.web.entity.server.Sys;

import java.util.ArrayList;
import java.util.List;

public class Ten2ThirtySixUtil {

    public static String[] chars = new String[]{"0", "1", "2", "3", "4", "5", "6", "7", "8", "9",
            "a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z"};

    public static String generateShortUuid(long num) {
        StringBuffer shortBuffer = new StringBuffer();
        long B =num;//需转换的数
        long D =36;  //基数
        List<Long> temp=new ArrayList<>();
        //十进制到任意进制，这个数对基数依次取余，倒序输出，在之前正序输出最后一个商
        while (B/D!=0){
            temp.add(B%D);
            B=B/D;
        }

        for(int i=0;i<temp.size();i++) {
            shortBuffer.append(chars[Math.toIntExact(temp.get(i))]);
        }
        return shortBuffer.reverse().toString();
    }

    public static void main(String[] args) throws InterruptedException {

        //System.out.println(new Long(System.currentTimeMillis()).toString());
        System.out.println(generateShortUuid(System.currentTimeMillis()));
        Thread.sleep(10L);
        System.out.println(generateShortUuid(System.currentTimeMillis()));
        Thread.sleep(10L);
        System.out.println(generateShortUuid(System.currentTimeMillis()));
        Thread.sleep(10L);
        System.out.println(generateShortUuid(System.currentTimeMillis()));

    }
}
