package vip.angryant.framework.aspectj;


import com.alibaba.fastjson.JSON;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import vip.angryant.common.utils.AESUtil;
import vip.angryant.common.utils.security.Md5Utils;
import vip.angryant.framework.aspectj.lang.annotation.AngryantApi;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.service.ISysSiteSettingService;

import javax.servlet.http.HttpServletResponse;

/**
 * @AngryantApi 注解的接口 自动加密和签名
 */
@Aspect
@Component
@Order(2)
public class AngryanApiResponseAspect {

    @Autowired
    private ISysSiteSettingService sysSiteSettingService;

    @AfterReturning(
            pointcut = "@annotation(angryantApi)",
            returning = "result"
    )
    public Object signResponse(JoinPoint jp, AngryantApi angryantApi, Object result) {

        // 1. 数据加密
        if (angryantApi.encrypt() && result instanceof AjaxResult) {
            AjaxResult respnseData = (AjaxResult) result;

            Integer code = (int) respnseData.get(AjaxResult.CODE_TAG);
            if (code!= null && code != 200) {
                return result;
            }


            Object data = respnseData.get(AjaxResult.DATA_TAG);
            String apiSecret = sysSiteSettingService.getApiSecret();

            if(data == null){
                return result;
            }

            String str =null ;
            if(!(data instanceof String)){
                String jsonStr = JSON.toJSONString(data);
                str = AESUtil.aesEncrypt(jsonStr, apiSecret);
            }else{
                str = AESUtil.aesEncrypt((String) data, apiSecret);
            }

            Long timestamp = System.currentTimeMillis();
            String newStr = str + timestamp + apiSecret;

            String currSign = Md5Utils.hash(newStr);

            // 2. 生成响应签名
            HttpServletResponse response = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getResponse();

            response.addHeader("sign",currSign);
            response.addHeader("timestamp",String.valueOf(timestamp));

//            AngryantRespnseData<String> newRespnseData = new AngryantRespnseData();
            respnseData.put(AjaxResult.DATA_TAG,str);
            return respnseData;
        }


        return result;
    }
}
