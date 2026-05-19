package vip.angryant.project.system.strategy.factory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.angryant.framework.service.push.IRegistorSmsService;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年09月06日 18:02:00
 */
@Service
public class RegistorStrategyFactory {

    @Autowired(required = false)
    Map<String, IRegistorSmsService> strategyMap = new ConcurrentHashMap<>(16);

    public IRegistorSmsService getStrategy(String component) {
        IRegistorSmsService strategy = strategyMap.get(component);
        if (strategy == null) {
            throw new RuntimeException("未找到注册短信验证码发送策略");
        }
        return strategy;
    }
}
