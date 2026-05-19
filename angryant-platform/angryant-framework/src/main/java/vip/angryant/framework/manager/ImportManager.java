package vip.angryant.framework.manager;

import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.framework.tenant.InitData;

import javax.annotation.PostConstruct;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年12月08日 22:10:00
 */
@Component
public class ImportManager {

    @Autowired
    private RedisCache redisCache;

    private String importRedisCache = "redis_import_key";

    @InitData
    private void init()
    {
        String key = importRedisCache;
        Collection<String> keys = redisCache.keys(key + "*");
        redisCache.deleteObject(keys);
    }


    // 进度信息
    public JSONObject importProcess(String key){
        boolean has = redisCache.hasKey(key);
        if (!has){
            return null;
        }


        JSONObject ret = redisCache.getCacheObject(key);
        int total = ret.getInteger("total");
        int curr = ret.getInteger("curr");
        if (total == curr){
            redisCache.deleteObject(key);
            return null;
        }

        return ret;
    }


    public void updateProcess(String key,int curr){
        JSONObject ret = this.importProcess(key);
        if (ret == null){
            return;
        }
        ret.put("curr",curr);
        Long timeout = this.redisCache.getExpire(key,TimeUnit.SECONDS);

        this.redisCache.setCacheObject(key,ret,timeout.intValue(),TimeUnit.SECONDS);
    }


    public void addProcess(String key,int total,String title,int timeout){
        JSONObject ret = new JSONObject();
        ret.put("title",title);
        ret.put("curr",0);
        ret.put("total",total);

        this.redisCache.setCacheObject(key,ret,timeout, TimeUnit.SECONDS);
    }


    public void removeProcess(String key){
        redisCache.deleteObject(key);
    }


}
