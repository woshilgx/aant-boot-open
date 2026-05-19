package vip.angryant.framework.service.push;

import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.RegistCodeUtil;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.project.system.strategy.factory.RegistorStrategyFactory;

import java.util.concurrent.TimeUnit;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年09月06日 21:41:00
 */
@Component
public class RegistValidCodeManager {

    public static final String REDIS_PRE = "push_sms_code_";

    @Autowired
    private RegistorStrategyFactory registorStrategyFactory;

    @Autowired
    private RedisCache redisCache;

    public String sendValidCode(String phoneNum, String strategy) {
        String key = REDIS_PRE + phoneNum;
        if (redisCache.hasKey(key)) {
            throw new RuntimeException("验证码已经发送，请稍等再试");
        }
        String code = RegistCodeUtil.genRegistCode(6);
        Integer codeTimeout = PropertiesUtil.get("angryant.regist.valid-code-timeout", Integer.class, 600);

        IRegistorSmsService smsService = registorStrategyFactory.getStrategy(strategy);
        smsService.sendRegistValidateVode(phoneNum, code);

        JSONObject param = new JSONObject();
        param.put("code", code);
        redisCache.setCacheObject(key, code, codeTimeout, TimeUnit.SECONDS);
        return code;
    }

    public String getRegistCode(String phoneNum) {
        String key = REDIS_PRE + phoneNum;

        if (!redisCache.hasKey(key)) {
            return null;
        }
        return redisCache.getCacheObject(key);

    }
}
