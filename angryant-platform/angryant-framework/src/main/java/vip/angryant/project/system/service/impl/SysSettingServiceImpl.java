package vip.angryant.project.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.project.system.entity.SysSetting;
import vip.angryant.project.system.event.SettingChangeEvent;
import vip.angryant.project.system.mapper.SysSettingMapper;
import vip.angryant.project.system.service.ISysSettingService;

import java.util.Collection;
import java.util.List;

/**
 * 系统设置Service业务层处理
 *
 * @author xhq
 * @date 2020-10-02
 */
@Service
public class SysSettingServiceImpl extends ServiceImpl<SysSettingMapper, SysSetting> implements ISysSettingService {

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;



    @Override
    public synchronized int save(List<SysSetting> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }

        SysSetting first = list.get(0);

        String settingType = first.getSettingType();

        Collection<String> keys = redisCache.keys(settingType + "*");
        redisCache.deleteObject(keys);

        int count = list.size();

        this.baseMapper.deletePhysicsSysSettingByType(settingType);

        this.saveBatch(list);

        applicationEventPublisher.publishEvent(new SettingChangeEvent(this, first.getSettingType()));
        return count;
    }


    @Override
    public List<SysSetting> getList(String settiongType, List<SysSetting> defaultSetting) {
        QueryWrapper<SysSetting> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(SysSetting::getSettingType, settiongType);
        List<SysSetting> list = this.baseMapper.selectList(wrapper);

        defaultSetting.forEach(item -> {
            SysSetting setting = findByKey(item.getSettingKey(), list);
            if (setting != null) {
                item.setId(setting.getId());
                item.setSettingValue(setting.getSettingValue());
            }
        });

        return defaultSetting;
    }


    @Override
    public Object getByKey(String settiongType, String key) {

        String finalKey = settiongType + key;
        Object value = redisCache.getCacheObject(finalKey);
        if (ObjectUtils.isEmpty(value)) {
            QueryWrapper<SysSetting> wrapper = new QueryWrapper<>();
            wrapper.lambda().eq(SysSetting::getSettingType, settiongType);
            wrapper.lambda().eq(SysSetting::getSettingKey, key);
            wrapper.last("limit 1");
            SysSetting setting = this.baseMapper.selectOne(wrapper);
            if (setting == null) {
                return "";
            }

            String valueDb = setting.getSettingValue();

            redisCache.setCacheObject(finalKey, valueDb);
            return valueDb;
        }

        return value;
    }

    @Override
    public SysSetting findByKey(String key, List<SysSetting> list) {
        return list.stream().filter(i -> i.getSettingKey().equalsIgnoreCase(key)).findFirst().orElse(null);
    }
}
