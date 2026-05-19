package vip.angryant.common.utils.http;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.XmlUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSON;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.google.common.collect.Maps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.sign.ASCIISignUtil;

import javax.net.ssl.*;
import javax.xml.xpath.XPathConstants;
import java.io.*;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLConnection;
import java.security.cert.X509Certificate;
import java.util.Date;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * 通用http发送方法
 *
 * @author lgx
 * @date 2020-04-30
 */
public class HttpUtils {
    private static final Logger log = LoggerFactory.getLogger(HttpUtils.class);

    /**
     * 向指定 URL 发送GET方法的请求
     *
     * @param url   发送请求的 URL
     * @param param 请求参数，请求参数应该是 name1=value1&name2=value2 的形式。
     * @return 所代表远程资源的响应结果
     */
    public static String sendGet(String url, String param) {
        StringBuilder result = new StringBuilder();
        BufferedReader in = null;
        try {
            String urlNameString = url + "?" + param;
            log.info("sendGet - {}", urlNameString);
            URL realUrl = new URL(urlNameString);
            URLConnection connection = realUrl.openConnection();
            connection.setRequestProperty("accept", "*/*");
            connection.setRequestProperty("connection", "Keep-Alive");
            connection.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
            connection.setRequestProperty("Accept-Charset", "utf-8");
            connection.setRequestProperty("contentType", "utf-8");
            connection.connect();
            in = new BufferedReader(new InputStreamReader(connection.getInputStream(), "utf-8"));
            String line;
            while ((line = in.readLine()) != null) {
                result.append(line);
            }
            log.info("recv - {}", result);
        } catch (ConnectException e) {
            log.error("调用HttpUtils.sendGet ConnectException, url=" + url + ",param=" + param, e);
        } catch (SocketTimeoutException e) {
            log.error("调用HttpUtils.sendGet SocketTimeoutException, url=" + url + ",param=" + param, e);
        } catch (IOException e) {
            log.error("调用HttpUtils.sendGet IOException, url=" + url + ",param=" + param, e);
        } catch (Exception e) {
            log.error("调用HttpsUtil.sendGet Exception, url=" + url + ",param=" + param, e);
        } finally {
            try {
                if (in != null) {
                    in.close();
                }
            } catch (Exception ex) {
                log.error("调用in.close Exception, url=" + url + ",param=" + param, ex);
            }
        }
        return result.toString();
    }

    /**
     * 向指定 URL 发送POST方法的请求
     *
     * @param url   发送请求的 URL
     * @param param 请求参数，请求参数应该是 name1=value1&name2=value2 的形式。
     * @return 所代表远程资源的响应结果
     */
    public static String sendPost(String url, String param) {
        PrintWriter out = null;
        BufferedReader in = null;
        StringBuilder result = new StringBuilder();
        try {
            String urlNameString = url + "?" + param;
            log.info("sendPost - {}", urlNameString);
            URL realUrl = new URL(urlNameString);
            URLConnection conn = realUrl.openConnection();
            conn.setRequestProperty("accept", "*/*");
            conn.setRequestProperty("connection", "Keep-Alive");
            conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
            conn.setRequestProperty("Accept-Charset", "utf-8");
            conn.setRequestProperty("contentType", "utf-8");
            conn.setDoOutput(true);
            conn.setDoInput(true);
            out = new PrintWriter(conn.getOutputStream());
            out.print(param);
            out.flush();
            in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"));
            String line;
            while ((line = in.readLine()) != null) {
                result.append(line);
            }
            log.info("recv - {}", result);
        } catch (ConnectException e) {
            log.error("调用HttpUtils.sendPost ConnectException, url=" + url + ",param=" + param, e);
        } catch (SocketTimeoutException e) {
            log.error("调用HttpUtils.sendPost SocketTimeoutException, url=" + url + ",param=" + param, e);
        } catch (IOException e) {
            log.error("调用HttpUtils.sendPost IOException, url=" + url + ",param=" + param, e);
        } catch (Exception e) {
            log.error("调用HttpsUtil.sendPost Exception, url=" + url + ",param=" + param, e);
        } finally {
            try {
                if (out != null) {
                    out.close();
                }
                if (in != null) {
                    in.close();
                }
            } catch (IOException ex) {
                log.error("调用in.close Exception, url=" + url + ",param=" + param, ex);
            }
        }
        return result.toString();
    }

