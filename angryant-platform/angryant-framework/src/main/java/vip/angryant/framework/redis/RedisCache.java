package vip.angryant.framework.redis;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.*;
import org.springframework.stereotype.Component;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * spring redis 工具类
 *
 * @author lgx
 * @date 2020-04-30
 **/
@SuppressWarnings(value = {"unchecked", "rawtypes"})
@Component
public class RedisCache {

    @Autowired
    public RedisTemplate redisTemplate;

    @Value("${angryant.name}")
    private String appName;
    @Value("${angryant.tenant.open}")
    private boolean tenant = false;

    private String getKey(String key) {
        if (tenant) {
            return appName + "_" + DynamicDataSourceContextHolder.getDataSourceType() + "_" + key;
        }
        return appName + "_" + key;
    }

    private String getKey(String key, String tenantCode) {
        if (tenant) {
            return appName + "_" + tenantCode + "_" + key;
        }
        return appName + "_" + key;
    }

    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key   缓存的键值
     * @param value 缓存的值
     * @return 缓存的对象
     */
    public <T> ValueOperations<String, T> setCacheObject(String key, T value) {

        key = getKey(key);
        ValueOperations<String, T> operation = redisTemplate.opsForValue();
        operation.set(key, value);
        return operation;
    }

    public boolean hasKey(String key) {
        key = getKey(key);
        return this.redisTemplate.hasKey(key);
    }

    /**
     * 缓存基本的对象，Integer、String、实体类等
     *
     * @param key      缓存的键值
     * @param value    缓存的值
     * @param timeout  时间
     * @param timeUnit 时间颗粒度
     * @return 缓存的对象
     */
    public <T> ValueOperations<String, T> setCacheObject(String key, T value, Integer timeout, TimeUnit timeUnit) {
        key = getKey(key);
        ValueOperations<String, T> operation = redisTemplate.opsForValue();
        operation.set(key, value, timeout, timeUnit);
        return operation;
    }

    /**
     * 获得缓存的基本对象。
     *
     * @param key 缓存键值
     * @return 缓存键值对应的数据
     */
    public <T> T getCacheObject(String key) {
        key = getKey(key);
        ValueOperations<String, T> operation = redisTemplate.opsForValue();
        return operation.get(key);
    }


    /**
     * 获取不同租户下的缓存
     *
     * @param key
     * @param tenant
     * @param <T>
     * @return
     * @Auth xhq
     */
    public <T> T getCacheObject(String key, String tenant) {
        key = getKey(key, tenant);
        ValueOperations<String, T> operation = redisTemplate.opsForValue();
        return operation.get(key);
    }

    /**
     * 删除单个对象
     *
     * @param key
     */
    public void deleteObject(String key) {
        key = getKey(key);
        redisTemplate.delete(key);
    }

    /**
     * 删除集合对象
     *
     * @param collection
     */
    public void deleteObject(Collection collection) {
        redisTemplate.delete(collection);
    }

    /**
     * 缓存List数据
     *
     * @param key      缓存的键值
     * @param dataList 待缓存的List数据
     * @return 缓存的对象
     */
    public <T> ListOperations<String, T> setCacheList(String key, List<T> dataList) {
        key = getKey(key);
        ListOperations listOperation = redisTemplate.opsForList();
        if (null != dataList) {
            int size = dataList.size();
            for (int i = 0; i < size; i++) {
                listOperation.rightPush(key, dataList.get(i));
            }
        }
        return listOperation;
    }

    /**
     * 列表右边插入列表
     *
     * @param key
     * @param date
     * @param timeOut
     * @param timeUnit
     * @param <T>
     * @return
     */
    public <T> ListOperations<String, T> addCacheListItem(String key, T date, long timeOut, TimeUnit timeUnit) {
        key = getKey(key);
        ListOperations listOperation = redisTemplate.opsForList();
        listOperation.rightPush(key, date);

        redisTemplate.expire(key, timeOut, timeUnit);
        return listOperation;
    }

    public <T> ListOperations<String, T> addCacheListItem(String key, T date) {
        key = getKey(key);
        ListOperations listOperation = redisTemplate.opsForList();
        listOperation.rightPush(key, date);

        return listOperation;
    }

    public <T> T leftPopCacheListItem(String key) {
        key = getKey(key);
        ListOperations listOperation = redisTemplate.opsForList();
        return (T) listOperation.leftPop(key);
    }

    /**
     * 获得缓存的list对象
     *
     * @param key 缓存的键值
     * @return 缓存键值对应的数据
     */
    public <T> List<T> getCacheList(String key) {
        key = getKey(key);

        ListOperations<String, T> listOperation = redisTemplate.opsForList();
        return listOperation.range(key, 0, -1);

//        List<T> dataList = new ArrayList<T>();
//        Long size = listOperation.size(key);
//
//
//        for (int i = 0; i < size; i++) {
//            dataList.add(listOperation.index(key, i));
//        }
//        return dataList;
    }

    /**
     * 删除list中的元素
     *
     * @param listKey
     * @param v
     * @param comparable
     * @return java.util.List<T> 返回已经删除的元素
     * @author xhq
     * @date 2021-08-30 14:52
     **/
    public <T, V> List<T> removeFromList(String listKey, V v, RedisListComparable<T, V> comparable) {
        listKey = getKey(listKey);
        List<T> list = this.getCacheList(listKey);
        List<T> target = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            T t1 = list.get(i);
            boolean ret = comparable.compare(list.get(i), v);
            if (ret == true) {
                redisTemplate.opsForList().remove(listKey, 0, t1);
                target.add(t1);
            }
        }


