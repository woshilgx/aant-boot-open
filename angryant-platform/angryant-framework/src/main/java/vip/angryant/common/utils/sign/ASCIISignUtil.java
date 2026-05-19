package vip.angryant.common.utils.sign;

import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/**
 * 参数名按ASCII码 签名(微信规范签名)
 * <br/>Author: lgx
 * <br/>date: 2020/6/5
 * <br/>Version: 1.0
 */
public class ASCIISignUtil {


    /**
    * 对参数进行排序
    *<br/>author: lgx
    *<br/>date: 2020/6/12
     * @param params
     * @param key
    * @return java.lang.String
    */
    public static String ASCIISort(Map params, String key){
        StringBuffer sbkey = new StringBuffer();
        // entrySet 所有参与传参的参数按照accsii排序（升序）
        Set es = params.entrySet();
        Iterator it = es.iterator();

        while (it.hasNext()) {
            Map.Entry entry = (Map.Entry) it.next();
            String k = (String) entry.getKey();
            Object v = entry.getValue();
            //空值不传递，不参与签名组串
            if (null != v && !"".equals(v)) {
                sbkey.append(k + "=" + v + "&");
            }
        }

        sbkey = sbkey.append("key=" + key);
        System.out.println(sbkey);
        return  sbkey.toString();
    }

    /**
     * sign 签名 （参数名按ASCII码从小到大排序（字典序）+key+MD5+转大写签名）
     *
     * @return
     */
    public static String createSign(Map params, String key) {

        StringBuffer sbkey = new StringBuffer();
        // entrySet 所有参与传参的参数按照accsii排序（升序）
        Set es = params.entrySet();
        Iterator it = es.iterator();

        while (it.hasNext()) {
            Map.Entry entry = (Map.Entry) it.next();
            String k = (String) entry.getKey();
            Object v = entry.getValue();
            //空值不传递，不参与签名组串
            if (null != v && !"".equals(v)) {
                sbkey.append(k + "=" + v + "&");
            }
        }

        sbkey = sbkey.append("key=" + key);
        System.out.println(sbkey);
        //MD5加密,结果转换为大写字符
        String sign = encodeByMD5(sbkey.toString()).toUpperCase();
        return sign;
    }

    /**
     * 对字符串进行MD5加密
     *
     * @param str 需要加密的字符串
     * @return 小写MD5字符串 32位
     */
    public static String encodeByMD5(String str) {
        MessageDigest digest;

        try {
            digest = MessageDigest.getInstance("MD5");
            digest.update(str.getBytes("UTF-8"));
            return new BigInteger(1, digest.digest()).toString(16);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return  null;
    }

    public static void main(String[] args) {

        //appid=wxd930ea5d5a258f4f
        // &body=test
        // &device_info=1000
        // &mch_id=10000100
        // &nonce_str=ibuaiVcKdpRxkhJA
        // &key=192006250b4c09247ec02edce69f6a2d
        SortedMap <String, Object> params = new TreeMap <>();
       // access_key=6C1D93BC7DC2EA6186B14D148B8A2C8D&fee_type=CNY&jump_url=http://eg.angr
       // yant.vip&notify_url=http://eg.angryant.vip&out_trade_no=6e7a52ad41d6454f9e8fb2df
       // faaaa46c&pay_way=weixin&tname=10P 话费&tprice=0.1&ts=1591985430679&key=F64B3371E
       // 279F7922A2F62768E3B6E46
      //          >>>>>>>E833DE862C74A0CB72E2DFDC368ADE70
        params.put("access_key", "6C1D93BC7DC2EA6186B14D148B8A2C8D");
        params.put("fee_type", "CNY");
        params.put("jump_url", "http://eg.angryant.vip");
        params.put("otify_url", "http://eg.angryant.vip");
        params.put("out_trade_no", "6e7a52ad41d6454f9e8fb2dffaaaa46c");
        params.put("weixin", "weixin");
        params.put("tname", "10P 话费");
        params.put("tprice", "0.1");
        params.put("ts","1591985430679");
        String sign = createSign(params, "F64B3371E279F7922A2F62768E3B6E46");
        //9C5719D2CE48B8875101722D3A792434
        System.out.println(sign);
    }

}
