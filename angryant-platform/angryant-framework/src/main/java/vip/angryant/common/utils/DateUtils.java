package vip.angryant.common.utils;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import org.apache.commons.lang3.time.DateFormatUtils;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.lang.management.ManagementFactory;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 时间工具类
 *
 * @author lgx
 * @date 2020-04-30
 */
public class DateUtils extends org.apache.commons.lang3.time.DateUtils {
    public static String YYYY = "yyyy";

    public static String YYYY_MM = "yyyy-MM";

    public static String YYYY_MM_DD = "yyyy-MM-dd";

    public static String YYYYMMDDHHMMSS = "yyyyMMddHHmmss";

    public static String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";

    private static String[] parsePatterns = {
            "yyyy-MM-dd", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM",
            "yyyy/MM/dd", "yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd HH:mm", "yyyy/MM",
            "yyyy.MM.dd", "yyyy.MM.dd HH:mm:ss", "yyyy.MM.dd HH:mm", "yyyy.MM"};

    /**
     * 获取当前Date型日期
     *
     * @return Date() 当前日期
     */
    public static Date getNowDate() {
        return new Date();
    }

    /**
     * 获取当前日期, 默认格式为yyyy-MM-dd
     *
     * @return String
     */
    public static String getDate() {
        return dateTimeNow(YYYY_MM_DD);
    }

    public static final String getTime() {
        return dateTimeNow(YYYY_MM_DD_HH_MM_SS);
    }

    public static final String dateTimeNow() {
        return dateTimeNow(YYYYMMDDHHMMSS);
    }

    public static final String dateTimeNow(final String format) {
        return parseDateToStr(format, new Date());
    }

    public static final String dateTime(final Date date) {
        return parseDateToStr(YYYY_MM_DD, date);
    }

    public static final String parseDateToStr(final String format, final Date date) {
        return new SimpleDateFormat(format).format(date);
    }

    public static final Date dateTime(final String format, final String ts) {
        try {
            return new SimpleDateFormat(format).parse(ts);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 日期路径 即年/月/日 如2018/08/08
     */
    public static final String datePath() {
        Date now = new Date();
        return DateFormatUtils.format(now, "yyyy/MM/dd");
    }

    /**
     * 日期路径 即年/月/日 如201808/08
     */
    public static final String datePathByMonth() {
        Date now = new Date();
        return DateFormatUtils.format(now, "yyyyMM/dd");
    }

    /**
     * 日期路径 即年/月/日 如20180808
     */
    public static final String dateTime() {
        Date now = new Date();
        return DateFormatUtils.format(now, "yyyyMMdd");
    }

    /**
     * 日期型字符串转化为日期 格式
     */
    public static Date parseDate(Object str) {
        if (str == null) {
            return null;
        }
        try {
            return parseDate(str.toString(), parsePatterns);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * 获取服务器启动时间
     */
    public static Date getServerStartDate() {
        long time = ManagementFactory.getRuntimeMXBean().getStartTime();
        return new Date(time);
    }

    /**
     * 计算两个时间差
     */
    public static String getDatePoor(Date endDate, Date nowDate) {
        long nd = 1000 * 24 * 60 * 60;
        long nh = 1000 * 60 * 60;
        long nm = 1000 * 60;
        // long ns = 1000;
        // 获得两个时间的毫秒时间差异
        long diff = endDate.getTime() - nowDate.getTime();
        // 计算差多少天
        long day = diff / nd;
        // 计算差多少小时
        long hour = diff % nd / nh;
        // 计算差多少分钟
        long min = diff % nd % nh / nm;
        // 计算差多少秒//输出结果
        // long sec = diff % nd % nh % nm / ns;
        return day + "天" + hour + "小时" + min + "分钟";
    }



    /**
     * 获取几小时之前时间
     * <br/>author: lgx
     * <br/>date: 2020/12/9
     *
     * @param ihour
     * @return java.lang.String
     */
    public static String getBeforeByHourTime(int ihour) {
        String returnstr = "";
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, calendar.get(Calendar.HOUR_OF_DAY) - ihour);
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        returnstr = df.format(calendar.getTime());
        return returnstr;
    }

    /**
     * 获取当当天结束还剩余的秒数
     *
     * @param
     * @return int
     * @author xhq
     * @date 2021-06-22 10:34
     **/
    public static int getLastSecToday() {
        Calendar c = Calendar.getInstance();
        Date now = c.getTime();
        c.set(Calendar.HOUR_OF_DAY, 23);
        c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 60);
        c.set(Calendar.MILLISECOND, 0);

        long sub = c.getTime().getTime() - now.getTime();
        Long ret = sub / 1000;
        return ret.intValue();
    }

    /**
     * 获取指定年份的头尾2天
     *
     * @param year 指定年份
     * @return java.util.List<java.util.Date>
     * @author hqingx@qq.com
     * @date 2021-12-24 11:12
     **/
    public static List<Date> getYearBetween(int year) {
        List<Date> ret = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, 0);
        calendar.set(Calendar.DATE, 1);

        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 1);

        ret.add(calendar.getTime());
        calendar.add(Calendar.MONTH, 12);

        calendar.add(Calendar.MILLISECOND, -1);
        ret.add(calendar.getTime());
        return ret;
    }

