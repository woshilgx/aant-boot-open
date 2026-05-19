package vip.angryant.common.utils;

import cn.hutool.core.util.IdUtil;
import vip.angryant.common.core.lang.UUID;
import vip.angryant.common.exception.BaseException;

import java.util.*;

/**
 * ID生成器工具类
 *
 * @author lgx
 * @date 2020-04-30
 */
public class IdUtils {

    private static final char[] CHAR_36 = {'0','1','2','3','4','5','6','7','8','9','a','b','c','d','e','f','g','h','i','j','k','l','m','n','o','p','q','r','s','t','u','v','w','x','y','z'};

    private static final long year2023minsec;
    static {
        year2023minsec = DateUtils.parseDate("2023-01-01").getTime();
    }

    /**
     * 获取随机UUID
     *
     * @return 随机UUID
     */
    public static String randomUUID() {
        return UUID.randomUUID().toString();
    }

    /**
     * 简化的UUID，去掉了横线
     *
     * @return 简化的UUID，去掉了横线
     */
    public static String simpleUUID() {
        return UUID.randomUUID().toString(true);
    }

    /**
     * 获取随机UUID，使用性能更好的ThreadLocalRandom生成UUID
     *
     * @return 随机UUID
     */
    public static String fastUUID() {
        return UUID.fastUUID().toString();
    }

    /**
     * 简化的UUID，去掉了横线，使用性能更好的ThreadLocalRandom生成UUID
     *
     * @return 简化的UUID，去掉了横线
     */
    public static String fastSimpleUUID() {
        return UUID.fastUUID().toString(true);
    }

    /**
     * YYYYMMDD(日期)+snowflakeId
     * <br/>author: lgx
     * <br/>date: 2020/6/17
     *
     * @return java.lang.String
     */
    public static String snowflakeIdByDate() {
        String id = IdUtil.createSnowflake(0, 0).nextIdStr();
        return DateUtils.parseDateToStr("YYYYMMDD", new Date()) + id;
    }

    /**
     * YYYYMMDD(日期)+snowflakeId
     * <br/>author: lgx
     * <br/>date: 2020/6/17
     *
     * @param workerId     终端ID
     * @param datacenterId 数据中心ID
     * @return java.lang.String
     */
    public static String snowflakeIdByDate(long workerId, long datacenterId) {
        String id = IdUtil.createSnowflake(0, 0).nextIdStr();
        return DateUtils.parseDateToStr("YYYYMMDD", new Date()) + id;
    }

    /**
     * 自定义的id 20位  时间戳加随机数  36进制
     *
     * @param
     * @return java.lang.String
     * @author hqingx@qq.com
     * @date 2022-01-22 23:18
     **/
    public static String customId(int count) {
        if(count <= 8){
            throw new BaseException("全局id不能小于等于8位");
        }



        Long ms = System.currentTimeMillis() - year2023minsec;
        String time = Long.toString(ms,36);
        int last = count - time.length();

        return time + getRandom(last);
    }

    public static String customId20() {
        return customId(20);
    }

    /**
     * xhq
     * 纳秒id 长度只有10
     * @return
     */
    public static String nanoId() {
        return Long.toString(System.nanoTime(),36);
    }

    private static String getRandom(int len) {
        Random random = new Random();
        StringBuffer buffer = new StringBuffer();
        for (int i = 0; i < len; i++) {
            int index = random.nextInt(36);
            buffer.append(CHAR_36[index]);
        }
        return buffer.toString();
    }

    public static void main(String[] Str) throws InterruptedException {
        long t = System.currentTimeMillis() - year2023minsec;

        System.out.println(System.nanoTime());
        System.out.println(System.currentTimeMillis());
        System.out.println(System.nanoTime()/System.currentTimeMillis());


        for (int i=0;i<10000;i++){
            new Thread(new Task()).start();
        }
        Thread.sleep(1000);
    }


    static class Task implements Runnable{

        @Override
        public void run() {
            for (int i=0;i<2;i++){
                System.out.println(Long.toString(System.nanoTime(),62));
            }
        }
    }
}
