package vip.angryant.common.utils.redis;

import org.springframework.data.redis.core.RedisTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年09月17日 22:27:00
 */
public class RedisListUtil<T extends IRedisListItem> {

    private RedisTemplate redisTemplate;

    private Map<String,Long> indexCache;

    private String redisKey;

    public RedisListUtil(RedisTemplate redisTemplate, String redisKey) {
        this.redisTemplate = redisTemplate;
        this.redisKey = redisKey;
        this.indexCache = new HashMap<>();
    }

    public void push(T t){
        indexCache.put(t.getId(),redisTemplate.opsForList().leftPush(redisKey, t));
    }

    public void push(List<T> t){
        t.forEach(i->{
            indexCache.put(i.getId(),redisTemplate.opsForList().leftPush(redisKey, t));
        });

    }

    public T pop(){
        T data = (T) redisTemplate.opsForList().rightPop(redisKey);
        indexCache.remove(data.getId());
        return data;
    }

    public boolean update(T t){
        Long i = indexCache.get(t.getId());
        if (i == null){
            return false;
        }
        T old = (T) redisTemplate.opsForList().index(redisKey,i);
        if (old == null){
            return false;
        }
        redisTemplate.opsForList().remove(redisKey,0,old);
        redisTemplate.opsForList().leftPushIfPresent(redisKey,t);
        return true;
    }

    public boolean remove(T t){
        Long i = indexCache.get(t.getId());
        if (i == null){
            return false;
        }
        T old = (T) redisTemplate.opsForList().index(redisKey,i);
        if (old == null){
            return false;
        }
        redisTemplate.opsForList().remove(redisKey,0,old);
        indexCache.remove(t.getId());
        return true;
    }
}
