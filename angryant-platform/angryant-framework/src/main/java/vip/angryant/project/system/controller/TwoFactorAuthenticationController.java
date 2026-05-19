package vip.angryant.project.system.controller;


import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.angryant.common.annotation.AnonymousAccess;
import vip.angryant.common.annotation.IgnoreSecondValidApi;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.RegistCodeUtil;
import vip.angryant.common.utils.SecurityUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.security.LoginUser;
import vip.angryant.framework.service.push.ITwoFactorAuthenticationSmsSender;
import vip.angryant.framework.web.entity.AjaxResult;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/twoFactorAuth")
public class TwoFactorAuthenticationController {


    @Autowired(required = false)
    private Map<String, ITwoFactorAuthenticationSmsSender> smsSenders;

    @Autowired
    private RedisCache redisCache;

    private final static String pre_key="two_factorauth_sms_code:";

    @RequestMapping("sendCode")
    @IgnoreSecondValidApi
    public AjaxResult sendCode() {
        String code = RegistCodeUtil.genRegistCode(6);
        String redisCode = redisCache.getCacheObject(pre_key + SecurityUtils.getUserId());
        if(StringUtils.isNotBlank(redisCode)){
            return AjaxResult.error("请勿重复发送验证码");
        }
        smsSenders.forEach((k,v)->{
            boolean ret = v.sendSms(code);
            if(ret){
                redisCache.setCacheObject(pre_key + SecurityUtils.getUserId(),code,10, TimeUnit.MINUTES);
            }

        });

        return AjaxResult.success();
    }

    @RequestMapping("validateCode")
    @IgnoreSecondValidApi
    public AjaxResult validateCode(String code) {
        String redisCode = redisCache.getCacheObject(pre_key + SecurityUtils.getUserId());
        if(code.equals(redisCode)){
            redisCache.deleteObject(pre_key + SecurityUtils.getUserId());
            LoginUser loginUser = SecurityUtils.getLoginUser();
            loginUser.setNeedSmsValid(false);
            SecurityUtils.updateLoginUser(loginUser);
            return AjaxResult.success();
        }
        return AjaxResult.error("验证码错误");
    }


}
