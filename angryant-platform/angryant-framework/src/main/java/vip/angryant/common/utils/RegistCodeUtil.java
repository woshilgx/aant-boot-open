package vip.angryant.common.utils;

import java.util.Random;

public class RegistCodeUtil {
    public static String genRegistCode(int count){
        StringBuilder stringBuilder = new StringBuilder();

        Random rand =new Random();
        for (int i=0;i<count;i++){
            stringBuilder.append(rand.nextInt(10));
        }
        return stringBuilder.toString();
    }

    public static void main(String[] args) {
//        System.out.println(genRegistCode(6));
//        System.out.println(genRegistCode(6));
//        System.out.println(genRegistCode(6));
//        System.out.println(genRegistCode(6));
//        System.out.println(genRegistCode(6));

    }
}
