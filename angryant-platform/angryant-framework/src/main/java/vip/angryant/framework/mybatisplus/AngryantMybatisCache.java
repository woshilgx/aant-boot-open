package vip.angryant.framework.mybatisplus;

import com.sun.org.apache.xpath.internal.operations.Bool;
import org.apache.ibatis.cache.Cache;
import org.apache.ibatis.cache.CacheException;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.framework.datasource.DynamicDataSourceContextHolder;

import java.util.HashMap;
import java.util.Map;

public class AngryantMybatisCache implements Cache {
    private final String id;

    private final Map<Object, Object> cache = new HashMap<>();

    public AngryantMybatisCache(String id) {
        this.id = id;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public int getSize() {
        return cache.size();
    }

    @Override
    public void putObject(Object key, Object value) {
        boolean flag = PropertiesUtil.get("angryant.tenant.open", Boolean.class, false);
        if (flag) {
            key = DynamicDataSourceContextHolder.getDataSourceType() + key;
        }
        cache.put(key, value);
    }

    @Override
    public Object getObject(Object key) {
        boolean flag = PropertiesUtil.get("angryant.tenant.open", Boolean.class, false);
        if (flag) {
            key = DynamicDataSourceContextHolder.getDataSourceType() + key;
        }
        return cache.get(key);
    }

    @Override
    public Object removeObject(Object key) {
        boolean flag = PropertiesUtil.get("angryant.tenant.open", Boolean.class, false);
        if (flag) {
            key = DynamicDataSourceContextHolder.getDataSourceType() + key;
        }
        return cache.remove(key);
    }

    @Override
    public void clear() {
        cache.clear();
    }

    @Override
    public boolean equals(Object o) {
        if (getId() == null) {
            throw new CacheException("Cache instances require an ID.");
        }
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cache)) {
            return false;
        }

        Cache otherCache = (Cache) o;
        return getId().equals(otherCache.getId());
    }

    @Override
    public int hashCode() {
        if (getId() == null) {
            throw new CacheException("Cache instances require an ID.");
        }
        return getId().hashCode();
    }
}