        return target;
    }

    public long removeFromList(String listKey, Object v) {
        listKey = getKey(listKey);
       return redisTemplate.opsForList().remove(listKey,0l,v);
    }

    /**
     * 缓存Set
     *
     * @param key     缓存键值
     * @param dataSet 缓存的数据
     * @return 缓存数据的对象
     */
    public <T> BoundSetOperations<String, T> setCacheSet(String key, Set<T> dataSet) {
        key = getKey(key);
        BoundSetOperations<String, T> setOperation = redisTemplate.boundSetOps(key);
        Iterator<T> it = dataSet.iterator();
        while (it.hasNext()) {
            setOperation.add(it.next());
        }
        return setOperation;
    }

    /**
     * 获得缓存的set
     *
     * @param key
     * @return
     */
    public <T> Set<T> getCacheSet(String key) {
        key = getKey(key);
        BoundSetOperations<String, T> operation = redisTemplate.boundSetOps(key);
        Set<T> dataSet = operation.members();
        return dataSet;
    }

    /**
     * 缓存Map
     *
     * @param key
     * @param dataMap
     * @return
     */
    public <T> HashOperations<String, String, T> setCacheMap(String key, Map<String, T> dataMap) {
        key = getKey(key);
        HashOperations hashOperations = redisTemplate.opsForHash();
        if (null != dataMap) {
            for (Map.Entry<String, T> entry : dataMap.entrySet()) {
                hashOperations.put(key, entry.getKey(), entry.getValue());
            }
        }
        return hashOperations;
    }

    /**
     * 获得缓存的Map
     *
     * @param key
     * @return
     */
    public <T> Map<String, T> getCacheMap(String key) {
        key = getKey(key);
        Map<String, T> map = redisTemplate.opsForHash().entries(key);
        return map;
    }

    /**
     * 获得缓存的基本对象列表
     *
     * @param pattern 字符串前缀
     * @return 对象列表
     */
    public Collection<String> keys(String pattern) {
        pattern = getKey(pattern);
        return redisTemplate.keys(pattern);
    }

    public Long getExpire(String key, TimeUnit timeUnit) {
        key = getKey(key);
        return this.redisTemplate.getExpire(key, timeUnit);
    }

    /**
     * 验证码不需要分租户隔离
     */
    public String getValidCode(String verifyKey) {
        ValueOperations<String, String> operation = redisTemplate.opsForValue();
        return operation.get(verifyKey);
    }

    /**
     * 验证码不需要分租户隔离
     */
    public void setValidCode(String verifyKey, String value) {
        ValueOperations<String, String> operation = redisTemplate.opsForValue();
        operation.set(verifyKey, value, 300l, TimeUnit.SECONDS);
    }

    /**
     * 验证码不需要分租户隔离
     */
    public void deleteValidCode(String verifyKey) {
        redisTemplate.delete(verifyKey);
    }

    public Double zSetScore(String key, Object o) {
        key = getKey(key);
        return redisTemplate.opsForZSet().score(key, o);
    }

    public <V> Boolean zSetAdd(String key, V value, double score) {
        key = getKey(key);
        return redisTemplate.opsForZSet().add(key, value, score);
    }

    public <V> Long zSetRemove( String key, Object... values) {
        key = getKey(key);
        return redisTemplate.opsForZSet().remove(key, values);
    }

    public <V>Set<V> rangeByScore( String key,  double min, double max) {
        key = getKey(key);
        return redisTemplate.opsForZSet().rangeByScore(key, min,max);
    }

    public Boolean expire(String key, final long timeout, final TimeUnit unit) {
        key = getKey(key);
        return redisTemplate.expire(key, timeout, unit);
    }

    public <V> Double zSetIncrementScore(String key, V value, double delta) {
        key = getKey(key);
        return redisTemplate.opsForZSet().incrementScore(key, value, delta);
    }

    public <V> Long listLeftPush(String key, V value) {
        key = getKey(key);
        return redisTemplate.opsForList().leftPush(key, value);
    }

    public <V> V listRightPop(String key) {
        key = getKey(key);
        return (V) redisTemplate.opsForList().rightPop(key);
    }

    public <V> List<V> listRightGet(String key, int count) {
        key = getKey(key);
        long size = redisTemplate.opsForList().size(key);
        if (size == 0) {
            return new ArrayList<>();
        }

        if (count >= size) {
            return redisTemplate.opsForList().range(key, 0, size - 1);
        }

        return redisTemplate.opsForList().range(key, size - count, size - 1);
    }

    public long listRemove(String key, int count, Object val) {
        key = getKey(key);
        return redisTemplate.opsForList().remove(key, count, val);
    }


    public <V> List<V> multiGet(Collection<String> key) {
        List keys = key.stream().map(i -> getKey(i)).collect(Collectors.toList());
        return redisTemplate.opsForValue().multiGet(keys);
    }

    /**
     * 递增
     *
     * @param key 缓存键值
     * @return 递增后的值
     */
    public Long increment(String key) {
        key = getKey(key);
        return redisTemplate.opsForValue().increment(key);
    }

    /**
     * 递增（指定增量）
     *
     * @param key       缓存键值
     * @param increment 增量
     * @return 递增后的值
     */
    public Long increment(String key, long increment) {
        key = getKey(key);
        return redisTemplate.opsForValue().increment(key, increment);
    }

}
