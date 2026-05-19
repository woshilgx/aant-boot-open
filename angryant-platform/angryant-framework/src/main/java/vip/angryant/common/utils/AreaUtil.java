package vip.angryant.common.utils;

/**
 * 行政区划工具类
 * 第一、二位表示省（自治区、直辖市、特别行政区）。
 *  * 第三、四位表示市（地区、自治州、盟及国家直辖市所属市辖区和县的汇总码）。其中，01-20，51-70表示省直辖市；21-50表示地区（自治州、盟）。
 *  * 第五、六位表示县（市辖区、县级市、旗）。01-18表示市辖区或地区（自治州、盟）辖县级市；21-80表示县（旗）；81-99表示省直辖县级市。
 *  * 第七至九位表示乡、镇（街道办事处）
 *  * 为了更详细地反映乡镇以下区划情况，国家统计局补充了三位表示居委会、村委会的代码。
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年11月23日 13:15:00
 */
public class AreaUtil {
    /**获取所属十分*/
    public static String getParentCode(String code){
        // 居委
        if(code.length() == 12){
            return code.substring(0,9);
        }
        // 乡镇 街道
        if(code.length() == 9){
            return code.substring(0,6);
        }

        // 省，市 ，区
        if(code.length() == 6) {
            String qu = code.substring(4, 6);
            Long qul = Long.valueOf(qu);
            if(qul !=0){ // 区 返回市编码
                return code.substring(0,4) + "00";
            }

            String city = code.substring(2, 4);
            Long cityL = Long.valueOf(city);
            if(cityL !=0){
                return code.substring(0,2) + "0000";
            }
            return "100000";
        }

        return "100000";
    }

    public static void main(String[] args) {
        System.out.println(getParentCode("440605006019"));
    }
}
