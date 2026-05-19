package vip.angryant.common.utils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.text.NumberFormat;

/**
 * @author xhq
 * @version 1.0.0
 * @ClassName NumberUtil.java
 * @Description TODO 数字处理工具
 * @createTime 2021年04月25日 16:06:00
 */
public class NumberUtil {

    public static String dev(Integer p1, Integer p2, int minimumFractionDigits) {
        //获取格式化对象
        NumberFormat nt = NumberFormat.getPercentInstance();
        //设置百分数精确度2即保留两位小数
        nt.setMinimumFractionDigits(minimumFractionDigits);

        double ret = Float.valueOf(p1.toString()) / Float.valueOf(p2.toString());

        return nt.format(ret);
    }


    /**
     *  是否是数字类型
     * @author xhq
     * @date 2021-11-15 22:26
     * @param type

     * @return boolean
     **/
    public static boolean isNumber(Class<?> type) {
        if(Long.class == type){
            return true;
        }

        if(Integer.class == type){
            return true;
        }

        if(Double.class == type){
            return true;
        }

        if(Float.class == type){
            return true;
        }
        if(Short.class == type){
            return true;
        }

        return false;
    }
}