    /**
     * 获取当前的前后2点范围
     *
     * @param
     * @return java.util.List<java.util.Date>
     * @author hqingx@qq.com
     * @date 2022-04-11 23:37
     **/
    public static List<Date> getDateBetween() {
        List<Date> ret = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        ret.add(calendar.getTime());
        calendar.add(Calendar.HOUR_OF_DAY, 24);
        calendar.add(Calendar.MILLISECOND, -1);
        ret.add(calendar.getTime());
        return ret;
    }

    /**
     * 获取指定月份的头尾 到毫秒
     *
     * @param month yyyy-MM
     * @return java.util.List<java.util.Date>
     * @author hqingx@qq.com
     * @date 2022-01-23 22:12
     **/
    public static List<Date> getMonthEndToEnd(String month) {
        String str[] = month.split("-");
        List<Date> ret = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, Integer.valueOf(str[0]));
        calendar.set(Calendar.MONTH, Integer.valueOf(str[1]) - 1);
        calendar.set(Calendar.DATE, 1);

        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // 第一天时间
        ret.add(calendar.getTime());

        calendar.add(Calendar.MONTH, 1);
        calendar.add(Calendar.MILLISECOND, -1);
        ret.add(calendar.getTime());
        return ret;
    }

    /**
     * 计算年龄
     *
     * @param bitthday 生日
     * @return int
     * @author hqingx@qq.com
     * @date 2022-01-12 15:19
     **/
    public static int calAge(Date bitthday) {
        Calendar c = Calendar.getInstance();
        int y1 = c.get(Calendar.YEAR);
        int m1 = c.get(Calendar.MONTH);
        int d1 = c.get(Calendar.DATE);

        c.setTime(bitthday);
        int y2 = c.get(Calendar.YEAR);
        int m2 = c.get(Calendar.MONTH);
        int d2 = c.get(Calendar.DATE);

        int y3 = y1 - y2;
        int m3 = m1 - m2;
        int d3 = d1 - d2;

        if (m3 < 0) {
            return y3 - 1;
        }
        if (m3 > 0) {
            return y3;
        }

        if (d3 < 0) {
            return y3 - 1;
        }

        return y3;

    }

    /**
     * 根据身份证号码获取生日
     *
     * @param idCard
     * @return java.util.Date
     * @author hqingx@qq.com
     * @date 2022-05-04 17:51
     **/
    public static Date getBirthdayByIdCard(@NotBlank String idCard) {

        try {
            String dateStr = idCard.substring(6, 14);
            DateFormat df = new SimpleDateFormat("yyyyMMdd");
            return df.parse(dateStr);
        }catch (Exception e){
            e.printStackTrace();
        }
        return new Date();
    }

    public static void main(String[] args) throws ParseException {

        String dateStr1 = "2023-12-18 22:33:23";
        Date date1 = DateUtil.parse(dateStr1);

        String dateStr2 = "2017-03-01 23:33:23";
        Date date2 = DateUtil.parse(dateStr2);

        long betweenDay = DateUtil.between(date1, new Date(), DateUnit.SECOND,false);
        System.out.println(betweenDay);
    }
}
