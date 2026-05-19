package vip.angryant.project.monitor.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.connection.DataType;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.monitor.controller.vo.CacheVo;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 缓存监控
 * @author lgx
 */
@RestController
@RequestMapping("/monitor/cache")
public class CacheController
{
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping()
    public AjaxResult getInfo() throws Exception
    {
        Properties info = (Properties) redisTemplate.execute((RedisCallback<Object>) connection -> connection.info());
        Properties commandStats = (Properties) redisTemplate.execute((RedisCallback<Object>) connection -> connection.info("commandstats"));
        Object dbSize = redisTemplate.execute((RedisCallback<Object>) connection -> connection.dbSize());

        Map<String, Object> result = new HashMap<>(3);
        result.put("info", info);
        result.put("dbSize", dbSize);

        List<Map<String, String>> pieList = new ArrayList<>();
        commandStats.stringPropertyNames().forEach(key -> {
            Map<String, String> data = new HashMap<>(2);
            String property = commandStats.getProperty(key);
            data.put("name", StringUtils.removeStart(key, "cmdstat_"));
            data.put("value", StringUtils.substringBetween(property, "calls=", ",usec"));
            pieList.add(data);
        });
        result.put("commandStats", pieList);
        return AjaxResult.success(result);
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping("/getNames")
    public AjaxResult getNames()
    {
        try {
            // 从Redis中动态获取所有的缓存名称
            Set<String> allKeys = redisTemplate.keys("*");
            if (allKeys == null) {
                return AjaxResult.success(new ArrayList<>());
            }

            // 提取缓存名称（根据业务规则，这里假设缓存名称是键的第一个部分）
            Set<String> cacheNames = allKeys.stream()
                    .map(key -> extractCacheName(key))
                    .filter(StringUtils::isNotEmpty)
                    .collect(Collectors.toSet());

            // 转换为CacheVo列表
            List<CacheVo> cacheList = cacheNames.stream()
                    .map(cacheName -> new CacheVo(cacheName, getCacheRemark(cacheName)))
                    .sorted(Comparator.comparing(CacheVo::getCacheName))
                    .collect(Collectors.toList());

            return AjaxResult.success(cacheList);
        } catch (Exception e) {
            return AjaxResult.error("获取缓存名称失败: " + e.getMessage());
        }
    }

    /**
     * 从键中提取缓存名称
     * 根据您的键命名规则进行调整
     */
    private String extractCacheName(String key) {
        if (StringUtils.isEmpty(key)) {
            return "";
        }

        // 示例1: 如果键格式为 "cacheName:keyPart1:keyPart2"
        // 返回第一个冒号前的部分作为缓存名称
        int firstColonIndex = key.indexOf(':');
        if (firstColonIndex > 0) {
            return key.substring(0, firstColonIndex);
        }

        // 示例2: 如果键没有冒号分隔，直接返回整个键
        // 或者根据其他规则提取

        return key;
    }

    /**
     * 根据缓存名称获取备注信息
     * 可以维护一个映射表，或者从配置文件中读取
     */
    private String getCacheRemark(String cacheName) {
        // 可以在这里维护一个缓存名称到备注的映射
        Map<String, String> remarkMap = new HashMap<>();
        remarkMap.put("login_tokens", "用户信息");
        remarkMap.put("sys_config", "配置信息");
        remarkMap.put("sys_dict", "数据字典");
        remarkMap.put("captcha_codes", "验证码");
        remarkMap.put("repeat_submit", "防重提交");
        remarkMap.put("rate_limit", "限流处理");
        remarkMap.put("pwd_err_cnt", "密码错误次数");

        // 添加其他缓存名称的映射...

        return remarkMap.getOrDefault(cacheName, "系统缓存");
    }

    /**
     * 获取所有缓存key（支持分页和查询）
     */
    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping("/getAllKeys")
    public AjaxResult getAllKeys(
            @RequestParam(defaultValue = "0") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String searchKey) {

        try {
            // 获取所有匹配的key
            Set<String> allKeys;
            if (StringUtils.isNotEmpty(searchKey)) {
                allKeys = redisTemplate.keys("*" + searchKey + "*");
            } else {
                allKeys = redisTemplate.keys("*");
            }

            if (allKeys == null) {
                allKeys = new TreeSet<>();
            }

            // 转换为有序集合
            TreeSet<String> sortedKeys = new TreeSet<>(allKeys);
            List<String> keyList = new ArrayList<>(sortedKeys);

            // 手动分页
            int total = keyList.size();
            int fromIndex = pageNum * pageSize;
            if (fromIndex >= total) {
                return AjaxResult.success(new PageImpl<>(new ArrayList<>(), PageRequest.of(pageNum, pageSize), total));
            }

            int toIndex = Math.min(fromIndex + pageSize, total);
            List<String> pageContent = keyList.subList(fromIndex, toIndex);

            // 构建分页对象
            Page<String> page = new PageImpl<>(pageContent, PageRequest.of(pageNum, pageSize), total);

            Map<String, Object> result = new HashMap<>();
            result.put("keys", page.getContent());
            result.put("total", page.getTotalElements());
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            result.put("totalPages", page.getTotalPages());

            return AjaxResult.success(result);
        } catch (Exception e) {
            return AjaxResult.error("获取缓存key失败: " + e.getMessage());
        }
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping("/getKeys/{cacheName}")
    public AjaxResult getCacheKeys(@PathVariable String cacheName)
    {
        Set<String> cacheKeys = redisTemplate.keys(cacheName + "*");
        return AjaxResult.success(new TreeSet<>(cacheKeys));
    }

    /**
     * 根据key获取缓存值
     */
    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping("/getValue/{cacheKey}")
    public AjaxResult getCacheValue(@PathVariable String cacheKey)
    {
        try {
            // 使用getValueAndType方法获取值和数据类型
            Map<String, Object> result = getValueAndType(cacheKey);
            if (result == null) {
                return AjaxResult.error("缓存不存在或已过期");
            }

            Object value = result.get("value");
            String dataType = (String) result.get("dataType");

            // 创建CacheVo
            CacheVo sysCache = new CacheVo("", cacheKey, value != null ? value.toString() : "");
            sysCache.setDataType(dataType); // 设置数据类型

            // 如果可能，设置缓存名称
            if (cacheKey.contains(":")) {
                String cacheName = cacheKey.substring(0, cacheKey.indexOf(":"));
                sysCache.setCacheName(cacheName);
            } else {
                sysCache.setCacheName(cacheKey);
            }

            return AjaxResult.success(sysCache);
        } catch (Exception e) {
            return AjaxResult.error("获取缓存值失败: " + e.getMessage());
        }
    }

    /**
     * 获取缓存值和数据类型
     */
    private Map<String, Object> getValueAndType(String key) {
        try {
            // 首先检查键是否存在
            if (Boolean.FALSE.equals(redisTemplate.hasKey(key))) {
                return null;
            }

            // 获取键的数据类型
            DataType type = redisTemplate.type(key);
            if (type == null) {
                return null;
            }

            Map<String, Object> result = new HashMap<>();
            result.put("dataType", type.toString());

            // 根据不同类型获取值
            switch (type) {
                case STRING:
                    try {
                        result.put("value", redisTemplate.opsForValue().get(key));
                        break;
                    } catch (Exception e) {
                        result.put("value", "String value (unable to decode)");
                        break;
                    }

                case LIST:
                    // 获取列表的所有元素
                    try {
                        List<String> list = redisTemplate.opsForList().range(key, 0, -1);
                        result.put("value", list != null ? String.join(", ", list) : null);
                        break;
                    } catch (Exception e) {
                        result.put("value", "List value (unable to decode)");
                        break;
                    }

                case SET:
                    // 获取集合的所有成员
                    try {
                        Set<String> set = redisTemplate.opsForSet().members(key);
                        result.put("value", set != null ? String.join(", ", set) : null);
                        break;
                    } catch (Exception e) {
                        result.put("value", "Set value (unable to decode)");
                        break;
                    }

                case ZSET:
                    // 获取有序集合的所有成员（带分数）
                    try {
                        Set<ZSetOperations.TypedTuple<String>> zset = redisTemplate.opsForZSet().rangeWithScores(key, 0, -1);
                        if (zset == null) {
                            result.put("value", null);
                        } else {
                            List<String> zsetValues = new ArrayList<>();
                            for (ZSetOperations.TypedTuple<String> tuple : zset) {
                                zsetValues.add(tuple.getValue() + "(" + tuple.getScore() + ")");
                            }
                            result.put("value", String.join(", ", zsetValues));
                        }
                        break;
                    } catch (Exception e) {
                        result.put("value", "ZSet value (unable to decode)");
                        break;
                    }

                case HASH:
                    // 获取哈希的所有字段和值
                    try {
                        Map<Object, Object> hash = redisTemplate.opsForHash().entries(key);
                        if (hash == null) {
                            result.put("value", null);
                        } else {
                            List<String> hashValues = new ArrayList<>();
                            for (Map.Entry<Object, Object> entry : hash.entrySet()) {
                                hashValues.add(entry.getKey() + "=" + entry.getValue());
                            }
                            result.put("value", String.join(", ", hashValues));
                        }
                        break;
                    } catch (Exception e) {
                        result.put("value", "Hash value (unable to decode)");
                        break;
                    }

                default:
                    result.put("value", "Unsupported data type: " + type);
                    break;
            }

            return result;
        } catch (Exception e) {
            // 记录错误日志
            System.err.println("Error getting value for key " + key + ": " + e.getMessage());
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("dataType", "UNKNOWN");
            errorResult.put("value", "Error: " + e.getMessage());
            return errorResult;
        }
    }

    /**
     * 尝试获取不同类型的缓存值（保持原有方法，用于其他地方）
     */
    private Object getValueByType(String key) {
        Map<String, Object> result = getValueAndType(key);
        return result != null ? result.get("value") : null;
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:del')")
    @DeleteMapping("/clearCacheName/{cacheName}")
    public AjaxResult clearCacheName(@PathVariable String cacheName)
    {
        try {
            Collection<String> cacheKeys = redisTemplate.keys(cacheName + "*");
            if (cacheKeys != null && !cacheKeys.isEmpty()) {
                redisTemplate.delete(cacheKeys);
                return AjaxResult.success("成功删除 " + cacheKeys.size() + " 个缓存");
            }
            return AjaxResult.success("未找到匹配的缓存");
        } catch (Exception e) {
            return AjaxResult.error("删除缓存失败: " + e.getMessage());
        }
    }

    /**
     * 根据key删除缓存
     */
    @PreAuthorize("@ss.hasPermi('monitor:cache:del')")
    @DeleteMapping("/deleteByKey/{cacheKey}")
    public AjaxResult deleteByKey(@PathVariable String cacheKey)
    {
        try {
            Boolean result = redisTemplate.delete(cacheKey);
            if (Boolean.TRUE.equals(result)) {
                return AjaxResult.success("删除成功");
            } else {
                return AjaxResult.error("缓存不存在或删除失败");
            }
        } catch (Exception e) {
            // 如果是数据类型错误，也允许删除
            if (e.getMessage().contains("WRONGTYPE")) {
                try {
                    Boolean result = redisTemplate.delete(cacheKey);
                    if (Boolean.TRUE.equals(result)) {
                        return AjaxResult.success("删除成功");
                    }
                } catch (Exception ex) {
                    return AjaxResult.error("删除缓存失败: " + ex.getMessage());
                }
            }
            return AjaxResult.error("删除缓存失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除缓存
     */
    @PreAuthorize("@ss.hasPermi('monitor:cache:del')")
    @DeleteMapping("/batchDelete")
    public AjaxResult batchDelete(@RequestParam List<String> cacheKeys)
    {
        try {
            if (cacheKeys != null && !cacheKeys.isEmpty()) {
                Long count = redisTemplate.delete(cacheKeys);
                return AjaxResult.success("成功删除 " + count + " 个缓存");
            }
            return AjaxResult.error("请选择要删除的缓存");
        } catch (Exception e) {
            return AjaxResult.error("批量删除缓存失败: " + e.getMessage());
        }
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:del')")
    @DeleteMapping("/clearCacheAll")
    public AjaxResult clearCacheAll()
    {
        try {
            Collection<String> cacheKeys = redisTemplate.keys("*");
            if (cacheKeys != null && !cacheKeys.isEmpty()) {
                redisTemplate.delete(cacheKeys);
                return AjaxResult.success("成功清空所有缓存，共 " + cacheKeys.size() + " 个");
            }
            return AjaxResult.success("缓存已为空");
        } catch (Exception e) {
            return AjaxResult.error("清空缓存失败: " + e.getMessage());
        }
    }
}