    public static String sendSSLPost(String url, String param) {
        StringBuilder result = new StringBuilder();
        String urlNameString = url + "?" + param;
        try {
            log.info("sendSSLPost - {}", urlNameString);
            SSLContext sc = SSLContext.getInstance("SSL");
            sc.init(null, new TrustManager[]{new TrustAnyTrustManager()}, new java.security.SecureRandom());
            URL console = new URL(urlNameString);
            HttpsURLConnection conn = (HttpsURLConnection) console.openConnection();
            conn.setRequestProperty("accept", "*/*");
            conn.setRequestProperty("connection", "Keep-Alive");
            conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
            conn.setRequestProperty("Accept-Charset", "utf-8");
            conn.setRequestProperty("contentType", "utf-8");
            conn.setDoOutput(true);
            conn.setDoInput(true);

            conn.setSSLSocketFactory(sc.getSocketFactory());
            conn.setHostnameVerifier(new TrustAnyHostnameVerifier());
            conn.connect();
            InputStream is = conn.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String ret = "";
            while ((ret = br.readLine()) != null) {
                if (ret != null && !ret.trim().equals("")) {
                    result.append(new String(ret.getBytes("ISO-8859-1"), "utf-8"));
                }
            }
            log.info("recv - {}", result);
            conn.disconnect();
            br.close();
        } catch (ConnectException e) {
            log.error("调用HttpUtils.sendSSLPost ConnectException, url=" + url + ",param=" + param, e);
        } catch (SocketTimeoutException e) {
            log.error("调用HttpUtils.sendSSLPost SocketTimeoutException, url=" + url + ",param=" + param, e);
        } catch (IOException e) {
            log.error("调用HttpUtils.sendSSLPost IOException, url=" + url + ",param=" + param, e);
        } catch (Exception e) {
            log.error("调用HttpsUtil.sendSSLPost Exception, url=" + url + ",param=" + param, e);
        }
        return result.toString();
    }

