package vip.angryant.project.system.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.angryant.common.constant.UserConstants;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.IdUtils;
import vip.angryant.common.utils.PropertiesUtil;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.redis.RedisCache;
import vip.angryant.project.system.entity.SysConfig;
import vip.angryant.project.system.mapper.SysConfigMapper;
import vip.angryant.project.system.service.ISysConfigService;

import java.util.*;

/**
 * 参数配置 服务层实现
 *
 * @author lgx
 * @date 2020-04-30
 */
@Service
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements ISysConfigService {

    // Redis 键前缀
    private static final String REDIS_CONFIG_KEY_PREFIX = "SysConfig:";

    @Autowired
    private SysConfigMapper configMapper;

    @Autowired
    private RedisCache redisCache;



    /**
     * 获取带前缀的 Redis 键
     */
    private String getRedisKey(String configKey) {
        return REDIS_CONFIG_KEY_PREFIX + configKey;
    }

    /**
     * 查询参数配置信息
     *
     * @param configId 参数配置ID
     * @return 参数配置信息
     */
    @Override
    public SysConfig selectConfigById(String configId) {
        SysConfig config = new SysConfig();
        config.setConfigId(configId);
        return configMapper.selectConfig(config);
    }

    /**
     * 根据键名查询参数配置信息
     *
     * @param configKey 参数key
     * @return 参数键值
     */
    @Override
    public String selectConfigByKey(String configKey) {
        // ========== 新增：检查是否启用配置缓存 ==========
        // 用于首次初始化时跳过缓存，直接读取数据库
        Boolean enableCache = PropertiesUtil.get("oss-v2.config.enable-cache", Boolean.class, true);
        if (!enableCache) {
            // 缓存已关闭，直接查数据库
            SysConfig config = new SysConfig();
            config.setConfigKey(configKey);
            SysConfig retConfig = configMapper.selectConfig(config);
            return retConfig != null ? retConfig.getConfigValue() : "";
        }
        // ========== 缓存开关结束 ==========

        // 原有逻辑：使用 Redis 缓存
        String redisKey = getRedisKey(configKey);
        String configValue = redisCache.getCacheObject(redisKey);
        if (StringUtils.isBlank(configValue)) {
            SysConfig config = new SysConfig();
            config.setConfigKey(configKey);
            SysConfig retConfig = configMapper.selectConfig(config);
            if (retConfig != null) {
                redisCache.setCacheObject(redisKey, retConfig.getConfigValue());
                return retConfig.getConfigValue();
            } else {
                return "";
            }
        } else {
            return configValue;
        }
    }

    /**
     * 查询参数配置列表
     *
     * @param config 参数配置信息
     * @return 参数配置集合
     */
    @Override
    public List<SysConfig> selectConfigList(SysConfig config) {
        return configMapper.selectConfigList(config);
    }

    /**
     * 新增参数配置
     *
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public int insertConfig(SysConfig config) {
        config.setConfigId(IdUtils.simpleUUID());
        return configMapper.insertConfig(config);
    }

    /**
     * 修改参数配置
     *
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public int updateConfig(SysConfig config) {
        redisCache.deleteObject(getRedisKey(config.getConfigKey()));
        return configMapper.updateConfig(config);
    }

    /**
     *  根据参数key更新数据
     * <br/>author: lgx
     * <br/>date: 2020/6/16
     * @param config
     * @return int
     */
    @Override
    public int updateConfigByKey(SysConfig config) {
        redisCache.deleteObject(getRedisKey(config.getConfigKey()));
        return configMapper.updateConfigByKey(config);
    }


    /**
     * 删除参数配置信息
     *
     * @param configId 参数ID
     * @return 结果
     */
    @Override
    public int deleteConfigById(String configId) {
        SysConfig sysConfig = baseMapper.selectById(configId);
        if (sysConfig != null) {
            redisCache.deleteObject(getRedisKey(sysConfig.getConfigKey()));
        }
        return configMapper.deleteConfigById(configId);
    }

    /**
     * 批量删除参数信息
     *
     * @param configIds 需要删除的参数ID
     * @return 结果
     */
    @Override
    public int deleteConfigByIds(String[] configIds) {
        if (configIds != null && configIds.length > 0) {
            List<String> configIdList = new ArrayList<>(Arrays.asList(configIds));
            List<SysConfig> sysConfigList = baseMapper.selectBatchIds(configIdList);
            for (SysConfig sysConfig : sysConfigList) {
                redisCache.deleteObject(getRedisKey(sysConfig.getConfigKey()));
            }
        }
        return configMapper.deleteConfigByIds(configIds);
    }

    /**
     * 校验参数键名是否唯一
     *
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public String checkConfigKeyUnique(SysConfig config) {
        //String configId = StringUtils.isNull(config.getConfigId()) ? -1L : config.getConfigId();
        String configId = StringUtils.isNull(config.getConfigId()) ? "" : config.getConfigId();
        SysConfig info = configMapper.checkConfigKeyUnique(config.getConfigKey());
        if (StringUtils.isNotNull(info) && !info.getConfigId().equals(configId)) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 根据配置键和JSON中的key获取对应的value值
     * 适用于配置值为JSON数组格式的情况，如：[{"key":"appId","value":"abc","description":"登录标识"},{"key":"serc","value":"abc","description":"密匙"}]
     *
     * @param configKey 系统配置键
     * @param jsonKey   JSON数据中的key
     * @return 对应的value值，如果未找到返回空字符串
     */
    @Override
    public String getJsonConfigValue(String configKey, String jsonKey) {
        if (StringUtils.isBlank(configKey) || StringUtils.isBlank(jsonKey)) {
            throw new CustomException("configKey或者jsonKey不能为空");
        }

        try {
            // 获取配置的JSON字符串
            String configJson = selectConfigByKey(configKey);
            if (StringUtils.isBlank(configJson)) {
                throw new CustomException("获取不到对应json值configKey："+configKey+",jsonKey:"+jsonKey);
            }

            // 解析JSON数组
            List<Map<String, Object>> configList = JSON.parseObject(configJson,
                    new TypeReference<List<Map<String, Object>>>() {});
            // 遍历查找匹配的key
            for (Map<String, Object> configItem : configList) {
                Object itemKey = configItem.get("key");
                Object itemValue = configItem.get("value");

                if (jsonKey.equals(itemKey) && itemValue != null) {
                    String value = itemValue.toString();
                    return value;
                }
            }

            return "";
        } catch (Exception e) {
            // JSON解析异常或其他异常
           throw new CustomException("获取配置JSON值失败");
        }
    }

    /**
     * 根据配置键获取整个JSON配置列表
     *
     * @param configKey 系统配置键
     * @return JSON配置列表，如果解析失败返回空列表
     */
    @Override
    public List<Map<String, Object>> getJsonConfigList(String configKey) {
        if (StringUtils.isBlank(configKey)) {
            throw new CustomException("configKey不能为空");
        }

        try {
            // 获取配置的JSON字符串
            String configJson = selectConfigByKey(configKey);
            if (StringUtils.isBlank(configJson)) {
                return new ArrayList<>();
            }

            // 解析JSON数组
            List<Map<String, Object>> configList = JSON.parseObject(configJson,
                    new TypeReference<List<Map<String, Object>>>() {});
            return configList;
        } catch (Exception e) {
            throw new CustomException("解析配置JSON列表失败, configKey: "+configKey);
        }
    }

    // ========== JSON 配置批量操作方法实现 ==========

    /**
     * 保存 JSON 配置（新增或更新）
     */
    @Override
    @Transactional
    public void saveJsonConfig(String configKey, List<Map<String, Object>> items, String configType) {
        if (StringUtils.isBlank(configKey)) {
            throw new CustomException("configKey 不能为空");
        }
        if (items == null) {
            items = new ArrayList<>();
        }

        // 1. 构建 JSON 字符串
        String configValue = JSONArray.toJSONString(items);

        // 2. 查询现有配置
        SysConfig queryConfig = new SysConfig();
        queryConfig.setConfigKey(configKey);
        if (StringUtils.isNotBlank(configType)) {
            queryConfig.setConfigType(configType);
        }
        List<SysConfig> existingList = selectConfigList(queryConfig);
        SysConfig existing = existingList != null && !existingList.isEmpty()
            ? existingList.get(0)
            : null;

        // 3. 新增或更新
        if (existing != null && existing.getConfigId() != null) {
            // 更新现有配置
            existing.setConfigValue(configValue);
            existing.setUpdateTime(new Date());
            updateConfig(existing);
        } else {
            // 新增配置
            SysConfig newConfig = new SysConfig();
            newConfig.setConfigKey(configKey);
            newConfig.setConfigType(StringUtils.isNotBlank(configType) ? configType : "1");
            newConfig.setConfigValue(configValue);
            newConfig.setCreateTime(new Date());
            insertConfig(newConfig);
        }

        // 4. 清除缓存
        clearConfigCache(configKey);
    }

    /**
     * 更新 JSON 配置中的单个配置项
     */
    @Override
    @Transactional
    public void updateJsonConfigItem(String configKey, String itemKey, String itemValue, String description) {
        if (StringUtils.isBlank(itemKey)) {
            throw new CustomException("itemKey 不能为空");
        }

        Map<String, String> updates = new HashMap<>();
        updates.put(itemKey, itemValue);
        updateJsonConfigItems(configKey, updates);
    }

    /**
     * 批量更新 JSON 配置项
     */
    @Override
    @Transactional
    public void updateJsonConfigItems(String configKey, Map<String, String> updates) {
        if (StringUtils.isBlank(configKey)) {
            throw new CustomException("configKey 不能为空");
        }
        if (updates == null || updates.isEmpty()) {
            return;
        }

        // 1. 获取现有配置
        List<Map<String, Object>> items = getJsonConfigList(configKey);

        // 2. 更新值
        for (Map.Entry<String, String> entry : updates.entrySet()) {
            boolean found = false;
            for (Map<String, Object> item : items) {
                if (entry.getKey().equals(item.get("key"))) {
                    item.put("value", entry.getValue());
                    found = true;
                    break;
                }
            }
            if (!found) {
                // 新增配置项
                Map<String, Object> newItem = new HashMap<>();
                newItem.put("key", entry.getKey());
                newItem.put("value", entry.getValue());
                newItem.put("description", "");
                items.add(newItem);
            }
        }

        // 3. 获取配置类型（从现有配置中获取，如果没有则使用默认值）
        SysConfig queryConfig = new SysConfig();
        queryConfig.setConfigKey(configKey);
        List<SysConfig> existingList = selectConfigList(queryConfig);
        String configType = null;
        if (existingList != null && !existingList.isEmpty()) {
            configType = existingList.get(0).getConfigType();
        }

        // 4. 保存
        saveJsonConfig(configKey, items, configType);
    }

    /**
     * 清除指定配置的缓存
     */
    @Override
    public void clearConfigCache(String configKey) {
        if (StringUtils.isBlank(configKey)) {
            return;
        }

        // 清除 Redis 缓存
        String redisKey = getRedisKey(configKey);
        redisCache.deleteObject(redisKey);

        // 清除可能的 JSON 相关缓存（兼容旧版本缓存格式）
        // 例如：oss:v2:oss_v2_base:*
        Collection<String> keys = redisCache.keys("*" + configKey + "*");
        if (keys != null && !keys.isEmpty()) {
            redisCache.deleteObject(keys);
        }
    }

    /**
     * 获取或创建 JSON 配置
     */
    @Override
    @Transactional
    public List<Map<String, Object>> getOrCreateJsonConfig(
        String configKey,
        List<Map<String, Object>> defaultItems,
        String configType
    ) {
        if (StringUtils.isBlank(configKey)) {
            throw new CustomException("configKey 不能为空");
        }

        // 1. 尝试获取现有配置
        List<Map<String, Object>> items = getJsonConfigList(configKey);

        // 2. 如果不存在或为空，使用默认值创建
        if (items == null || items.isEmpty()) {
            if (defaultItems == null) {
                defaultItems = new ArrayList<>();
            }
            saveJsonConfig(configKey, defaultItems, configType);
            return defaultItems;
        }

        return items;
    }
}
