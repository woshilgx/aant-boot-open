package vip.angryant.framework.interceptor;

import com.alibaba.fastjson.JSONObject;

public interface ISmsSender {
     boolean sendValidCode(String mobile, String busCode, JSONObject data);

}