    private static class TrustAnyTrustManager implements X509TrustManager {
        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType) {
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType) {
        }

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[]{};
        }
    }

    private static class TrustAnyHostnameVerifier implements HostnameVerifier {
        @Override
        public boolean verify(String hostname, SSLSession session) {
            return true;
        }
    }

    private final static HostnameVerifier DO_NOT_VERIFY = new HostnameVerifier() {
        public boolean verify(String hostname, SSLSession session) {
            return true;
        }
    };

    private static void trustAllHosts() {
        // Create a trust manager that does not validate certificate chains
        TrustManager[] trustAllCerts = new TrustManager[]{new X509TrustManager() {
            public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                return new java.security.cert.X509Certificate[]{};
            }

            public void checkClientTrusted(X509Certificate[] chain, String authType) {
            }

            public void checkServerTrusted(X509Certificate[] chain, String authType) {
            }
        }};
        // Install the all-trusting trust manager
        try {
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * post https  json 数据
     * <br/>author: lgx
     * <br/>date: 2020/6/14
     *
     * @param url
     * @param params
     * @return java.lang.String
     */
    public static String https(String url, Map<String, Object> params) throws Exception {
        // 构建请求参数
        String result = "";
        PrintWriter out = null;
        BufferedReader in = null;

        String sendString = "";
        if (params != null && params.size() > 0) {
            JSON json = JSONUtil.parse(params);

            System.out.println("发送报文:" + json.toString());
            sendString = json.toString();
        }
        System.out.println("请求连接:" + url);
        System.out.println("发送信息:" + sendString);

        try {
            trustAllHosts();
            URL url2 = new URL(url);

            HttpsURLConnection urlCon = (HttpsURLConnection) url2.openConnection();
            urlCon.setHostnameVerifier(DO_NOT_VERIFY);
            urlCon.setDoOutput(true);
            urlCon.setDoInput(true);
            urlCon.setRequestMethod("POST");
            urlCon.setRequestProperty("accept", "*/*");
            urlCon.setRequestProperty("Content-type", "application/json;charset=UTF-8");
            urlCon.setRequestProperty("Accept-Charset", "utf-8");
            urlCon.setConnectTimeout(180000);//3分钟超时
            // 发送POST请求必须设置如下两行
            urlCon.setDoOutput(true);
            urlCon.setDoInput(true);
            // 获取URLConnection对象对应的输出流
            OutputStream os = urlCon.getOutputStream();
            //参数是键值队  , 不以"?"开始
            os.write(sendString.getBytes("UTF-8"));
            //os.write("googleTokenKey=&username=admin&password=5df5c29ae86331e1b5b526ad90d767e4".getBytes());
            os.flush();
            // 发送请求参数
            //out.print(a);
            // flush输出流的缓冲
            //out.flush();
            // 定义BufferedReader输入流来读取URL的响应

            //System.out.println(urlCon.getInputStream());
            in = new BufferedReader(
                    new InputStreamReader(urlCon.getInputStream(), "UTF-8"));
            String line;
            while ((line = in.readLine()) != null) {
                result += line;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {// 使用finally块来关闭输出流、输入流
            try {
                if (out != null) {
                    out.close();
                }
                if (in != null) {
                    in.close();
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
        return result;
    }

    public static void main(String[] arr) {

//        String out_trade_no = IdUtils.fastSimpleUUID();


        //VsProduct vsProductNew = vsProductService.getById(vsProduct.getId());
        //vsProductNew.setPriceRmb(vsProduct.getPriceRmb());

//        SortedMap<String, Object> paramMap = new TreeMap<>();
//        System.out.println(">>>>>>>>>out_trade_no:"+out_trade_no);
//        paramMap.put("access_key","6C1D93BC7DC2EA6186B14D148B8A2C8D");//由 Fucent 分配的字符串
//        paramMap.put("pay_way","weixin");//pay_way string 是 支付方式：“weixin”或“alipay”
//        //out_trade_no string 否 out_trade_no 可以一起传也可以不传，它必 须唯一，可以用户系统相对应的关系字段
//        paramMap.put("out_trade_no", out_trade_no);//  tname string 是 商户自定义商品名
//        paramMap.put("tname","测试");//  tname string 是 商户自定义商品名
//        //paramMap.put("tprice",String.valueOf(vsProduct.getPriceRmb()));//   tprice string 是 价格，1.02；
//        paramMap.put("tprice", "0.1");
//        //fee_type string 是 CNY 或 PHP，默认“PHP”
//        paramMap.put("fee_type","CNY");
//        //platform string 否 平台信息，如“Fucent”
//        //paramMap.put("platform","");
//        //notify_url string 是
//        //回调通知 URL, 不允许带传参数，商户需要主
//        //动用查单接口查询订单是否成功，不要等待回
//        //调通知，因为有可能异常导致通知没有接收到
//        paramMap.put("notify_url","http://eg.angryant.vip");
//        //jump_url string 是 支付成功后跳转链接
//        paramMap.put("jump_url","http://eg.angryant.vip");
//        //attach_data string 否 自定义附加内容，长度 500 以内的 JSON 字符串
//        //paramMap.put("attach_data","");
//        //extend_params string 否 自定义附加参数：如{“store”:”xxxx”}
//        //paramMap.put("extend_params","");
//        // ts int 是 时间戳
//        long ts = new Date().getTime();
//        paramMap.put("ts",new Date().getTime());
//
//        String key = "F64B3371E279F7922A2F62768E3B6E46";// 需要写成设置
//        String  paramStr = ASCIISignUtil.ASCIISort(paramMap,key);
//        String sign = ASCIISignUtil.encodeByMD5(paramStr).toUpperCase();
//        System.out.println(">>>>>>>"+sign);
//        paramMap.put("sign",sign);

//        paramMap.put("access_key", "6C1D93BC7DC2EA6186B14D148B8A2C8D");
//        paramMap.put("pay_way", "weixin");
//        paramMap.put("out_trade_no", "3875c7576d48415880d3182c2236e7ad");
//        paramMap.put("ts", new Date().getTime());

//        String key = "F64B3371E279F7922A2F62768E3B6E46";// 需要写成设置
//        String paramStr = ASCIISignUtil.ASCIISort(paramMap, key);
//        String sign = ASCIISignUtil.encodeByMD5(paramStr).toUpperCase();
//        System.out.println(">>>>>>>" + sign);
//        paramMap.put("sign", sign);
//        String result = null;
//        try {
//            result = HttpUtils.https("https://pay.bananapay.cn/phl/api/v3.0/Cashier.Payment.QueryOrder", paramMap);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        System.out.println(result);

        //HttpUtils.testGlobe();
        //String id = IdUtil.createSnowflake(0,0).nextIdStr();
        //System.out.println(id);

        //HttpUtils.testApplyRefund();

        //HttpUtils.testGlobeStatus();

        //HttpUtils.testGlobeStatus();

        //{"app_key":"uTOdDKXzTeBFTuD","app_secret":"LIJrPZNcIcepCVB","account":"test","password":"eFSktdfPPMgNPLq"}\
        Map<String,Object> mapObj = Maps.newHashMap();
        mapObj.put("app_key","uTOdDKXzTeBFTuD");
        mapObj.put("app_secret","LIJrPZNcIcepCVB");
        mapObj.put("account","test");
        mapObj.put("password","eFSktdfPPMgNPLq");
        String jsonStr = null;
        try {
            jsonStr = HttpUtils.https("https://localhost:8443/datacenter-app/security/login",mapObj);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println(jsonStr);

    }

    /**
     * 测试公共渠道
     * <br/>author: lgx
     * <br/>date: 2020/6/14
     *
     * @param
     * @return void
     */
    public static void testLoadcentral() {
        //分配的配置
        String rrn = "XXWA" + IdUtil.objectId();
        String uid = "henry143";//
        String loadcentral_secret = "henry143Aa123456";

        //接口要求的参数
        String auth = ASCIISignUtil.encodeByMD5((ASCIISignUtil.encodeByMD5(rrn) + ASCIISignUtil.encodeByMD5(loadcentral_secret)));

        String apiUrl = "https://loadcentral.net/sellapi.do";
        String params = "uid=" + uid + "&auth=" + auth + "&pcode=ZTEST1" + "&to=09477222795" + "&rrn=" + rrn;
        /** SortedMap<String, Object> paramMap = new TreeMap<>();
         paramMap.put("uid", uid);
         paramMap.put("auth", auth);
         paramMap.put("pcode", "ZTEST1");
         paramMap.put("to", "09477222795");
         paramMap.put("rrn", rrn); */

        String result = null;
        try {
            //支付地址需要写配置
            result = HttpUtils.sendSSLPost(apiUrl, params);
        } catch (Exception e) {
            e.printStackTrace();
        }

        log.debug("请求结果:" + result);
        Document docResult = XmlUtil.readXML("<RESULT>" + result + "</RESULT>");
        //结果为“ok”
        Object resp = XmlUtil.getByXPath("//RESULT/RESP", docResult, XPathConstants.STRING);
        System.out.println(String.valueOf(resp));


    }

    /**
     * 测试GlobeStatus
     * <br/>author: lgx
     * <br/>date: 2020/6/14
     * @return void
     */
    public static void testLoadcentralStatus() {
        //分配的配置
        String rrn = "XXWA5ee833791760dc5a60894551";
        String uid = "henry143";//
        String loadcentral_secret = "henry143Aa123456";

        //接口要求的参数
        String auth = ASCIISignUtil.encodeByMD5((ASCIISignUtil.encodeByMD5(rrn) + ASCIISignUtil.encodeByMD5(loadcentral_secret)));

        String apiUrl = "https://loadcentral.net/sellapiinq.do";
        String params = "uid=" + uid + "&auth=" + auth + "&rrn=" + rrn;

        String result = null;
        try {
            //支付地址需要写配置
            result = HttpUtils.sendSSLPost(apiUrl, params);
        } catch (Exception e) {
            e.printStackTrace();
        }

        log.debug("请求结果:" + result);
        Document docResult = XmlUtil.readXML("<RESULT>" + result + "</RESULT>");
        //结果为“ok”
        Object RET = XmlUtil.getByXPath("//RESULT/RET", docResult, XPathConstants.STRING);
        System.out.println(String.valueOf(RET));
    }


    /**
     * 测试Globe
     * <br/>author: lgx
     * <br/>date: 2020/6/14
     *
     * @param
     * @return void
     */
    public static void testGlobe() {

        /**
         $postdata["app_id"] = "KpMpFbg7b7u7oT5899i7oKudpp5bF8ko";
         $postdata["app_secret"] = "aa9dea88520a826278820542b765c9b083d0b8deb34ff850366fbf1b536168a9";
         $postdata["rewards_token"] = "fdtnquW9RIujuEVgGifNBw==";
         $postdata["promo"] = M("list")->where(array("sku_id" => $orderinfo["sku_id"]))->getField("only_product_code");
         //$postdata["promo"]="ACSEASY50";
         $postdata["address"] = $orderinfo["mobile"];
         //$postdata["address"]="09672068268";
         $data = array();
         $data["outboundRewardRequest"] = $postdata;
         $url = "https://devapi.globelabs.com.ph/rewards/v1/transactions/send";
         */

      /**  String apiUrl = "https://devapi.globelabs.com.ph/rewards/v1/transactions/send";

        Map<String, Object> paramMap = Maps.newLinkedHashMap();
        paramMap.put("app_id", "KpMpFbg7b7u7oT5899i7oKudpp5bF8ko");
        paramMap.put("app_secret", "aa9dea88520a826278820542b765c9b083d0b8deb34ff850366fbf1b536168a9");
        paramMap.put("rewards_token", "fdtnquW9RIujuEVgGifNBw==");
        paramMap.put("promo", "ACS10");
        paramMap.put("address", "09158660100");


        Map<String, Object> outboundRewardRequestParam = Maps.newLinkedHashMap();
        outboundRewardRequestParam.put("outboundRewardRequest", paramMap);
        String result = null;
        try {
            //result= HttpUtil.post(apiUrl, outboundRewardRequestParam);
            String sendString = "";
            if (outboundRewardRequestParam != null && outboundRewardRequestParam.size() > 0) {
                JSON json = JSONUtil.parse(outboundRewardRequestParam);

                //System.out.println("发送报文:" + json.toString());
                sendString = json.toString();
            }
            //System.out.println("请求连接:" + url);
            System.out.println("发送信息:" + sendString);

            result = HttpRequest.post(apiUrl)
                    .body(sendString, "application/json;charset=UTF-8")
                    .execute().body();

            result = "{\n" +
                    "  \"outboundRewardRequest\": {\n" +
                    "    \"transaction_id\": 13557140,\n" +
                    "    \"status\": \"Please check your Rewards Callback URI for status\",\n" +
                    "    \"address\": \"09672068268\",\n" +
                    "    \"promo\": \"ACS50\",\n" +
                    "    \"timestamp\": \"Mon, Jun 15 2020 06:51:01 GMT+0000 (UTC)\"\n" +
                    "  }\n" +
                    "}";
            JSONObject jsonObject = JSONUtil.parseObj(result);
            Object error = jsonObject.get("error");

            //说明失败
            if (error != null) {
                System.out.println((String) error);
            } else {
                Object outboundRewardRequest = jsonObject.get("outboundRewardRequest");
                if (outboundRewardRequest != null) {
                    JSONObject resultsObjJson = JSONUtil.parseObj(outboundRewardRequest);
                    String transaction_id = String.valueOf(resultsObjJson.getInt("transaction_id"));
                    System.out.println(transaction_id);
                }
            }

        } catch (Exception e) {
            System.out.println(">>>>>>>>>>>>");
            e.printStackTrace();
        }
        System.out.println(result);*/
    }

    /**
     * 测试GlobeStatus
     * <br/>author: lgx
     * <br/>date: 2020/6/14
     * @return void
     */
    public static void testGlobeStatus() {
        String apiUrl = "https://devapi.globelabs.com.ph/rewards/v1/transactions/status";

        Map<String, Object> paramMap = Maps.newLinkedHashMap();
        paramMap.put("app_id", "KpMpFbg7b7u7oT5899i7oKudpp5bF8ko");
        paramMap.put("app_secret", "aa9dea88520a826278820542b765c9b083d0b8deb34ff850366fbf1b536168a9");
        paramMap.put("rewards_token", "fdtnquW9RIujuEVgGifNBw==");
        paramMap.put("transaction_id", "13654150");

        Map<String, Object> outboundRewardRequestParam = Maps.newLinkedHashMap();
        outboundRewardRequestParam.put("rewardStatusRequest", paramMap);

        String sendString = "";
        if (outboundRewardRequestParam.size() > 0) {
            JSON json = JSONUtil.parse(outboundRewardRequestParam);

            //System.out.println("发送报文:" + json.toString());
            sendString = json.toString();
        }

        System.out.println("发送信息:" + sendString);

        String result = HttpRequest.post(apiUrl)
                .body(sendString, "application/json;charset=UTF-8")
                .execute().body();

        System.out.println(result);
        if (StringUtils.isBlank(result)){

        }
        JSONObject jsonObject = JSONUtil.parseObj(result);
        Object error = jsonObject.get("error");
        //说明失败
        if (error != null) {
            System.out.println((String) error);
        } else {
            Object rewardStatusRequest = jsonObject.get("rewardStatusRequest");
            if (rewardStatusRequest != null) {
                JSONObject resultsObjJson = JSONUtil.parseObj(rewardStatusRequest);
                String status = resultsObjJson.getStr("status");
                Integer statusCode = resultsObjJson.getInt("statusCode");
                if ("Approved".equals(status) && statusCode == 0){
                    //充值成功
                    System.out.println(">>>>>>充值成功");
                }else{
                    //充值失败
                    System.out.println(">>>>>>充值失败");
                }
            }
        }
    }


    /**
     * 测试退款申请
     * <br/>author: lgx
     * <br/>date: 2020/6/14
     *
     * @param
     * @return void
     */
    public static void testApplyRefund() {

        String out_trade_no = "2020061701273607013628116992";


        //VsProduct vsProductNew = vsProductService.getById(vsProduct.getId());
        //vsProductNew.setPriceRmb(vsProduct.getPriceRmb());

        SortedMap<String, Object> paramMap = new TreeMap<>();
        System.out.println(">>>>>>>>>out_trade_no:" + out_trade_no);
        paramMap.put("access_key", "6C1D93BC7DC2EA6186B14D148B8A2C8D");//由 Fucent 分配的字符串
        paramMap.put("pay_way", "weixin");//pay_way string 是 支付方式：“weixin”或“alipay”
        paramMap.put("out_trade_no", out_trade_no);//
        paramMap.put("refund_fee", "0.1");//  退款金额
        paramMap.put("fee_type", "CNY");
        long ts = new Date().getTime();
        paramMap.put("ts", new Date().getTime());

        String key = "F64B3371E279F7922A2F62768E3B6E46";// 需要写成设置
        String paramStr = ASCIISignUtil.ASCIISort(paramMap, key);
        String sign = ASCIISignUtil.encodeByMD5(paramStr).toUpperCase();
        System.out.println(">>>>>>>" + sign);
        paramMap.put("sign", sign);

        String result = null;
        try {
            result = HttpUtils.https("https://pay.bananapay.cn/phl/api/v3.0/Cashier.Payment.ApplyRefund", paramMap);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println(result);

        JSONObject jsonObject = JSONUtil.parseObj(result);
        Object errno = jsonObject.get("errno");
        if ((errno instanceof Integer && (Integer) errno == 0) || (errno instanceof String && "3007".equals(errno))) {
            // =3007 时支付成功,但表中没有保存记录;
            Object resultsObj = jsonObject.get("results");
            JSONObject resultsObjJson = JSONUtil.parseObj(resultsObj);

            String out_refund_no = resultsObjJson.getStr("out_refund_no");
            System.out.println(">>>>>>>>>>" + out_refund_no);
            //插入退款记录

        } else {
            throw new CustomException("申请退款失败！");
        }
    }


    /**
     * 测试退款
     * <br/>author: lgx
     * <br/>date: 2020/6/14
     *
     * @return void
     */
    public static void testVerifyRefund() {

        String out_trade_no = "2020061701273607013628116992";
        String out_refund_no = "C2111S45677692202006182125532164";

        //VsProduct vsProductNew = vsProductService.getById(vsProduct.getId());
        //vsProductNew.setPriceRmb(vsProduct.getPriceRmb());

        SortedMap<String, Object> paramMap = new TreeMap<>();
        System.out.println(">>>>>>>>>out_trade_no:" + out_trade_no);
        paramMap.put("access_key", "6C1D93BC7DC2EA6186B14D148B8A2C8D");//由 Fucent 分配的字符串
        paramMap.put("pay_way", "weixin");//pay_way string 是 支付方式：“weixin”或“alipay”
        paramMap.put("out_trade_no", out_trade_no);//
        paramMap.put("out_refund_no", out_refund_no);//  退款金额
        paramMap.put("refund_mode", "refund_password");
        paramMap.put("refund_pwd", "56781234");
        paramMap.put("operate", "verify");


        long ts = new Date().getTime();
        paramMap.put("ts", new Date().getTime());

        String key = "F64B3371E279F7922A2F62768E3B6E46";// 需要写成设置
        String paramStr = ASCIISignUtil.ASCIISort(paramMap, key);
        String sign = ASCIISignUtil.encodeByMD5(paramStr).toUpperCase();
        System.out.println(">>>>>>>" + sign);
        paramMap.put("sign", sign);

        String result = null;
        try {
            result = HttpUtils.https("https://pay.bananapay.cn/phl/api/v3.0/Cashier.Payment.VerifyRefund", paramMap);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println(result);

        JSONObject jsonObject = JSONUtil.parseObj(result);
        Object errno = jsonObject.get("errno");
        if (errno instanceof Integer && (Integer) errno == 0) {
            // =3007 时支付成功,但表中没有保存记录;
            Object resultsObj = jsonObject.get("results");
            JSONObject resultsObjJson = JSONUtil.parseObj(resultsObj);

            String refund_time = resultsObjJson.getStr("refund_time");
            System.out.println(">>>>>>>>>>" + refund_time);
            //插入退款记录

        } else {
            throw new CustomException("退款失败！");
        }
    }
}