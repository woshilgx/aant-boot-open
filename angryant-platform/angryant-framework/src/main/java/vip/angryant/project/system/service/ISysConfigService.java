package vip.angryant.project.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.angryant.project.system.entity.SysConfig;

import java.util.List;
import java.util.Map;

/**
 * 参数配置 服务层
 *
 * @author lgx
 * @date 2020-04-30
 */
public interface ISysConfigService extends IService<SysConfig> {
    /**
     * 查询参数配置信息
     *
     * @param configId 参数配置ID
     * @return 参数配置信息
     */
    public SysConfig selectConfigById(String configId);

    /**
     * 根据键名查询参数配置信息
     *
     * @param configKey 参数键名
     * @return 参数键值
     */
    public String selectConfigByKey(String configKey);

    /**
     * 查询参数配置列表
     *
     * @param config 参数配置信息
     * @return 参数配置集合
     */
    public List<SysConfig> selectConfigList(SysConfig config);

    /**
     * 新增参数配置
     *
     * @param config 参数配置信息
     * @return 结果
     */
    public int insertConfig(SysConfig config);

    /**
     * 修改参数配置
     *
     * @param config 参数配置信息
     * @return 结果
     */
    public int updateConfig(SysConfig config);

    /**
     * 修改参数配置
     *
     * @param config 参数配置信息
     * @return 结果
     */
    public int updateConfigByKey(SysConfig config);

    /**
     * 删除参数配置信息
     *
     * @param configId 参数ID
     * @return 结果
     */
    public int deleteConfigById(String configId);

    /**
     * 批量删除参数信息
     *
     * @param configIds 需要删除的参数ID
     * @return 结果
     */
    public int deleteConfigByIds(String[] configIds);

    /**
     * 校验参数键名是否唯一
     *
     * @param config 参数信息
     * @return 结果
     */
    public String checkConfigKeyUnique(SysConfig config);

    /**
     * 根据配置键和JSON中的key获取对应的value值
     */
    String getJsonConfigValue(String configKey, String jsonKey);

    /**
     * 根据配置键获取整个JSON配置列表
     */
    List<Map<String, Object>> getJsonConfigList(String configKey);

    // ========== JSON 配置批量操作方法 ==========

    /**
     * 保存 JSON 配置（新增或更新）
     * 如果配置不存在则新增，存在则更新
     *
     * @param configKey 配置键
     * @param items 配置项列表 [{key: xxx, value: xxx, description: xxx}]
     * @param configType 配置类型（可选，为空时使用默认值）
     */
    void saveJsonConfig(String configKey, List<Map<String, Object>> items, String configType);

    /**
     * 更新 JSON 配置中的单个配置项
     *
     * @param configKey 配置键
     * @param itemKey 配置项 key
     * @param itemValue 配置项 value
     * @param description 配置项描述（可选）
     */
    void updateJsonConfigItem(String configKey, String itemKey, String itemValue, String description);

    /**
     * 批量更新 JSON 配置项
     *
     * @param configKey 配置键
     * @param updates 配置项更新映射 {itemKey: itemValue}
     */
    void updateJsonConfigItems(String configKey, Map<String, String> updates);

    /**
     * 清除指定配置的缓存
     * 包括 Redis 缓存和本地缓存（如果有）
     *
     * @param configKey 配置键
     */
    void clearConfigCache(String configKey);

    /**
     * 获取或创建 JSON 配置
     * 如果配置不存在，使用默认值创建
     *
     * @param configKey 配置键
     * @param defaultItems 默认配置项
     * @param configType 配置类型（可选，为空时使用默认值）
     * @return 配置项列表
     */
    List<Map<String, Object>> getOrCreateJsonConfig(
        String configKey,
        List<Map<String, Object>> defaultItems,
        String configType
    );
}
